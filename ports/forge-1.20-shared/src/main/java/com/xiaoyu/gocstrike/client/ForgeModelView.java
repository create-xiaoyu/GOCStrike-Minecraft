package com.xiaoyu.gocstrike.client;

import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;

final class ForgeModelView {
    private ForgeModelView() {
    }

    static void push() {
        RenderSystem.getModelViewStack().pushPose();
    }

    static void multiply(Matrix4f view) {
        ForgeRenderApi.multiplyPose(RenderSystem.getModelViewStack(), view);
    }

    static void pop() {
        RenderSystem.getModelViewStack().popPose();
    }
}
