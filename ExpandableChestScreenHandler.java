package com.expandablechests;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

/** Окно 6x9 слотов со страницами: на сервере показывает кусок общего инвентаря. */
public class ExpandableChestScreenHandler extends ScreenHandler {
    public static final int VIEW_SLOTS = 54;

    private final Inventory inventory;
    private final boolean server;
    private final int totalSlots;
    private final PropertyDelegate data;

    // клиент
    public ExpandableChestScreenHandler(int syncId, PlayerInventory pi, PacketByteBuf buf) {
        this(syncId, pi, buf.readInt());
    }

    public ExpandableChestScreenHandler(int syncId, PlayerInventory pi, int totalSlots) {
        this(syncId, pi, new SimpleInventory(VIEW_SLOTS), totalSlots, false);
    }

    // сервер
    public ExpandableChestScreenHandler(int syncId, PlayerInventory pi, ClusterInventory inv) {
        this(syncId, pi, inv, inv.size(), true);
    }

    private ExpandableChestScreenHandler(int syncId, PlayerInventory pi, Inventory inv, int total, boolean server) {
        super(ExpandableChestsMod.SCREEN, syncId);
        this.inventory = inv;
        this.server = server;
        this.totalSlots = total;
        this.data = new ArrayPropertyDelegate(1);
        addProperties(data);

        for (int r = 0; r < 6; r++)
            for (int c = 0; c < 9; c++)
                addSlot(new ViewSlot(inv, c + r * 9, 8 + c * 18, 18 + r * 18));
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++)
                addSlot(new Slot(pi, c + r * 9 + 9, 8 + c * 18, 139 + r * 18));
        for (int c = 0; c < 9; c++)
            addSlot(new Slot(pi, c, 8 + c * 18, 197));
    }

    public int getPage() { return data.get(0); }

    public int getPages() { return Math.max(1, (totalSlots + VIEW_SLOTS - 1) / VIEW_SLOTS); }

    @Override
    public boolean onButtonClick(PlayerEntity player, int id) {
        int p = getPage();
        if (id == 0 && p > 0) { data.set(0, p - 1); return true; }
        if (id == 1 && p + 1 < getPages()) { data.set(0, p + 1); return true; }
        return false;
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasStack()) return ItemStack.EMPTY;
        ItemStack original = slot.getStack();
        ItemStack copy = original.copy();
        if (index < VIEW_SLOTS) {
            if (!insertItem(original, VIEW_SLOTS, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            if (!insertItem(original, 0, VIEW_SLOTS, false)) return ItemStack.EMPTY;
        }
        if (original.isEmpty()) slot.setStack(ItemStack.EMPTY);
        else slot.markDirty();
        return copy;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return inventory.canPlayerUse(player);
    }

    private class ViewSlot extends Slot {
        private final int view;

        ViewSlot(Inventory inv, int view, int x, int y) {
            super(inv, view, x, y);
            this.view = view;
        }

        private int real() { return server ? getPage() * VIEW_SLOTS + view : view; }

        private boolean valid() { return getPage() * VIEW_SLOTS + view < totalSlots; }

        @Override public ItemStack getStack() { return valid() ? inventory.getStack(real()) : ItemStack.EMPTY; }

        @Override
        public void setStackNoCallbacks(ItemStack stack) {
            if (!server) inventory.setStack(view, stack);
            else if (valid()) inventory.setStack(real(), stack);
        }

        @Override
        public ItemStack takeStack(int amount) {
            return valid() ? inventory.removeStack(real(), amount) : ItemStack.EMPTY;
        }

        @Override public boolean canInsert(ItemStack stack) { return valid(); }

        @Override public boolean canTakeItems(PlayerEntity player) { return valid(); }
    }
}
