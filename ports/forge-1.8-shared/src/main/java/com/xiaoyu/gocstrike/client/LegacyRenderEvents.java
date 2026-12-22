package com.xiaoyu.gocstrike.client;

import java.io.IOException;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class LegacyRenderEvents {
    private final LegacyBloom bloom;
    private final LegacySubtitles subtitles;

    LegacyRenderEvents(DamoclesMesh sword) throws IOException {
        bloom = new LegacyBloom(sword);
        subtitles = new LegacySubtitles();
    }

    @SubscribeEvent
    public void renderWorld(RenderWorldLastEvent event) {
        bloom.render(Minecraft.getMinecraft().theWorld, event.partialTicks);
    }

    @SubscribeEvent
    public void renderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type == RenderGameOverlayEvent.ElementType.ALL) {
            Minecraft game = Minecraft.getMinecraft();
            subtitles.render(game.theWorld, game.fontRendererObj, event.resolution, event.partialTicks);
        }
    }

    @SubscribeEvent
    public void unload(WorldEvent.Unload event) {
        if (event.world.isRemote) {
            bloom.releaseTargets();
        }
    }
}
