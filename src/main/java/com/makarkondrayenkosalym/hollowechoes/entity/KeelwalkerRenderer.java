package com.makarkondrayenkosalym.hollowechoes.entity;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class KeelwalkerRenderer extends MobRenderer<KeelwalkerEntity, KeelwalkerModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(HollowEchoes.MOD_ID, "textures/entity/keelwalker.png");

    public KeelwalkerRenderer(EntityRendererProvider.Context context) {
        super(context, new KeelwalkerModel(context.bakeLayer(KeelwalkerModel.LAYER_LOCATION)), 0.82F);
    }

    @Override
    protected void scale(KeelwalkerEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(1.08F, 1.08F, 1.08F);
    }

    @Override
    public ResourceLocation getTextureLocation(KeelwalkerEntity entity) {
        return TEXTURE;
    }
}
