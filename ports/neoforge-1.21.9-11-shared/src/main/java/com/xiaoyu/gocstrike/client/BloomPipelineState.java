package com.xiaoyu.gocstrike.client;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;

final class BloomPipelineState {
    private BloomPipelineState() {
    }

    static RenderPipeline.Builder geometry(RenderPipeline.Builder builder, boolean writeDepth) {
        return builder.withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                .withDepthWrite(writeDepth).withBlend(BlendFunction.TRANSLUCENT);
    }

    static RenderPipeline.Builder screen(RenderPipeline.Builder builder, BlendFunction blend) {
        builder.withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false);
        return blend == null ? builder.withoutBlend() : builder.withBlend(blend).withColorWrite(true, false);
    }
}
