package com.makarkondrayenkosalym.hollowechoes.client;

import com.makarkondrayenkosalym.hollowechoes.entity.TyrantChickenEntity;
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

/**
 * Full custom Tyrannosaurid model. It deliberately does not reuse ChickenModel:
 * the long skull, separate jaw, deep chest, heavy hind legs and counterbalancing
 * tail give it a recognizably different silhouette.
 */
public final class TyrantChickenModel extends EntityModel<TyrantChickenEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation("hollowechoes", "tyrant_chicken"), "main");

    private final ModelPart body;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart tail;
    private final ModelPart tailTip;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart crest;

    public TyrantChickenModel(ModelPart root) {
        this.body = root.getChild("body");
        this.neck = root.getChild("neck");
        this.head = root.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tail = root.getChild("tail");
        this.tailTip = this.tail.getChild("tail_tip");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.crest = this.head.getChild("crest");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Deep, horizontal chest and abdomen.
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-6.0F, -5.0F, -9.0F, 12.0F, 10.0F, 18.0F)
                        .texOffs(0, 29)
                        .addBox(-5.0F, 3.0F, -7.0F, 10.0F, 5.0F, 15.0F)
                        .texOffs(36, 0)
                        .addBox(-6.5F, -3.0F, -5.0F, 13.0F, 7.0F, 9.0F),
                PartPose.offset(0.0F, 16.0F, 1.0F));

        // Thick forward neck: the head no longer sits on a tiny chicken stalk.
        root.addOrReplaceChild("neck",
                CubeListBuilder.create().texOffs(0, 49)
                        .addBox(-4.5F, -5.0F, -9.0F, 9.0F, 11.0F, 12.0F)
                        .texOffs(42, 48)
                        .addBox(-3.5F, 2.0F, -8.0F, 7.0F, 5.0F, 9.0F),
                PartPose.offset(0.0F, 12.0F, -6.0F));

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0)
                        // Cranium
                        .addBox(-5.0F, -5.5F, -7.0F, 10.0F, 10.0F, 10.0F)
                        // Long upper snout
                        .texOffs(0, 32)
                        .addBox(-6.0F, -2.0F, -15.0F, 12.0F, 6.0F, 10.0F)
                        // Brow ridges make the eyes look deep-set and angry
                        .texOffs(44, 32)
                        .addBox(-5.5F, -5.0F, -7.5F, 4.0F, 2.0F, 4.0F)
                        .addBox(1.5F, -5.0F, -7.5F, 4.0F, 2.0F, 4.0F)
                        // Nostrils
                        .texOffs(54, 42)
                        .addBox(-4.0F, 0.0F, -15.2F, 1.5F, 1.5F, 1.0F)
                        .addBox(2.5F, 0.0F, -15.2F, 1.5F, 1.5F, 1.0F),
                PartPose.offset(0.0F, 7.0F, -14.0F));

        head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(0, 49)
                        .addBox(-5.5F, -1.0F, -14.0F, 11.0F, 4.0F, 13.0F)
                        .texOffs(48, 52)
                        .addBox(-4.5F, 1.0F, -12.0F, 9.0F, 2.0F, 9.0F),
                PartPose.offset(0.0F, 3.5F, -1.0F));

        // Separate teeth along both jaws.
        head.addOrReplaceChild("upper_teeth",
                CubeListBuilder.create().texOffs(52, 36)
                        .addBox(-4.5F, 2.5F, -13.0F, 1.5F, 2.0F, 1.5F)
                        .addBox(-1.0F, 2.5F, -13.5F, 1.5F, 2.0F, 1.5F)
                        .addBox(2.5F, 2.5F, -13.0F, 1.5F, 2.0F, 1.5F),
                PartPose.ZERO);

        head.addOrReplaceChild("lower_teeth",
                CubeListBuilder.create().texOffs(52, 42)
                        .addBox(-4.0F, -2.0F, -12.5F, 1.5F, 2.0F, 1.5F)
                        .addBox(-0.75F, -2.0F, -13.0F, 1.5F, 2.0F, 1.5F)
                        .addBox(2.5F, -2.0F, -12.5F, 1.5F, 2.0F, 1.5F),
                PartPose.ZERO);

        thisCrest(head);

        // A long counterweight tail with a broad, animated tip.
        PartDefinition tail = root.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 17.0F)
                        .texOffs(30, 20)
                        .addBox(-2.5F, -2.5F, 13.0F, 5.0F, 5.0F, 7.0F),
                PartPose.offset(0.0F, 14.0F, 8.0F));
        tail.addOrReplaceChild("tail_tip",
                CubeListBuilder.create().texOffs(32, 29)
                        .addBox(-1.5F, -2.0F, 0.0F, 3.0F, 4.0F, 9.0F),
                PartPose.offset(0.0F, 0.0F, 18.0F));

        // Massive thighs, broad feet and visible hooked claws.
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-3.0F, 0.0F, -3.5F, 6.0F, 9.0F, 7.0F)
                        .texOffs(28, 38)
                        .addBox(-4.0F, 7.0F, -5.0F, 8.0F, 3.0F, 10.0F)
                        .texOffs(52, 0)
                        .addBox(-3.0F, 8.0F, -7.0F, 2.0F, 2.0F, 3.0F)
                        .addBox(1.0F, 8.0F, -7.0F, 2.0F, 2.0F, 3.0F),
                PartPose.offset(4.0F, 19.0F, 4.0F));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(0, 0).mirror()
                        .addBox(-3.0F, 0.0F, -3.5F, 6.0F, 9.0F, 7.0F)
                        .texOffs(28, 38).mirror()
                        .addBox(-4.0F, 7.0F, -5.0F, 8.0F, 3.0F, 10.0F)
                        .texOffs(52, 0).mirror()
                        .addBox(-3.0F, 8.0F, -7.0F, 2.0F, 2.0F, 3.0F)
                        .addBox(1.0F, 8.0F, -7.0F, 2.0F, 2.0F, 3.0F),
                PartPose.offset(-4.0F, 19.0F, 4.0F));

        // Comically tiny T-rex arms, not chicken wings.
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.5F, 3.0F)
                        .texOffs(50, 20)
                        .addBox(-2.0F, 4.0F, -2.0F, 4.0F, 2.0F, 3.0F),
                PartPose.offset(6.0F, 12.0F, -5.0F));
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(40, 0).mirror()
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.5F, 3.0F)
                        .texOffs(50, 20).mirror()
                        .addBox(-2.0F, 4.0F, -2.0F, 4.0F, 2.0F, 3.0F),
                PartPose.offset(-6.0F, 12.0F, -5.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    private static void thisCrest(PartDefinition head) {
        head.addOrReplaceChild("crest",
                CubeListBuilder.create().texOffs(40, 10)
                        .addBox(-2.5F, -4.5F, -1.0F, 5.0F, 3.0F, 4.0F)
                        .texOffs(48, 10)
                        .addBox(-1.5F, -6.0F, 0.0F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
    }

    @Override
    public void setupAnim(TyrantChickenEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float stride = Mth.sin(limbSwing * 0.6662F) * Mth.clamp(limbSwingAmount, 0.0F, 1.0F);
        float idle = Mth.sin(ageInTicks * 0.075F);

        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F) * 0.8F;
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F) * 0.65F;
        this.jaw.xRot = 0.04F + Math.max(0.0F, Mth.sin(ageInTicks * 0.16F)) * 0.23F
                + (entity.getTarget() != null ? 0.32F : 0.0F);
        this.body.xRot = 0.025F + stride * 0.055F;
        this.neck.xRot = -0.07F + idle * 0.025F;
        this.leftLeg.xRot = stride * 1.25F;
        this.rightLeg.xRot = -stride * 1.25F;
        this.leftArm.xRot = -0.38F - stride * 0.35F;
        this.rightArm.xRot = -0.38F + stride * 0.35F;
        this.tail.yRot = Mth.sin(ageInTicks * 0.085F) * 0.28F;
        this.tail.xRot = 0.04F + Mth.sin(ageInTicks * 0.055F) * 0.07F;
        this.tailTip.yRot = Mth.sin(ageInTicks * 0.11F + 0.8F) * 0.16F;
        this.crest.xRot = Mth.sin(ageInTicks * 0.09F) * 0.07F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        this.body.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.neck.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.head.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.tail.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leftLeg.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.rightLeg.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leftArm.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.rightArm.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
