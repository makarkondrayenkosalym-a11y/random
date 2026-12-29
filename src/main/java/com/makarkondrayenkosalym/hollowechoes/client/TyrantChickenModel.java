package com.makarkondrayenkosalym.hollowechoes.client;

import com.makarkondrayenkosalym.hollowechoes.entity.TyrantChickenEntity;
import net.minecraft.client.model.EntityModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class TyrantChickenModel extends EntityModel<TyrantChickenEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation("hollowechoes", "tyrant_chicken"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart leftArm;
    private final ModelPart rightArm;

    public TyrantChickenModel(ModelPart root) {
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.tail = root.getChild("tail");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-6.0F, -5.0F, -6.0F, 12.0F, 10.0F, 12.0F)
                        .texOffs(0, 25).addBox(-3.5F, -2.5F, -6.2F, 7.0F, 6.0F, 1.0F),
                PartPose.offset(0.0F, 15.0F, 0.0F));

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 40)
                        .addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                        .texOffs(12, 42).addBox(-4.05F, -2.0F, -4.5F, 1.0F, 2.0F, 1.0F)
                        .texOffs(19, 42).addBox(3.05F, -2.0F, -4.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 9.0F, -5.0F));

        head.addOrReplaceChild("snout",
                CubeListBuilder.create().texOffs(36, 40)
                        .addBox(-3.0F, -1.0F, -3.0F, 6.0F, 3.0F, 3.0F),
                PartPose.offset(0.0F, 1.0F, -3.0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(36, 53)
                        .addBox(-3.0F, -1.0F, -3.0F, 6.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, 3.0F, -3.0F));
        head.addOrReplaceChild("crest",
                CubeListBuilder.create().texOffs(46, 0)
                        .addBox(-2.0F, -2.0F, -1.0F, 4.0F, 3.0F, 3.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));

        root.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 4.0F)
                        .texOffs(0, 40).addBox(-1.5F, -1.0F, 3.0F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, 14.0F, 6.0F));

        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(36, 40)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F)
                        .texOffs(36, 53).addBox(-2.0F, 5.0F, -3.0F, 4.0F, 2.0F, 4.0F),
                PartPose.offset(3.5F, 19.0F, 2.0F));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(36, 40)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F)
                        .texOffs(36, 53).addBox(-2.0F, 5.0F, -3.0F, 4.0F, 2.0F, 4.0F),
                PartPose.offset(-3.5F, 19.0F, 2.0F));

        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(36, 40)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 3.0F),
                PartPose.offset(6.0F, 12.0F, -2.0F));
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(36, 40)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 3.0F),
                PartPose.offset(-6.0F, 12.0F, -2.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }


    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        this.body.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.head.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.tail.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leftLeg.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.rightLeg.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leftArm.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.rightArm.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    @Override
    public void setupAnim(TyrantChickenEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);
        this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.35F * limbSwingAmount;
        this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.35F * limbSwingAmount;
        this.leftArm.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 0.45F * limbSwingAmount;
        this.rightArm.xRot = Mth.cos(limbSwing * 0.6662F) * 0.45F * limbSwingAmount;
        this.tail.yRot = Mth.sin(ageInTicks * 0.22F) * 0.28F;
        this.tail.xRot = 0.16F + Mth.sin(ageInTicks * 0.13F) * 0.08F;
        this.body.xRot = Mth.sin(ageInTicks * 0.16F) * 0.035F;
    }
}
