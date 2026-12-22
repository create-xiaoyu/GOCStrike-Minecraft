package com.xiaoyu.gocstrike;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;

public final class ForgeItemDamage {
    private ForgeItemDamage() {
    }

    public static boolean isInvulnerableTo(ItemEntity entity, DamageSource source) {
        return source.isFire() && entity.getItem().getItem() instanceof StrikeItem
                || entity.isInvulnerableTo(source);
    }
}
