package com.xiaoyu.gocstrike;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;

public final class LockedChunk {
    private static final Map<WorldServer, Map<ChunkPos, Integer>> TICKETS = new IdentityHashMap<>();
    private final WorldServer world;
    private final ChunkPos position;

    private LockedChunk(WorldServer world, ChunkPos position) {
        this.world = world;
        this.position = position;
    }

    static LockedChunk hold(WorldServer world, ChunkPos position) {
        // 1.13.2 的 /forceload 会持久化，短暂演出只对内存中的区块卸载生效。
        TICKETS.computeIfAbsent(world, key -> new HashMap<>()).merge(position, 1, Integer::sum);
        world.getChunkProvider().func_212469_a(position.x, position.z);
        return new LockedChunk(world, position);
    }

    void release() {
        Map<ChunkPos, Integer> chunks = TICKETS.get(world);
        if (chunks == null || chunks.computeIfPresent(position, (key, count) -> count > 1 ? count - 1 : null) != null) {
            return;
        }
        if (chunks.isEmpty()) {
            TICKETS.remove(world);
        }
        if (world.getPlayerChunkMap().contains(position.x, position.z) || world.isSpawnChunk(position.x, position.z)) {
            return;
        }
        Chunk chunk = world.getChunkProvider().provideChunk(position.x, position.z, false, false);
        if (chunk != null) {
            world.getChunkProvider().queueUnload(chunk);
        }
    }

    static void unload(World world) {
        TICKETS.remove(world);
    }

    public static boolean keepLoaded(World world, int x, int z) {
        Map<ChunkPos, Integer> chunks = TICKETS.get(world);
        return (chunks != null && chunks.containsKey(new ChunkPos(x, z))) || world.func_212416_f(x, z);
    }
}
