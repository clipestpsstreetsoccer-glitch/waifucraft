package com.venice.waifucraft.network;

import com.venice.waifucraft.client.ClientPenisCache;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class S2CPenisSize {
    private final int entityId;
    private final int size;

    public S2CPenisSize(int entityId, int size) {
        this.entityId = entityId;
        this.size = size;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.entityId);
        buf.writeVarInt(this.size);
    }

    public static S2CPenisSize decode(FriendlyByteBuf buf) {
        return new S2CPenisSize(buf.readVarInt(), buf.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> ClientPenisCache.set(this.entityId, this.size));
        ctx.setPacketHandled(true);
    }
}
