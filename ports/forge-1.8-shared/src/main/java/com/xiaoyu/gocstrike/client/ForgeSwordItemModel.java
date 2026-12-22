package com.xiaoyu.gocstrike.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.xiaoyu.gocstrike.GOCStrike;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.joml.Vector3f;

public final class ForgeSwordItemModel {
    static final ModelResourceLocation KEY = new ModelResourceLocation("gocstrike:damocles_sword", "inventory");
    private static final ResourceLocation WHITE = new ResourceLocation(GOCStrike.MODID, "damocles_white");
    private final DamoclesMesh mesh;

    ForgeSwordItemModel(DamoclesMesh mesh) {
        this.mesh = mesh;
    }

    @SubscribeEvent
    public void stitch(TextureStitchEvent.Pre event) {
        event.map.registerSprite(WHITE);
    }

    @SubscribeEvent
    public void bake(ModelBakeEvent event) {
        IBakedModel display = (IBakedModel) event.modelRegistry.getObject(KEY);
        if (display == null || display == event.modelManager.getMissingModel()) {
            throw new IllegalStateException("Cannot load Damocles sword item transforms");
        }
        TextureMap atlas = Minecraft.getMinecraft().getTextureMapBlocks();
        TextureAtlasSprite white = atlas.getAtlasSprite(WHITE.toString());
        if (white == atlas.getMissingSprite()) {
            throw new IllegalStateException("Cannot load Damocles sword white atlas texture");
        }
        List<BakedQuad> quads = new ArrayList<>();
        mesh.forEachFace(face -> {
            for (int i = 1; i + 1 < face.length; i++) {
                quads.add(bakeTriangle(white, face[0], face[i], face[i + 1]));
            }
        });
        event.modelRegistry.putObject(KEY, new SimpleBakedModel(quads,
                Collections.nCopies(EnumFacing.values().length, Collections.emptyList()),
                false, true, white, display.getItemCameraTransforms()));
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
        // 1.8 的物品顶点固定占 7 个整数。重复三角形的末点，顶点颜色按 ABGR 排列。
        int[] data = new int[28];
        int index = 0;
        int packedNormal = (Math.round(normal.x * 127) & 255) | ((Math.round(normal.y * 127) & 255) << 8)
                | ((Math.round(normal.z * 127) & 255) << 16);
        for (DamoclesMesh.Vertex vertex : new DamoclesMesh.Vertex[]{a, b, c, c}) {
            data[index++] = Float.floatToRawIntBits(vertex.point.x);
            data[index++] = Float.floatToRawIntBits(vertex.point.y);
            data[index++] = Float.floatToRawIntBits(vertex.point.z);
            int color = vertex.color;
            data[index++] = (color & 0xff00ff00) | ((color & 255) << 16) | ((color >>> 16) & 255);
            data[index++] = Float.floatToRawIntBits((white.getMinU() + white.getMaxU()) * 0.5F);
            data[index++] = Float.floatToRawIntBits((white.getMinV() + white.getMaxV()) * 0.5F);
            data[index++] = packedNormal;
        }
        return new BakedQuad(data, -1, EnumFacing.getFacingFromVector(normal.x, normal.y, normal.z));
    }
}
