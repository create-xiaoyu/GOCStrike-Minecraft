package com.xiaoyu.gocstrike;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

final class NeoForgeMessages {
    private NeoForgeMessages() {
    }

    static void overlay(ServerPlayer player, Component message) {
        player.displayClientMessage(message, true);
    }
}
