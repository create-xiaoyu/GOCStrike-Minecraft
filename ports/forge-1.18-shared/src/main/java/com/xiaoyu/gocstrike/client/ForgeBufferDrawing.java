package com.xiaoyu.gocstrike.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.VertexBuffer;

final class ForgeBufferDrawing {
    private ForgeBufferDrawing() {
    }

    static void draw(BufferBuilder vertices) {
        vertices.end();
        BufferUploader.end(vertices);
    }

    static void upload(BufferBuilder vertices, VertexBuffer target) {
        vertices.end();
        target.upload(vertices);
    }

    static void discardEmpty(BufferBuilder vertices) {
        // 1.18.2 的 end 将批次放入队列，空批次也要取出才能开始下一帧。
        vertices.end();
        vertices.popNextBuffer();
    }
}
