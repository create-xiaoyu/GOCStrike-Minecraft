package com.xiaoyu.gocstrike.client;

import java.io.IOException;

import net.minecraft.item.ItemStack;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

public final class DamoclesItemRenderer extends TileEntityItemStackRenderer {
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
        // 物品模型的 display 变换由 RenderItem 应用，网格保持原有的物品坐标。
        batch.clear();
        mesh.draw(batch, new Matrix4f(), 1, 1, 0);
        // 顶点颜色数组绘制结束后，当前颜色没有确定值。恢复它以免后续物品继承错误的颜色。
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
