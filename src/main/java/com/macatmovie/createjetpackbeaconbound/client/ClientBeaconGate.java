package com.macatmovie.createjetpackbeaconbound.client;

import com.macatmovie.createjetpackbeaconbound.BeaconRangeCache;
import com.macatmovie.createjetpackbeaconbound.CreateJetpackDetector;
import com.possible_triangle.flightlib.api.FlightKey;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;

import java.lang.reflect.Constructor;
import java.util.UUID;

public final class ClientBeaconGate {
    private static long cachedTick = Long.MIN_VALUE;
    private static UUID cachedPlayerId = null;
    private static boolean cachedHasCreateJetpack = false;
    private static boolean cachedInsideBeaconRange = false;
    private static boolean wasOutsideSignal = false;

    private static Constructor<?> keyPressedEventConstructor = null;
    private static boolean keyReleaseFailed = false;

    private ClientBeaconGate() {
    }

    public static boolean isOutsideBeaconSignal(LocalPlayer player) {
        refreshCache(player);
        boolean outside = cachedHasCreateJetpack && !cachedInsideBeaconRange;
        if (!outside) {
            wasOutsideSignal = false;
        }
        return outside;
    }

    public static boolean shouldSuppressFlightControls(LocalPlayer player) {
        boolean outside = isOutsideBeaconSignal(player);
        if (!outside) {
            return false;
        }

        if (!wasOutsideSignal) {
            wasOutsideSignal = true;
            sendOneReleaseBurst();
        }

        return true;
    }

    private static void refreshCache(LocalPlayer player) {
        long tick = player.level().getGameTime();
        UUID playerId = player.getUUID();
        if (tick == cachedTick && playerId.equals(cachedPlayerId)) {
            return;
        }

        cachedTick = tick;
        cachedPlayerId = playerId;
        cachedHasCreateJetpack = CreateJetpackDetector.hasCreateJetpack(player);
        cachedInsideBeaconRange = cachedHasCreateJetpack && BeaconRangeCache.isPlayerInsideBeaconRange(player);
    }

    private static void sendOneReleaseBurst() {
        if (keyReleaseFailed) {
            return;
        }

        for (FlightKey key : FlightKey.values()) {
            if (!key.getToggle()) {
                sendRelease(key);
            }
        }
    }

    private static void sendRelease(FlightKey key) {
        try {
            if (keyPressedEventConstructor == null) {
                Class<?> eventClass = Class.forName("com.possible_triangle.flightlib.logic.network.KeyPressedEvent");
                keyPressedEventConstructor = eventClass.getConstructor(FlightKey.class, boolean.class, boolean.class);
            }

            Object event = keyPressedEventConstructor.newInstance(key, false, false);
            PacketDistributor.sendToServer((CustomPacketPayload) event);
        } catch (Throwable ignored) {
            keyReleaseFailed = true;
        }
    }
}
