package com.xiaoyu.gocstrike;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.DamageSource;

public final class ForgeItemDamage {
    private ForgeItemDamage() {
    }

    public static boolean isInvulnerableTo(EntityItem entity, DamageSource source) {
        return (source.isFireDamage() && entity.getItem().getItem() == GOCStrike.strikeItem)
                || entity.isInvulnerableTo(source);
    }
}
