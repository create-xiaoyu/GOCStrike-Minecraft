package com.xiaoyu.gocstrike;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraftforge.network.NetworkHooks;

public final class ForgePlatform {
    private ForgePlatform() {
    }

    static Item.Properties itemProperties() {
        return new Item.Properties();
    }

    public static SoundEvent variableRangeSound(ResourceLocation id) {
        return SoundEvent.createVariableRangeEvent(id);
    }

    static Packet<ClientGamePacketListener> spawnPacket(Entity entity) {
        return NetworkHooks.getEntitySpawningPacket(entity);
    }
}
