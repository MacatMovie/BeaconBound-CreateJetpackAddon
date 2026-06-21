package com.macatmovie.createjetpackbeaconbound.mixin;

import com.macatmovie.createjetpackbeaconbound.client.ClientBeaconGate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.possible_triangle.flightlib.logic.ControlSender", remap = false)
public abstract class ControlSenderMixin {
    @Inject(
        method = "onTick(Lnet/minecraft/client/player/LocalPlayer;)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private void createJetpackBeaconBound$suppressControlPacketsOutsideBeacon(LocalPlayer player, CallbackInfo ci) {
        if (ClientBeaconGate.shouldSuppressFlightControls(player)) {
            ci.cancel();
        }
    }

    @Inject(
        method = "checkKeys()V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private void createJetpackBeaconBound$suppressToggleKeysOutsideBeacon(CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && ClientBeaconGate.isOutsideBeaconSignal(player)) {
            ci.cancel();
        }
    }
}
