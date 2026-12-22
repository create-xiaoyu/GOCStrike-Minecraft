package com.xiaoyu.gocstrike;

import java.util.concurrent.Executor;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.Util;

public final class NeoForgePlatform {
    public static final ResourceLocation GOC_SEAL = id("textures/goc_seal.png");

    private NeoForgePlatform() {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(GOCStrike.MODID, path);
    }

    static ResourceLocation name(ResourceKey<?> key) {
        return key.location();
    }

    public static Executor soundIoExecutor() {
        return Util.nonCriticalIoPool();
    }
}
