package com.venice.waifucraft.client;

import com.venice.waifucraft.WaifuState;
import com.venice.waifucraft.entity.WaifuEntity;
import com.venice.waifucraft.network.C2SWaifuAction;
import com.venice.waifucraft.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

public class WaifuDialogueScreen extends Screen {

    private static final int PANEL_WIDTH = 132;
    private final int entityId;

    public WaifuDialogueScreen(int entityId) {
        super(Component.literal("Waifu"));
        this.entityId = entityId;
    }

    private WaifuEntity waifu() {
        if (this.minecraft == null || this.minecraft.level == null) return null;
        Entity entity = this.minecraft.level.getEntity(this.entityId);
        return entity instanceof WaifuEntity w ? w : null;
    }

    @Override
    protected void init() {
        WaifuEntity waifu = this.waifu();
        int x = this.width - PANEL_WIDTH + 14;
        int y = this.height / 2 - 60;

        if (waifu != null) {
            WaifuState state = waifu.getState();
            if (state == WaifuState.DRESSED) {
                y = this.addButton(x, y, "Strip", C2SWaifuAction.STRIP);
            } else if (state == WaifuState.STRIPPED) {
                y = this.addButton(x, y, "Nud", C2SWaifuAction.NUDE);
                y = this.addButton(x, y, "Dress", C2SWaifuAction.DRESS);
            } else {
                y = this.addButton(x, y, "Dress", C2SWaifuAction.DRESS);
            }
        }

        this.addRenderableWidget(Button.builder(Component.literal("Close"), b -> this.onClose())
                .bounds(x, y + 8, 108, 20).build());
    }

    private int addButton(int x, int y, String label, int action) {
        this.addRenderableWidget(Button.builder(Component.literal(label),
                b -> ModNetwork.CHANNEL.sendToServer(new C2SWaifuAction(this.entityId, action)))
                .bounds(x, y, 108, 20).build());
        return y + 24;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        int x = this.width - PANEL_WIDTH;
        graphics.fill(x, 0, this.width, this.height, 0xB0101010);
        graphics.fill(x, 0, x + 1, this.height, 0xFF6B3FA0);

        WaifuEntity waifu = this.waifu();
        String name = waifu != null ? waifu.getVariant().getDisplay() : "Waifu";
        graphics.drawString(this.font, name, x + 14, this.height / 2 - 84, 0xFFFFFF, false);
        graphics.drawString(this.font, "__________________", x + 14, this.height / 2 - 72, 0x6B3FA0, false);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        ModNetwork.CHANNEL.sendToServer(new C2SWaifuAction(this.entityId, C2SWaifuAction.CLOSE));
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
