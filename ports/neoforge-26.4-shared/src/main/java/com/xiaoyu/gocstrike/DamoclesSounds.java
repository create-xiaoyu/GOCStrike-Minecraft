package com.xiaoyu.gocstrike;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

final class DamoclesSounds {
    private DamoclesSounds() {
    }

    static SoundEvent crystalBreak() {
        return SoundEvents.AMETHYST_BLOCK.breakSound().orElseThrow().value();
    }
}
