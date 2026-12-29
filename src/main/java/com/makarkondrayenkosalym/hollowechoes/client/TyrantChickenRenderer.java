package com.makarkondrayenkosalym.hollowechoes.client;

import com.makarkondrayenkosalym.hollowechoes.entity.TyrantChickenEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.vertex.PoseStack;

public final class TyrantChickenRenderer
        extends MobRenderer<TyrantChickenEntity, TyrantChickenModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("hollowechoes", "textures/entity/tyrant_chicken.png");

    public TyrantChickenRenderer(EntityRendererProvider.Context context) {
        super(context, new TyrantChickenModel(context.bakeLayer(TyrantChickenModel.LAYER_LOCATION)), 1.05F);
    }

    @Override
    protected void scale(TyrantChickenEntity entity, PoseStack poseStack, float partialTick) {
        // The entity's registered 1.2 × 1.8 collision box is sized for this 3D model scale.
        poseStack.scale(1.5F, 1.5F, 1.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(TyrantChickenEntity entity) {
        return TEXTURE;
    }
}
