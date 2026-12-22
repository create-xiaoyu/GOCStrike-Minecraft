package com.xiaoyu.gocstrike.client;

import java.util.function.Consumer;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.model.data.ModelData;

final class ForgeItemQuads {
    private ForgeItemQuads() {
    }

    static void forEach(BakedModel model, ItemStack stack, Consumer<BakedQuad> consumer) {
        var random = RandomSource.create(42L);
        for (var pass : model.getRenderPasses(stack, true)) {
            random.setSeed(42L);
            pass.getQuads(null, null, random, ModelData.EMPTY, null).forEach(consumer);
        }
    }
}
