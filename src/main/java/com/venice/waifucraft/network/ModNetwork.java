package com.venice.waifucraft.network;

import com.venice.waifucraft.WaifuCraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(WaifuCraft.MODID, "main"))
            .clientAcceptedVersions(VERSION::equals)
            .serverAcceptedVersions(VERSION::equals)
            .networkProtocolVersion(() -> VERSION)
            .simpleChannel();

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(C2SWaifuAction.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(C2SWaifuAction::encode).decoder(C2SWaifuAction::decode)
                .consumerMainThread(C2SWaifuAction::handle).add();
        CHANNEL.messageBuilder(S2COpenDialogue.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(S2COpenDialogue::encode).decoder(S2COpenDialogue::decode)
                .consumerMainThread(S2COpenDialogue::handle).add();
        CHANNEL.messageBuilder(S2CPenisSize.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(S2CPenisSize::encode).decoder(S2CPenisSize::decode)
                .consumerMainThread(S2CPenisSize::handle).add();
    }

    public static void sendTo(ServerPlayer player, Object packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }
}
