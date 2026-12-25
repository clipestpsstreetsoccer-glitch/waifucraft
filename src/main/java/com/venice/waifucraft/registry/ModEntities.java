package com.venice.waifucraft.registry;

import com.venice.waifucraft.WaifuCraft;
import com.venice.waifucraft.WaifuVariant;
import com.venice.waifucraft.entity.WaifuEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, WaifuCraft.MODID);

    public static final Map<WaifuVariant, RegistryObject<EntityType<WaifuEntity>>> WAIFUS =
            new EnumMap<>(WaifuVariant.class);

    static {
        for (WaifuVariant v : WaifuVariant.values()) {
            WAIFUS.put(v, ENTITIES.register(v.getId(), () -> {
                EntityType.Builder<WaifuEntity> builder = EntityType.Builder.of(
                        (type, level) -> new WaifuEntity(type, level, v), MobCategory.CREATURE);
                return builder.sized(0.7F, 2.0F).clientTrackingRange(12).build(v.getId());
            }));
        }
    }

    public static RegistryObject<EntityType<WaifuEntity>> get(WaifuVariant v) {
        return WAIFUS.get(v);
    }
}
