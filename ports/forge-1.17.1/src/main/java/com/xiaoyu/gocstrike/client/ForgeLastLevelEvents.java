package com.xiaoyu.gocstrike.client;

import com.xiaoyu.gocstrike.GOCStrike;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(modid = GOCStrike.MODID, value = Dist.CLIENT)
public final class ForgeLastLevelEvents {
    private ForgeLastLevelEvents() {
    }

    @SubscribeEvent
    public static void render(RenderWorldLastEvent event) {
        if (!StrikeBloom.isReady()) {
            return;
        }
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        var poses = event.getMatrixStack();
        // 此事件在世界渲染完成后、清除深度和绘制手部前触发，仍可用场景深度遮挡光源。
        var frustum = new Frustum(poses.last().pose(), event.getProjectionMatrix());
        frustum.prepare(camera.x, camera.y, camera.z);
        StrikeBloom.render(ForgeRenderApi.view(poses), event.getPartialTicks(), camera, frustum);
    }
}
