package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.item.DyeColor;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Tiny, infrequent vanilla-mob anomalies. All gameplay changes run on the server.
 */
@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class VanillaMobOdditiesEvent {
    private static final String PRISM_SHEEP_TAG = "hollowechoes_prism_sheep";
    private static final String PRISM_TICK_TAG = "hollowechoes_prism_tick";
    private static final DyeColor[] PRISM_PALETTE = {
            DyeColor.RED, DyeColor.ORANGE, DyeColor.YELLOW, DyeColor.LIME,
            DyeColor.CYAN, DyeColor.LIGHT_BLUE, DyeColor.BLUE, DyeColor.PURPLE,
            DyeColor.MAGENTA, DyeColor.PINK
    };

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof Sheep sheep)
                || sheep.getPersistentData().getBoolean(PRISM_SHEEP_TAG)
                || level.random.nextInt(4200) != 0) {
            return;
        }

        sheep.getPersistentData().putBoolean(PRISM_SHEEP_TAG, true);
        sheep.getPersistentData().putInt(PRISM_TICK_TAG, 0);
        sheep.setColor(PRISM_PALETTE[level.random.nextInt(PRISM_PALETTE.length)]);
        sheep.setCustomName(Component.translatable("entity.hollowechoes.prism_sheep"));
        sheep.setCustomNameVisible(true);
        sheep.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 5, 0));
        level.sendParticles(ParticleTypes.END_ROD, sheep.getX(), sheep.getY() + 0.7D, sheep.getZ(),
                14, 0.35D, 0.4D, 0.35D, 0.035D);
        level.playSound(null, sheep.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.NEUTRAL, 0.75F, 1.55F);
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (entity.level().isClientSide || !(entity.level() instanceof ServerLevel level)
                || entity.tickCount % 80 != 0) {
            return;
        }

        if (entity instanceof Sheep sheep
                && sheep.getPersistentData().getBoolean(PRISM_SHEEP_TAG)) {
            int index = sheep.getPersistentData().getInt(PRISM_TICK_TAG);
            sheep.setColor(PRISM_PALETTE[Math.floorMod(index, PRISM_PALETTE.length)]);
            sheep.getPersistentData().putInt(PRISM_TICK_TAG, index + 1);
            if (index % 2 == 0) {
                level.sendParticles(ParticleTypes.END_ROD, sheep.getX(), sheep.getY() + 0.65D, sheep.getZ(),
                        2, 0.18D, 0.25D, 0.18D, 0.012D);
            }
            return;
        }

        if (entity instanceof Creeper creeper && creeper.isAlive()
                && creeper.getSwellDir() <= 0 && !creeper.isIgnited() && !creeper.isPowered()
                && level.random.nextInt(34) == 0) {
            // A harmless sneeze: never triggers or accelerates the creeper's fuse.
            creeper.setDeltaMovement(creeper.getDeltaMovement().add(0.0D, 0.13D, 0.0D));
            creeper.hasImpulse = true;
            level.sendParticles(ParticleTypes.CLOUD, creeper.getX(), creeper.getY() + 1.25D, creeper.getZ(),
                    9, 0.28D, 0.12D, 0.28D, 0.025D);
            level.playSound(null, creeper.blockPosition(), SoundEvents.CREEPER_HURT,
                    SoundSource.HOSTILE, 0.45F, 1.8F);
            return;
        }

        if (entity instanceof Skeleton skeleton && skeleton.isAlive()
                && skeleton.getTarget() != null && level.random.nextInt(32) == 0) {
            // The skeleton briefly fumbles its bow. This is a tiny window, not a stun-lock.
            skeleton.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 14, 0));
            level.sendParticles(ParticleTypes.CRIT, skeleton.getX(), skeleton.getY() + 1.25D, skeleton.getZ(),
                    6, 0.18D, 0.2D, 0.18D, 0.025D);
            level.playSound(null, skeleton.blockPosition(), SoundEvents.CROSSBOW_SHOOT,
                    SoundSource.HOSTILE, 0.35F, 0.55F);
        }
    }

    private VanillaMobOdditiesEvent() {
    }
}
