package com.xiaoyu.gocstrike.client;

import java.io.IOException;
import java.nio.FloatBuffer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterShadersEvent;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;

final class ForgeRenderApi {
    private static final FloatBuffer COLUMNS = BufferUtils.createFloatBuffer(16);
    private static final Matrix4f VIEW = new Matrix4f();

    private ForgeRenderApi() {
    }

    static Matrix4f view(PoseStack poses) {
        poses.last().pose().store(COLUMNS);
        return VIEW.set(COLUMNS);
    }

    static void multiplyPose(PoseStack poses, Matrix4f transform) {
        poses.mulPoseMatrix(vanillaMatrix(transform));
    }

    static void draw(VertexBuffer buffer, Matrix4f modelView, Matrix4f transform) {
        RenderSystem.getModelViewMatrix().store(COLUMNS);
        modelView.set(COLUMNS).mul(transform);
        buffer.drawWithShader(vanillaMatrix(modelView), RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
    }

    // 动画仍用 JOML。两套矩阵在渲染线程按列互转，逐顶点路径只计算坐标。
    private static com.mojang.math.Matrix4f vanillaMatrix(Matrix4f matrix) {
        matrix.get(COLUMNS);
        var result = new com.mojang.math.Matrix4f();
        result.load(COLUMNS);
        return result;
    }

    static VertexConsumer vertex(VertexConsumer vertices, Matrix4f pose, float x, float y, float z) {
        return vertices.vertex(pose.m00() * x + pose.m10() * y + pose.m20() * z + pose.m30(),
                pose.m01() * x + pose.m11() * y + pose.m21() * z + pose.m31(),
                pose.m02() * x + pose.m12() * y + pose.m22() * z + pose.m32());
    }

    static ShaderInstance bloomShader(RegisterShadersEvent event, ResourceLocation id) throws IOException {
        return new ShaderInstance(event.getResourceManager(), id, DefaultVertexFormat.POSITION_TEX);
    }
}
