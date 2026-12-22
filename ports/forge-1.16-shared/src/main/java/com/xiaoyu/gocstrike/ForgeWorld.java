package com.xiaoyu.gocstrike;

import java.util.function.Predicate;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public final class ForgeWorld {
    private ForgeWorld() {
    }

    public static Level level(Entity entity) {
        return entity.level;
    }

    static Iterable<Entity> loadedEntities(ServerLevel level) {
        return level.getAllEntities();
    }

    static ResourceLocation dimensionId(ServerLevel level) {
        return level.dimension().location();
    }

    static void clearCrafting(ServerPlayer player) {
        player.inventoryMenu.getCraftSlots().clearContent();
    }

    static EntityHitResult projectileHit(Level level, Entity launcher, Vec3 from, Vec3 to,
            AABB bounds, Predicate<Entity> predicate) {
        return ProjectileUtil.getEntityHitResult(level, launcher, from, to, bounds, predicate);
    }

    // 1.16.1 尚无 Entity.getPosition(float)，与后续版本一样对上一刻坐标做线性插值。
    public static Vec3 renderPosition(Entity entity, float partialTick) {
        Vec3 position = entity.position();
        return new Vec3(
                Mth.lerp((double) partialTick, entity.xo, position.x),
                Mth.lerp((double) partialTick, entity.yo, position.y),
                Mth.lerp((double) partialTick, entity.zo, position.z));
    }
}
