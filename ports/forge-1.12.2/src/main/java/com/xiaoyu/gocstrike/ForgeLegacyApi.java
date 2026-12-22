package com.xiaoyu.gocstrike;

import java.util.List;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

final class ForgeLegacyApi {
    static final String ACCEPTED_MINECRAFT_VERSIONS = "[1.12,1.12.2]";

    private ForgeLegacyApi() {
    }

    static void disconnect(EntityPlayerMP player, ITextComponent reason) {
        player.connection.disconnect(reason);
    }

    abstract static class TooltipItem extends Item {
        @Override
        @SideOnly(Side.CLIENT)
        public final void addInformation(ItemStack stack, World world, List<String> lines, ITooltipFlag flag) {
            appendTooltip(lines);
        }

        @SideOnly(Side.CLIENT)
        abstract void appendTooltip(List<String> lines);
    }
}
