package com.venice.waifucraft.registry;

import com.venice.waifucraft.WaifuCraft;
import com.venice.waifucraft.WaifuVariant;
import com.venice.waifucraft.item.PenisPotionItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, WaifuCraft.MODID);

    public static final Map<WaifuVariant, RegistryObject<Item>> EGGS = new EnumMap<>(WaifuVariant.class);

    static {
        for (WaifuVariant v : WaifuVariant.values()) {
            EGGS.put(v, ITEMS.register("egg_" + v.getId(), () ->
                    new ForgeSpawnEggItem(ModEntities.get(v), v.getEggBg(), v.getEggHl(), new Item.Properties())));
        }
    }

    public static final RegistryObject<Item> PENIS_PLUS = ITEMS.register("penis_plus",
            () -> new PenisPotionItem(1));
    public static final RegistryObject<Item> PENIS_PLUS_PLUS = ITEMS.register("penis_plus_plus",
            () -> new PenisPotionItem(2));
}
