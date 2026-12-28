package com.makarkondrayenkosalym.hollowechoes.entity;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class SkyMantaRenderer extends MobRenderer<SkyMantaEntity, SkyMantaModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(HollowEchoes.MOD_ID, "textures/entity/sky_manta.png");

    public SkyMantaRenderer(EntityRendererProvider.Context context) {
        super(context, new SkyMantaModel(context.bakeLayer(SkyMantaModel.LAYER_LOCATION)), 0.55F);
    }

    @Override
    protected void scale(SkyMantaEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(1.15F, 1.15F, 1.15F);
    }

    @Override
    public ResourceLocation getTextureLocation(SkyMantaEntity entity) {
        return TEXTURE;
    }
}
