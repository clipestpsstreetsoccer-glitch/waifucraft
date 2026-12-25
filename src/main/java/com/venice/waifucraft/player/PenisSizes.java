package com.venice.waifucraft.player;

import com.venice.waifucraft.network.ModNetwork;
import com.venice.waifucraft.network.S2CPenisSize;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.PacketDistributor;

public class PenisSizes {
    public static final int MAX = 2;
    private static final String KEY = "waifucraft_penis_size";

    public static int get(Player player) {
        return player.getPersistentData().getInt(KEY);
    }

    public static void set(ServerPlayer player, int value) {
        player.getPersistentData().putInt(KEY, value);
        sync(player);
    }

    public static void sync(ServerPlayer player) {
        ModNetwork.CHANNEL.send(
                PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new S2CPenisSize(player.getId(), get(player)));
    }
}
