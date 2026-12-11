package com.fsbboss.client;

import com.fsbboss.FsbBossMod;
import com.fsbboss.entity.ArtemFSBBossEntity;

import net.minecraft.client.model.PiglinModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ArtemFSBBossRenderer extends MobRenderer<ArtemFSBBossEntity, PiglinModel<ArtemFSBBossEntity>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(FsbBossMod.MODID, "textures/entity/artem_fsb_boss.png");

    public ArtemFSBBossRenderer(EntityRendererProvider.Context context) {
        super(context, new PiglinModel<>(context.bakeLayer(ModelLayers.PIGLIN)), 0.8F);
    }

    @Override
    public ResourceLocation getTextureLocation(ArtemFSBBossEntity entity) {
        return TEXTURE;
    }
}
