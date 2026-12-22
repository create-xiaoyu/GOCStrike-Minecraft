package com.xiaoyu.gocstrike;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;

final class ForgeChunkTickets {
    private ForgeChunkTickets() {
    }

    // Forge 36 之前用原版区域票据，让锁定点和周边区块保持实体刻。
    static void add(ServerLevel level, TicketType<Integer> type, ChunkPos chunk, int radius, int entityId) {
        level.getChunkSource().addRegionTicket(type, chunk, radius, entityId);
    }

    static void remove(ServerLevel level, TicketType<Integer> type, ChunkPos chunk, int radius, int entityId) {
        level.getChunkSource().removeRegionTicket(type, chunk, radius, entityId);
    }
}
