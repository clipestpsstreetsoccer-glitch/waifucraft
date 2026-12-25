package com.venice.waifucraft.event;

import com.venice.waifucraft.player.PenisSizes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CommonEvents {

    @SubscribeEvent
    public void onLevelTick(TickEvent.LevelTickEvent event) {
        WaifuSpawner.tick(event);
    }

    @SubscribeEvent
    public void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer tracked && event.getEntity() instanceof ServerPlayer receiver) {
            com.venice.waifucraft.network.ModNetwork.sendTo(receiver,
                    new com.venice.waifucraft.network.S2CPenisSize(tracked.getId(), PenisSizes.get(tracked)));
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PenisSizes.sync(player);
        }
    }
}
