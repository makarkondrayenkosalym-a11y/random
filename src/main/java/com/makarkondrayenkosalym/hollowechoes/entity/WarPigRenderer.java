package com.makarkondrayenkosalym.hollowechoes.entity;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class WarPigRenderer extends MobRenderer<WarPigEntity, WarPigModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(HollowEchoes.MOD_ID, "textures/entity/war_pig.png");

    public WarPigRenderer(EntityRendererProvider.Context context) {
        super(context, new WarPigModel(context.bakeLayer(WarPigModel.LAYER_LOCATION)), 0.55F);
    }

    @Override
    protected void scale(WarPigEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(1.08F, 1.08F, 1.08F);
    }

    @Override
    public ResourceLocation getTextureLocation(WarPigEntity entity) {
        return TEXTURE;
    }
}
