package com.macatmovie.createjetpackbeaconbound.client;

import com.macatmovie.createjetpackbeaconbound.BeaconRangeCache;
import com.macatmovie.createjetpackbeaconbound.CreateJetpackDetector;
import com.possible_triangle.flightlib.api.FlightKey;
import net.minecraft.client.player.LocalPlayer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.UUID;

public final class ClientBeaconGate {
    private static long cachedTick = Long.MIN_VALUE;
    private static UUID cachedPlayerId = null;
    private static boolean cachedHasCreateJetpack = false;
    private static boolean cachedInsideBeaconRange = false;
    private static boolean wasOutsideSignal = false;

    private static Constructor<?> keyEventConstructor = null;
    private static Object flightLibNetwork = null;
    private static Method sendToServerMethod = null;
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
            ensureFlightLibNetworkReflection();
            Object event = keyEventConstructor.newInstance(key, false, false);
            sendToServerMethod.invoke(flightLibNetwork, event);
        } catch (Throwable ignored) {
            keyReleaseFailed = true;
        }
    }

    private static void ensureFlightLibNetworkReflection() throws ReflectiveOperationException {
        if (keyEventConstructor == null) {
            Class<?> eventClass = Class.forName("com.possible_triangle.flightlib.logic.network.KeyEvent");
            keyEventConstructor = eventClass.getConstructor(FlightKey.class, boolean.class, boolean.class);
        }

        if (flightLibNetwork == null) {
            Class<?> servicesClass = Class.forName("com.possible_triangle.flightlib.platform.Services");
            Field instanceField = servicesClass.getField("INSTANCE");
            Object servicesInstance = instanceField.get(null);
            Method getNetworkMethod = servicesClass.getMethod("getNETWORK");
            flightLibNetwork = getNetworkMethod.invoke(servicesInstance);
        }

        if (sendToServerMethod == null) {
            sendToServerMethod = flightLibNetwork.getClass().getMethod("sendToServer", Object.class);
            sendToServerMethod.setAccessible(true);
        }
    }
}
