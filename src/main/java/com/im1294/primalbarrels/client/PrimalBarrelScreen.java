package com.im1294.primalbarrels.client;

import com.im1294.primalbarrels.BarrelTier;
import com.im1294.primalbarrels.PrimalBarrels;
import com.im1294.primalbarrels.menu.PrimalBarrelMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class PrimalBarrelScreen extends AbstractContainerScreen<PrimalBarrelMenu> {
    private final Identifier texture;

    public PrimalBarrelScreen(BarrelTier tier, PrimalBarrelMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 114 + 18 * tier.height);
        this.inventoryLabelY = this.imageHeight - 94;
        this.texture = Identifier.fromNamespaceAndPath(
                PrimalBarrels.MODID, "textures/gui/container/" + tier.id + ".png");
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, texture, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
    }
}
