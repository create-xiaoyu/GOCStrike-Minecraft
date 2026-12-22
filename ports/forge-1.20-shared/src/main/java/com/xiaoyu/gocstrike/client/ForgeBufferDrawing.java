package com.xiaoyu.gocstrike.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.VertexBuffer;

final class ForgeBufferDrawing {
    private ForgeBufferDrawing() {
    }

    static void draw(BufferBuilder vertices) {
        var batch = vertices.endOrDiscardIfEmpty();
        if (batch != null) {
            BufferUploader.drawWithShader(batch);
        }
    }

    static void upload(BufferBuilder vertices, VertexBuffer target) {
        target.upload(vertices.end());
    }

    static void discardEmpty(BufferBuilder vertices) {
        vertices.endOrDiscardIfEmpty();
    }
}
