package com.xiaoyu.gocstrike.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.xiaoyu.gocstrike.GOCStrike;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.joml.Matrix4f;

@EventBusSubscriber(modid = GOCStrike.MODID, value = Dist.CLIENT)
public final class ForgeRenderStage {
    private static final Matrix4f WORLD_VIEW = new Matrix4f();
    private static float roll;

    private ForgeRenderStage() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void cameraAngles(ViewportEvent.ComputeCameraAngles event) {
        // 相机对象只保留偏航角和俯仰角，横滚角必须从同帧的视角事件取得。
        roll = event.getRoll();
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() == Stage.AFTER_LEVEL && StrikeBloom.isReady()) {
            // Forge 50 的 AFTER_ENTITIES 把投影矩阵同时传入了两个矩阵参数。
            // 按原版相机朝向重建视图旋转；几何绘制时已减去相机位置。
            var camera = event.getCamera();
            WORLD_VIEW.rotationXYZ(camera.getXRot() * Mth.DEG_TO_RAD,
                    camera.getYRot() * Mth.DEG_TO_RAD + Mth.PI, roll * Mth.DEG_TO_RAD);
            StrikeBloom.render(WORLD_VIEW, event.getPartialTick(), camera.getPosition(), event.getFrustum());
        }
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
