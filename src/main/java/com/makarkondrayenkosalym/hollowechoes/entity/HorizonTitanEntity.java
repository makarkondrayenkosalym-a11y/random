package com.makarkondrayenkosalym.hollowechoes.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;

public final class HorizonTitanEntity extends PathfinderMob implements Enemy {
    private static final EntityDataAccessor<Integer> VARIANT =
            SynchedEntityData.defineId(HorizonTitanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> AGGRESSIVE =
            SynchedEntityData.defineId(HorizonTitanEntity.class, EntityDataSerializers.BOOLEAN);

    private double wanderX = 1.0D;
    private double wanderZ = 0.0D;
    private int nextTurnTick = 220;
    private int nextStompTick = 180;
    private int nextBiteTick = 80;
    private int nextRoarTick = 100;
    private int ageTicks;

    public HorizonTitanEntity(EntityType<? extends HorizonTitanEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.xpReward = 180;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 1800.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.10D)
                .add(Attributes.ATTACK_DAMAGE, 24.0D)
                .add(Attributes.ARMOR, 24.0D)
                .add(Attributes.FOLLOW_RANGE, 180.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(VARIANT, 0);
        this.entityData.define(AGGRESSIVE, false);
    }

    public int getVariant() {
        return this.entityData.get(VARIANT);
    }

    public void setVariant(int variant) {
        this.entityData.set(VARIANT, Math.floorMod(variant, 3));
    }

    public boolean isAggressiveMode() {
        return this.entityData.get(AGGRESSIVE);
    }

    public void setAggressiveMode(boolean aggressive) {
        this.entityData.set(AGGRESSIVE, aggressive);
    }

    public void setWanderDirection(double x, double z) {
        double length = Math.max(0.001D, Math.sqrt(x * x + z * z));
        this.wanderX = x / length;
        this.wanderZ = z / length;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel level) || !this.isAlive()) {
            return;
        }

        this.ageTicks++;
        long now = level.getGameTime();

        if (this.tickCount >= this.nextRoarTick) {
            this.nextRoarTick = this.tickCount + 180 + level.random.nextInt(180);
            this.roar(level);
        }

        Player nearest = level.getNearestPlayer(this, 180.0D);
        if (!this.isAggressiveMode() && nearest != null
                && this.distanceToSqr(nearest) <= 58.0D * 58.0D
                && level.random.nextInt(3600) == 0) {
            this.setAggressiveMode(true);
            nearest.displayClientMessage(
                    net.minecraft.network.chat.Component.translatable("event.hollowechoes.titan_noticed_you"), true);
            this.playSound(SoundEvents.ENDER_DRAGON_GROWL, 3.0F, 0.55F);
        }

        if (this.isAggressiveMode()) {
            if (this.getTarget() == null || !this.getTarget().isAlive()
                    || this.distanceToSqr(this.getTarget()) > 180.0D * 180.0D) {
                this.setTarget(nearest);
            }

            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive()) {
                this.moveToward(target.getX(), target.getZ(), 0.22D, level);
                double distance = this.distanceToSqr(target);
                if (distance <= 42.0D * 42.0D && this.tickCount >= this.nextStompTick) {
                    this.nextStompTick = this.tickCount + 180 + level.random.nextInt(80);
                    this.stomp(level);
                }
                if (distance <= 17.0D * 17.0D && this.tickCount >= this.nextBiteTick) {
                    this.nextBiteTick = this.tickCount + 90;
                    this.bite(level, target);
                }
            } else {
                this.setAggressiveMode(false);
                this.setTarget(null);
            }
        } else {
            if (nearest != null && this.distanceToSqr(nearest) < 140.0D * 140.0D) {
                double lookX = nearest.getX() - this.getX();
                double lookZ = nearest.getZ() - this.getZ();
                this.setYHeadRot((float) (Math.atan2(-lookX, lookZ) * (180.0D / Math.PI)));
            }
            if (this.tickCount >= this.nextTurnTick) {
                this.nextTurnTick = this.tickCount + 180 + level.random.nextInt(260);
                double angle = level.random.nextDouble() * Math.PI * 2.0D;
                this.setWanderDirection(Math.cos(angle), Math.sin(angle));
            }
            this.moveToward(this.getX() + this.wanderX * 100.0D,
                    this.getZ() + this.wanderZ * 100.0D, 0.055D, level);

            if (this.ageTicks > 20 * 420 && (nearest == null
                    || this.distanceToSqr(nearest) > 360.0D * 360.0D)) {
                this.discard();
                return;
            }
        }

        if (this.tickCount % 95 == 0) {
            level.sendParticles(ParticleTypes.ASH,
                    this.getX(), this.getY() + 2.0D, this.getZ(),
                    16, 5.0D, 1.2D, 5.0D, 0.012D);
        }

        if (this.ageTicks > 20 * 720) {
            this.discard();
        }
    }

    private void moveToward(double targetX, double targetZ, double speed, ServerLevel level) {
        double dx = targetX - this.getX();
        double dz = targetZ - this.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance < 0.01D) {
            return;
        }

        dx /= distance;
        dz /= distance;
        double nextX = this.getX() + dx * speed;
        double nextZ = this.getZ() + dz * speed;
        this.setPos(nextX, this.getY(), nextZ);
        this.setYRot((float) (Math.atan2(-dx, dz) * (180.0D / Math.PI)));
        this.yRotO = this.getYRot();

        if (this.tickCount % 20 == 0) {
            BlockPos surfaceProbe = BlockPos.containing(nextX, this.getY(), nextZ);
            if (level.hasChunkAt(surfaceProbe)) {
                int surfaceY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        surfaceProbe.getX(), surfaceProbe.getZ());
                double adjustedY = this.getY() + Mth.clamp(surfaceY - this.getY(), -1.0D, 1.0D);
                this.setPos(nextX, adjustedY, nextZ);
            }
        }
    }

    private void roar(ServerLevel level) {
        float pitch = this.getVariant() == 1 ? 0.48F : this.getVariant() == 2 ? 0.62F : 0.55F;
        level.playSound(null, this.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL,
                SoundSource.HOSTILE, 7.0F, pitch);
        level.sendParticles(ParticleTypes.CLOUD,
                this.getX(), this.getY() + 48.0D, this.getZ(),
                30, 8.0D, 5.0D, 8.0D, 0.025D);
        level.sendParticles(ParticleTypes.ASH,
                this.getX(), this.getY() + 15.0D, this.getZ(),
                44, 10.0D, 4.0D, 10.0D, 0.018D);
    }

    private void stomp(ServerLevel level) {
        level.playSound(null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM,
                SoundSource.HOSTILE, 5.0F, 0.42F + level.random.nextFloat() * 0.08F);
        level.sendParticles(ParticleTypes.SONIC_BOOM,
                this.getX(), this.getY() + 1.0D, this.getZ(),
                1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.sendParticles(ParticleTypes.CLOUD,
                this.getX(), this.getY() + 0.5D, this.getZ(),
                75, 22.0D, 1.0D, 22.0D, 0.09D);

        AABB impact = new AABB(this.getX() - 42.0D, this.getY() - 4.0D, this.getZ() - 42.0D,
                this.getX() + 42.0D, this.getY() + 10.0D, this.getZ() + 42.0D);
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, impact,
                candidate -> candidate.isAlive() && candidate.distanceToSqr(this) <= 42.0D * 42.0D)) {
            player.hurt(this.damageSources().mobAttack(this), 18.0F);
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 90, 1));
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
            player.knockback(2.4D, player.getX() - this.getX(), player.getZ() - this.getZ());
            player.setDeltaMovement(player.getDeltaMovement().add(0.0D, 0.55D, 0.0D));
            player.hasImpulse = true;
        }
    }

    private void bite(ServerLevel level, LivingEntity target) {
        target.hurt(this.damageSources().mobAttack(this), 34.0F);
        target.knockback(3.0D, target.getX() - this.getX(), target.getZ() - this.getZ());
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1));
        level.playSound(null, this.blockPosition(), SoundEvents.RAVAGER_ATTACK,
                SoundSource.HOSTILE, 3.0F, 0.45F);
        level.sendParticles(ParticleTypes.CRIT,
                target.getX(), target.getY() + 1.0D, target.getZ(),
                22, 1.0D, 1.0D, 1.0D, 0.1D);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (target instanceof LivingEntity living && this.level() instanceof ServerLevel serverLevel) {
            this.bite(serverLevel, living);
            return true;
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && source.getEntity() instanceof Player player) {
            this.setAggressiveMode(true);
            this.setTarget(player);
        }
        return hurt;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("HorizonVariant", this.getVariant());
        tag.putBoolean("HorizonAggressive", this.isAggressiveMode());
        tag.putDouble("HorizonWanderX", this.wanderX);
        tag.putDouble("HorizonWanderZ", this.wanderZ);
        tag.putInt("HorizonAge", this.ageTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setVariant(tag.getInt("HorizonVariant"));
        this.setAggressiveMode(tag.getBoolean("HorizonAggressive"));
        this.setWanderDirection(tag.getDouble("HorizonWanderX"), tag.getDouble("HorizonWanderZ"));
        this.ageTicks = tag.getInt("HorizonAge");
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENDER_DRAGON_GROWL;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WARDEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WARDEN_DEATH;
    }
}
