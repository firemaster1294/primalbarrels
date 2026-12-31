/*
 * Huge thanks to the Metal Barrels mod, which provided the backbone to this mod.
 */
package com.im1294.primalbarrels;

import com.im1294.primalbarrels.block.PrimalBarrelBlock;
import com.im1294.primalbarrels.block.PrimalBarrelBlockEntity;
import com.im1294.primalbarrels.menu.PrimalBarrelMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

@Mod(PrimalBarrels.MODID)
public class PrimalBarrels {
    public static final String MODID = "primalbarrels";

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MODID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final Map<BarrelTier, DeferredBlock<PrimalBarrelBlock>> BARRELS = new EnumMap<>(BarrelTier.class);
    public static final Map<BarrelTier, DeferredHolder<BlockEntityType<?>, BlockEntityType<PrimalBarrelBlockEntity>>>
            BARREL_ENTITIES = new EnumMap<>(BarrelTier.class);
    public static final Map<BarrelTier, DeferredHolder<MenuType<?>, MenuType<PrimalBarrelMenu>>>
            BARREL_MENUS = new EnumMap<>(BarrelTier.class);

    static {
        for (BarrelTier tier : BarrelTier.values()) {
            DeferredBlock<PrimalBarrelBlock> block = BLOCKS.registerBlock(
                    tier.id + "_barrel",
                    properties -> new PrimalBarrelBlock(tier, properties),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.WOOD)
                            .instrument(NoteBlockInstrument.BASS)
                            .strength(2.5F)
                            .sound(SoundType.WOOD)
                            .ignitedByLava());
            BARRELS.put(tier, block);

            Item.Properties itemProperties = new Item.Properties();
            if (tier == BarrelTier.DEVELOPED) {
                itemProperties.fireResistant();
            }
            ITEMS.registerSimpleBlockItem(block, itemProperties);

            BARREL_ENTITIES.put(tier, BLOCK_ENTITIES.register(tier.id + "_tile", () -> BlockEntityType.Builder
                    .of((pos, state) -> new PrimalBarrelBlockEntity(tier, pos, state), block.get())
                    .build(null)));

            BARREL_MENUS.put(tier, MENUS.register(tier.id + "_container", () -> new MenuType<>(
                    (containerId, inventory) -> new PrimalBarrelMenu(tier, containerId, inventory),
                    FeatureFlags.VANILLA_SET)));
        }

        TABS.register(MODID, () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup." + MODID))
                .icon(() -> BARRELS.get(BarrelTier.PRIMAL).toStack())
                .displayItems((parameters, output) -> BARRELS.values().forEach(block -> output.accept(block.get())))
                .build());
    }

    public PrimalBarrels(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        MENUS.register(modBus);
        TABS.register(modBus);
        modBus.addListener(this::registerCapabilities);
    }

    /** Lets hoppers and pipes insert into and extract from the barrels. */
    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        BARREL_ENTITIES.values().forEach(type -> event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK, type.get(), (barrel, side) -> barrel.items));
    }
}
