package com.makarkondrayenkosalym.hollowechoes.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class StarFragmentItem extends Item {
    private static final int COOLDOWN = 20 * 60;

    public StarFragmentItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            HitResult hit = player.pick(30.0D, 0.0F, false);
            Vec3 impact = hit.getType() == HitResult.Type.MISS
                    ? player.getEyePosition().add(player.getLookAngle().scale(26.0D))
                    : hit.getLocation();
            if (!serverLevel.hasChunkAt(net.minecraft.core.BlockPos.containing(impact))) {
                return InteractionResultHolder.fail(stack);
            }

            player.getCooldowns().addCooldown(this, COOLDOWN);
            AABB blast = new AABB(impact, impact).inflate(4.0D, 3.0D, 4.0D);
            for (LivingEntity living : serverLevel.getEntitiesOfClass(LivingEntity.class, blast,
                    entity -> entity.isAlive() && entity != player && entity instanceof Enemy)) {
                living.hurt(player.damageSources().magic(), 9.0F);
                living.setSecondsOnFire(4);
                living.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.GLOWING, 100, 0));
                living.knockback(1.0D, living.getX() - impact.x, living.getZ() - impact.z);
            }

            serverLevel.sendParticles(ParticleTypes.EXPLOSION,
                    impact.x, impact.y, impact.z, 2, 0.2D, 0.2D, 0.2D, 0.0D);
            serverLevel.sendParticles(ParticleTypes.FLAME,
                    impact.x, impact.y, impact.z, 40, 1.4D, 0.8D, 1.4D, 0.08D);
            serverLevel.sendParticles(ParticleTypes.LAVA,
                    impact.x, impact.y, impact.z, 18, 1.0D, 0.4D, 1.0D, 0.02D);
            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    impact.x, impact.y, impact.z, 28, 1.4D, 1.0D, 1.4D, 0.1D);
            serverLevel.playSound(null, net.minecraft.core.BlockPos.containing(impact),
                    SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.9F, 0.72F);
            player.displayClientMessage(Component.translatable("message.hollowechoes.star_fragment_activated")
                    .withStyle(ChatFormatting.GOLD), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hollowechoes.star_fragment").withStyle(ChatFormatting.GOLD));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
