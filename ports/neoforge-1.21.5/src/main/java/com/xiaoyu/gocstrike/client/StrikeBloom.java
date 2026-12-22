package com.xiaoyu.gocstrike.client;

import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.xiaoyu.gocstrike.GOCStrike;
import com.xiaoyu.gocstrike.NeoForgePlatform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

@EventBusSubscriber(modid = GOCStrike.MODID, value = Dist.CLIENT)
public final class StrikeBloom {
    private static final Vector4f WHITE = new Vector4f(1);
    private static final Vector4f BLUE = new Vector4f(0.20F, 0.45F, 1, 1);
    private static final RenderPipeline SOLID = geometryPipeline("solid", false, true);
    private static final RenderPipeline TRANSLUCENT = geometryPipeline("translucent", false, false);
    private static final RenderPipeline SEAL = geometryPipeline("seal", true, false);
    private static final RenderPipeline BLUR = screenPipeline("bloom_blur", null);
    private static final RenderPipeline COMPOSITE = screenPipeline("bloom_composite", new BlendFunction(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_COLOR));

    private static TextureTarget mask;
    private static TextureTarget halfScratch;
    private static TextureTarget halfGlow;
    private static TextureTarget quarterScratch;
    private static TextureTarget quarterGlow;

    private StrikeBloom() {
    }

    static net.minecraft.world.phys.Vec3 cameraPosition(Minecraft game) {
        return game.gameRenderer.getMainCamera().getPosition();
    }

    private static RenderPipeline geometryPipeline(String name, boolean textured, boolean writeDepth) {
        String shader = textured ? "core/position_tex_color" : "core/position_color";
        var builder = RenderPipeline.builder()
                .withLocation(NeoForgePlatform.id("pipeline/" + name))
                .withVertexShader(shader)
                .withFragmentShader(shader)
                .withUniform("ModelViewMat", UniformType.MATRIX4X4)
                .withUniform("ProjMat", UniformType.MATRIX4X4)
                .withUniform("ColorModulator", UniformType.VEC4)
                .withVertexFormat(textured ? DefaultVertexFormat.POSITION_TEX_COLOR : DefaultVertexFormat.POSITION_COLOR,
                        textured ? VertexFormat.Mode.QUADS : VertexFormat.Mode.TRIANGLES)
                .withCull(!textured);
        if (textured) {
            builder.withSampler("Sampler0");
        }
        return builder.withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                .withDepthWrite(writeDepth).withBlend(BlendFunction.TRANSLUCENT).build();
    }

    private static RenderPipeline screenPipeline(String name, BlendFunction blend) {
        var builder = RenderPipeline.builder()
                .withLocation(NeoForgePlatform.id("pipeline/" + name))
                .withVertexShader("core/blit_screen")
                .withFragmentShader(NeoForgePlatform.id("core/" + name))
                .withSampler("Sampler0")
                .withVertexFormat(DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS)
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false);
        if (blend == null) {
            return builder.withUniform("Step", UniformType.VEC2).withoutBlend().build();
        }
        return builder.withUniform("Strength", UniformType.FLOAT).withBlend(blend).withColorWrite(true, false).build();
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        // 实体承担同步和跟踪。特效几何由 AfterLevel 统一绘制，便于与场景共用深度。
        event.registerEntityRenderer(GOCStrike.STRIKE.get(), NoopRenderer::new);
        event.registerEntityRenderer(GOCStrike.DAMOCLES.get(), NoopRenderer::new);
    }

    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        for (RenderPipeline pipeline : List.of(SOLID, TRANSLUCENT, SEAL, BLUR, COMPOSITE)) {
            event.registerPipeline(pipeline);
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (Minecraft.getInstance().level == null) {
            releaseTargets();
            BloomGeometry.release();
        }
    }

    static void render(Matrix4f view, Vec3 camera, float partialTick) {
        Minecraft game = Minecraft.getInstance();
        if (game.level == null) {
            return;
        }
        var frame = BloomGeometry.build(game, camera, partialTick);
        if (frame == null) {
            releaseTargets();
            BloomGeometry.release();
            return;
        }

        RenderTarget main = game.getMainRenderTarget();
        ensureTargets(main);
        mask.copyDepthFrom(main);
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();

        var modelView = RenderSystem.getModelViewStack();
        var previousColor = RenderSystem.getShaderColor().clone();
        // 1.21.5 在每次绘制时用 RenderSystem 的状态填充原版矩阵和颜色 uniform。
        modelView.pushMatrix().set(view);
        try (Draw swordDraw = upload(frame.solid()); Draw effectsDraw = upload(frame.translucent());
                Draw sealDraw = upload(frame.seal()); Draw strikeDraw = upload(frame.strike())) {
            // 首次使用时需要上传法印贴图，须在打开渲染通道前完成。
            GpuTexture sealTexture = sealDraw == null ? null
                    : game.getTextureManager().getTexture(NeoForgePlatform.GOC_SEAL).getTexture();
            // 本体与泛光共享同一帧几何。墙体深度先复制到遮罩，模糊在遮罩上完成。
            renderGeometry(encoder, mask, true, BLUE, swordDraw, effectsDraw, sealDraw, sealTexture, strikeDraw);
            renderGeometry(encoder, main, false, WHITE, swordDraw, effectsDraw, sealDraw, sealTexture, strikeDraw);
            screen(encoder, BLUR, mask, halfScratch, 1F / mask.width, 0, 0);
            screen(encoder, BLUR, halfScratch, halfGlow, 0, 1F / halfScratch.height, 0);
            screen(encoder, BLUR, halfGlow, quarterScratch, 1F / halfGlow.width, 0, 0);
            screen(encoder, BLUR, quarterScratch, quarterGlow, 0, 1F / quarterScratch.height, 0);
            screen(encoder, COMPOSITE, halfGlow, main, 0, 0, 0.85F);
            screen(encoder, COMPOSITE, quarterGlow, main, 0, 0, 1.25F);
        } finally {
            modelView.popMatrix();
            RenderSystem.setShaderColor(previousColor[0], previousColor[1], previousColor[2], previousColor[3]);
        }
    }

    private static Draw upload(BufferBuilder builder) {
        if (builder == null) {
            return null;
        }
        try (var mesh = builder.build()) {
            return mesh == null ? null : new Draw(RenderSystem.getDevice().createBuffer(
                    () -> "GOC Strike vertices", BufferType.VERTICES, BufferUsage.STATIC_WRITE, mesh.vertexBuffer()),
                    mesh.drawState().vertexCount(), mesh.drawState().indexCount());
        }
    }

    private static void renderGeometry(CommandEncoder encoder, RenderTarget target, boolean clear,
            Vector4f swordColor, Draw sword, Draw effects, Draw seal,
            GpuTexture sealTexture, Draw strike) {
        var indices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
        var sealIndices = seal == null ? null : indices.getBuffer(seal.indices);
        try (var pass = encoder.createRenderPass(target.getColorTexture(),
                clear ? OptionalInt.of(0) : OptionalInt.empty(), target.getDepthTexture(), OptionalDouble.empty())) {
            draw(pass, SOLID, sword, swordColor);
            draw(pass, TRANSLUCENT, effects, swordColor);
            if (seal != null) {
                pass.setPipeline(SEAL);
                setColor(swordColor);
                pass.bindSampler("Sampler0", sealTexture);
                pass.setVertexBuffer(0, seal.vertices);
                pass.setIndexBuffer(sealIndices, indices.type());
                pass.drawIndexed(0, seal.indices);
            }
            draw(pass, TRANSLUCENT, strike, WHITE);
        }
    }

    private static void draw(RenderPass pass, RenderPipeline pipeline, Draw geometry, Vector4f color) {
        if (geometry != null) {
            pass.setPipeline(pipeline);
            setColor(color);
            pass.setVertexBuffer(0, geometry.vertices);
            pass.draw(0, geometry.count);
        }
    }

    private static void setColor(Vector4f color) {
        RenderSystem.setShaderColor(color.x, color.y, color.z, color.w);
    }

    private static void screen(CommandEncoder encoder, RenderPipeline pipeline, RenderTarget input, RenderTarget output,
            float stepX, float stepY, float strength) {
        var indices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
        var indexBuffer = indices.getBuffer(6);
        try (var pass = encoder.createRenderPass(output.getColorTexture(), OptionalInt.empty())) {
            pass.setPipeline(pipeline);
            if (pipeline == BLUR) {
                pass.setUniform("Step", stepX, stepY);
            } else {
                pass.setUniform("Strength", strength);
            }
            pass.bindSampler("Sampler0", input.getColorTexture());
            pass.setVertexBuffer(0, RenderSystem.getQuadVertexBuffer());
            pass.setIndexBuffer(indexBuffer, indices.type());
            pass.drawIndexed(0, 6);
        }
    }

    private static void ensureTargets(RenderTarget main) {
        if (mask != null && mask.width == main.width && mask.height == main.height) {
            return;
        }
        releaseTargets();
        mask = target("mask", main.width, main.height, true);
        halfScratch = target("half scratch", Math.max(1, main.width / 2), Math.max(1, main.height / 2), false);
        halfGlow = target("half glow", halfScratch.width, halfScratch.height, false);
        quarterScratch = target("quarter scratch", Math.max(1, main.width / 4), Math.max(1, main.height / 4), false);
        quarterGlow = target("quarter glow", quarterScratch.width, quarterScratch.height, false);
    }

    private static TextureTarget target(String name, int width, int height, boolean withDepth) {
        var target = new TextureTarget("GOC Strike " + name, width, height, withDepth);
        target.setFilterMode(FilterMode.LINEAR);
        return target;
    }

    private static void releaseTargets() {
        if (mask != null) {
            for (TextureTarget target : List.of(mask, halfScratch, halfGlow, quarterScratch, quarterGlow)) {
                target.destroyBuffers();
            }
            mask = halfScratch = halfGlow = quarterScratch = quarterGlow = null;
        }
    }

    private record Draw(GpuBuffer vertices, int count, int indices) implements AutoCloseable {
        @Override
        public void close() {
            vertices.close();
        }
    }
}
