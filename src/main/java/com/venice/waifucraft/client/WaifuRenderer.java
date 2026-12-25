package com.venice.waifucraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.venice.waifucraft.WaifuCraft;
import com.venice.waifucraft.WaifuState;
import com.venice.waifucraft.entity.WaifuEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class WaifuRenderer extends GeoEntityRenderer<WaifuEntity> {

    public WaifuRenderer(EntityRendererProvider.Context context) {
        super(context, new WaifuModel());
        this.shadowRadius = 0.55F;
    }

    @Override
    public ResourceLocation getTextureLocation(WaifuEntity entity) {
        return new ResourceLocation(WaifuCraft.MODID, "textures/entity/" + entity.getVariant().getId() + ".png");
    }

    @Override
    public void render(WaifuEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        this.applyVisibility(entity);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    private void applyVisibility(WaifuEntity entity) {
        GeoModel<WaifuEntity> model = this.getGeoModel();
        boolean dressed = entity.getState() == WaifuState.DRESSED;
        boolean nude = entity.getState() == WaifuState.NUDE;

        for (CoreGeoBone bone : model.getAnimationProcessor().getRegisteredBones()) {
            String name = bone.getName();
            if (name.startsWith("outfit_")) {
                bone.setHidden(!dressed);
            } else if (name.startsWith("bikini_")) {
                bone.setHidden(nude);
            } else if (name.startsWith("nude_")) {
                bone.setHidden(!nude);
            }
        }
    }
}
