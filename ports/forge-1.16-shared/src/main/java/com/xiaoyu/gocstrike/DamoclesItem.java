package com.xiaoyu.gocstrike;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class DamoclesItem extends Item {
    public DamoclesItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            EntityType<DamoclesEntity> type = GOCStrike.DAMOCLES.get();
            List<Entity> previous = serverLevel.getEntities(type, sword -> ((DamoclesEntity) sword).isOwnedBy(player));
            if (ForgePlatform.isCrouchPressed(player)) {
                previous.forEach(entity -> ((DamoclesEntity) entity).cancel());
                return ForgePlatform.useSuccess(stack, false);
            }
            DamoclesEntity sword = new DamoclesEntity(type, serverLevel);
            sword.begin(player);
            if (!serverLevel.addFreshEntity(sword)) {
                return ForgePlatform.useFailure(stack);
            }
            // 新的剑成功生成后再收起旧剑，避免生成被拦截时丢失正在展示的效果。
            previous.forEach(entity -> ((DamoclesEntity) entity).cancel());
            player.getCooldowns().addCooldown(this, 10);
        }
        return ForgePlatform.useSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(ForgeComponents.translatable("tooltip.gocstrike.damocles_sword.use").withStyle(ChatFormatting.AQUA));
        tooltip.add(ForgeComponents.translatable("tooltip.gocstrike.damocles_sword.lock").withStyle(ChatFormatting.GRAY));
        tooltip.add(ForgeComponents.translatable("tooltip.gocstrike.damocles_sword.impact").withStyle(ChatFormatting.RED));
        tooltip.add(ForgeComponents.translatable("tooltip.gocstrike.damocles_sword.cancel").withStyle(ChatFormatting.GRAY));
    }
}
