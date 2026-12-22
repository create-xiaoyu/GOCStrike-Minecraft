package com.xiaoyu.gocstrike;

import java.util.List;

import com.google.common.util.concurrent.Futures;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketDisconnect;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

final class ForgeLegacyApi {
    static final String ACCEPTED_MINECRAFT_VERSIONS = "[" + Loader.MC_VERSION + "]";

    private ForgeLegacyApi() {
    }

    static void disconnect(EntityPlayerMP player, ITextComponent reason) {
        // Forge 1.11 的断线入口只接收字符串。沿用原版发送与关闭顺序，保留客户端翻译组件。
        NetworkManager network = player.connection.getNetworkManager();
        ChannelFutureListener close = result -> network.closeChannel(reason);
        network.sendPacket(new SPacketDisconnect(reason), close, new ChannelFutureListener[0]);
        network.disableAutoRead();
        Futures.getUnchecked(player.server.addScheduledTask((Runnable) network::handleDisconnection));
    }

    abstract static class TooltipItem extends Item {
        @Override
        @SideOnly(Side.CLIENT)
        public final void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced) {
            appendTooltip(lines);
        }

        @SideOnly(Side.CLIENT)
        abstract void appendTooltip(List<String> lines);
    }
}
