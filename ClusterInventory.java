package com.expandablechests;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/** Общий инвентарь из всех соединённых блоков: слотов = блоков * 27. */
public class ClusterInventory implements Inventory {
    private final List<ExpandableChestBlockEntity> parts;

    public ClusterInventory(List<ExpandableChestBlockEntity> parts) {
        this.parts = parts;
    }

    private boolean in(int slot) { return slot >= 0 && slot < size(); }

    @Override public int size() { return parts.size() * ExpandableChestBlockEntity.SLOTS_PER_BLOCK; }

    @Override
    public boolean isEmpty() {
        for (ExpandableChestBlockEntity p : parts) if (!p.isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getStack(int slot) {
        return in(slot) ? parts.get(slot / 27).getStack(slot % 27) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        return in(slot) ? parts.get(slot / 27).removeStack(slot % 27, amount) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeStack(int slot) {
        return in(slot) ? parts.get(slot / 27).removeStack(slot % 27) : ItemStack.EMPTY;
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        if (in(slot)) parts.get(slot / 27).setStack(slot % 27, stack);
    }

    @Override
    public void markDirty() {
        for (ExpandableChestBlockEntity p : parts) p.markDirty();
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        boolean near = false;
        for (ExpandableChestBlockEntity p : parts) {
            if (p.isRemoved()) return false;
            if (player.squaredDistanceTo(Vec3d.ofCenter(p.getPos())) <= 64.0) near = true;
        }
        return near;
    }

    @Override
    public void clear() {
        for (ExpandableChestBlockEntity p : parts) p.clear();
    }
}
