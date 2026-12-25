package com.venice.waifucraft.client;

import com.venice.waifucraft.WaifuCraft;
import com.venice.waifucraft.entity.WaifuEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class WaifuModel extends GeoModel<WaifuEntity> {

    @Override
    public ResourceLocation getModelResource(WaifuEntity entity) {
        return new ResourceLocation(WaifuCraft.MODID, "geo/entity/" + entity.getVariant().getId() + ".geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(WaifuEntity entity) {
        return new ResourceLocation(WaifuCraft.MODID, "textures/entity/" + entity.getVariant().getId() + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(WaifuEntity entity) {
        return new ResourceLocation(WaifuCraft.MODID, "animations/entity/waifu.animation.json");
    }
}
