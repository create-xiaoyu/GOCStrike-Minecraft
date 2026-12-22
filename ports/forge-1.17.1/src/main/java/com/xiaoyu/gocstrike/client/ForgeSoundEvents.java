package com.xiaoyu.gocstrike.client;

import net.minecraftforge.client.event.sound.PlaySoundEvent;

final class ForgeSoundEvents {
    private ForgeSoundEvents() {
    }

    static void mute(PlaySoundEvent event) {
        event.setResultSound(null);
    }
}
