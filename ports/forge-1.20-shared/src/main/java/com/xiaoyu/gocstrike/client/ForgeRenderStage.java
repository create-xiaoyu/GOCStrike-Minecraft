package com.xiaoyu.gocstrike.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.xiaoyu.gocstrike.GOCStrike;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.joml.Matrix4f;

@EventBusSubscriber(modid = GOCStrike.MODID, value = Dist.CLIENT)
public final class ForgeRenderStage {
    private static final Matrix4f WORLD_VIEW = new Matrix4f();
    private static boolean worldViewCaptured;

    private ForgeRenderStage() {
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (!StrikeBloom.isReady()) {
            return;
        }
        if (event.getStage() == Stage.AFTER_ENTITIES) {
            // Forge 1.20.x 在 AFTER_LEVEL 的姿态栈里传入投影矩阵，因此提前保存本帧的世界视图。
            WORLD_VIEW.set(ForgeRenderApi.view(event.getPoseStack()));
            worldViewCaptured = true;
        } else if (event.getStage() == Stage.AFTER_LEVEL && worldViewCaptured) {
            worldViewCaptured = false;
            StrikeBloom.render(WORLD_VIEW, event.getPartialTick(), event.getCamera().getPosition(), event.getFrustum());
        }
    }

    @SubscribeEvent
    public static void renderOverlay(RenderGuiEvent.Post event) {
        StrikeEffects.renderFinalFlash(event.getGuiGraphics(), event.getPartialTick());
    }

    static VertexBuffer createVertexBuffer() {
        return new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
    }

    static int saveTarget() {
        return 0;
    }

    static void restoreTarget(int previousFramebuffer, RenderTarget main) {
        main.bindWrite(true);
    }
}
