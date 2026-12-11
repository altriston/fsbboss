package com.fsbboss;

import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.LootTableLoadEvent;

@EventBusSubscriber(modid = FsbBossMod.MODID)
public class GameEvents {
    /** Шанс найти повестку в каждом сундуке данжа (комнаты со спавнером). */
    public static final float DUNGEON_SUMMONS_CHANCE = 0.05F;

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        if (event.getName().equals(BuiltInLootTables.SIMPLE_DUNGEON.location())) {
            event.getTable().addPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1.0F))
                    .when(LootItemRandomChanceCondition.randomChance(DUNGEON_SUMMONS_CHANCE))
                    .add(LootItem.lootTableItem(ModItems.SUMMONS.get()))
                    .build());
        }
    }
}
