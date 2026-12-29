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
    private static final String CLOUD_UNTIL = "hollowechoes_pollen_cloud_until";
    private static final String CLOUD_X = "hollowechoes_pollen_cloud_x";
    private static final String CLOUD_Y = "hollowechoes_pollen_cloud_y";
    private static final String CLOUD_Z = "hollowechoes_pollen_cloud_z";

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
            double y = player.getY() + 1.05D;
            double z = player.getZ();

            // The cloud remains at the smoking spot for fourteen seconds.
            player.getPersistentData().putLong(CLOUD_UNTIL, serverLevel.getGameTime() + 20L * 14L);
            player.getPersistentData().putDouble(CLOUD_X, x);
            player.getPersistentData().putDouble(CLOUD_Y, y);
            player.getPersistentData().putDouble(CLOUD_Z, z);

            serverLevel.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE,
                    SoundSource.PLAYERS, 0.9F, 0.72F);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.BEE_LOOP,
                    SoundSource.AMBIENT, 0.65F, 0.55F);

            // White pollen replaces the former yellow wax sparkles.
            serverLevel.sendParticles(ParticleTypes.WHITE_ASH, x, y, z,
                    72, 0.9D, 0.75D, 0.9D, 0.045D);
            serverLevel.sendParticles(ParticleTypes.CLOUD, x, y, z,
                    34, 0.65D, 0.5D, 0.65D, 0.025D);
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, x, y + 0.2D, z,
                    28, 0.75D, 0.8D, 0.75D, 0.025D);

            // Long nausea gives the vanilla screen-warp shader time to reach full strength.
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 20 * 34, 0, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 16, 1));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 10, 0));
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 34, 0, false, false));

            if (serverLevel.random.nextInt(4) == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 32, 0));
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 20 * 12, 2));
                player.displayClientMessage(Component.translatable("message.hollowechoes.pollen_cigarette_float")
                        .withStyle(ChatFormatting.LIGHT_PURPLE), true);
            } else if (serverLevel.random.nextInt(3) == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 20 * 12, 0));
                player.displayClientMessage(Component.translatable("message.hollowechoes.pollen_cigarette_used")
                        .withStyle(ChatFormatting.LIGHT_PURPLE), true);
            } else {
                player.displayClientMessage(Component.translatable("message.hollowechoes.pollen_cigarette_used")
                        .withStyle(ChatFormatting.LIGHT_PURPLE), true);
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
