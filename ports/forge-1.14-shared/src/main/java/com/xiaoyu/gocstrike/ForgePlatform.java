package com.xiaoyu.gocstrike;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.network.NetworkHooks;

public final class ForgePlatform {
    private ForgePlatform() {
    }

    static Item.Properties itemProperties() {
        // 1.19.2 及以前在注册物品时指定创造标签页。
        return new Item.Properties().tab(CreativeModeTab.TAB_TOOLS);
    }

    public static SoundEvent variableRangeSound(ResourceLocation id) {
        return new SoundEvent(id);
    }

    static boolean isCrouchPressed(Player player) {
        return player.isSneaking();
    }

    static <T> InteractionResultHolder<T> useSuccess(T result, boolean clientSide) {
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, result);
    }

    static <T> InteractionResultHolder<T> useFailure(T result) {
        return new InteractionResultHolder<>(InteractionResult.FAIL, result);
    }

    static Packet<ClientGamePacketListener> spawnPacket(Entity entity) {
        // 旧接口声明为 Packet<?>，Forge 的 PLAY_TO_CLIENT 固定使用此包。
        return (ClientboundCustomPayloadPacket) NetworkHooks.getEntitySpawningPacket(entity);
    }
}
