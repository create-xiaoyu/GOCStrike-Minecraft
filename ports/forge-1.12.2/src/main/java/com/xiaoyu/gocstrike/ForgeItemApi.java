package com.xiaoyu.gocstrike;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.World;

abstract class ForgeItemApi extends ForgeLegacyApi.TooltipItem {
    @Override
    public final ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        return use(player.getHeldItem(hand), world, player);
    }

    abstract ActionResult<ItemStack> use(ItemStack stack, World world, EntityPlayer player);

    static void sendStatus(EntityPlayer player, ITextComponent message) {
        player.sendStatusMessage(message, true);
    }

    static ItemStack emptyStack() {
        return ItemStack.EMPTY;
    }
}
