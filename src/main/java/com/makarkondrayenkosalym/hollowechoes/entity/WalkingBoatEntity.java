package com.makarkondrayenkosalym.hollowechoes.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import com.makarkondrayenkosalym.hollowechoes.HollowEchoesAchievements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;

public final class WalkingBoatEntity extends PathfinderMob {
    private int nextHopTick;

    public WalkingBoatEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 4;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 18.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.FOLLOW_RANGE, 18.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.12D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Player.class, 9.0F, 1.15D, 1.38D));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.72D));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.tickCount % 40 == 0
                && this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            for (ServerPlayer player : serverLevel.getPlayers(candidate ->
                    candidate.distanceToSqr(this) < 12.0D * 12.0D)) {
                if (!player.getPersistentData().getBoolean("hollowechoes_walking_boat_seen")) {
                    player.getPersistentData().putBoolean("hollowechoes_walking_boat_seen", true);
                    HollowEchoesAchievements.award(player, "first_walking_boat", "discovered");
                }
            }
        }
        if (this.level().isClientSide || !this.onGround() || this.tickCount < this.nextHopTick
                || this.isInWaterOrBubble()) {
            return;
        }

        this.nextHopTick = this.tickCount + 58 + this.getRandom().nextInt(64);
        double x = (this.getRandom().nextDouble() - 0.5D) * 0.22D;
        double z = (this.getRandom().nextDouble() - 0.5D) * 0.22D;
        if (this.getTarget() != null) {
            x += (this.getX() - this.getTarget().getX()) * 0.035D;
            z += (this.getZ() - this.getTarget().getZ()) * 0.035D;
        }
        this.setDeltaMovement(this.getDeltaMovement().add(x, 0.56D, z));
        this.hasImpulse = true;

        if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    this.getX(), this.getY() + 0.08D, this.getZ(),
                    5, 0.45D, 0.08D, 0.45D, 0.02D);
        }
        this.playSound(SoundEvents.SLIME_JUMP, 0.65F, 0.55F + this.getRandom().nextFloat() * 0.2F);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.3D, 0.0D));
        }
        return hurt;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WOOD_STEP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WOOD_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOOD_BREAK;
    }

    public static boolean checkSpawnRules(EntityType<WalkingBoatEntity> type,
                                          ServerLevelAccessor level,
                                          net.minecraft.world.entity.MobSpawnType reason,
                                          BlockPos pos,
                                          RandomSource random) {
        BlockState ground = level.getBlockState(pos.below());
        return level.getFluidState(pos).isEmpty()
                && (ground.is(Blocks.SAND) || ground.is(Blocks.RED_SAND)
                || ground.is(Blocks.GRAVEL) || ground.is(Blocks.GRASS_BLOCK)
                || ground.is(Blocks.COARSE_DIRT) || ground.is(Blocks.PODZOL)
                || ground.is(Blocks.STONE) || ground.is(Blocks.ANDESITE));
    }
}
