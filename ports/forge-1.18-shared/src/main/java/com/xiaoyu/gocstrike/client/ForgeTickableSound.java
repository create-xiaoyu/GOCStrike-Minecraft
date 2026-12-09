package com.xiaoyu.gocstrike.client;

import java.util.concurrent.CompletableFuture;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

abstract class ForgeTickableSound extends AbstractTickableSoundInstance {
    ForgeTickableSound(SoundEvent sound, SoundSource source) {
        super(sound, source);
    }

    public abstract CompletableFuture<AudioStream> getStream(SoundBufferLibrary buffers, Sound sound, boolean looping);
}
