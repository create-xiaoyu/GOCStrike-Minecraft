package com.xiaoyu.gocstrike.client;

import com.xiaoyu.gocstrike.GOCStrike;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHudEvent;

@EventBusSubscriber(modid = GOCStrike.MODID, value = Dist.CLIENT)
public final class StrikeHud {
    private StrikeHud() {
    }

    @SubscribeEvent
    public static void renderFinalFlash(RenderHudEvent.Post event) {
        var graphics = event.getGuiGraphics();
        float partialTick = graphics.deltaTracker().getGameTimeDeltaPartialTick(false);
        int alpha = StrikeEffects.render(partialTick, time -> StrikeCaptionRenderer.render(time, graphics));
        if (alpha > 0) {
            graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), (alpha << 24) | 0x00ffffff);
        }
    }
}
