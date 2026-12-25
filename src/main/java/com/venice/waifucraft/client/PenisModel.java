package com.venice.waifucraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.venice.waifucraft.WaifuCraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class PenisModel extends EntityModel<Player> {

    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(WaifuCraft.MODID, "penis"), "main");

    private final ModelPart shaft;
    private final ModelPart balls;

    public PenisModel(ModelPart root) {
        this.shaft = root.getChild("shaft");
        this.balls = root.getChild("balls");
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("shaft", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -5.0F, -1.0F, 2, 5, 2), PartPose.ZERO);
        root.addOrReplaceChild("balls", CubeListBuilder.create()
                .texOffs(0, 8).addBox(-2.0F, -1.0F, -1.5F, 4, 2, 3), PartPose.ZERO);
        return LayerDefinition.create(mesh, 16, 16);
    }

    @Override
    public void setupAnim(Player entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) { }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, float r, float g, float b, float a) {
        this.shaft.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        this.balls.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
    }
}
