package com.xiaoyu.gocstrike.client;

import com.xiaoyu.gocstrike.GOCStrike;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(modid = GOCStrike.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ForgeGuiLayers {
    private ForgeGuiLayers() {
    }

    @SubscribeEvent
    public static void register(AddGuiOverlayLayersEvent event) {
        // 1.20.6 改用原版分层 HUD，把字幕和终击白光绘制在原版界面之后。
        event.getLayeredDraw().add(GOCStrike.id("strike_overlay"), StrikeEffects::renderFinalFlash);
    }
}
