package com.xiaoyu.gocstrike;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;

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
        // 从 1.20.2 起，未携带额外生成数据的实体使用原版生成包。
        return new ClientboundAddEntityPacket(entity);
    }
}
