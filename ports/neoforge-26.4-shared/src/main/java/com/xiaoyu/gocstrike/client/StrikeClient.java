package com.xiaoyu.gocstrike.client;

import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.xiaoyu.gocstrike.GOCStrike;
import com.xiaoyu.gocstrike.NeoForgePlatform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

@Mod(value = GOCStrike.MODID, dist = Dist.CLIENT)
public final class StrikeClient {
    public StrikeClient(IEventBus modBus) {
        // 26.4 把实体渲染器改为依赖实体类型的客户端注册表。几何仍由 AfterLevel 统一绘制。
        var renderers = DependentDeferredRegister.createEntityRenderers(GOCStrike.MODID);
        renderers.registerRenderer(GOCStrike.STRIKE, NoopRenderer::new);
        renderers.registerRenderer(GOCStrike.DAMOCLES, NoopRenderer::new);
        renderers.register(modBus);
    }

    static GpuTextureView sealTexture(Minecraft game) {
        return game.getTextureManager().getTexture(NeoForgePlatform.GOC_SEAL).textureView();
    }
}
