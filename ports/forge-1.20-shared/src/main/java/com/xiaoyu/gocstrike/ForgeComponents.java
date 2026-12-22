package com.xiaoyu.gocstrike;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class ForgeComponents {
    private ForgeComponents() {
    }

    public static MutableComponent literal(String value) {
        return Component.literal(value);
    }

    public static MutableComponent translatable(String key) {
        return Component.translatable(key);
    }
}
