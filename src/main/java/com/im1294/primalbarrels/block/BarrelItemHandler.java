package com.im1294.primalbarrels.block;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

/** A barrel's inventory, exposing its backing list so it can be saved in vanilla's container format. */
public class BarrelItemHandler extends ItemStacksResourceHandler {
    private final Runnable onChanged;

    public BarrelItemHandler(int size, Runnable onChanged) {
        super(size);
        this.onChanged = onChanged;
    }

    NonNullList<ItemStack> stacks() {
        return stacks;
    }

    @Override
    protected void onContentsChanged(int index, ItemStack previousContents) {
        onChanged.run();
    }
}
