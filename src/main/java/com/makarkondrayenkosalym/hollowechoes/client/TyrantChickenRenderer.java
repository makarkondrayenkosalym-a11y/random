package com.makarkondrayenkosalym.hollowechoes.client;

import com.makarkondrayenkosalym.hollowechoes.entity.TyrantChickenEntity;
import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.vertex.PoseStack;

public final class TyrantChickenRenderer
        extends MobRenderer<TyrantChickenEntity, ChickenModel<TyrantChickenEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("minecraft", "textures/entity/chicken.png");

    public TyrantChickenRenderer(EntityRendererProvider.Context context) {
        super(context, new ChickenModel<>(context.bakeLayer(ModelLayers.CHICKEN)), 1.05F);
    }

    @Override
    protected void scale(TyrantChickenEntity entity, PoseStack poseStack, float partialTick) {
        // The entity's registered 1.2 × 1.8 collision box is sized for this 3D model scale.
        poseStack.scale(2.0F, 2.0F, 2.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(TyrantChickenEntity entity) {
        return TEXTURE;
    }
}
