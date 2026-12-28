package com.makarkondrayenkosalym.hollowechoes.entity;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class TempestLeviathanRenderer extends MobRenderer<TempestLeviathanEntity, TempestLeviathanModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(HollowEchoes.MOD_ID, "textures/entity/tempest_leviathan.png");

    public TempestLeviathanRenderer(EntityRendererProvider.Context context) {
        super(context, new TempestLeviathanModel(context.bakeLayer(TempestLeviathanModel.LAYER_LOCATION)), 1.4F);
    }

    @Override
    protected void scale(TempestLeviathanEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(1.65F, 1.65F, 1.65F);
    }

    @Override
    public ResourceLocation getTextureLocation(TempestLeviathanEntity entity) {
        return TEXTURE;
    }
}
