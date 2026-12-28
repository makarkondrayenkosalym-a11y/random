package com.makarkondrayenkosalym.hollowechoes.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public final class RubberChickenItem extends Item {
    private static final double CALL_RADIUS = 16.0D;
    private static final int COOLDOWN_TICKS = 20 * 35;

    public RubberChickenItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            List<Chicken> flock = serverLevel.getEntitiesOfClass(
                    Chicken.class,
                    player.getBoundingBox().inflate(CALL_RADIUS),
                    chicken -> chicken.isAlive() && !chicken.isPassenger()
            );

            for (Chicken chicken : flock) {
                chicken.getNavigation().moveTo(player, 1.1D);
            }

            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.CHICKEN_AMBIENT,
                    SoundSource.PLAYERS, 0.85F, 0.65F + level.random.nextFloat() * 0.4F);

            if (flock.isEmpty()) {
                player.displayClientMessage(Component.translatable("message.hollowechoes.rubber_chicken_lonely")
                        .withStyle(ChatFormatting.YELLOW), true);
            } else {
                player.displayClientMessage(Component.translatable(
                        "message.hollowechoes.rubber_chicken_called", flock.size()
                ).withStyle(ChatFormatting.YELLOW), true);
            }
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hollowechoes.rubber_chicken")
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
