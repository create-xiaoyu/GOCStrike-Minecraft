package com.xiaoyu.gocstrike;

import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.world.World;
import org.joml.Vector3d;

public abstract class TimedEntity extends Entity {
    private static final DataParameter<Integer> START_TICK = EntityDataManager.createKey(TimedEntity.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> STARTED = EntityDataManager.createKey(TimedEntity.class, DataSerializers.BOOLEAN);
    protected UUID owner;

    protected TimedEntity(EntityType<?> type, World world, float size) {
        super(type, world);
        setSize(size, size);
        noClip = true;
        isImmuneToFire = true;
    }

    @Override
    protected void registerData() {
        dataManager.register(START_TICK, 0);
        dataManager.register(STARTED, false);
    }

    protected final void start() {
        dataManager.set(START_TICK, (int) world.getGameTime());
        dataManager.set(STARTED, true);
    }

    public final boolean hasStarted() {
        return dataManager.get(STARTED);
    }

    public final float elapsed(float partialTick) {
        return hasStarted() ? secondsSince(dataManager.get(START_TICK), partialTick) : 0;
    }

    protected final float secondsSince(int tick, float partialTick) {
        // 整数差值支持这段短时间轴跨越世界刻数的整数溢出边界。
        int ticks = (int) world.getGameTime() - tick;
        return Math.max(0F, (ticks + partialTick) / 20F);
    }

    public final boolean ownedBy(EntityPlayer player) {
        return player.getUniqueID().equals(owner);
    }

    public Vector3d renderPosition(float partialTick) {
        // 共用的几何代码会原地减去相机坐标，必须返回独立的渲染坐标。
        return new Vector3d(
                prevPosX + (posX - prevPosX) * partialTick,
                prevPosY + (posY - prevPosY) * partialTick,
                prevPosZ + (posZ - prevPosZ) * partialTick);
    }

    @Override
    public final boolean writeUnlessPassenger(NBTTagCompound tag) {
        return false;
    }

    @Override
    public final boolean writeUnlessRemoved(NBTTagCompound tag) {
        return false;
    }

    @Override
    protected final void readAdditional(NBTTagCompound tag) {
    }

    @Override
    protected final void writeAdditional(NBTTagCompound tag) {
    }
}
