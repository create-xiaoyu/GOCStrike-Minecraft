package com.xiaoyu.gocstrike;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;

final class ForgeChunkTickets {
    private ForgeChunkTickets() {
    }

    static void add(ServerLevel level, TicketType<Integer> type, ChunkPos chunk, int radius, int entityId) {
        level.getChunkSource().addRegionTicket(type, chunk, radius, entityId, true);
    }

    static void remove(ServerLevel level, TicketType<Integer> type, ChunkPos chunk, int radius, int entityId) {
        level.getChunkSource().removeRegionTicket(type, chunk, radius, entityId, true);
    }
}
