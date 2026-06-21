package com.macatmovie.createjetpackbeaconbound;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SafetyFallHandler {
    private static final int SLOW_FALLING_DURATION_TICKS = 60;
    private static final int SLOW_FALLING_REFRESH_THRESHOLD_TICKS = 20;

    private static final Set<UUID> RESCUE_UNTIL_LANDING = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> HAD_ACTIVE_USABLE_JETPACK_INSIDE_BEACON = ConcurrentHashMap.newKeySet();

    private SafetyFallHandler() {
    }

    public static void onInsideBeaconRangeTick(Player player) {
        if (player.level().isClientSide()) {
            return;
        }

        UUID id = player.getUUID();
        RESCUE_UNTIL_LANDING.remove(id);

        if (player instanceof ServerPlayer serverPlayer
            && !serverPlayer.isCreative()
            && !serverPlayer.isSpectator()
            && FlightLibToggleAccess.hasActiveUsableJetpack(serverPlayer)) {
            HAD_ACTIVE_USABLE_JETPACK_INSIDE_BEACON.add(id);
        } else {
            HAD_ACTIVE_USABLE_JETPACK_INSIDE_BEACON.remove(id);
        }
    }

    public static void onOutsideBeaconRangeTick(Player player) {
        if (player.level().isClientSide()) {
            return;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        UUID id = serverPlayer.getUUID();
        boolean justLostBeaconSignal = HAD_ACTIVE_USABLE_JETPACK_INSIDE_BEACON.remove(id);

        if (FlightLibToggleAccess.isEngineEnabled(serverPlayer)) {
            FlightLibToggleAccess.forceDeactivate(serverPlayer);
        }

        if (!justLostBeaconSignal) {
            return;
        }

        warnSignalLost(serverPlayer);

        if (!serverPlayer.isCreative()
            && !serverPlayer.isSpectator()
            && !serverPlayer.onGround()
            && !serverPlayer.isInWaterOrBubble()) {
            RESCUE_UNTIL_LANDING.add(id);
            applySafetyFall(serverPlayer);
        }
    }

    public static void onPlayerTickPost(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }

        UUID id = player.getUUID();
        if (!RESCUE_UNTIL_LANDING.contains(id)) {
            return;
        }

        if (player.isCreative()
            || player.isSpectator()
            || player.onGround()
            || player.isInWaterOrBubble()
            || !CreateJetpackDetector.hasCreateJetpack(player)
            || BeaconRangeCache.isPlayerInsideBeaconRange(player)) {
            RESCUE_UNTIL_LANDING.remove(id);
            player.fallDistance = 0.0F;
            return;
        }

        applySafetyFall(player);
    }

    public static void onLivingFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        UUID id = player.getUUID();
        if (RESCUE_UNTIL_LANDING.remove(id)) {
            event.setCanceled(true);
            player.fallDistance = 0.0F;
        }
    }

    private static void applySafetyFall(ServerPlayer player) {
        player.fallDistance = 0.0F;

        MobEffectInstance current = player.getEffect(MobEffects.SLOW_FALLING);
        if (current != null && current.getDuration() > SLOW_FALLING_REFRESH_THRESHOLD_TICKS) {
            return;
        }

        player.addEffect(new MobEffectInstance(
            MobEffects.SLOW_FALLING,
            SLOW_FALLING_DURATION_TICKS,
            0,
            true,
            false,
            true
        ));
    }

    private static void warnSignalLost(ServerPlayer player) {
        player.displayClientMessage(Component.translatable("message.create_jetpack_beacon_bound.signal_lost"), true);
        player.playNotifySound(SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 0.75F, 0.55F);
    }
}
