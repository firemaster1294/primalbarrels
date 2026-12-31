package com.im1294.primalbarrels.client;

import com.im1294.primalbarrels.PrimalBarrels;
import com.im1294.primalbarrels.menu.PrimalBarrelMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class PrimalBarrelScreen extends AbstractContainerScreen<PrimalBarrelMenu> {
    private final ResourceLocation texture;

    public PrimalBarrelScreen(PrimalBarrelMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageHeight = 114 + 18 * menu.getTier().height;
        this.inventoryLabelY = this.imageHeight - 94;
        this.texture = ResourceLocation.fromNamespaceAndPath(
                PrimalBarrels.MODID, "textures/gui/container/" + menu.getTier().id + ".png");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(texture, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }
}
