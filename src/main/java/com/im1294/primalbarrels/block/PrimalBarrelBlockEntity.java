package com.im1294.primalbarrels.block;

import com.im1294.primalbarrels.BarrelTier;
import com.im1294.primalbarrels.PrimalBarrels;
import com.im1294.primalbarrels.menu.PrimalBarrelMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class PrimalBarrelBlockEntity extends BlockEntity implements MenuProvider, Nameable {
    private final BarrelTier tier;
    public final BarrelItemHandler items;

    private @Nullable Component customName;
    private int openers;

    public PrimalBarrelBlockEntity(BarrelTier tier, BlockPos pos, BlockState state) {
        super(PrimalBarrels.BARREL_ENTITIES.get(tier).get(), pos, state);
        this.tier = tier;
        this.items = new BarrelItemHandler(tier.slots(), this::setChanged);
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
        Vec3i normal = state.getValue(BarrelBlock.FACING).getUnitVec3i();
        level.playSound(null,
                worldPosition.getX() + 0.5D + normal.getX() / 2.0D,
                worldPosition.getY() + 0.5D + normal.getY() / 2.0D,
                worldPosition.getZ() + 0.5D + normal.getZ() / 2.0D,
                open ? SoundEvents.BARREL_OPEN : SoundEvents.BARREL_CLOSE,
                SoundSource.BLOCKS, 0.5F, level.getRandom().nextFloat() * 0.1F + 0.9F);
        level.setBlock(worldPosition, state.setValue(BarrelBlock.OPEN, open), 3);
    }

    /** Drops the contents when the block is broken or replaced. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null) {
            for (ItemStack stack : items.stacks()) {
                if (!stack.isEmpty()) {
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack.copy());
                }
            }
            items.stacks().clear();
        }
    }

    // Saving

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output.child("inv"), items.stacks());
        output.storeNullable("CustomName", ComponentSerialization.CODEC, customName);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        // clear() resets every slot to empty; loading only fills the occupied ones.
        items.stacks().clear();
        ContainerHelper.loadAllItems(input.childOrEmpty("inv"), items.stacks());
        customName = parseCustomNameSafe(input, "CustomName");
    }

    // Custom name, carried between the item and the placed block

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        customName = components.get(DataComponents.CUSTOM_NAME);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CUSTOM_NAME, customName);
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard("CustomName");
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
    public @Nullable Component getCustomName() {
        return customName;
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new PrimalBarrelMenu(tier, containerId, inventory, this);
    }
}
