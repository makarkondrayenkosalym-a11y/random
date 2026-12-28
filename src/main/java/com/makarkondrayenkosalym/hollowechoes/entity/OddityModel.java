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

public final class OddityModel<T extends OddityMonster> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(HollowEchoes.MOD_ID, "oddity"), "main");

    private final ModelPart body;
    private final ModelPart[] tentacles = new ModelPart[6];
    private final ModelPart spikes;

    public OddityModel(ModelPart root) {
        this.body = root.getChild("body");
        this.tentacles[0] = body.getChild("tentacle_0");
        this.tentacles[1] = body.getChild("tentacle_1");
        this.tentacles[2] = body.getChild("tentacle_2");
        this.tentacles[3] = body.getChild("tentacle_3");
        this.tentacles[4] = body.getChild("tentacle_4");
        this.tentacles[5] = body.getChild("tentacle_5");
        this.spikes = body.getChild("spikes");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -3.0F, -4.0F, 8.0F, 6.0F, 8.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));

        body.addOrReplaceChild("left_eye",
                CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F),
                PartPose.offset(-1.45F, -0.6F, -4.0F));
        body.addOrReplaceChild("right_eye",
                CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F),
                PartPose.offset(1.45F, -0.6F, -4.0F));

        addTentacle(body, "tentacle_0", -2.7F, 2.0F, -2.3F);
        addTentacle(body, "tentacle_1", 0.0F, 2.1F, -2.9F);
        addTentacle(body, "tentacle_2", 2.7F, 2.0F, -2.3F);
        addTentacle(body, "tentacle_3", -2.7F, 2.0F, 2.3F);
        addTentacle(body, "tentacle_4", 0.0F, 2.1F, 2.9F);
        addTentacle(body, "tentacle_5", 2.7F, 2.0F, 2.3F);

        PartDefinition spikes = body.addOrReplaceChild("spikes",
                CubeListBuilder.create().texOffs(48, 0)
                        .addBox(-3.2F, -4.5F, -1.0F, 2.0F, 3.0F, 2.0F)
                        .addBox(1.2F, -4.5F, -1.0F, 2.0F, 3.0F, 2.0F)
                        .addBox(-1.0F, -4.5F, -3.2F, 2.0F, 3.0F, 2.0F)
                        .addBox(-1.0F, -4.5F, 1.2F, 2.0F, 3.0F, 2.0F),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 32);
    }

    private static void addTentacle(PartDefinition body, String name, float x, float y, float z) {
        body.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(32, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(x, y, z));
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer,
                               int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        body.render(poseStack, vertexConsumer, packedLight, packedOverlay,
                red, green, blue, alpha);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        body.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.22F;
        body.xRot = headPitch * Mth.DEG_TO_RAD * 0.16F
                + Mth.sin(ageInTicks * 0.16F) * 0.045F;
        spikes.visible = entity.oddityKind() != OddityKind.LAND_SQUID;

        for (int i = 0; i < tentacles.length; i++) {
            float phase = limbSwing * 0.72F + i * 1.05F;
            tentacles[i].zRot = Mth.cos(phase) * 0.48F * limbSwingAmount;
            tentacles[i].xRot = 0.08F + Mth.sin(ageInTicks * 0.12F + i) * 0.07F;
        }
    }
}
