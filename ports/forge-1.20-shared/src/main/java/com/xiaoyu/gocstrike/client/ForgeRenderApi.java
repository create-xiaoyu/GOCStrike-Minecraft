package com.xiaoyu.gocstrike.client;

import java.io.IOException;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterShadersEvent;
import org.joml.Matrix4f;

final class ForgeRenderApi {
    private ForgeRenderApi() {
    }

    static Matrix4f view(PoseStack poses) {
        return poses.last().pose();
    }

    static void multiplyPose(PoseStack poses, Matrix4f transform) {
        poses.mulPoseMatrix(transform);
    }

    static void draw(VertexBuffer buffer, Matrix4f modelView, Matrix4f transform) {
        modelView.set(RenderSystem.getModelViewMatrix()).mul(transform);
        buffer.drawWithShader(modelView, RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
    }

    static VertexConsumer vertex(VertexConsumer vertices, Matrix4f pose, float x, float y, float z) {
        return vertices.vertex(pose, x, y, z);
    }

    static ShaderInstance bloomShader(RegisterShadersEvent event, ResourceLocation id) throws IOException {
        return new ShaderInstance(event.getResourceProvider(), id, DefaultVertexFormat.POSITION_TEX);
    }
}
