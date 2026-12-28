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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class KeelHeartItem extends Item {
    private static final int COOLDOWN = 20 * 90;

    public KeelHeartItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            player.getCooldowns().addCooldown(this, COOLDOWN);
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 20 * 45, 0));
            player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 20 * 30, 0));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 6, 0));
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 5, 0));

            AABB wave = player.getBoundingBox().inflate(7.0D, 3.0D, 7.0D);
            for (LivingEntity living : serverLevel.getEntitiesOfClass(LivingEntity.class, wave,
                    entity -> entity != player && entity.isAlive() && entity instanceof Enemy)) {
                living.knockback(1.35D, living.getX() - player.getX(), living.getZ() - player.getZ());
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
                living.hurt(player.damageSources().magic(), 3.0F);
            }

            serverLevel.sendParticles(ParticleTypes.BUBBLE,
                    player.getX(), player.getY() + 0.5D, player.getZ(),
                    75, 2.8D, 1.2D, 2.8D, 0.045D);
            serverLevel.sendParticles(ParticleTypes.SPLASH,
                    player.getX(), player.getY(), player.getZ(),
                    48, 2.6D, 0.6D, 2.6D, 0.12D);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 1.15F, 0.72F);
            player.displayClientMessage(Component.translatable("message.hollowechoes.keel_heart_activated")
                    .withStyle(ChatFormatting.AQUA), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hollowechoes.keel_heart").withStyle(ChatFormatting.AQUA));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
