package com.macatmovie.createjetpackbeaconbound.mixin;

import com.macatmovie.createjetpackbeaconbound.client.ClientBeaconGate;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.possible_triangle.create_jetpack.client.ControlsDisplay", remap = false)
public abstract class ControlsDisplayMixin {
    @Inject(
        method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private void createJetpackBeaconBound$hideOverlayOutsideBeacon(GuiGraphics graphics, DeltaTracker tracker, CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && ClientBeaconGate.isOutsideBeaconSignal(player)) {
            ci.cancel();
        }
    }
}
