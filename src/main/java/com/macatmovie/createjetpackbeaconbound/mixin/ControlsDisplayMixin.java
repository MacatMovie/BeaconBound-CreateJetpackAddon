package com.macatmovie.createjetpackbeaconbound.mixin;

import com.macatmovie.createjetpackbeaconbound.client.ClientBeaconGate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.possible_triangle.create_jetpack.client.ControlsDisplay", remap = false)
public abstract class ControlsDisplayMixin {
    @Inject(
        method = "render(Lnet/minecraftforge/client/gui/overlay/ForgeGui;Lnet/minecraft/client/gui/GuiGraphics;FII)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private void createJetpackBeaconBound$hideOverlayOutsideBeacon(
        ForgeGui gui,
        GuiGraphics graphics,
        float partialTick,
        int width,
        int height,
        CallbackInfo ci
    ) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && ClientBeaconGate.isOutsideBeaconSignal(player)) {
            ci.cancel();
        }
    }
}
