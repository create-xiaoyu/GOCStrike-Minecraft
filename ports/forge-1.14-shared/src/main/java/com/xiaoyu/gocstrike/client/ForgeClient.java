package com.xiaoyu.gocstrike.client;

import java.io.IOException;

import com.xiaoyu.gocstrike.DamoclesEntity;
import com.xiaoyu.gocstrike.GOCStrike;
import com.xiaoyu.gocstrike.StrikeEntity;
import net.minecraft.client.renderer.culling.Culler;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = GOCStrike.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ForgeClient {
    private ForgeClient() {
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        // 实体只同步位置和时间，世界渲染阶段统一绘制效果。
        RenderingRegistry.registerEntityRenderingHandler(StrikeEntity.class, EffectEntityRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(DamoclesEntity.class, EffectEntityRenderer::new);
        try {
            MinecraftForge.EVENT_BUS.register(new LegacyBloom(new DamoclesMesh()));
            MinecraftForge.EVENT_BUS.register(new LegacySubtitles());
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot load GOC Strike client assets", exception);
        }
    }

    private static final class EffectEntityRenderer<T extends Entity> extends EntityRenderer<T> {
        private EffectEntityRenderer(EntityRenderDispatcher dispatcher) {
            super(dispatcher);
        }

        @Override
        public boolean shouldRender(T entity, Culler culler, double x, double y, double z) {
            return false;
        }

        @Override
        protected ResourceLocation getTextureLocation(T entity) {
            return null;
        }
    }
}
