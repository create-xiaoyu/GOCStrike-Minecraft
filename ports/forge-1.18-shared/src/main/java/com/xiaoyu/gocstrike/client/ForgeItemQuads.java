package com.xiaoyu.gocstrike.client;

import java.util.Random;
import java.util.function.Consumer;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.model.data.EmptyModelData;

final class ForgeItemQuads {
    private ForgeItemQuads() {
    }

    static void forEach(BakedModel model, ItemStack stack, Consumer<BakedQuad> consumer) {
        model.getQuads(null, null, new Random(42L), EmptyModelData.INSTANCE).forEach(consumer);
    }
}
