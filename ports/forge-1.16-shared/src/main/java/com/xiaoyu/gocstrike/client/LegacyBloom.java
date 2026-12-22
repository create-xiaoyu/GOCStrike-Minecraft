package com.xiaoyu.gocstrike.client;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;

import com.xiaoyu.gocstrike.DamoclesEntity;
import com.xiaoyu.gocstrike.DamoclesTimeline;
import com.xiaoyu.gocstrike.StrikeEntity;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.BufferUtils;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.world.WorldEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL;

public final class LegacyBloom {
    private final StrikeGeometry strikeGeometry = new StrikeGeometry();
    private final DamoclesGeometry damoclesGeometry = new DamoclesGeometry(strikeGeometry);
    private final DamoclesMesh mesh;
    private final FloatBuffer matrix = BufferUtils.createFloatBuffer(16);
    private final LegacyBatch sword = new LegacyBatch(GL11.GL_TRIANGLES, false, 6000);
    private final LegacyBatch effects = new LegacyBatch(GL11.GL_TRIANGLES, false, 20000);
    private final LegacyBatch seal = new LegacyBatch(GL11.GL_QUADS, true, 576);
    private final LegacyBatch strike = new LegacyBatch(GL11.GL_TRIANGLES, false, 120000);
    private Program blur;
    private Program composite;
    private Program maskGeometry;
    private RenderTarget mask, halfScratch, halfGlow, quarterScratch, quarterGlow;

    LegacyBloom(DamoclesMesh mesh) {
        this.mesh = mesh;
    }

    @SubscribeEvent
    public void render(RenderWorldLastEvent event) {
        Minecraft game = Minecraft.getInstance();
        if (game.level == null) {
            return;
        }
        sword.clear();
        effects.clear();
        seal.clear();
        strike.clear();
        Vec3 camera = game.gameRenderer.getMainCamera().getPosition();
        for (Entity object : game.level.entitiesForRendering()) {
            if (object instanceof StrikeEntity) {
                StrikeEntity entity = (StrikeEntity) object;
                if (entity.isAlive() && entity.hasStarted() && entity.elapsed(event.getPartialTicks()) < StrikeEntity.DURATION
                        && entity.distanceToSqr(camera) < 512 * 512) {
                    strikeGeometry.appendStrike(strike, entity, event.getPartialTicks(), camera);
                }
            } else if (object instanceof DamoclesEntity) {
                DamoclesEntity entity = (DamoclesEntity) object;
                int range = entity.hasLocked() ? 256 : 128;
                if (entity.isAlive() && entity.renderTime(event.getPartialTicks()) < DamoclesTimeline.END
                        && entity.distanceToSqr(camera) < range * range) {
                    damoclesGeometry.append(entity, event.getPartialTicks(), camera, mesh, sword, effects, seal);
                }
            }
        }
        if (sword.isEmpty() && effects.isEmpty() && seal.isEmpty() && strike.isEmpty()) {
            releaseTargets();
            return;
        }

        boolean gl30 = GL.getCapabilities().OpenGL30;
        boolean shaders = GL.getCapabilities().OpenGL20;
        int drawTarget = gl30 ? GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING) : 0;
        int readTarget = gl30 ? GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING) : 0;
        int previousProgram = shaders ? GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM) : 0;
        RenderTarget main = game.getMainRenderTarget();
        boolean glow = shaders && gl30 && drawTarget == main.frameBufferId;
        int oldTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int sealTexture = 0;
        GL11.glPushAttrib(GL11.GL_VIEWPORT_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        try {
            if (!seal.isEmpty()) {
                game.getTextureManager().bind(DamoclesGeometry.GOC_SEAL);
                sealTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
            }
            if (glow) {
                prepare(main);
            }
        } finally {
            // 原版缓存当前贴图，切回原值后才进入独立的 OpenGL 绘制。
            ForgeRenderTarget.bindTexture(oldTexture);
            if (gl30) {
                GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, readTarget);
                GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, drawTarget);
            }
            GL11.glPopAttrib();
        }
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        int oldMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        // Forge 在世界渲染末尾传入相机矩阵。几何坐标已经减去相机原点。
        ForgeRenderTarget.pushProjection(event, matrix);
        ForgeRenderTarget.pushModelView(event, matrix);
        try {
            if (shaders) {
                GL20.glUseProgram(0);
            }
            if (glow) {
                bindTarget(mask);
                GL11.glClearColor(0, 0, 0, 0);
                GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
                // 复制主画面的深度，只让未被墙体遮挡的特效像素进入泛光。
                GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
                GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, mask.frameBufferId);
                GL30.glBlitFramebuffer(0, 0, main.width, main.height,
                        0, 0, mask.width, mask.height, GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST);
                bindTarget(mask);
                geometry(sealTexture, true);
                bindTarget(main);
                GL20.glUseProgram(0);
            }
            geometry(sealTexture, false);
            if (glow) {
                GL11.glDisable(GL11.GL_DEPTH_TEST);
                GL11.glDisable(GL11.GL_CULL_FACE);
                GL11.glDisable(GL11.GL_BLEND);
                blur(mask, halfScratch, true);
                blur(halfScratch, halfGlow, false);
                blur(halfGlow, quarterScratch, true);
                blur(quarterScratch, quarterGlow, false);
                bindTarget(main);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_COLOR);
                composite(halfGlow, 0.85F);
                composite(quarterGlow, 1.25F);
            }
        } finally {
            if (gl30) {
                GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, readTarget);
                GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, drawTarget);
            }
            if (shaders) {
                GL20.glUseProgram(previousProgram);
            }
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GL11.glMatrixMode(GL11.GL_PROJECTION);
            GL11.glPopMatrix();
            GL11.glMatrixMode(oldMatrixMode);
            GL11.glPopAttrib();
        }
    }

    private static void bindTarget(RenderTarget target) {
        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, target.frameBufferId);
        GL11.glViewport(0, 0, target.viewWidth, target.viewHeight);
    }

    private void geometry(int sealTexture, boolean isMask) {
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthFunc(GL11.GL_LEQUAL);
        GL11.glEnable(GL11.GL_BLEND);
        GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
        if (GL.getCapabilities().OpenGL13) {
            GL13.glActiveTexture(GL13.GL_TEXTURE1);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL13.glActiveTexture(GL13.GL_TEXTURE0);
        }
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDepthMask(true);
        if (isMask) {
            maskGeometry.use();
            maskGeometry.tint(0.20F, 0.45F, 1, false);
        }
        sword.draw();
        GL11.glDepthMask(false);
        effects.draw();

        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, sealTexture);
        if (isMask) {
            maskGeometry.tint(0.20F, 0.45F, 1, true);
        }
        seal.draw();

        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        if (isMask) {
            maskGeometry.tint(1, 1, 1, false);
        }
        strike.draw();
    }

    private void blur(RenderTarget input, RenderTarget output, boolean horizontal) {
        bindTarget(output);
        blur.use();
        GL20.glUniform2f(blur.step, horizontal ? 1F / input.width : 0,
                horizontal ? 0 : 1F / input.height);
        quad(input);
    }

    private void composite(RenderTarget source, float strength) {
        composite.use();
        GL20.glUniform1f(composite.strength, strength);
        quad(source);
    }

    private static void quad(RenderTarget input) {
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, ForgeRenderTarget.colorTexture(input));
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0, 0);
        GL11.glVertex2f(-1, -1);
        GL11.glTexCoord2f(1, 0);
        GL11.glVertex2f(1, -1);
        GL11.glTexCoord2f(1, 1);
        GL11.glVertex2f(1, 1);
        GL11.glTexCoord2f(0, 1);
        GL11.glVertex2f(-1, 1);
        GL11.glEnd();
    }

    private void prepare(RenderTarget main) {
        int width = main.width;
        int height = main.height;
        if (blur == null) {
            blur = new Program("bloom_screen.vsh", "bloom_blur.fsh");
            composite = new Program("bloom_screen.vsh", "bloom_composite.fsh");
            maskGeometry = new Program("bloom_mask.vsh", "bloom_mask.fsh");
        }
        if (mask != null && mask.width == width && mask.height == height && ForgeRenderTarget.matchesDepth(mask, main)) {
            return;
        }
        releaseTargets();
        mask = ForgeRenderTarget.createMask(main);
        halfScratch = target(width / 2, height / 2, false);
        halfGlow = target(width / 2, height / 2, false);
        quarterScratch = target(width / 4, height / 4, false);
        quarterGlow = target(width / 4, height / 4, false);
    }

    static RenderTarget target(int width, int height, boolean depth) {
        RenderTarget result = new RenderTarget(Math.max(1, width), Math.max(1, height), depth, Minecraft.ON_OSX);
        result.setClearColor(0, 0, 0, 0);
        result.setFilterMode(GL11.GL_LINEAR);
        return result;
    }

    @SubscribeEvent
    public void unload(WorldEvent.Unload event) {
        if (event.getWorld().isClientSide()) {
            releaseTargets();
        }
    }

    private void releaseTargets() {
        if (mask == null) {
            return;
        }
        // 销毁帧缓冲会绑定默认目标，删除后恢复世界当前的读写目标。
        int drawTarget = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int readTarget = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        int oldTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try {
            for (RenderTarget target : new RenderTarget[]{mask, halfScratch, halfGlow, quarterScratch, quarterGlow}) {
                if (target != null) {
                    target.destroyBuffers();
                }
            }
            mask = halfScratch = halfGlow = quarterScratch = quarterGlow = null;
        } finally {
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, readTarget);
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, drawTarget);
            ForgeRenderTarget.bindTexture(oldTexture);
        }
    }

    private static final class Program {
        private final int id;
        private final int sampler;
        private final int step;
        private final int strength;
        private final int tint;
        private final int textured;

        private Program(String vertex, String fragment) {
            int vs = compile(GL20.GL_VERTEX_SHADER, vertex);
            int fs = 0;
            int program = 0;
            try {
                fs = compile(GL20.GL_FRAGMENT_SHADER, fragment);
                program = GL20.glCreateProgram();
                GL20.glAttachShader(program, vs);
                GL20.glAttachShader(program, fs);
                GL20.glLinkProgram(program);
                if (GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
                    throw new IllegalStateException("Cannot link bloom shader: " + GL20.glGetProgramInfoLog(program, 4096));
                }
                id = program;
            } catch (RuntimeException exception) {
                if (program != 0) {
                    GL20.glDeleteProgram(program);
                }
                throw exception;
            } finally {
                GL20.glDeleteShader(vs);
                if (fs != 0) {
                    GL20.glDeleteShader(fs);
                }
            }
            sampler = GL20.glGetUniformLocation(id, "Sampler0");
            step = GL20.glGetUniformLocation(id, "Step");
            strength = GL20.glGetUniformLocation(id, "Strength");
            tint = GL20.glGetUniformLocation(id, "Tint");
            textured = GL20.glGetUniformLocation(id, "Textured");
        }

        private void use() {
            GL20.glUseProgram(id);
            GL20.glUniform1i(sampler, 0);
        }

        private void tint(float r, float g, float b, boolean texture) {
            GL20.glUniform3f(tint, r, g, b);
            GL20.glUniform1i(textured, texture ? 1 : 0);
        }

        private static int compile(int type, String name) {
            String source;
            try (InputStream stream = LegacyBloom.class.getResourceAsStream("/assets/gocstrike/shaders/legacy/" + name)) {
                if (stream == null) {
                    throw new IOException("Missing bloom shader " + name);
                }
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                byte[] buffer = new byte[2048];
                int read;
                while ((read = stream.read(buffer)) != -1) {
                    bytes.write(buffer, 0, read);
                }
                source = new String(bytes.toByteArray(), StandardCharsets.UTF_8);
            } catch (IOException exception) {
                throw new IllegalStateException("Cannot load bloom shader " + name, exception);
            }
            int shader = GL20.glCreateShader(type);
            GL20.glShaderSource(shader, source);
            GL20.glCompileShader(shader);
            if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
                String message = GL20.glGetShaderInfoLog(shader, 4096);
                GL20.glDeleteShader(shader);
                throw new IllegalStateException("Cannot compile " + name + ": " + message);
            }
            return shader;
        }
    }
}
