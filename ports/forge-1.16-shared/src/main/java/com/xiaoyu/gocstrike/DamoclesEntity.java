package com.xiaoyu.gocstrike;

import java.util.Comparator;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class DamoclesEntity extends Entity {
    private static final float MAX_LIFT = 9;
    private static final double FLIGHT_SPEED = 1.8;
    private static final int FLIGHT_TICKS = 36;
    private static final int TICKING_RADIUS = 2;
    private static final TicketType<Integer> SHOW_TICKET = TicketType.create(
            "gocstrike:damocles", Comparator.<Integer>naturalOrder(), (int) ((DamoclesTimeline.END + 5) * 20));
    private static final ForgeSyncedTime START = new ForgeSyncedTime(DamoclesEntity.class);
    private static final EntityDataAccessor<Float> LIFT = SynchedEntityData.defineId(DamoclesEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HEAD = SynchedEntityData.defineId(DamoclesEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> CAPTIVE_ID = SynchedEntityData.defineId(DamoclesEntity.class, EntityDataSerializers.INT);
    private static final ForgeSyncedTime IMPACT_AT = new ForgeSyncedTime(DamoclesEntity.class);
    private UUID owner;
    private LivingEntity captive;
    private ChunkPos showChunk;
    private float safeLift;

    public DamoclesEntity(EntityType<? extends DamoclesEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
        setInvulnerable(true);
    }

    public void begin(Player player) {
        owner = player.getUUID();
        Vec3 origin = player.getEyePosition(1.0F).subtract(0, 0.12, 0);
        moveTo(origin.x, origin.y, origin.z, player.yRot, player.xRot);
        setDeltaMovement(player.getLookAngle().scale(FLIGHT_SPEED));
    }

    public Vec3 flightDirection(float partialTick) {
        return getViewVector(partialTick);
    }

    public boolean isOwnedBy(Player player) {
        return player.getUUID().equals(owner);
    }

    public boolean hasLocked() {
        return START.get(entityData) >= 0;
    }

    public float elapsed(float partialTick) {
        return hasLocked() ? Math.max(0, (ForgeWorld.level(this).getGameTime() - START.get(entityData) + partialTick) / 20.0F) : 0;
    }

    public float renderTime(float partialTick) {
        long impact = IMPACT_AT.get(entityData);
        // 客户端的插值时钟可能早一帧。等服务端确认下刺接触后，再开始闪光和分解。
        if (impact < 0) {
            return Math.min(elapsed(partialTick), Math.nextDown(DamoclesTimeline.IMPACT));
        }
        return DamoclesTimeline.IMPACT + Math.max(0, (ForgeWorld.level(this).getGameTime() - impact + partialTick) / 20.0F);
    }

    public float lift(float time) {
        return entityData.get(LIFT) * DamoclesTimeline.ease(time, DamoclesTimeline.LIFT_START, DamoclesTimeline.LIFT_END);
    }

    public float captiveHeight() {
        return entityData.get(HEAD);
    }

    public Vec3 captiveFeet(float partialTick) {
        Entity tracked = ForgeWorld.level(this).getEntity(entityData.get(CAPTIVE_ID));
        if (tracked instanceof LivingEntity && tracked.isAlive()) {
            return ForgeWorld.renderPosition(tracked, partialTick);
        }
        // 远处客户端可能只追踪特效实体；终击后目标也已经移除。此时沿锁定轴线保持徽记的位置。
        return ForgeWorld.renderPosition(this, partialTick).add(0, lift(elapsed(partialTick)), 0);
    }

    @Override
    protected void defineSynchedData() {
        START.define(entityData);
        entityData.define(LIFT, 0F);
        entityData.define(HEAD, 0F);
        entityData.define(CAPTIVE_ID, -1);
        IMPACT_AT.define(entityData);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel server = (ServerLevel) level;
        Player caster = server.getPlayerByUUID(owner);
        if (IMPACT_AT.get(entityData) < 0 && (caster == null || !caster.isAlive())) {
            cancel();
        } else if (hasLocked()) {
            tickLocked(server);
        } else {
            tickFlight(server);
        }
    }

    private void tickFlight(ServerLevel server) {
        Vec3 from = position();
        Vec3 to = from.add(getDeltaMovement());
        if (tickCount > FLIGHT_TICKS || !server.hasChunkAt(new BlockPos(Mth.floor(to.x), Mth.floor(to.y), Mth.floor(to.z)))) {
            remove();
            return;
        }
        // 先截到方块碰撞位置，再检查这一段遇到的第一个生物，避免穿墙锁定。
        BlockHitResult wall = server.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        EntityHitResult hit = ForgeWorld.projectileHit(server, this, from, wall.getLocation(),
                getBoundingBox().expandTowards(wall.getLocation().subtract(from)).inflate(0.3),
                entity -> entity instanceof LivingEntity && entity.isAlive() && entity.isPickable()
                        && !entity.isSpectator() && !entity.getUUID().equals(owner));
        if (hit != null && hit.getEntity() instanceof LivingEntity) {
            LivingEntity living = (LivingEntity) hit.getEntity();
            if (server.getEntities(GOCStrike.DAMOCLES.get(), sword -> ((DamoclesEntity) sword).captive == living).isEmpty()) {
                lock(server, living);
            } else {
                remove();
            }
        } else if (wall.getType() != HitResult.Type.MISS) {
            remove();
        } else {
            setPos(to.x, to.y, to.z);
        }
    }

    private void lock(ServerLevel server, LivingEntity living) {
        captive = living;
        living.stopRiding();
        living.setDeltaMovement(Vec3.ZERO);
        living.fallDistance = 0;
        Vec3 anchor = living.position();
        setPos(anchor.x, anchor.y, anchor.z);
        setDeltaMovement(Vec3.ZERO);

        // 从生物的实际碰撞箱逐段检查上方空间，接近天花板时缩短升空距离。
        AABB body = living.getBoundingBox();
        float lift = 0;
        for (float next = 0.25F; next <= MAX_LIFT; next += 0.25F) {
            if (body.maxY + next >= server.getMaxBuildHeight() || !server.noCollision(living, body.move(0, next, 0))) {
                break;
            }
            lift = next;
        }
        entityData.set(LIFT, lift);
        entityData.set(HEAD, living.getBbHeight());
        entityData.set(CAPTIVE_ID, living.getId());
        // 特效锚点和目标共用此列区块。观众后退时保留服务端实体 tick，收尾或取消时立即释放。
        showChunk = new ChunkPos(new BlockPos(Mth.floor(anchor.x), Mth.floor(anchor.y), Mth.floor(anchor.z)));
        ForgeChunkTickets.add(server, SHOW_TICKET, showChunk, TICKING_RADIUS, getId());
        START.set(entityData, server.getGameTime());
    }

    private void tickLocked(ServerLevel server) {
        float time = elapsed(0);
        if (IMPACT_AT.get(entityData) >= 0) {
            if (renderTime(0) >= DamoclesTimeline.END) {
                remove();
            }
            return;
        }
        if (validCaptive()) {
            float height = lift(time);
            Vec3 destination = position().add(0, height, 0);
            // 只移动到安全高度。升空路径后来被挡住时，把表演留在已到达的位置。
            if (spaceForCaptive(destination)) {
                moveCaptive(destination);
                safeLift = height;
            } else if (height > safeLift) {
                float progress = DamoclesTimeline.ease(time, DamoclesTimeline.LIFT_START, DamoclesTimeline.LIFT_END);
                entityData.set(LIFT, safeLift / progress);
            }
        } else if (captive != null) {
            // 目标死亡、卸载或换维度时保留演出，终击只作用于仍被锁定的原目标。
            captive = null;
            entityData.set(CAPTIVE_ID, -1);
        }
        if (time >= DamoclesTimeline.IMPACT) {
            IMPACT_AT.set(entityData, server.getGameTime());
            LivingEntity target = captive;
            captive = null;
            // 音效仍从剑尖传出。原版用音量参数扩展传播和衰减距离，让远观整个法阵的玩家也听得见。
            Vec3 anchor = position();
            double contactY = anchor.y + lift(time) + captiveHeight();
            server.playSound(null, anchor.x, contactY, anchor.z,
                    SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 10.0F, 0.66F);
            server.playSound(null, anchor.x, contactY, anchor.z,
                    SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 9.0F, 1.16F);
            if (target != null) {
                try {
                    StrikeEntity.eraseTarget(target);
                } catch (RuntimeException exception) {
                    GOCStrike.LOGGER.error("Damocles failed to erase entity {}", target.getUUID(), exception);
                }
            }
        }
    }

    private boolean validCaptive() {
        return captive != null && ForgeWorld.level(captive) == ForgeWorld.level(this) && captive.isAlive() && !captive.isSpectator();
    }

    private boolean spaceForCaptive(Vec3 destination) {
        return ForgeWorld.level(this).noCollision(captive, captive.getBoundingBox().move(destination.subtract(captive.position())));
    }

    private void moveCaptive(Vec3 destination) {
        captive.stopRiding();
        captive.setDeltaMovement(Vec3.ZERO);
        captive.fallDistance = 0;
        if (captive.position().distanceToSqr(destination) > 0.0004) {
            captive.teleportTo(destination.x, destination.y, destination.z);
        }
    }

    public void cancel() {
        if (validCaptive() && spaceForCaptive(position())) {
            moveCaptive(position());
        }
        captive = null;
        remove();
    }

    @Override
    public void onRemovedFromWorld() {
        if (showChunk != null && level instanceof ServerLevel) {
            ForgeChunkTickets.remove((ServerLevel) level, SHOW_TICKET, showChunk, TICKING_RADIUS, getId());
            showChunk = null;
        }
        super.onRemovedFromWorld();
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < (hasLocked() ? 256 * 256 : 128 * 128);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return hasLocked()
                ? getBoundingBox().inflate(DamoclesTimeline.AFTERSHOCK_RADIUS + 4, 7,
                        DamoclesTimeline.AFTERSHOCK_RADIUS + 4).expandTowards(0,
                        MAX_LIFT + captiveHeight() + DamoclesTimeline.GIANT_LENGTH + DamoclesTimeline.CORE_OVERTRAVEL + 12, 0)
                : getBoundingBox().inflate(2.2);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return ForgePlatform.spawnPacket(this);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
