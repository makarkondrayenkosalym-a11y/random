package com.makarkondrayenkosalym.hollowechoes.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.MobSpawnType;

public abstract class OddityMonster extends Monster {
    private int nextFoodTheftTick;

    protected OddityMonster(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 4;
    }

    public abstract OddityKind oddityKind();

    public static AttributeSupplier.Builder createAttributes(double health, double speed, double attack) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, health)
                .add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.ATTACK_DAMAGE, attack)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.08D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        float leapStrength = switch (oddityKind()) {
            case SAND_SKITTER -> 0.52F;
            case BOG_HOPPER -> 0.62F;
            case PANTRY_THIEF -> 0.26F;
            default -> 0.34F;
        };
        this.goalSelector.addGoal(1, new LeapAtTargetGoal(this, leapStrength));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, chaseSpeed(), true));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.82D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    private double chaseSpeed() {
        return switch (oddityKind()) {
            case LAND_SQUID -> 1.16D;
            case SAND_SKITTER -> 1.32D;
            case ECHO_MITE -> 1.25D;
            case BOG_HOPPER -> 1.18D;
            case PANTRY_THIEF -> 1.42D;
        };
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (!hit || !(target instanceof LivingEntity living)) {
            return hit;
        }

        switch (oddityKind()) {
            case LAND_SQUID -> {
                living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0));
            }
            case SAND_SKITTER -> {
                living.addEffect(new MobEffectInstance(MobEffects.POISON, 50, 0));
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 0));
            }
            case ECHO_MITE -> {
                living.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 0));
                living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 45, 0));
            }
            case BOG_HOPPER -> {
                living.addEffect(new MobEffectInstance(MobEffects.POISON, 65, 0));
                living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 60, 0));
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 0));
            }
            case PANTRY_THIEF -> tryStealFood(living);
        }
        return true;
    }

    private void tryStealFood(LivingEntity victim) {
        if (!(victim instanceof Player player) || this.tickCount < nextFoodTheftTick
                || this.random.nextInt(4) != 0) {
            return;
        }

        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack carried = player.getInventory().getItem(slot);
            if (!carried.isEmpty() && carried.isEdible()) {
                carried.shrink(1);
                player.getInventory().setChanged();
                player.displayClientMessage(
                        Component.translatable("message.hollowechoes.pantry_thief_stole_food"), true);
                this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0));
                this.nextFoodTheftTick = this.tickCount + 100;
                return;
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return switch (oddityKind()) {
            case LAND_SQUID -> SoundEvents.SQUID_AMBIENT;
            case SAND_SKITTER -> SoundEvents.SPIDER_AMBIENT;
            case ECHO_MITE -> SoundEvents.SILVERFISH_AMBIENT;
            case BOG_HOPPER -> SoundEvents.FROG_AMBIENT;
            case PANTRY_THIEF -> SoundEvents.RABBIT_AMBIENT;
        };
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return switch (oddityKind()) {
            case LAND_SQUID -> SoundEvents.SQUID_HURT;
            case SAND_SKITTER -> SoundEvents.SPIDER_HURT;
            case ECHO_MITE -> SoundEvents.SILVERFISH_HURT;
            case BOG_HOPPER -> SoundEvents.FROG_HURT;
            case PANTRY_THIEF -> SoundEvents.RABBIT_HURT;
        };
    }

    @Override
    protected SoundEvent getDeathSound() {
        return switch (oddityKind()) {
            case LAND_SQUID -> SoundEvents.SQUID_DEATH;
            case SAND_SKITTER -> SoundEvents.SPIDER_DEATH;
            case ECHO_MITE -> SoundEvents.SILVERFISH_DEATH;
            case BOG_HOPPER -> SoundEvents.FROG_DEATH;
            case PANTRY_THIEF -> SoundEvents.RABBIT_DEATH;
        };
    }

    public static boolean checkSurfaceSpawn(EntityType<? extends Monster> type,
                                            ServerLevelAccessor level, MobSpawnType reason,
                                            BlockPos pos, RandomSource random) {
        return Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }

    public static boolean checkCaveSpawn(EntityType<? extends Monster> type,
                                         ServerLevelAccessor level, MobSpawnType reason,
                                         BlockPos pos, RandomSource random) {
        return pos.getY() <= 48
                && Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }
}
