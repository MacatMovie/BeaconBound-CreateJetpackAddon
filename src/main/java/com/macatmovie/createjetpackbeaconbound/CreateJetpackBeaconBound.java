package com.macatmovie.createjetpackbeaconbound;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(CreateJetpackBeaconBound.MOD_ID)
public final class CreateJetpackBeaconBound {
    public static final String MOD_ID = "create_jetpack_beacon_bound";

    public CreateJetpackBeaconBound(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(SafetyFallHandler::onPlayerTickPost);
        NeoForge.EVENT_BUS.addListener(SafetyFallHandler::onLivingFall);
    }
}
