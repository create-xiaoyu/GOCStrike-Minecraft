package com.xiaoyu.gocstrike.client;

import java.util.function.Consumer;

import com.xiaoyu.gocstrike.StrikeEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

final class StrikeEffects {
    private StrikeEffects() {
    }

    static int render(float partialTick, Consumer<Float> caption) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return 0;
        }
        float opacity = 0;
        for (var entity : minecraft.level.entitiesForRendering()) {
            if (!(entity instanceof StrikeEntity strike) || strike.isRemoved()) {
                continue;
            }
            float time = strike.elapsed(partialTick);
            if (strike.hasStarted() && time < StrikeEntity.DURATION) {
                caption.accept(time);
            }
            if (time < 113.322667F || time >= StrikeEntity.DURATION) {
                continue;
            }
            // 沿原编排扩散白光，收尾时逐渐恢复 HUD。
            float progress = Math.clamp((time + 0.15F - 113.322667F) / (116.032F - 113.322667F), 0, 1);
            float smooth = progress * progress * progress * (progress * (progress * 6 - 15) + 10);
            float radius = Mth.lerp(smooth, 2.2F, 250.0F) * StrikeEntity.WORLD_SCALE;
            float distance = (float) StrikeBloom.cameraPosition(minecraft).distanceTo(strike.position());
            float front = Math.clamp(radius - distance, 0, 1);
            front *= front * (3 - 2 * front);
            float tail = Math.clamp((StrikeEntity.DURATION - time) / 0.7F, 0, 1);
            opacity = Math.max(opacity, front * tail);
        }
        return (int) (opacity * 255);
    }
}
