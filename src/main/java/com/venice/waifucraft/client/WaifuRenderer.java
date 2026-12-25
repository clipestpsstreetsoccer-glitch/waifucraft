package com.venice.waifucraft.client;

import com.venice.waifucraft.WaifuCraft;
import com.venice.waifucraft.entity.WaifuEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class WaifuRenderer extends MobRenderer<WaifuEntity, WaifuModel> {

    public WaifuRenderer(EntityRendererProvider.Context context) {
        super(context, new WaifuModel(context.bakeLayer(WaifuModel.LAYER)), 0.55F);
    }

    @Override
    public ResourceLocation getTextureLocation(WaifuEntity entity) {
        return new ResourceLocation(WaifuCraft.MODID, "textures/entity/" + entity.getVariant().getId() + ".png");
    }
}
