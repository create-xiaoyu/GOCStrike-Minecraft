package com.xiaoyu.gocstrike.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

final class StrikeCaptionRenderer {
    private StrikeCaptionRenderer() {
    }

    static void render(float time, GuiGraphicsExtractor graphics) {
        var caption = StrikeSubtitles.current(time);
        if (caption == null) {
            return;
        }
        var font = Minecraft.getInstance().font;
        float scale = Math.min(1.25F, (graphics.guiWidth() - 24.0F) / Math.max(1, font.width(caption.text())));
        float y = graphics.guiHeight() * (caption.top() ? 0.07F : 0.50F);
        graphics.pose().pushMatrix();
        graphics.pose().scale(scale, scale);
        graphics.centeredText(font, caption.text(), (int) (graphics.guiWidth() / (2 * scale)),
                (int) (y / scale), 0xffffffff);
        graphics.pose().popMatrix();
    }
}
