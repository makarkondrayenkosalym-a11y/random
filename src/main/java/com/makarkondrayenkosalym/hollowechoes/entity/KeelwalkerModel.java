package com.makarkondrayenkosalym.hollowechoes.entity;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class KeelwalkerModel extends EntityModel<KeelwalkerEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(HollowEchoes.MOD_ID, "keelwalker"), "main");

    private final ModelPart hull;
    private final ModelPart mast;
    private final ModelPart sail;
    private final ModelPart[] upperLegs = new ModelPart[4];
    private final ModelPart[] lowerLegs = new ModelPart[4];

    public KeelwalkerModel(ModelPart root) {
        this.hull = root.getChild("hull");
        this.mast = hull.getChild("mast");
        this.sail = hull.getChild("sail");

        String[] names = {"front_left", "front_right", "back_left", "back_right"};
        for (int i = 0; i < names.length; i++) {
            this.upperLegs[i] = hull.getChild(names[i]);
            this.lowerLegs[i] = this.upperLegs[i].getChild("lower");
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition hull = root.addOrReplaceChild("hull",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-13.0F, -3.0F, -8.0F, 26.0F, 7.0F, 16.0F)
                        .texOffs(0, 48).addBox(-5.0F, -2.0F, -14.0F, 10.0F, 4.0F, 7.0F),
                PartPose.offset(0.0F, 8.0F, 0.0F));

        hull.addOrReplaceChild("mast",
                CubeListBuilder.create().texOffs(88, 0)
                        .addBox(-1.0F, -30.0F, -1.0F, 2.0F, 30.0F, 2.0F),
                PartPose.offset(0.0F, -2.0F, 0.0F));

        hull.addOrReplaceChild("sail",
                CubeListBuilder.create().texOffs(0, 76)
                        .addBox(-9.0F, -25.0F, -0.5F, 18.0F, 16.0F, 1.0F),
                PartPose.offset(0.0F, -3.0F, 0.0F));

        addLeg(hull, "front_left", -9.0F, 2.0F, -5.0F);
        addLeg(hull, "front_right", 9.0F, 2.0F, -5.0F);
        addLeg(hull, "back_left", -9.0F, 2.0F, 5.0F);
        addLeg(hull, "back_right", 9.0F, 2.0F, 5.0F);

        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void addLeg(PartDefinition hull, String name, float x, float y, float z) {
        PartDefinition leg = hull.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(96, 64)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F),
                PartPose.offset(x, y, z));

        leg.addOrReplaceChild("lower",
                CubeListBuilder.create().texOffs(112, 64)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offset(0.0F, 8.0F, 0.0F));
    }

    @Override
    public void setupAnim(KeelwalkerEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float stride = limbSwing * 0.58F;
        float swing = Math.min(1.0F, limbSwingAmount);

        this.hull.y = 8.0F + Mth.sin(ageInTicks * 0.08F) * 0.42F;
        this.hull.xRot = entity.isAggressive() ? -0.07F : Mth.sin(ageInTicks * 0.06F) * 0.018F;
        this.mast.zRot = Mth.sin(ageInTicks * 0.045F) * 0.025F;
        this.sail.zRot = Mth.sin(ageInTicks * 0.075F) * 0.035F;
        this.sail.yRot = Mth.cos(ageInTicks * 0.04F) * 0.025F;

        for (int i = 0; i < 4; i++) {
            float phase = stride + ((i == 0 || i == 3) ? 0.0F : Mth.PI);
            float legSwing = Mth.cos(phase) * 0.62F * swing;
            this.upperLegs[i].xRot = legSwing;
            this.lowerLegs[i].xRot = Math.max(0.0F, -Mth.cos(phase)) * 0.72F * swing;
            this.upperLegs[i].zRot = (i == 0 || i == 2 ? -1.0F : 1.0F) * 0.06F;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer,
                               int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.hull.render(poseStack, vertexConsumer, packedLight, packedOverlay,
                red, green, blue, alpha);
    }
}
