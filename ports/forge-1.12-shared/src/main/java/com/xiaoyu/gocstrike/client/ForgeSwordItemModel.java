package com.xiaoyu.gocstrike.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.xiaoyu.gocstrike.GOCStrike;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.pipeline.UnpackedBakedQuad;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.joml.Vector3f;

final class ForgeSwordItemModel extends ForgePerspectiveModel {
    private static final ResourceLocation WHITE = new ResourceLocation(GOCStrike.MODID, "damocles_white");
    private static final VertexFormat FORMAT = DefaultVertexFormats.ITEM;
    private final List<BakedQuad> quads = new ArrayList<>();
    private final TextureAtlasSprite white;

    private ForgeSwordItemModel(IBakedModel display, DamoclesMesh mesh, TextureAtlasSprite white) {
        super(display);
        this.white = white;
        mesh.forEachFace(face -> {
            // 旧版 RenderItem 每次读取四个顶点，重复三角形末尾顶点以保留原有颜色和轮廓。
            for (int i = 1; i + 1 < face.length; i++) {
                quads.add(bakeTriangle(white, face[0], face[i], face[i + 1]));
            }
        });
    }

    static void register(DamoclesMesh mesh) {
        MinecraftForge.EVENT_BUS.register(new BakeListener(mesh));
    }

    @Override
    public boolean isBuiltInRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleTexture() {
        return white;
    }

    @Override
    public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long seed) {
        return side == null ? quads : Collections.emptyList();
    }

    private static BakedQuad bakeTriangle(TextureAtlasSprite white, DamoclesMesh.Vertex a,
            DamoclesMesh.Vertex b, DamoclesMesh.Vertex c) {
        Vector3f normal = new Vector3f(b.point.x - a.point.x, b.point.y - a.point.y, b.point.z - a.point.z)
                .cross(c.point.x - a.point.x, c.point.y - a.point.y, c.point.z - a.point.z);
        if (normal.lengthSquared() > 0) {
            normal.normalize();
        } else {
            normal.set(0, 1, 0);
        }
        UnpackedBakedQuad.Builder quad = new UnpackedBakedQuad.Builder(FORMAT);
        quad.setTexture(white);
        quad.setQuadOrientation(EnumFacing.getFacingFromVector(normal.x, normal.y, normal.z));
        quad.setApplyDiffuseLighting(false);
        float u = (white.getMinU() + white.getMaxU()) * 0.5F;
        float v = (white.getMinV() + white.getMaxV()) * 0.5F;
        for (DamoclesMesh.Vertex vertex : new DamoclesMesh.Vertex[]{a, b, c, c}) {
            for (int element = 0; element < FORMAT.getElementCount(); element++) {
                switch (FORMAT.getElement(element).getUsage()) {
                    case POSITION:
                        quad.put(element, vertex.point.x, vertex.point.y, vertex.point.z, 1);
                        break;
                    case COLOR:
                        int color = vertex.color;
                        quad.put(element, (color >>> 16 & 255) / 255F, (color >>> 8 & 255) / 255F,
                                (color & 255) / 255F, (color >>> 24) / 255F);
                        break;
                    case UV:
                        quad.put(element, u, v);
                        break;
                    case NORMAL:
                        quad.put(element, normal.x, normal.y, normal.z);
                        break;
                    default:
                        quad.put(element);
                }
            }
        }
        return quad.build();
    }

    public static final class BakeListener {
        private final DamoclesMesh mesh;

        private BakeListener(DamoclesMesh mesh) {
            this.mesh = mesh;
        }

        @SubscribeEvent
        public void stitch(TextureStitchEvent.Pre event) {
            event.getMap().registerSprite(WHITE);
        }

        @SubscribeEvent
        public void bake(ModelBakeEvent event) {
            ModelResourceLocation key = new ModelResourceLocation(GOCStrike.DAMOCLES_ITEM.getRegistryName(), "inventory");
            IBakedModel display = event.getModelRegistry().getObject(key);
            if (display == null || display == event.getModelManager().getMissingModel()) {
                throw new IllegalStateException("Cannot load Damocles sword item transforms");
            }
            // 以相同的 JSON 显示变换替换内置渲染入口，避免覆盖原版共用的 TEISR 实例。
            TextureMap atlas = Minecraft.getMinecraft().getTextureMapBlocks();
            TextureAtlasSprite white = atlas.getAtlasSprite(WHITE.toString());
            if (white == atlas.getMissingSprite()) {
                throw new IllegalStateException("Cannot load Damocles sword white atlas texture");
            }
            event.getModelRegistry().putObject(key, new ForgeSwordItemModel(display, mesh, white));
        }
    }
}
