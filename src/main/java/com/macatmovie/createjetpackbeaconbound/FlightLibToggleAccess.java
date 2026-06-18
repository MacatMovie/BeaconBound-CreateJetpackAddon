package com.macatmovie.createjetpackbeaconbound;

import com.possible_triangle.flightlib.api.FlightKey;
import com.possible_triangle.flightlib.api.IFlightApi;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class FlightLibToggleAccess {
    private static Object controlManagerInstance = null;
    private static Method setKeyMethod = null;
    private static Method loadMethod = null;
    private static boolean reflectionFailed = false;

    private FlightLibToggleAccess() {
    }

    public static boolean isEngineEnabled(LivingEntity entity) {
        try {
            return IFlightApi.Companion.getINSTANCE().isPressed(FlightKey.TOGGLE_ACTIVE, entity);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean hasActiveUsableJetpack(LivingEntity entity) {
        try {
            return IFlightApi.Companion.getINSTANCE().findActiveJetpack(entity) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void forceDeactivate(ServerPlayer player) {
        if (reflectionFailed) {
            return;
        }

        try {
            ensureReflection();
            setKeyMethod.invoke(controlManagerInstance, player, FlightKey.TOGGLE_ACTIVE, false);
            setKeyMethod.invoke(controlManagerInstance, player, FlightKey.TOGGLE_HOVER, false);
            loadMethod.invoke(controlManagerInstance, player);
        } catch (Throwable ignored) {
            reflectionFailed = true;
        }
    }

    private static void ensureReflection() throws ReflectiveOperationException {
        if (controlManagerInstance == null) {
            Class<?> controlManagerClass = Class.forName("com.possible_triangle.flightlib.logic.ControlManager");
            Field instanceField = controlManagerClass.getField("INSTANCE");
            controlManagerInstance = instanceField.get(null);

            for (Method method : controlManagerClass.getDeclaredMethods()) {
                if (method.getName().startsWith("setKey") && method.getParameterCount() == 3) {
                    setKeyMethod = method;
                    setKeyMethod.setAccessible(true);
                } else if (method.getName().equals("load") && method.getParameterCount() == 1) {
                    loadMethod = method;
                    loadMethod.setAccessible(true);
                }
            }
        }

        if (setKeyMethod == null || loadMethod == null) {
            throw new NoSuchMethodException("Could not find FlightLib ControlManager setKey/load methods");
        }
    }
}
