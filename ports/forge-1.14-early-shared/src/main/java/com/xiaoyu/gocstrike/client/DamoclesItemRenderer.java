package com.xiaoyu.gocstrike.client;

import java.io.IOException;

import net.minecraft.client.renderer.EntityBlockRenderer;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

public final class DamoclesItemRenderer extends EntityBlockRenderer {
    private final DamoclesMesh mesh;
    private final LegacyBatch batch = new LegacyBatch(GL11.GL_TRIANGLES, false, 6000);

    public DamoclesItemRenderer() {
        try {
            mesh = new DamoclesMesh();
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot load the Damocles item mesh", exception);
        }
    }

    @Override
    public void renderByItem(ItemStack stack) {
        // 原版物品渲染器已经应用 display 变换，按模型坐标绘制原网格。
        batch.clear();
        mesh.draw(batch, new Matrix4f(), 1, 1, 0);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT);
        try {
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_CULL_FACE);
            batch.draw();
        } finally {
            GL11.glPopAttrib();
        }
    }
}
