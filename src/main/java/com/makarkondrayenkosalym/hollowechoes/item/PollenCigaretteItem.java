package com.makarkondrayenkosalym.hollowechoes.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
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

public final class PollenCigaretteItem extends Item {
    private static final int COOLDOWN_TICKS = 20 * 28;

    public PollenCigaretteItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            double x = player.getX();
            double y = player.getY() + 1.1D;
            double z = player.getZ();

            serverLevel.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE,
                    SoundSource.PLAYERS, 0.55F, 1.45F);
            serverLevel.sendParticles(ParticleTypes.CLOUD, x, y, z,
                    18, 0.3D, 0.25D, 0.3D, 0.015D);
            serverLevel.sendParticles(ParticleTypes.WAX_ON, x, y, z,
                    26, 0.5D, 0.45D, 0.5D, 0.035D);
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y + 0.15D, z,
                    12, 0.4D, 0.35D, 0.4D, 0.025D);

            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 14, 0));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 5, 0));
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 20 * 7, 0));

            if (serverLevel.random.nextInt(5) == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 28, 0));
                player.displayClientMessage(Component.translatable("message.hollowechoes.pollen_cigarette_float")
                        .withStyle(ChatFormatting.LIGHT_PURPLE), true);
            } else {
                player.displayClientMessage(Component.translatable("message.hollowechoes.pollen_cigarette_used")
                        .withStyle(ChatFormatting.GREEN), true);
            }

            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hollowechoes.pollen_cigarette")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
