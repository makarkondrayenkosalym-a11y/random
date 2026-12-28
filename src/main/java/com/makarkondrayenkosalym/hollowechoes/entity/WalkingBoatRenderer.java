package com.makarkondrayenkosalym.hollowechoes.entity;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class WalkingBoatRenderer extends MobRenderer<WalkingBoatEntity, WalkingBoatModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(HollowEchoes.MOD_ID, "textures/entity/walking_boat.png");

    public WalkingBoatRenderer(EntityRendererProvider.Context context) {
        super(context, new WalkingBoatModel(context.bakeLayer(WalkingBoatModel.LAYER_LOCATION)), 0.55F);
    }

    @Override
    protected void scale(WalkingBoatEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(1.12F, 1.12F, 1.12F);
    }

    @Override
    public ResourceLocation getTextureLocation(WalkingBoatEntity entity) {
        return TEXTURE;
    }
}
