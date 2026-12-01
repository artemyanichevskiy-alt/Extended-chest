package com.expandablechests;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ExpandableChestScreen extends HandledScreen<ExpandableChestScreenHandler> {
    private static final Identifier TEXTURE = new Identifier("textures/gui/container/generic_54.png");

    public ExpandableChestScreen(ExpandableChestScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundHeight = 222;
        this.playerInventoryTitleY = this.backgroundHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        int by = y + playerInventoryTitleY - 3;
        addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> click(0))
                .dimensions(x + 92, by, 14, 12).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> click(1))
                .dimensions(x + 154, by, 14, 12).build());
    }

    private void click(int id) {
        if (client != null && client.interactionManager != null)
            client.interactionManager.clickButton(handler.syncId, id);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (amount > 0) click(0);
        else if (amount < 0) click(1);
        return true;
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        super.drawForeground(context, mouseX, mouseY);
        String s = (handler.getPage() + 1) + "/" + handler.getPages();
        context.drawText(textRenderer, s, 130 - textRenderer.getWidth(s) / 2, playerInventoryTitleY, 0x404040, false);
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        context.drawTexture(TEXTURE, x, y, 0, 0, backgroundWidth, 6 * 18 + 17);
        context.drawTexture(TEXTURE, x, y + 6 * 18 + 17, 0, 126, backgroundWidth, 96);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        super.render(context, mouseX, mouseY, delta);
        drawMouseoverTooltip(context, mouseX, mouseY);
    }
}
