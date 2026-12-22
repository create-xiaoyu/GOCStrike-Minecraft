package com.xiaoyu.gocstrike;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.DamageSource;

public final class ForgeItemDamage {
    private ForgeItemDamage() {
    }

    public static boolean isInvulnerableTo(EntityItem entity, DamageSource source) {
        return entity.isEntityInvulnerable(source)
                || (source.isFireDamage() && entity.getEntityItem().getItem() == GOCStrike.STRIKE_ITEM);
    }
}
