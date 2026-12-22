package com.xiaoyu.gocstrike;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.SPacketChat;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.World;

abstract class ForgeItemApi extends ForgeLegacyApi.TooltipItem {
    @Override
    public final ActionResult<ItemStack> onItemRightClick(ItemStack stack, World world, EntityPlayer player, EnumHand hand) {
        return use(stack, world, player);
    }

    abstract ActionResult<ItemStack> use(ItemStack stack, World world, EntityPlayer player);

    static void sendStatus(EntityPlayer player, ITextComponent message) {
        // 1.10 的单参数 sendStatusMessage 会写入聊天栏，类型 2 才会在快捷栏上方显示。
        // Forge 的模拟玩家没有连接，仍然允许其施放和取消。
        if (player instanceof EntityPlayerMP && ((EntityPlayerMP) player).connection != null) {
            ((EntityPlayerMP) player).connection.sendPacket(new SPacketChat(message, (byte) 2));
        }
    }

    static ItemStack emptyStack() {
        // 1.10 用 null 表示空槽，数量为零的物品栈仍会被合成界面读取。
        return null;
    }
}
