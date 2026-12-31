package com.im1294.primalbarrels.client;

import com.im1294.primalbarrels.PrimalBarrels;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@Mod(value = PrimalBarrels.MODID, dist = Dist.CLIENT)
public class PrimalBarrelsClient {
    public PrimalBarrelsClient(IEventBus modBus) {
        modBus.addListener((RegisterMenuScreensEvent event) -> PrimalBarrels.BARREL_MENUS.values()
                .forEach(menu -> event.register(menu.get(), PrimalBarrelScreen::new)));
    }
}
