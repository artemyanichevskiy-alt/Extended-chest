package com.expandablechests;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public class ExpandableChestsMod implements ModInitializer {
    public static final String MODID = "expandablechests";

    public static ExpandableChestBlock CHEST;
    public static BlockEntityType<ExpandableChestBlockEntity> CHEST_BE;
    public static ScreenHandlerType<ExpandableChestScreenHandler> SCREEN;

    public static Identifier id(String path) {
        return new Identifier(MODID, path);
    }

    @Override
    public void onInitialize() {
        CHEST = Registry.register(Registries.BLOCK, id("expandable_chest"),
                new ExpandableChestBlock(FabricBlockSettings.copyOf(Blocks.CHEST)));
        Registry.register(Registries.ITEM, id("expandable_chest"),
                new BlockItem(CHEST, new FabricItemSettings()));
        CHEST_BE = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("expandable_chest"),
                FabricBlockEntityTypeBuilder.create(ExpandableChestBlockEntity::new, CHEST).build());
        SCREEN = Registry.register(Registries.SCREEN_HANDLER, id("expandable_chest"),
                new ExtendedScreenHandlerType<>(ExpandableChestScreenHandler::new));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(e -> e.add(CHEST));
    }
}
