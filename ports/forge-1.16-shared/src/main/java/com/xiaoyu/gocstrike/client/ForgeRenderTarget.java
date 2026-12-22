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
        matrix.clear();
        event.getProjectionMatrix().store(matrix);
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadMatrixf(matrix);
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
        return mask.isStencilEnabled() == main.isStencilEnabled();
    }

    static RenderTarget createMask(RenderTarget main) {
        RenderTarget mask = LegacyBloom.target(main.width, main.height, true);
        // 深度复制要求源和目标的附件格式一致。
        if (main.isStencilEnabled()) {
            mask.enableStencil();
        }
        return mask;
    }

    static int colorTexture(RenderTarget target) {
        return target.getColorTextureId();
    }
}
