package com.makarkondrayenkosalym.hollowechoes.entity;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class OddityRenderer<T extends OddityMonster> extends MobRenderer<T, OddityModel<T>> {
    private static final ResourceLocation LAND_SQUID_TEXTURE =
            new ResourceLocation(HollowEchoes.MOD_ID, "textures/entity/land_squid.png");
    private static final ResourceLocation SAND_SKITTER_TEXTURE =
            new ResourceLocation(HollowEchoes.MOD_ID, "textures/entity/sand_skitter.png");
    private static final ResourceLocation ECHO_MITE_TEXTURE =
            new ResourceLocation(HollowEchoes.MOD_ID, "textures/entity/echo_mite.png");
    private static final ResourceLocation BOG_HOPPER_TEXTURE =
            new ResourceLocation(HollowEchoes.MOD_ID, "textures/entity/bog_hopper.png");
    private static final ResourceLocation PANTRY_THIEF_TEXTURE =
            new ResourceLocation(HollowEchoes.MOD_ID, "textures/entity/pantry_thief.png");

    public OddityRenderer(EntityRendererProvider.Context context) {
        super(context, new OddityModel<>(context.bakeLayer(OddityModel.LAYER_LOCATION)), 0.28F);
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTickTime) {
        float scale = switch (entity.oddityKind()) {
            case LAND_SQUID -> 0.76F;
            case SAND_SKITTER -> 0.82F;
            case ECHO_MITE -> 0.61F;
            case BOG_HOPPER -> 0.91F;
            case PANTRY_THIEF -> 0.72F;
        };
        poseStack.scale(scale, scale, scale);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return switch (entity.oddityKind()) {
            case LAND_SQUID -> LAND_SQUID_TEXTURE;
            case SAND_SKITTER -> SAND_SKITTER_TEXTURE;
            case ECHO_MITE -> ECHO_MITE_TEXTURE;
            case BOG_HOPPER -> BOG_HOPPER_TEXTURE;
            case PANTRY_THIEF -> PANTRY_THIEF_TEXTURE;
        };
    }
}
