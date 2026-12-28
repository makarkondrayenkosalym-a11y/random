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

public final class WalkingBoatModel extends EntityModel<WalkingBoatEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(HollowEchoes.MOD_ID, "walking_boat"), "main");

    private final ModelPart hull;
    private final ModelPart[] legs = new ModelPart[4];
    private final ModelPart leftPaddle;
    private final ModelPart rightPaddle;

    public WalkingBoatModel(ModelPart root) {
        this.hull = root.getChild("hull");
        this.legs[0] = root.getChild("front_left");
        this.legs[1] = root.getChild("front_right");
        this.legs[2] = root.getChild("back_left");
        this.legs[3] = root.getChild("back_right");
        this.leftPaddle = hull.getChild("left_paddle");
        this.rightPaddle = hull.getChild("right_paddle");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition hull = root.addOrReplaceChild("hull",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-9.0F, -3.0F, -6.0F, 18.0F, 5.0F, 12.0F)
                        .texOffs(0, 36).addBox(-8.0F, -5.0F, -5.0F, 16.0F, 2.0F, 10.0F)
                        .texOffs(56, 0).addBox(-7.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, 9.0F, 0.0F));

        hull.addOrReplaceChild("left_paddle",
                CubeListBuilder.create().texOffs(60, 32)
                        .addBox(-1.0F, -1.0F, -8.0F, 2.0F, 2.0F, 11.0F)
                        .texOffs(88, 32).addBox(-3.0F, -1.0F, -12.0F, 6.0F, 2.0F, 4.0F),
                PartPose.offset(-9.0F, -1.0F, 0.0F));

        hull.addOrReplaceChild("right_paddle",
                CubeListBuilder.create().texOffs(60, 32).mirror()
                        .addBox(-1.0F, -1.0F, -8.0F, 2.0F, 2.0F, 11.0F)
                        .texOffs(88, 32).mirror().addBox(-3.0F, -1.0F, -12.0F, 6.0F, 2.0F, 4.0F),
                PartPose.offset(9.0F, -1.0F, 0.0F));

        addLeg(root, "front_left", -6.0F, 10.0F, -3.8F);
        addLeg(root, "front_right", 6.0F, 10.0F, -3.8F);
        addLeg(root, "back_left", -6.0F, 10.0F, 3.8F);
        addLeg(root, "back_right", 6.0F, 10.0F, 3.8F);

        return LayerDefinition.create(mesh, 128, 64);
    }

    private static void addLeg(PartDefinition root, String name, float x, float y, float z) {
        root.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(104, 0)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F)
                        .texOffs(104, 16).addBox(-2.0F, 5.0F, -2.0F, 4.0F, 1.0F, 4.0F),
                PartPose.offset(x, y, z));
    }

    @Override
    public void setupAnim(WalkingBoatEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.hull.y = 9.0F + Mth.sin(ageInTicks * 0.14F) * 0.28F;
        this.hull.xRot = Mth.sin(ageInTicks * 0.07F) * 0.035F;
        this.leftPaddle.zRot = Mth.sin(ageInTicks * 0.12F) * 0.18F;
        this.rightPaddle.zRot = -this.leftPaddle.zRot;
        for (int i = 0; i < 4; i++) {
            float phase = limbSwing * 0.55F + ((i == 0 || i == 3) ? 0.0F : Mth.PI);
            this.legs[i].xRot = Mth.cos(phase) * 0.7F * Math.max(0.25F, limbSwingAmount);
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer,
                               int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.hull.render(poseStack, vertexConsumer, packedLight, packedOverlay,
                red, green, blue, alpha);
        for (ModelPart leg : this.legs) {
            leg.render(poseStack, vertexConsumer, packedLight, packedOverlay,
                    red, green, blue, alpha);
        }
    }
}
