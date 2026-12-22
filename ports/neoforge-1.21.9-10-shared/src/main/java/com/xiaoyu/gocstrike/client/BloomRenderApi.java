package com.xiaoyu.gocstrike.client;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

final class BloomRenderApi {
    private BloomRenderApi() {
    }

    static TextureTarget target(String name, int width, int height, boolean withDepth) {
        var target = new TextureTarget(name, width, height, withDepth);
        target.setFilterMode(FilterMode.LINEAR);
        return target;
    }

    static void bind(RenderPass pass, GpuTextureView texture) {
        pass.bindSampler("Sampler0", texture);
    }

    static GpuBufferSlice transform(Matrix4f matrix, Vector4f color, Vector3f offset, Matrix4f textureMatrix) {
        return RenderSystem.getDynamicUniforms().writeTransform(matrix, color, offset, textureMatrix, 1F);
    }
}
