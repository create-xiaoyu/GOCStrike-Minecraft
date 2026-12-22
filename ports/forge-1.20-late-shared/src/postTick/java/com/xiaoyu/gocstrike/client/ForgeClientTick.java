package com.xiaoyu.gocstrike.client;

import com.xiaoyu.gocstrike.GOCStrike;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(modid = GOCStrike.MODID, value = Dist.CLIENT)
public final class ForgeClientTick {
    private ForgeClientTick() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent.Post event) {
        StrikeBloom.tick();
        StrikeMedia.tick();
    }
}
