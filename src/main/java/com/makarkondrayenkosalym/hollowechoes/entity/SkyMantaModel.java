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

public final class SkyMantaModel extends EntityModel<SkyMantaEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(HollowEchoes.MOD_ID, "sky_manta"), "main");

    private final ModelPart body;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart[] tendrils = new ModelPart[4];
    private final ModelPart[] fins = new ModelPart[2];

    public SkyMantaModel(ModelPart root) {
        this.body = root.getChild("body");
        this.leftWing = body.getChild("left_wing");
        this.rightWing = body.getChild("right_wing");
        this.tendrils[0] = body.getChild("tendril_0");
        this.tendrils[1] = body.getChild("tendril_1");
        this.tendrils[2] = body.getChild("tendril_2");
        this.tendrils[3] = body.getChild("tendril_3");
        this.fins[0] = body.getChild("fin_left");
        this.fins[1] = body.getChild("fin_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-5.0F, -2.0F, -4.0F, 10.0F, 4.0F, 8.0F)
                        .texOffs(0, 24).addBox(-3.0F, 1.0F, -2.0F, 6.0F, 2.0F, 4.0F),
                PartPose.offset(0.0F, 13.0F, 0.0F));

        body.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(0, 52)
                        .addBox(-15.0F, -0.5F, -5.0F, 15.0F, 1.0F, 10.0F),
                PartPose.offset(-4.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(0, 52).mirror()
                        .addBox(0.0F, -0.5F, -5.0F, 15.0F, 1.0F, 10.0F),
                PartPose.offset(4.0F, 0.0F, 0.0F));

        addTendril(body, "tendril_0", -2.5F, 2.0F, 3.2F, 96);
        addTendril(body, "tendril_1", -0.8F, 2.0F, 3.8F, 104);
        addTendril(body, "tendril_2", 0.8F, 2.0F, 3.8F, 112);
        addTendril(body, "tendril_3", 2.5F, 2.0F, 3.2F, 120);

        body.addOrReplaceChild("fin_left",
                CubeListBuilder.create().texOffs(64, 32)
                        .addBox(-2.0F, -0.5F, -1.0F, 4.0F, 1.0F, 8.0F),
                PartPose.offset(-3.0F, 0.0F, -3.0F));
        body.addOrReplaceChild("fin_right",
                CubeListBuilder.create().texOffs(64, 32).mirror()
                        .addBox(-2.0F, -0.5F, -1.0F, 4.0F, 1.0F, 8.0F),
                PartPose.offset(3.0F, 0.0F, -3.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void addTendril(PartDefinition body, String name, float x, float y, float z, int texX) {
        body.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(texX, 0)
                        .addBox(-0.5F, 0.0F, -0.5F, 1.0F, 11.0F, 1.0F),
                PartPose.offset(x, y, z));
    }

    @Override
    public void setupAnim(SkyMantaEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float flap = Mth.sin(ageInTicks * 0.22F) * 0.48F;
        this.body.y = 13.0F + Mth.sin(ageInTicks * 0.09F) * 0.7F;
        this.body.xRot = Mth.sin(ageInTicks * 0.055F) * 0.045F;
        this.leftWing.zRot = flap;
        this.rightWing.zRot = -flap;

        for (int i = 0; i < this.tendrils.length; i++) {
            this.tendrils[i].xRot = 0.12F + Mth.sin(ageInTicks * 0.11F + i * 0.8F) * 0.16F;
            this.tendrils[i].zRot = Mth.cos(ageInTicks * 0.09F + i) * 0.08F;
        }
        this.fins[0].zRot = flap * 0.34F;
        this.fins[1].zRot = -flap * 0.34F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer,
                               int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.body.render(poseStack, vertexConsumer, packedLight, packedOverlay,
                red, green, blue, alpha);
    }
}
