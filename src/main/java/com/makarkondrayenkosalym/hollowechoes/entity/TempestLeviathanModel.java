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

public final class TempestLeviathanModel extends EntityModel<TempestLeviathanEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(HollowEchoes.MOD_ID, "tempest_leviathan"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart leftFin;
    private final ModelPart rightFin;
    private final ModelPart tail;
    private final ModelPart tailFluke;

    public TempestLeviathanModel(ModelPart root) {
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.jaw = head.getChild("jaw");
        this.leftFin = body.getChild("left_fin");
        this.rightFin = body.getChild("right_fin");
        this.tail = body.getChild("tail");
        this.tailFluke = tail.getChild("tail_fluke");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-9.0F, -7.0F, -13.0F, 18.0F, 14.0F, 30.0F)
                        .texOffs(0, 66).addBox(-7.0F, 4.0F, -10.0F, 14.0F, 5.0F, 23.0F),
                PartPose.offset(0.0F, 13.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 96).addBox(-7.0F, -6.0F, -12.0F, 14.0F, 12.0F, 13.0F)
                        .texOffs(54, 96).addBox(-9.0F, -2.0F, -9.0F, 2.0F, 4.0F, 6.0F)
                        .texOffs(54, 96).mirror().addBox(7.0F, -2.0F, -9.0F, 2.0F, 4.0F, 6.0F),
                PartPose.offset(0.0F, -1.0F, -12.0F));

        head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(84, 96)
                        .addBox(-6.0F, -1.0F, -11.0F, 12.0F, 3.0F, 12.0F),
                PartPose.offset(0.0F, 5.0F, -2.0F));

        body.addOrReplaceChild("left_fin",
                CubeListBuilder.create().texOffs(0, 48)
                        .addBox(-25.0F, -1.0F, -4.0F, 18.0F, 2.0F, 21.0F),
                PartPose.offset(-8.0F, 0.0F, 2.0F));

        body.addOrReplaceChild("right_fin",
                CubeListBuilder.create().texOffs(0, 48).mirror()
                        .addBox(7.0F, -1.0F, -4.0F, 18.0F, 2.0F, 21.0F),
                PartPose.offset(8.0F, 0.0F, 2.0F));

        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(68, 0)
                        .addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 22.0F),
                PartPose.offset(0.0F, -1.0F, 15.0F));

        tail.addOrReplaceChild("tail_fluke",
                CubeListBuilder.create().texOffs(92, 48)
                        .addBox(-15.0F, -1.0F, 0.0F, 30.0F, 2.0F, 13.0F),
                PartPose.offset(0.0F, 0.0F, 20.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(TempestLeviathanEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float pulse = Mth.sin(ageInTicks * 0.11F);
        this.body.y = 13.0F + Mth.sin(ageInTicks * 0.075F) * 1.15F;
        this.body.xRot = Mth.sin(ageInTicks * 0.045F) * 0.06F;
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F) * 0.28F;
        this.head.xRot = headPitch * ((float) Math.PI / 180F) * 0.22F;
        this.jaw.xRot = 0.06F + Math.max(0.0F, pulse) * 0.18F;
        this.leftFin.zRot = pulse * 0.13F;
        this.rightFin.zRot = -pulse * 0.13F;
        this.tail.yRot = Mth.sin(ageInTicks * 0.09F) * 0.3F;
        this.tailFluke.zRot = Mth.sin(ageInTicks * 0.12F) * 0.34F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer,
                               int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.body.render(poseStack, vertexConsumer, packedLight, packedOverlay,
                red, green, blue, alpha);
    }
}
