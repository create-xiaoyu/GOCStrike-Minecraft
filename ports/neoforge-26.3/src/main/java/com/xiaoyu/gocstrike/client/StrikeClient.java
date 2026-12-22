package com.xiaoyu.gocstrike.client;

import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.xiaoyu.gocstrike.GOCStrike;
import com.xiaoyu.gocstrike.NeoForgePlatform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = GOCStrike.MODID, value = Dist.CLIENT)
public final class StrikeClient {
    private StrikeClient() {
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        // 实体承担同步和跟踪。特效几何由 AfterLevel 统一绘制，便于与场景共用深度。
        event.registerEntityRenderer(GOCStrike.STRIKE.get(), NoopRenderer::new);
        event.registerEntityRenderer(GOCStrike.DAMOCLES.get(), NoopRenderer::new);
    }

    static GpuTextureView sealTexture(Minecraft game) {
        return game.getTextureManager().getTexture(NeoForgePlatform.GOC_SEAL).getTextureView();
    }
}
