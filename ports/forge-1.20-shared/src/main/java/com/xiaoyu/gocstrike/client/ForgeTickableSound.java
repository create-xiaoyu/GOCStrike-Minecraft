package com.xiaoyu.gocstrike.client;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

abstract class ForgeTickableSound extends AbstractTickableSoundInstance {
    ForgeTickableSound(SoundEvent sound, SoundSource source) {
        super(sound, source, SoundInstance.createUnseededRandom());
    }
}
