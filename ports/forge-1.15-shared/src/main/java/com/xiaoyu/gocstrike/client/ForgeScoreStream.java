package com.xiaoyu.gocstrike.client;

import java.util.concurrent.CompletableFuture;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.ResourceLocation;

public final class ForgeScoreStream {
    private ForgeScoreStream() {
    }

    public static CompletableFuture<AudioStream> open(SoundBufferLibrary buffers, ResourceLocation path, SoundInstance sound) {
        if (sound instanceof StrikeScore) {
            StrikeScore score = (StrikeScore) sound;
            if (score.getSound() != null && path.equals(score.getSound().getPath())) {
                return score.getStream(buffers, score.getSound(), false);
            }
        }
        return buffers.getStream(path);
    }
}
