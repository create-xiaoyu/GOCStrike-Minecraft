package com.xiaoyu.gocstrike.client;

import java.io.IOException;

import com.xiaoyu.gocstrike.CommonProxy;
import com.xiaoyu.gocstrike.TimedEntity;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.common.MinecraftForge;
import paulscode.sound.SoundSystemException;

class ClientEffects extends CommonProxy {
    @Override
    public void init() {
        // 同步实体只提供坐标和时间，实际画面由 LegacyBloom 在世界渲染阶段绘制。
        RenderingRegistry.registerEntityRenderingHandler(TimedEntity.class, EffectEntityRenderer::new);
        try {
            DamoclesMesh sword = new DamoclesMesh();
            ForgeSwordItemModel.register(sword);
            MinecraftForge.EVENT_BUS.register(new LegacyRenderEvents(sword));
            LegacyAudio audio = new LegacyAudio();
            MinecraftForge.EVENT_BUS.register(audio);
        } catch (IOException | SoundSystemException exception) {
            throw new IllegalStateException("Cannot initialize GOC Strike client effects", exception);
        }
    }
}
