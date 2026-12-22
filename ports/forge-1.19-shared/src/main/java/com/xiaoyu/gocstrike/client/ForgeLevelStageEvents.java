package com.xiaoyu.gocstrike.client;

import com.xiaoyu.gocstrike.GOCStrike;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(modid = GOCStrike.MODID, value = Dist.CLIENT)
public final class ForgeLevelStageEvents {
    private ForgeLevelStageEvents() {
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (StrikeBloom.isReady() && event.getStage() == RenderLevelStageEvent.Stage.AFTER_WEATHER) {
            StrikeBloom.render(ForgeRenderApi.view(event.getPoseStack()), event.getPartialTick(),
                    event.getCamera().getPosition(), event.getFrustum());
        }
    }
}
