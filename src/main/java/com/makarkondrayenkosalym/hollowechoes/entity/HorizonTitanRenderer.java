package com.makarkondrayenkosalym.hollowechoes.entity;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class HorizonTitanRenderer extends MobRenderer<HorizonTitanEntity, HorizonTitanModel> {
    private static final ResourceLocation[] TEXTURES = {
            new ResourceLocation(HollowEchoes.MOD_ID, "textures/entity/horizon_titan_ashen.png"),
            new ResourceLocation(HollowEchoes.MOD_ID, "textures/entity/horizon_titan_abyss.png"),
            new ResourceLocation(HollowEchoes.MOD_ID, "textures/entity/horizon_titan_moss.png")
    };

    public HorizonTitanRenderer(EntityRendererProvider.Context context) {
        super(context, new HorizonTitanModel(context.bakeLayer(HorizonTitanModel.LAYER_LOCATION)), 38.0F);
    }

    @Override
    protected void scale(HorizonTitanEntity entity, PoseStack poseStack, float partialTickTime) {
        // Model height is approximately 100 blocks. The registered collision box is sized to match it.
        poseStack.scale(28.0F, 28.0F, 28.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(HorizonTitanEntity entity) {
        return TEXTURES[entity.getVariant() % TEXTURES.length];
    }
}
