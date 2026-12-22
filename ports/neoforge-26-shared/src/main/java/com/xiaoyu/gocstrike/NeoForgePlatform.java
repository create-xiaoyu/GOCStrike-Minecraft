package com.xiaoyu.gocstrike;

import java.util.concurrent.Executor;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;

public final class NeoForgePlatform {
    public static final Identifier GOC_SEAL = id("textures/goc_seal.png");

    private NeoForgePlatform() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(GOCStrike.MODID, path);
    }

    static Identifier name(ResourceKey<?> key) {
        return key.identifier();
    }

    public static Executor soundIoExecutor() {
        return Util.nonCriticalIoPool();
    }
}
