package com.xiaoyu.gocstrike.client;

import java.nio.FloatBuffer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.lwjgl.opengl.GL11;

final class ForgeRenderTarget {
    private ForgeRenderTarget() {
    }

    static void pushProjection(RenderWorldLastEvent event, FloatBuffer matrix) {
        // 1.15 的事件触发时，游戏投影矩阵仍在 OpenGL 的矩阵栈上。
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
    }

    static void pushModelView(RenderWorldLastEvent event, FloatBuffer matrix) {
        matrix.clear();
        event.getMatrixStack().last().pose().store(matrix);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glLoadMatrixf(matrix);
    }

    static void bindTexture(int id) {
        RenderSystem.bindTexture(id);
    }

    static boolean matchesDepth(RenderTarget mask, RenderTarget main) {
        // Forge 29/30 的帧缓冲没有可选模板附件，两端沿用原版深度附件。
        return mask.useDepth == main.useDepth;
    }

    static RenderTarget createMask(RenderTarget main) {
        return LegacyBloom.target(main.width, main.height, main.useDepth);
    }

    static int colorTexture(RenderTarget target) {
        return target.colorTextureId;
    }
}
