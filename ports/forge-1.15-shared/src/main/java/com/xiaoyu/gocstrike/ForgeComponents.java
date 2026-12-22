package com.xiaoyu.gocstrike;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;

public final class ForgeComponents {
    private ForgeComponents() {
    }

    public static Component literal(String value) {
        return new TextComponent(value);
    }

    public static Component translatable(String key) {
        return new TranslatableComponent(key);
    }
}
