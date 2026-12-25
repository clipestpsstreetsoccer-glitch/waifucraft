package com.venice.waifucraft;

import com.venice.waifucraft.entity.WaifuEntity;
import com.venice.waifucraft.event.CommonEvents;
import com.venice.waifucraft.network.ModNetwork;
import com.venice.waifucraft.registry.ModCreativeTabs;
import com.venice.waifucraft.registry.ModEntities;
import com.venice.waifucraft.registry.ModItems;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(WaifuCraft.MODID)
public class WaifuCraft {
    public static final String MODID = "waifucraft";

    public WaifuCraft() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITIES.register(bus);
        ModItems.ITEMS.register(bus);
        ModCreativeTabs.TABS.register(bus);
        bus.addListener(this::registerAttributes);
        ModNetwork.register();
        MinecraftForge.EVENT_BUS.register(new CommonEvents());
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        ModEntities.WAIFUS.values().forEach(type ->
                event.put(type.get(), WaifuEntity.createAttributes().build()));
    }
}
