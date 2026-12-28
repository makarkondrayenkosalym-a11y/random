package com.makarkondrayenkosalym.hollowechoes.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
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
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.MobSpawnType;

public abstract class OddityMonster extends Monster {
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
        this.goalSelector.addGoal(1, new LeapAtTargetGoal(this,
                oddityKind() == OddityKind.SAND_SKITTER ? 0.48F : 0.34F));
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
        };
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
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
            }
        }
        return hit;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return switch (oddityKind()) {
            case LAND_SQUID -> SoundEvents.SQUID_AMBIENT;
            case SAND_SKITTER -> SoundEvents.SPIDER_AMBIENT;
            case ECHO_MITE -> SoundEvents.SILVERFISH_AMBIENT;
        };
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return switch (oddityKind()) {
            case LAND_SQUID -> SoundEvents.SQUID_HURT;
            case SAND_SKITTER -> SoundEvents.SPIDER_HURT;
            case ECHO_MITE -> SoundEvents.SILVERFISH_HURT;
        };
    }

    @Override
    protected SoundEvent getDeathSound() {
        return switch (oddityKind()) {
            case LAND_SQUID -> SoundEvents.SQUID_DEATH;
            case SAND_SKITTER -> SoundEvents.SPIDER_DEATH;
            case ECHO_MITE -> SoundEvents.SILVERFISH_DEATH;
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
