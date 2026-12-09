package com.xiaoyu.gocstrike;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;

final class ForgeChunkTickets {
    private ForgeChunkTickets() {
    }

    static void add(ServerLevel level, TicketType<Integer> type, ChunkPos chunk, int radius, int entityId) {
        level.getChunkSource().registerTickingTicket(type, chunk, radius, entityId);
    }

    static void remove(ServerLevel level, TicketType<Integer> type, ChunkPos chunk, int radius, int entityId) {
        level.getChunkSource().releaseTickingTicket(type, chunk, radius, entityId);
    }
}
