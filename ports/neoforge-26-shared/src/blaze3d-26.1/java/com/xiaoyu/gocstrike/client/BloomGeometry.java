package com.xiaoyu.gocstrike.client;

import java.util.List;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.xiaoyu.gocstrike.DamoclesEntity;
import com.xiaoyu.gocstrike.DamoclesTimeline;
import com.xiaoyu.gocstrike.StrikeEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

final class BloomGeometry {
    private static StrikeGeometry strikeGeometry;
    private static DamoclesGeometry damoclesGeometry;
    private static ByteBufferBuilder solidBuffer;
    private static ByteBufferBuilder translucentBuffer;
    private static ByteBufferBuilder sealBuffer;
    private static ByteBufferBuilder strikeBuffer;

    private BloomGeometry() {
    }

    static Frame build(Minecraft game, Vec3 camera, float partialTick) {
        BufferBuilder solid = null;
        BufferBuilder translucent = null;
        BufferBuilder seal = null;
        BufferBuilder strike = null;
        DamoclesMesh swordMesh = null;
        for (var entity : game.level.entitiesForRendering()) {
            if (entity.isRemoved()) {
                continue;
            }
            if (strike == null && entity instanceof StrikeEntity effect && effect.hasStarted()
                    && effect.elapsed(partialTick) < StrikeEntity.DURATION
                    && effect.position().distanceToSqr(camera) < 512 * 512) {
                prepareGeometry();
                strike = colorBuilder(strikeBuffer);
                strikeGeometry.appendStrike(strike, effect, partialTick, camera);
            } else if (entity instanceof DamoclesEntity sword && sword.renderTime(partialTick) < DamoclesTimeline.END
                    && sword.shouldRenderAtSqrDistance(sword.position().distanceToSqr(camera))) {
                if (solid == null) {
                    prepareGeometry();
                    solid = colorBuilder(solidBuffer);
                    translucent = colorBuilder(translucentBuffer);
                    seal = new BufferBuilder(sealBuffer, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
                    swordMesh = SwordModel.get(game.getModelManager());
                }
                damoclesGeometry.append(sword, partialTick, camera, swordMesh, solid, translucent, seal);
            }
        }
        if (solid == null && strike == null) {
            return null;
        }
        return new Frame(solid, translucent, seal, strike);
    }

    private static BufferBuilder colorBuilder(ByteBufferBuilder buffer) {
        return new BufferBuilder(buffer, VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
    }

    private static void prepareGeometry() {
        if (strikeGeometry == null) {
            strikeGeometry = new StrikeGeometry();
            damoclesGeometry = new DamoclesGeometry(strikeGeometry);
        }
        if (solidBuffer == null) {
            solidBuffer = new ByteBufferBuilder(64 * 1024);
            translucentBuffer = new ByteBufferBuilder(1024 * 1024);
            strikeBuffer = new ByteBufferBuilder(3 * 1024 * 1024);
            sealBuffer = new ByteBufferBuilder(32 * 1024);
        }
    }

    static void release() {
        if (solidBuffer != null) {
            for (ByteBufferBuilder buffer : List.of(solidBuffer, translucentBuffer, sealBuffer, strikeBuffer)) {
                buffer.close();
            }
            solidBuffer = translucentBuffer = sealBuffer = strikeBuffer = null;
        }
    }

    record Frame(BufferBuilder solid, BufferBuilder translucent, BufferBuilder seal, BufferBuilder strike) {
    }
}
