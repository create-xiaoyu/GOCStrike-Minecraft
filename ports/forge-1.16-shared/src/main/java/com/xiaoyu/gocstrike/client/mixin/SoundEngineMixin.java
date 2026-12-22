package com.xiaoyu.gocstrike.client.mixin;

import java.util.concurrent.CompletableFuture;

import com.xiaoyu.gocstrike.client.StrikeScore;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SoundEngine.class)
abstract class SoundEngineMixin {
    @Redirect(method = "play", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/sounds/SoundBufferLibrary;getStream(Lnet/minecraft/resources/ResourceLocation;Z)Ljava/util/concurrent/CompletableFuture;"))
    private CompletableFuture<AudioStream> gocstrike$openScoreStream(SoundBufferLibrary buffers,
            ResourceLocation path, boolean looping, SoundInstance original) {
        // 旧 Forge 没有逐声音的流钩子。只替换本模组配乐的解码流，以同步中途加入的客户端。
        if (original instanceof StrikeScore) {
            StrikeScore score = (StrikeScore) original;
            return score.getStream(buffers, score.getSound(), looping);
        }
        return buffers.getStream(path, looping);
    }
}
