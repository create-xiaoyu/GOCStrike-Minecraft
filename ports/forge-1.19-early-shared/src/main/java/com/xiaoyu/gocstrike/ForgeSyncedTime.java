package com.xiaoyu.gocstrike;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;

final class ForgeSyncedTime {
    private final EntityDataAccessor<CompoundTag> accessor;

    ForgeSyncedTime(Class<? extends Entity> owner) {
        accessor = SynchedEntityData.defineId(owner, EntityDataSerializers.COMPOUND_TAG);
    }

    long get(SynchedEntityData data) {
        return data.get(accessor).getLong("tick");
    }

    void define(SynchedEntityData data) {
        data.define(accessor, tag(-1L));
    }

    void set(SynchedEntityData data, long time) {
        data.set(accessor, tag(time));
    }

    // 旧版没有原生 long 序列化器，复用 NBT 可保留完整的世界刻数。
    private static CompoundTag tag(long time) {
        CompoundTag value = new CompoundTag();
        value.putLong("tick", time);
        return value;
    }
}
