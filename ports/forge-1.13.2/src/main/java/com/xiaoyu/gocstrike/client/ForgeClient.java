package com.xiaoyu.gocstrike.client;

import java.io.IOException;

import com.xiaoyu.gocstrike.DamoclesEntity;
import com.xiaoyu.gocstrike.GOCStrike;
import com.xiaoyu.gocstrike.StrikeEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import paulscode.sound.SoundSystemException;

@Mod.EventBusSubscriber(modid = GOCStrike.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ForgeClient {
    private ForgeClient() {
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        // 实体提供同步坐标和时间，法阵与剑身由世界渲染阶段统一绘制。
        RenderingRegistry.registerEntityRenderingHandler(StrikeEntity.class, EffectEntityRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(DamoclesEntity.class, EffectEntityRenderer::new);
        try {
            MinecraftForge.EVENT_BUS.register(new LegacyBloom(new DamoclesMesh()));
            MinecraftForge.EVENT_BUS.register(new LegacySubtitles());
            MinecraftForge.EVENT_BUS.register(new LegacyAudio());
        } catch (IOException | SoundSystemException exception) {
            throw new IllegalStateException("Cannot initialize GOC Strike client effects", exception);
        }
    }
}
