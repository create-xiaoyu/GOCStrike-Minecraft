package com.xiaoyu.gocstrike;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;

public final class ForgeComponents {
    private ForgeComponents() {
    }

    public static MutableComponent literal(String value) {
        return new TextComponent(value);
    }

    public static MutableComponent translatable(String key) {
        return new TranslatableComponent(key);
    }
}
