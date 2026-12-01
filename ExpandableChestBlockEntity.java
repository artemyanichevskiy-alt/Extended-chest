package com.expandablechests;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.*;

/** Один блок = 27 слотов. Соединённые блоки образуют общий инвентарь. */
public class ExpandableChestBlockEntity extends BlockEntity implements Inventory {
    public static final int SLOTS_PER_BLOCK = 27;
    public static final int MAX_CLUSTER = 512;

    private final DefaultedList<ItemStack> items = DefaultedList.ofSize(SLOTS_PER_BLOCK, ItemStack.EMPTY);

    public ExpandableChestBlockEntity(BlockPos pos, BlockState state) {
        super(ExpandableChestsMod.CHEST_BE, pos, state);
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        Inventories.writeNbt(nbt, items);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        for (int i = 0; i < items.size(); i++) items.set(i, ItemStack.EMPTY);
        Inventories.readNbt(nbt, items);
    }

    @Override public int size() { return SLOTS_PER_BLOCK; }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : items) if (!s.isEmpty()) return false;
        return true;
    }

    @Override public ItemStack getStack(int slot) { return items.get(slot); }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        ItemStack r = Inventories.splitStack(items, slot, amount);
        if (!r.isEmpty()) markDirty();
        return r;
    }

    @Override public ItemStack removeStack(int slot) { return Inventories.removeStack(items, slot); }

    @Override
    public void setStack(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxCountPerStack()) stack.setCount(getMaxCountPerStack());
        markDirty();
    }

    @Override public boolean canPlayerUse(PlayerEntity player) { return true; }

    @Override
    public void clear() {
        for (int i = 0; i < items.size(); i++) items.set(i, ItemStack.EMPTY);
        markDirty();
    }

    /** Все соединённые (по граням) блоки сундука, в стабильном порядке. */
    public static List<ExpandableChestBlockEntity> findCluster(World world, BlockPos start) {
        List<ExpandableChestBlockEntity> result = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start);
        seen.add(start);
        while (!queue.isEmpty() && result.size() < MAX_CLUSTER) {
            BlockPos p = queue.poll();
            if (!(world.getBlockEntity(p) instanceof ExpandableChestBlockEntity be)) continue;
            result.add(be);
            for (Direction d : Direction.values()) {
                BlockPos n = p.offset(d);
                if (world.isChunkLoaded(n) && seen.add(n)) queue.add(n);
            }
        }
        result.sort(Comparator.<ExpandableChestBlockEntity>comparingInt(b -> b.getPos().getY())
                .thenComparingInt(b -> b.getPos().getX())
                .thenComparingInt(b -> b.getPos().getZ()));
        return result;
    }
}
