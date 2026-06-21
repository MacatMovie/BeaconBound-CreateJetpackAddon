package com.macatmovie.createjetpackbeaconbound.mixin;

import com.macatmovie.createjetpackbeaconbound.BeaconRangeCache;
import com.macatmovie.createjetpackbeaconbound.CreateJetpackDetector;
import com.macatmovie.createjetpackbeaconbound.SafetyFallHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.possible_triangle.flightlib.logic.JetpackLogic", remap = false)
public abstract class JetpackLogicMixin {
    @Inject(
        method = "onTick(Lnet/minecraft/world/entity/LivingEntity;)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private void createJetpackBeaconBound$skipOutsideBeaconRange(LivingEntity entity, CallbackInfo ci) {
        if (!(entity instanceof Player player)) {
            return;
        }

        if (!CreateJetpackDetector.hasCreateJetpack(player)) {
            return;
        }

        if (BeaconRangeCache.isPlayerInsideBeaconRange(player)) {
            SafetyFallHandler.onInsideBeaconRangeTick(player);
            return;
        }

        SafetyFallHandler.onOutsideBeaconRangeTick(player);
        ci.cancel();
    }
}
