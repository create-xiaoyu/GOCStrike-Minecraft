package com.xiaoyu.gocstrike.client;

import com.xiaoyu.gocstrike.GOCStrike;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(modid = GOCStrike.MODID, value = Dist.CLIENT)
public final class ForgeGuiEvents {
    private ForgeGuiEvents() {
    }

    @SubscribeEvent
    public static void renderHud(RenderGuiEvent.Post event) {
        StrikeEffects.renderFinalFlash(event.getPoseStack(), event.getWindow(), event.getPartialTick());
    }
}
