package com.macatmovie.createjetpackbeaconbound.mixin;

import com.macatmovie.createjetpackbeaconbound.BeaconRangeCache;
import com.possible_triangle.flightlib.api.IJetpack;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.possible_triangle.create_jetpack.item.JetpackItem", remap = false)
public abstract class JetpackItemMixin {
    @Inject(
        method = "isUsable(Lcom/possible_triangle/flightlib/api/IJetpack$Context;)Z",
        at = @At("RETURN"),
        cancellable = true,
        remap = false
    )
    private void createJetpackBeaconBound$requireBeaconRange(
        IJetpack.Context context,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (!cir.getReturnValueZ()) {
            return;
        }

        if (context.getEntity() instanceof Player player && !BeaconRangeCache.isPlayerInsideBeaconRange(player)) {
            cir.setReturnValue(false);
        }
    }
}
