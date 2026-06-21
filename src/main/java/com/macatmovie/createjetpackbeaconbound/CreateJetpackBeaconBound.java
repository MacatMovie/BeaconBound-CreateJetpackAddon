package com.macatmovie.createjetpackbeaconbound;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;

@Mod(CreateJetpackBeaconBound.MOD_ID)
public final class CreateJetpackBeaconBound {
    public static final String MOD_ID = "create_jetpack_beacon_bound";

    public CreateJetpackBeaconBound() {
        MinecraftForge.EVENT_BUS.addListener(SafetyFallHandler::onPlayerTickPost);
        MinecraftForge.EVENT_BUS.addListener(SafetyFallHandler::onLivingFall);
    }
}
