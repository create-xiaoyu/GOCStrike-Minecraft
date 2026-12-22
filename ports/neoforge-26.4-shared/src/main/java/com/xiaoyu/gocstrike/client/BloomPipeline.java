package com.xiaoyu.gocstrike.client;

import java.util.Optional;
import java.util.OptionalDouble;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import org.joml.Vector4fc;

record BloomPipeline(RenderPipeline pipeline) {
    static final String SCREEN_SHADER = "core/screentriangle";

    static RenderPipeline.Builder builder() {
        return RenderPipeline.builder();
    }

    static ColorTargetState screenBlend() {
        return new ColorTargetState(Optional.of(new BlendFunction(BlendFactor.ONE, BlendFactor.ONE_MINUS_SRC_COLOR)),
                ColorTargetState.WRITE_COLOR);
    }

    void register(RegisterRenderPipelinesEvent event) {
        // 26.4 预编译和实际绘制必须使用相同的附件布局。法阵使用世界深度，模糊和合成只写颜色。
        event.registerStaticPipeline(pipeline, pipeline.wantsDepthTexture()
                ? RenderPassLayouts.COLOR_DEPTH : RenderPassLayouts.COLOR_ONLY);
    }

    void bind(RenderPass pass) {
        pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline, pass.activeSubpass()));
    }

    static RenderPass geometryPass(CommandEncoder encoder, RenderTarget target, Optional<Vector4fc> clear) {
        return encoder.createRenderPass(() -> "GOC Strike geometry", RenderPassLayouts.COLOR_DEPTH,
                target.getColorTextureView(), clear, target.getDepthTextureView(), OptionalDouble.empty());
    }

    static RenderPass screenPass(CommandEncoder encoder, RenderTarget target) {
        return encoder.createRenderPass(() -> "GOC Strike bloom", RenderPassLayouts.COLOR_ONLY,
                target.getColorTextureView(), Optional.empty());
    }
}
