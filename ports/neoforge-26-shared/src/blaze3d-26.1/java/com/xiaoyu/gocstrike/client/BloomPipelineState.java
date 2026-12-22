package com.xiaoyu.gocstrike.client;

import java.util.Optional;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;

final class BloomPipelineState {
    private BloomPipelineState() {
    }

    static RenderPipeline.Builder geometry(RenderPipeline.Builder builder, boolean writeDepth) {
        return builder.withDepthStencilState(new DepthStencilState(DepthStencilState.DEFAULT.depthTest(), writeDepth))
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT));
    }

    static RenderPipeline.Builder screen(RenderPipeline.Builder builder, BlendFunction blend) {
        return builder.withColorTargetState(blend == null ? ColorTargetState.DEFAULT
                : new ColorTargetState(Optional.of(blend), ColorTargetState.WRITE_COLOR));
    }
}
