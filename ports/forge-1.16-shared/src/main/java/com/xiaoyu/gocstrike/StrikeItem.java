package com.xiaoyu.gocstrike;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class StrikeItem extends Item {
    public StrikeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            // 每个维度只允许一场演出，避免多个法阵同时绘制造成负担。
            StrikeEntity active = null;
            for (Entity entity : serverLevel.getEntities(GOCStrike.STRIKE.get(), Entity::isAlive)) {
                if (entity instanceof StrikeEntity && entity.isAlive()) {
                    active = (StrikeEntity) entity;
                    break;
                }
            }
            if (ForgePlatform.isCrouchPressed(player)) {
                if (active != null && active.isOwnedBy(player)) {
                    active.remove();
                    player.displayClientMessage(ForgeComponents.translatable("message.gocstrike.cancelled"), true);
                } else {
                    player.displayClientMessage(ForgeComponents.translatable("message.gocstrike.nothing_to_cancel"), true);
                }
            } else if (active != null) {
                player.displayClientMessage(ForgeComponents.translatable("message.gocstrike.already_active"), true);
            } else {
                StrikeEntity strike = new StrikeEntity(GOCStrike.STRIKE.get(), level);
                strike.begin(player);
                if (!serverLevel.addFreshEntity(strike)) {
                    return ForgePlatform.useFailure(stack);
                }
                player.displayClientMessage(ForgeComponents.translatable("message.gocstrike.summoned"), true);
            }
            player.getCooldowns().addCooldown(this, 10);
        }
        return ForgePlatform.useSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(ForgeComponents.translatable("tooltip.gocstrike.use").withStyle(ChatFormatting.AQUA));
        tooltip.add(ForgeComponents.translatable("tooltip.gocstrike.cancel").withStyle(ChatFormatting.GRAY));
        tooltip.add(ForgeComponents.translatable("tooltip.gocstrike.impact").withStyle(ChatFormatting.RED));
    }
}
