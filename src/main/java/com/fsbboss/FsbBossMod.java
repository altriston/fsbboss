package com.fsbboss;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(FsbBossMod.MODID)
public class FsbBossMod {
    public static final String MODID = "fsbboss";

    public FsbBossMod(IEventBus modEventBus) {
        ModEntities.ENTITIES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModItems.TABS.register(modEventBus);
    }
}
