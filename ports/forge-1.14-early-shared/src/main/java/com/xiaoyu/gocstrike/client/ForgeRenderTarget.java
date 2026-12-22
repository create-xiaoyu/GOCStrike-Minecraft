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
        // 此版本保留原版投影矩阵。
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
    }

    static void pushModelView(RenderWorldLastEvent event, FloatBuffer matrix) {
        // 世界事件保留原版相机变换，几何顶点已减去相机坐标。
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
    }

    static void bindTexture(int id) {
        GlStateManager.bindTexture(id);
    }

    static boolean matchesDepth(RenderTarget mask, RenderTarget main) {
        // Forge 26/27 的原版目标只有一种深度附件布局。
        return mask.useDepth == main.useDepth;
    }

    static RenderTarget createMask(RenderTarget main) {
        return LegacyBloom.target(main.width, main.height, main.useDepth);
    }

    static int colorTexture(RenderTarget target) {
        return target.colorTextureId;
    }
}
