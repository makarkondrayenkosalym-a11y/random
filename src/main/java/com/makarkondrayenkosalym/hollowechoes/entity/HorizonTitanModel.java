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

public final class HorizonTitanModel extends EntityModel<HorizonTitanEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(HollowEchoes.MOD_ID, "horizon_titan"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart tail;
    private final ModelPart backSpines;

    public HorizonTitanModel(ModelPart root) {
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.tail = root.getChild("tail");
        this.backSpines = this.body.getChild("back_spines");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-12.0F, -10.0F, -10.0F, 24.0F, 22.0F, 20.0F)
                        .texOffs(0, 64).addBox(-8.0F, 8.0F, -11.0F, 16.0F, 7.0F, 22.0F),
                PartPose.offset(0.0F, -18.0F, 0.0F));

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 32)
                        .addBox(-12.0F, -8.0F, -8.0F, 24.0F, 16.0F, 16.0F)
                        .texOffs(64, 0).addBox(-9.0F, -2.0F, -15.0F, 18.0F, 8.0F, 10.0F)
                        .texOffs(80, 24).addBox(-7.0F, -5.0F, -16.0F, 14.0F, 3.0F, 3.0F),
                PartPose.offset(0.0F, -28.0F, -8.0F));

        head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(80, 32)
                        .addBox(-9.0F, 0.0F, -12.0F, 18.0F, 5.0F, 12.0F),
                PartPose.offset(0.0F, 5.0F, -1.0F));

        head.addOrReplaceChild("left_horn",
                CubeListBuilder.create().texOffs(96, 48)
                        .addBox(-2.0F, -9.0F, -2.0F, 4.0F, 10.0F, 4.0F),
                PartPose.offset(-8.0F, -7.0F, 1.0F));
        head.addOrReplaceChild("right_horn",
                CubeListBuilder.create().texOffs(96, 48).mirror()
                        .addBox(-2.0F, -9.0F, -2.0F, 4.0F, 10.0F, 4.0F),
                PartPose.offset(8.0F, -7.0F, 1.0F));

        body.addOrReplaceChild("back_spines",
                CubeListBuilder.create().texOffs(104, 0)
                        .addBox(-2.0F, -5.0F, 0.0F, 4.0F, 9.0F, 4.0F)
                        .addBox(-2.0F, -4.0F, 7.0F, 4.0F, 8.0F, 4.0F)
                        .addBox(-2.0F, -3.0F, 14.0F, 4.0F, 7.0F, 4.0F),
                PartPose.offset(0.0F, -9.0F, 7.0F));

        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(80, 64)
                        .addBox(-5.0F, 0.0F, -4.0F, 10.0F, 23.0F, 8.0F)
                        .texOffs(96, 64).addBox(-6.0F, 19.0F, -7.0F, 12.0F, 5.0F, 10.0F),
                PartPose.offset(22.0F, -19.0F, 0.0F));
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(80, 64).mirror()
                        .addBox(-4.0F, 0.0F, -4.0F, 8.0F, 23.0F, 8.0F)
                        .texOffs(96, 64).mirror().addBox(-5.0F, 19.0F, -7.0F, 10.0F, 5.0F, 10.0F),
                PartPose.offset(-22.0F, -19.0F, 0.0F));

        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(-4.0F, 0.0F, -5.0F, 9.0F, 13.0F, 10.0F)
                        .texOffs(40, 24).addBox(-5.0F, 11.0F, -7.0F, 11.0F, 5.0F, 14.0F),
                PartPose.offset(5.0F, 2.0F, 2.0F));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(40, 0).mirror()
                        .addBox(-5.0F, 0.0F, -5.0F, 9.0F, 13.0F, 10.0F)
                        .texOffs(40, 24).mirror().addBox(-6.0F, 11.0F, -7.0F, 11.0F, 5.0F, 14.0F),
                PartPose.offset(-5.0F, 2.0F, 2.0F));

        root.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(0, 96)
                        .addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 18.0F)
                        .texOffs(48, 96).addBox(-5.0F, -4.0F, 16.0F, 10.0F, 8.0F, 9.0F),
                PartPose.offset(0.0F, -16.0F, 8.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(HorizonTitanEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float sway = Mth.sin(ageInTicks * 0.035F);
        float stride = Mth.sin(ageInTicks * 0.055F);
        this.body.xRot = Mth.sin(ageInTicks * 0.025F) * 0.025F;
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F) * 0.18F;
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F) * 0.15F;
        this.jaw.xRot = 0.06F + Math.max(0.0F, Mth.sin(ageInTicks * 0.08F)) * 0.2F;
        this.leftArm.xRot = stride * 0.2F;
        this.rightArm.xRot = -stride * 0.2F;
        this.leftLeg.xRot = -stride * 0.12F;
        this.rightLeg.xRot = stride * 0.12F;
        this.tail.yRot = sway * 0.22F;
        this.tail.xRot = 0.05F + Math.max(0.0F, sway) * 0.1F;
        this.backSpines.xRot = -0.03F + Mth.sin(ageInTicks * 0.06F) * 0.025F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        this.body.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.head.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leftArm.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.rightArm.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leftLeg.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.rightLeg.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.tail.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
