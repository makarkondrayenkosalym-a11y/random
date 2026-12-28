package com.makarkondrayenkosalym.hollowechoes.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class TempestCoreItem extends Item {
    private static final int COOLDOWN = 20 * 100;

    public TempestCoreItem(Properties properties) {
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
            Vec3 center = player.position().add(player.getLookAngle().scale(5.0D));
            AABB vortex = new AABB(center, center).inflate(9.0D, 6.0D, 9.0D);

            for (Entity entity : serverLevel.getEntitiesOfClass(Entity.class, vortex,
                    candidate -> candidate.isAlive() && candidate != player
                            && (candidate instanceof LivingEntity || candidate instanceof net.minecraft.world.entity.item.ItemEntity))) {
                double dx = center.x - entity.getX();
                double dz = center.z - entity.getZ();
                double distance = Math.max(1.0D, Math.sqrt(dx * dx + dz * dz));
                entity.setDeltaMovement(entity.getDeltaMovement().add(
                        dx / distance * 0.38D, 0.16D, dz / distance * 0.38D));
                if (entity instanceof LivingEntity living && living instanceof Enemy) {
                    living.hurt(player.damageSources().magic(), 5.0F);
                    living.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.LEVITATION, 24, 0));
                }
            }

            for (int ring = 0; ring < 4; ring++) {
                double radius = 2.0D + ring * 1.65D;
                for (int point = 0; point < 18; point++) {
                    double angle = serverLevel.getGameTime() * 0.14D + point * (Math.PI * 2.0D / 18.0D);
                    double x = center.x + Math.cos(angle) * radius;
                    double z = center.z + Math.sin(angle) * radius;
                    serverLevel.sendParticles(ring % 2 == 0 ? ParticleTypes.CLOUD : ParticleTypes.ELECTRIC_SPARK,
                            x, center.y + ring * 1.2D, z, 1, 0.04D, 0.1D, 0.04D, 0.01D);
                }
            }

            serverLevel.sendParticles(ParticleTypes.FLASH, center.x, center.y, center.z,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER,
                    SoundSource.PLAYERS, 1.0F, 0.55F);
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.SLOW_FALLING, 20 * 12, 0));
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 20 * 6, 0));
            player.displayClientMessage(Component.translatable("message.hollowechoes.tempest_core_activated")
                    .withStyle(ChatFormatting.BLUE), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hollowechoes.tempest_core").withStyle(ChatFormatting.BLUE));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
