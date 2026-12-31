package com.im1294.primalbarrels.block;

import com.im1294.primalbarrels.BarrelTier;
import com.im1294.primalbarrels.PrimalBarrels;
import com.im1294.primalbarrels.menu.PrimalBarrelMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class PrimalBarrelBlockEntity extends BlockEntity implements MenuProvider, Nameable {
    private final BarrelTier tier;
    public final ItemStackHandler items;

    @Nullable
    private Component customName;
    private int openers;

    public PrimalBarrelBlockEntity(BarrelTier tier, BlockPos pos, BlockState state) {
        super(PrimalBarrels.BARREL_ENTITIES.get(tier).get(), pos, state);
        this.tier = tier;
        this.items = new ItemStackHandler(tier.slots()) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
    }

    // Opening and closing

    public void startOpen(Player player) {
        if (!player.isSpectator() && openers++ == 0) {
            setOpen(true);
        }
    }

    public void stopOpen(Player player) {
        if (!player.isSpectator() && openers > 0 && --openers == 0) {
            setOpen(false);
        }
    }

    private void setOpen(boolean open) {
        if (level == null || isRemoved()) {
            return;
        }
        BlockState state = level.getBlockState(worldPosition);
        if (!(state.getBlock() instanceof PrimalBarrelBlock)) {
            return;
        }
        Vec3i normal = state.getValue(BarrelBlock.FACING).getNormal();
        level.playSound(null,
                worldPosition.getX() + 0.5D + normal.getX() / 2.0D,
                worldPosition.getY() + 0.5D + normal.getY() / 2.0D,
                worldPosition.getZ() + 0.5D + normal.getZ() / 2.0D,
                open ? SoundEvents.BARREL_OPEN : SoundEvents.BARREL_CLOSE,
                SoundSource.BLOCKS, 0.5F, level.getRandom().nextFloat() * 0.1F + 0.9F);
        level.setBlock(worldPosition, state.setValue(BarrelBlock.OPEN, open), 3);
    }

    // Saving

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inv", items.serializeNBT(registries));
        if (customName != null) {
            tag.putString("CustomName", Component.Serializer.toJson(customName, registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.deserializeNBT(registries, tag.getCompound("inv"));
        customName = tag.contains("CustomName", Tag.TAG_STRING)
                ? Component.Serializer.fromJson(tag.getString("CustomName"), registries)
                : null;
    }

    // Custom name, carried between the item and the placed block

    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput components) {
        super.applyImplicitComponents(components);
        customName = components.get(DataComponents.CUSTOM_NAME);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CUSTOM_NAME, customName);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("CustomName");
    }

    @Override
    public Component getName() {
        return customName != null ? customName : getBlockState().getBlock().getName();
    }

    @Override
    public Component getDisplayName() {
        return getName();
    }

    @Override
    @Nullable
    public Component getCustomName() {
        return customName;
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new PrimalBarrelMenu(tier, containerId, inventory, this);
    }
}
