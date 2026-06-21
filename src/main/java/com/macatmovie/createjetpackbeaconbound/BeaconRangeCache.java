package com.macatmovie.createjetpackbeaconbound;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class BeaconRangeCache {
    private static final int MAX_BEACON_RADIUS = 50;
    private static final int CHECK_INTERVAL_TICKS = 20;

    private static final Map<CacheKey, CacheEntry> CACHE = new ConcurrentHashMap<>();
    private BeaconRangeCache() {
    }

    public static boolean isPlayerInsideBeaconRange(Player player) {
        Level level = player.level();
        long now = level.getGameTime();
        CacheKey key = new CacheKey(player.getUUID(), level.dimension(), level.isClientSide());
        CacheEntry cached = CACHE.get(key);

        if (cached != null && now < cached.expiresAtTick()) {
            return cached.insideRange();
        }

        boolean insideRange = scanLoadedBeacons(player);
        CACHE.put(key, new CacheEntry(now + CHECK_INTERVAL_TICKS, insideRange));
        return insideRange;
    }

    public static void invalidate(Player player) {
        Level level = player.level();
        CACHE.remove(new CacheKey(player.getUUID(), level.dimension(), level.isClientSide()));
    }

    private static boolean scanLoadedBeacons(Player player) {
        Level level = player.level();
        int playerBlockX = player.blockPosition().getX();
        int playerBlockZ = player.blockPosition().getZ();

        int minChunkX = (playerBlockX - MAX_BEACON_RADIUS) >> 4;
        int maxChunkX = (playerBlockX + MAX_BEACON_RADIUS) >> 4;
        int minChunkZ = (playerBlockZ - MAX_BEACON_RADIUS) >> 4;
        int maxChunkZ = (playerBlockZ + MAX_BEACON_RADIUS) >> 4;

        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                if (!level.hasChunk(chunkX, chunkZ)) {
                    continue;
                }

                LevelChunk chunk = level.getChunk(chunkX, chunkZ);
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (!(blockEntity instanceof BeaconBlockEntity beacon)) {
                        continue;
                    }

                    BlockPos beaconPos = beacon.getBlockPos();
                    int beaconLevel = getBeaconLevel(beacon);
                    if (beaconLevel <= 0) {
                        continue;
                    }

                    int radius = Math.min(MAX_BEACON_RADIUS, beaconLevel * 10 + 10);
                    double dx = player.getX() - (beaconPos.getX() + 0.5D);
                    double dz = player.getZ() - (beaconPos.getZ() + 0.5D);
                    if ((dx * dx + dz * dz) <= (double) radius * radius) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private static int getBeaconLevel(BeaconBlockEntity beacon) {
        Level level = beacon.getLevel();
        if (level == null) {
            return 0;
        }

        BlockPos beaconPos = beacon.getBlockPos();
        int detectedLevels = 0;

        for (int beaconLevel = 1; beaconLevel <= 4; beaconLevel++) {
            int baseY = beaconPos.getY() - beaconLevel;
            boolean validLayer = true;

            for (int x = beaconPos.getX() - beaconLevel; x <= beaconPos.getX() + beaconLevel && validLayer; x++) {
                for (int z = beaconPos.getZ() - beaconLevel; z <= beaconPos.getZ() + beaconLevel; z++) {
                    BlockPos basePos = new BlockPos(x, baseY, z);
                    if (!level.hasChunkAt(basePos) || !level.getBlockState(basePos).is(BlockTags.BEACON_BASE_BLOCKS)) {
                        validLayer = false;
                        break;
                    }
                }
            }

            if (!validLayer) {
                break;
            }

            detectedLevels = beaconLevel;
        }

        return detectedLevels;
    }

    private record CacheKey(UUID playerId, ResourceKey<Level> dimension, boolean clientSide) {
    }

    private record CacheEntry(long expiresAtTick, boolean insideRange) {
    }
}
