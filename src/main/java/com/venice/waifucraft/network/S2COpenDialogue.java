package com.venice.waifucraft.network;

import com.venice.waifucraft.client.WaifuDialogueScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class S2COpenDialogue {
    private final int entityId;

    public S2COpenDialogue(int entityId) {
        this.entityId = entityId;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.entityId);
    }

    public static S2COpenDialogue decode(FriendlyByteBuf buf) {
        return new S2COpenDialogue(buf.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> Minecraft.getInstance().setScreen(new WaifuDialogueScreen(this.entityId))));
        ctx.setPacketHandled(true);
    }
}
