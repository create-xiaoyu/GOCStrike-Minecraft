package com.xiaoyu.gocstrike.client;

import java.nio.FloatBuffer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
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
        // Forge 28 的世界事件保留原版相机和视野变换，顶点使用相对相机坐标。
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
    }

    static void bindTexture(int id) {
        GlStateManager.bindTexture(id);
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
        return target.colorTextureId;
    }
}
