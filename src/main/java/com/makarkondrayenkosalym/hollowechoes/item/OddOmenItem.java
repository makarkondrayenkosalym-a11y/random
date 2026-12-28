package com.makarkondrayenkosalym.hollowechoes.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public final class OddOmenItem extends Item {
    private static final int COOLDOWN_TICKS = 20 * 25;
    private static final String[] OMEN_MESSAGES = {
            "message.hollowechoes.oracle.speed",
            "message.hollowechoes.oracle.jump",
            "message.hollowechoes.oracle.slow_fall",
            "message.hollowechoes.oracle.luck",
            "message.hollowechoes.oracle.glowing",
            "message.hollowechoes.oracle.nausea",
            "message.hollowechoes.oracle.slowness",
            "message.hollowechoes.oracle.nothing"
    };

    public OddOmenItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            int omen = level.random.nextInt(OMEN_MESSAGES.length);
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            player.displayClientMessage(Component.translatable(OMEN_MESSAGES[omen])
                    .withStyle(ChatFormatting.LIGHT_PURPLE), true);

            switch (omen) {
                case 0 -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 8));
                case 1 -> player.addEffect(new MobEffectInstance(MobEffects.JUMP, 20 * 8));
                case 2 -> player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 12));
                case 3 -> player.addEffect(new MobEffectInstance(MobEffects.LUCK, 20 * 20));
                case 4 -> player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 5));
                case 5 -> player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 20 * 4));
                case 6 -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20 * 6));
                default -> {
                    // Sometimes the oracle has nothing useful to say.
                }
            }

            serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 0.65F, 0.65F + level.random.nextFloat() * 0.7F);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hollowechoes.odd_omen")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
