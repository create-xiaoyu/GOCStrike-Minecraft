package com.xiaoyu.gocstrike;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** 演出实体由服务器创建并同步，每次进世界都重新开始。 */
abstract class TransientEntity extends Entity {
    TransientEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected final void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected final void addAdditionalSaveData(ValueOutput output) {
    }
}
