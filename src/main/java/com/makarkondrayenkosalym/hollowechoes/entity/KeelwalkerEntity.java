package com.makarkondrayenkosalym.hollowechoes.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.AABB;

public final class KeelwalkerEntity extends Monster {
    private static final double DECK_CRASH_RANGE = 4.4D;
    private static final int DECK_CRASH_COOLDOWN = 100;
    private int nextDeckCrashTick;
    private boolean rageTriggered;
    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.hollowechoes.keelwalker"),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);

    public KeelwalkerEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 28;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 58.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.235D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.ARMOR, 7.0D)
                .add(Attributes.FOLLOW_RANGE, 36.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.58D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.12D, true));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.62D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 20.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.bossEvent.setProgress(Math.max(0.0F, this.getHealth() / this.getMaxHealth()));
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide) {
            return;
        }

        if (this.isOnGround() && this.tickCount % 8 == 0
                && this.getDeltaMovement().horizontalDistanceSqr() > 0.012D
                && this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    this.getX(), this.getY() + 0.08D, this.getZ(),
                    2, 0.45D, 0.05D, 0.45D, 0.015D);
        }

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || !this.isOnGround()
                || this.tickCount < this.nextDeckCrashTick
                || this.distanceToSqr(target) > DECK_CRASH_RANGE * DECK_CRASH_RANGE) {
            return;
        }

        this.nextDeckCrashTick = this.tickCount + DECK_CRASH_COOLDOWN;
        performDeckCrash();
    }

    private void performDeckCrash() {
        this.level().playSound(null, this.blockPosition(), SoundEvents.RAVAGER_ROAR,
                SoundSource.HOSTILE, 1.2F, 0.72F);

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SPLASH,
                    this.getX(), this.getY() + 0.25D, this.getZ(),
                    34, 1.6D, 0.12D, 1.6D, 0.16D);
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    this.getX(), this.getY() + 0.2D, this.getZ(),
                    20, 1.3D, 0.15D, 1.3D, 0.055D);
        }

        AABB impactArea = this.getBoundingBox().inflate(3.2D, 0.8D, 3.2D);
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, impactArea,
                entity -> entity.isAlive() && entity != this && !entity.isAlliedTo(this))) {
            if (victim.distanceToSqr(this) > 24.0D) {
                continue;
            }

            victim.hurt(this.damageSources().mobAttack(this), this.rageTriggered ? 8.0F : 6.0F);
            victim.knockback(1.05D, victim.getX() - this.getX(), victim.getZ() - this.getZ());
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 0));
        }

        this.playSound(SoundEvents.GENERIC_EXPLODE, 0.38F, 0.62F);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0));
            living.knockback(0.55D, living.getX() - this.getX(), living.getZ() - this.getZ());
        }
        return hit;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean damaged = super.hurt(source, amount);
        if (damaged && !this.rageTriggered && this.getHealth() > 0.0F
                && this.getHealth() <= this.getMaxHealth() * 0.5F) {
            this.rageTriggered = true;
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 18, 0));
            this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 5, 0));
            this.playSound(SoundEvents.RAVAGER_ROAR, 1.35F, 0.55F);
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SOUL,
                        this.getX(), this.getY() + 1.0D, this.getZ(),
                        26, 1.0D, 0.8D, 1.0D, 0.08D);
                serverLevel.getPlayers(player -> player.distanceToSqr(this) < 30.0D * 30.0D)
                        .forEach(player -> player.displayClientMessage(
                                Component.translatable("event.hollowechoes.keelwalker_enraged"), true));
            }
        }
        return damaged;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        this.playSound(SoundEvents.RAVAGER_STEP, 0.72F, 0.72F);
    }

    public static boolean checkSpawnRules(EntityType<? extends Monster> type,
                                          ServerLevelAccessor level,
                                          MobSpawnType reason,
                                          BlockPos pos,
                                          RandomSource random) {
        if (pos.getY() < 58 || pos.getY() > 110) {
            return false;
        }

        BlockState ground = level.getBlockState(pos.below());
        boolean coastalGround = ground.is(Blocks.SAND)
                || ground.is(Blocks.RED_SAND)
                || ground.is(Blocks.GRAVEL)
                || ground.is(Blocks.STONE)
                || ground.is(Blocks.COBBLESTONE)
                || ground.is(Blocks.GRASS_BLOCK)
                || ground.is(Blocks.COARSE_DIRT);

        return coastalGround
                && Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }
}
