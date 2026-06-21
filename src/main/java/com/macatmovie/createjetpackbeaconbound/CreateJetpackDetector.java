package com.macatmovie.createjetpackbeaconbound;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Optional;
import java.util.function.Predicate;

public final class CreateJetpackDetector {
    private static final String CREATE_JETPACK_NAMESPACE = "create_jetpack";

    private static boolean curiosLookupFailed = false;
    private static Method curiosGetInventory = null;
    private static Method curiosFindCurios = null;

    private CreateJetpackDetector() {
    }

    public static boolean hasCreateJetpack(LivingEntity entity) {
        if (!(entity instanceof Player player)) {
            return false;
        }

        if (isCreateJetpackStack(player.getItemBySlot(EquipmentSlot.CHEST))) {
            return true;
        }

        return hasCreateJetpackInCurios(player);
    }

    public static boolean isCreateJetpackStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }

        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!CREATE_JETPACK_NAMESPACE.equals(id.getNamespace())) {
            return false;
        }

        String path = id.getPath();
        return "jetpack".equals(path) || "netherite_jetpack".equals(path);
    }

    @SuppressWarnings("unchecked")
    private static boolean hasCreateJetpackInCurios(Player player) {
        if (curiosLookupFailed || !ModList.get().isLoaded("curios")) {
            return false;
        }

        try {
            if (curiosGetInventory == null) {
                Class<?> curiosApi = Class.forName("top.theillusivec4.curios.api.CuriosApi");
                curiosGetInventory = curiosApi.getMethod("getCuriosInventory", LivingEntity.class);
            }

            Object optionalObj = curiosGetInventory.invoke(null, player);
            if (!(optionalObj instanceof Optional<?> optional) || optional.isEmpty()) {
                return false;
            }

            Object handler = optional.get();
            if (curiosFindCurios == null) {
                curiosFindCurios = handler.getClass().getMethod("findCurios", Predicate.class);
            }

            Object result = curiosFindCurios.invoke(handler, (Predicate<ItemStack>) CreateJetpackDetector::isCreateJetpackStack);
            return result instanceof Collection<?> collection && !collection.isEmpty();
        } catch (Throwable ignored) {
            // Keep the addon hard-independent from Curios API changes. Chest-slot jetpacks still work.
            curiosLookupFailed = true;
            return false;
        }
    }
}
