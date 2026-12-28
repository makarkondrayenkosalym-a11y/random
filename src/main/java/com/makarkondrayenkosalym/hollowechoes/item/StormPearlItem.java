package com.makarkondrayenkosalym.hollowechoes.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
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

public final class StormPearlItem extends Item {
    private static final int COOLDOWN = 20 * 45;

    public StormPearlItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            HitResult hit = player.pick(28.0D, 0.0F, false);
            Vec3 strike = hit.getType() == HitResult.Type.MISS
                    ? player.getEyePosition().add(player.getLookAngle().scale(24.0D))
                    : hit.getLocation();
            BlockPos strikePos = BlockPos.containing(strike);
            if (!serverLevel.hasChunkAt(strikePos)) {
                return InteractionResultHolder.fail(stack);
            }

            player.getCooldowns().addCooldown(this, COOLDOWN);
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(serverLevel);
            if (bolt != null) {
                bolt.moveTo(strike.x, strike.y, strike.z);
                bolt.setVisualOnly(true);
                serverLevel.addFreshEntity(bolt);
            }

            AABB impact = new AABB(strike, strike).inflate(4.5D, 3.5D, 4.5D);
            for (LivingEntity living : serverLevel.getEntitiesOfClass(LivingEntity.class, impact,
                    entity -> entity.isAlive() && entity != player && entity instanceof Enemy)) {
                living.hurt(player.damageSources().magic(), 7.0F);
                living.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.LEVITATION, 32, 0));
                living.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.GLOWING, 80, 0));
                living.knockback(0.9D, living.getX() - strike.x, living.getZ() - strike.z);
            }

            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    strike.x, strike.y + 0.5D, strike.z, 42, 2.2D, 1.4D, 2.2D, 0.12D);
            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    strike.x, strike.y + 0.5D, strike.z, 20, 1.6D, 1.0D, 1.6D, 0.08D);
            serverLevel.playSound(null, strikePos, SoundEvents.LIGHTNING_BOLT_THUNDER,
                    SoundSource.PLAYERS, 1.0F, 1.18F);
            player.displayClientMessage(Component.translatable("message.hollowechoes.storm_pearl_activated")
                    .withStyle(ChatFormatting.AQUA), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hollowechoes.storm_pearl").withStyle(ChatFormatting.BLUE));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
