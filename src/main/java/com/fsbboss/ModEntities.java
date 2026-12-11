package com.fsbboss;

import com.fsbboss.entity.ArtemFSBBossEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    private ModEntities() {}

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, FsbBossMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<ArtemFSBBossEntity>> ARTEM_FSB_BOSS =
            ENTITIES.register("artem_fsb_boss", () -> EntityType.Builder.<ArtemFSBBossEntity>of(ArtemFSBBossEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(64)
                    .build("artem_fsb_boss"));
}
