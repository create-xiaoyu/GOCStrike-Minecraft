package com.xiaoyu.gocstrike.client;

import com.xiaoyu.gocstrike.GOCStrike;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(modid = GOCStrike.MODID, value = Dist.CLIENT)
public final class ForgeClientTicks {
    private ForgeClientTicks() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            StrikeMedia.tickActiveScore();
        }
    }
}
