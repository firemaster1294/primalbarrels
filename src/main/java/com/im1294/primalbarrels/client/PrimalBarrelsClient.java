package com.im1294.primalbarrels.client;

import com.im1294.primalbarrels.BarrelTier;
import com.im1294.primalbarrels.PrimalBarrels;
import com.im1294.primalbarrels.menu.PrimalBarrelMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

@Mod(value = PrimalBarrels.MODID, dist = Dist.CLIENT)
public class PrimalBarrelsClient {
    public PrimalBarrelsClient(IEventBus modBus) {
        DependentDeferredRegister.MenuScreen screens =
                DependentDeferredRegister.createMenuScreens(PrimalBarrels.MODID);
        for (BarrelTier tier : BarrelTier.values()) {
            screens.<PrimalBarrelMenu, PrimalBarrelScreen>registerScreen(PrimalBarrels.BARREL_MENUS.get(tier),
                (menu, inventory, title) -> new PrimalBarrelScreen(tier, menu, inventory, title));
        }
        screens.register(modBus);
    }
}
