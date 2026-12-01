package com.expandablechests;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screen.ingame.HandledScreens;

public class ExpandableChestsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HandledScreens.register(ExpandableChestsMod.SCREEN, ExpandableChestScreen::new);
    }
}
