package com.venice.waifucraft.registry;

import com.venice.waifucraft.WaifuCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WaifuCraft.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.waifucraft.main"))
            .icon(() -> new ItemStack(ModItems.PENIS_PLUS_PLUS.get()))
            .displayItems((params, output) -> {
                ModItems.EGGS.values().forEach(e -> output.accept(e.get()));
                output.accept(ModItems.PENIS_PLUS.get());
                output.accept(ModItems.PENIS_PLUS_PLUS.get());
            })
            .build());
}
