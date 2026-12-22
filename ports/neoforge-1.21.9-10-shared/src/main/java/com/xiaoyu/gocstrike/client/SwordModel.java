package com.xiaoyu.gocstrike.client;

import java.util.ArrayList;
import java.util.List;

import com.xiaoyu.gocstrike.GOCStrike;
import com.xiaoyu.gocstrike.NeoForgePlatform;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.QuadCollection;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

@EventBusSubscriber(modid = GOCStrike.MODID, value = Dist.CLIENT)
public final class SwordModel {
    private static final StandaloneModelKey<QuadCollection> SWORD = new StandaloneModelKey<>(() -> "GOC Strike sword");

    private static QuadCollection lastBaked;
    private static DamoclesMesh cachedMesh;

    private SwordModel() {
    }

    @SubscribeEvent
    public static void register(ModelEvent.RegisterStandalone event) {
        var id = NeoForgePlatform.id("item/damocles_sword");
        event.register(SWORD, SimpleUnbakedStandaloneModel.quadCollection(id));
    }

    static DamoclesMesh get(ModelManager models) {
        QuadCollection baked = models.getStandaloneModel(SWORD);
        // 资源重载后模型实例会更换，届时重新生成演出几何。
        if (baked != lastBaked) {
            cachedMesh = baked == null ? null : bake(baked.getAll());
            lastBaked = baked;
        }
        return cachedMesh;
    }

    private static DamoclesMesh bake(List<BakedQuad> quads) {
        var faces = new ArrayList<DamoclesMesh.Vertex[]>(quads.size());
        for (BakedQuad quad : quads) {
            var vertices = new DamoclesMesh.Vertex[4];
            int[] packed = quad.vertices();
            for (int i = 0; i < vertices.length; i++) {
                int offset = i * IQuadTransformer.STRIDE;
                int xyz = offset + IQuadTransformer.POSITION;
                var point = new DamoclesMesh.Point(Float.intBitsToFloat(packed[xyz]),
                        Float.intBitsToFloat(packed[xyz + 1]), Float.intBitsToFloat(packed[xyz + 2]));
                // 旧版 OBJ 烘焙将顶点颜色写成 ABGR，剑身动画使用 ARGB。
                int abgr = packed[offset + IQuadTransformer.COLOR];
                int argb = (abgr & 0xff00ff00) | ((abgr & 255) << 16) | ((abgr >>> 16) & 255);
                vertices[i] = new DamoclesMesh.Vertex(point, argb);
            }
            faces.add(vertices);
        }
        return new DamoclesMesh(faces);
    }
}
