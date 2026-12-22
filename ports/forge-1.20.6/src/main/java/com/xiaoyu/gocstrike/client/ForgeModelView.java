package com.xiaoyu.gocstrike.client;

import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;

final class ForgeModelView {
    private ForgeModelView() {
    }

    static void push() {
        RenderSystem.getModelViewStack().pushMatrix();
    }

    static void multiply(Matrix4f view) {
        RenderSystem.getModelViewStack().mul(view);
    }

    static void pop() {
        RenderSystem.getModelViewStack().popMatrix();
    }
}
