package com.xiaoyu.gocstrike;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;

final class ForgeSyncedTime {
    private final EntityDataAccessor<Long> accessor;

    ForgeSyncedTime(Class<? extends Entity> owner) {
        accessor = SynchedEntityData.defineId(owner, EntityDataSerializers.LONG);
    }

    long get(SynchedEntityData data) {
        return data.get(accessor);
    }

    void define(SynchedEntityData data) {
        data.define(accessor, -1L);
    }

    void set(SynchedEntityData data, long time) {
        data.set(accessor, time);
    }
}
