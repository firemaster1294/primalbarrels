package com.im1294.primalbarrels.menu;

import com.im1294.primalbarrels.BarrelTier;
import com.im1294.primalbarrels.PrimalBarrels;
import com.im1294.primalbarrels.block.PrimalBarrelBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

public class PrimalBarrelMenu extends AbstractContainerMenu {
    private final BarrelTier tier;
    /** Null on the client, which only holds a synced copy of the contents. */
    @Nullable
    private final PrimalBarrelBlockEntity barrel;
    private final ContainerLevelAccess access;

    /** Client side. */
    public PrimalBarrelMenu(BarrelTier tier, int containerId, Inventory playerInventory) {
        this(tier, containerId, playerInventory, new ItemStackHandler(tier.slots()), null, ContainerLevelAccess.NULL);
    }

    /** Server side. */
    public PrimalBarrelMenu(BarrelTier tier, int containerId, Inventory playerInventory, PrimalBarrelBlockEntity barrel) {
        this(tier, containerId, playerInventory, barrel.items, barrel,
                ContainerLevelAccess.create(barrel.getLevel(), barrel.getBlockPos()));
        barrel.startOpen(playerInventory.player);
    }

    private PrimalBarrelMenu(BarrelTier tier, int containerId, Inventory playerInventory, IItemHandler items,
                             @Nullable PrimalBarrelBlockEntity barrel, ContainerLevelAccess access) {
        super(PrimalBarrels.BARREL_MENUS.get(tier).get(), containerId);
        this.tier = tier;
        this.barrel = barrel;
        this.access = access;

        // Rows narrower than nine slots are centred.
        int left = 8 + (9 - tier.width) / 2 * 18;
        for (int row = 0; row < tier.height; row++) {
            for (int column = 0; column < tier.width; column++) {
                addSlot(new SlotItemHandler(items, column + row * tier.width, left + column * 18, 18 + row * 18));
            }
        }

        int playerTop = 32 + tier.height * 18;
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, playerTop + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(playerInventory, column, 8 + column * 18, playerTop + 58));
        }
    }

    public BarrelTier getTier() {
        return tier;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, PrimalBarrels.BARRELS.get(tier).get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            ItemStack remaining = stack.copy();
            boolean moved = index < tier.slots()
                    ? moveItemStackTo(remaining, tier.slots(), slots.size(), true)
                    : moveItemStackTo(remaining, 0, tier.slots(), false);
            if (!moved) {
                return ItemStack.EMPTY;
            }
            slot.setByPlayer(remaining.isEmpty() ? ItemStack.EMPTY : remaining);
        }
        return result;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (barrel != null) {
            barrel.stopOpen(player);
        }
    }
}
