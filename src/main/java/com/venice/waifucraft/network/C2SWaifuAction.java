package com.venice.waifucraft.network;

import com.venice.waifucraft.WaifuState;
import com.venice.waifucraft.entity.WaifuEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class C2SWaifuAction {
    public static final int STRIP = 0;
    public static final int NUDE = 1;
    public static final int DRESS = 2;
    public static final int CLOSE = 3;

    private final int entityId;
    private final int action;

    public C2SWaifuAction(int entityId, int action) {
        this.entityId = entityId;
        this.action = action;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.entityId);
        buf.writeVarInt(this.action);
    }

    public static C2SWaifuAction decode(FriendlyByteBuf buf) {
        return new C2SWaifuAction(buf.readVarInt(), buf.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) return;
            if (!(player.level().getEntity(this.entityId) instanceof WaifuEntity waifu)) return;
            if (waifu.distanceTo(player) > 8.0F) return;

            switch (this.action) {
                case STRIP -> waifu.setState(waifu.getState() == WaifuState.DRESSED ? WaifuState.STRIPPED : waifu.getState());
                case NUDE -> {
                    if (waifu.getState() == WaifuState.STRIPPED) waifu.setState(WaifuState.NUDE);
                }
                case DRESS -> waifu.setState(WaifuState.DRESSED);
                case CLOSE -> {
                    waifu.setTalking(false);
                    waifu.setTalkingTo(null);
                    return;
                }
                default -> { }
            }

            waifu.setTalking(true);
            waifu.setTalkingTo(player);
            ModNetwork.sendTo(player, new S2COpenDialogue(waifu.getId()));
        });
        ctx.setPacketHandled(true);
    }
}
