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

public final class WarPigModel extends EntityModel<WarPigEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(HollowEchoes.MOD_ID, "war_pig"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart[] legs = new ModelPart[4];
    private final ModelPart crossbow;
    private final ModelPart quiver;

    public WarPigModel(ModelPart root) {
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.crossbow = body.getChild("crossbow");
        this.quiver = body.getChild("quiver");
        this.legs[0] = root.getChild("front_left");
        this.legs[1] = root.getChild("front_right");
        this.legs[2] = root.getChild("back_left");
        this.legs[3] = root.getChild("back_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F)
                        .texOffs(0, 64).addBox(-5.5F, -4.5F, -4.0F, 11.0F, 2.0F, 8.0F),
                PartPose.offset(0.0F, 14.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 24)
                        .addBox(-4.0F, -3.0F, -5.0F, 8.0F, 8.0F, 8.0F)
                        .texOffs(32, 24).addBox(-2.0F, 0.0F, -7.0F, 4.0F, 3.0F, 2.0F)
                        .texOffs(52, 24).addBox(-5.0F, -7.0F, -3.0F, 3.0F, 4.0F, 2.0F)
                        .texOffs(52, 24).mirror().addBox(2.0F, -7.0F, -3.0F, 3.0F, 4.0F, 2.0F),
                PartPose.offset(0.0F, -1.0F, -8.0F));

        body.addOrReplaceChild("crossbow",
                CubeListBuilder.create().texOffs(68, 0)
                        .addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 12.0F)
                        .texOffs(68, 18).addBox(-5.0F, -1.0F, 2.0F, 10.0F, 1.0F, 2.0F)
                        .texOffs(68, 22).addBox(-5.0F, -1.0F, 7.0F, 10.0F, 1.0F, 2.0F),
                PartPose.offset(5.2F, -1.0F, -2.0F));

        body.addOrReplaceChild("quiver",
                CubeListBuilder.create().texOffs(92, 0)
                        .addBox(-2.0F, -3.0F, -4.0F, 4.0F, 7.0F, 5.0F)
                        .texOffs(92, 16).addBox(-1.0F, -5.0F, -3.0F, 2.0F, 3.0F, 1.0F),
                PartPose.offset(-4.0F, -1.0F, 3.0F));

        addLeg(root, "front_left", -3.3F, 14.0F, -4.8F);
        addLeg(root, "front_right", 3.3F, 14.0F, -4.8F);
        addLeg(root, "back_left", -3.3F, 14.0F, 4.8F);
        addLeg(root, "back_right", 3.3F, 14.0F, 4.8F);

        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void addLeg(PartDefinition root, String name, float x, float y, float z) {
        root.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(0, 80)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F)
                        .texOffs(16, 80).addBox(-1.75F, 4.0F, -1.75F, 3.5F, 2.0F, 3.5F),
                PartPose.offset(x, y, z));
    }

    @Override
    public void setupAnim(WarPigEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.body.y = 14.0F + Mth.sin(ageInTicks * 0.18F) * 0.16F;
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F) * 0.45F;
        this.head.xRot = headPitch * ((float) Math.PI / 180F) * 0.38F;
        this.crossbow.zRot = Mth.sin(ageInTicks * 0.06F) * 0.03F;
        this.quiver.zRot = Mth.sin(ageInTicks * 0.07F) * 0.04F;
        for (int i = 0; i < 4; i++) {
            float phase = limbSwing * 0.62F + ((i == 0 || i == 3) ? 0.0F : Mth.PI);
            this.legs[i].xRot = Mth.cos(phase) * 0.62F * limbSwingAmount;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer,
                               int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.body.render(poseStack, vertexConsumer, packedLight, packedOverlay,
                red, green, blue, alpha);
        for (ModelPart leg : this.legs) {
            leg.render(poseStack, vertexConsumer, packedLight, packedOverlay,
                    red, green, blue, alpha);
        }
    }
}
