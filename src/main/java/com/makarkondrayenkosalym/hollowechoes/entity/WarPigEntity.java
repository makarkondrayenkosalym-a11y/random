package com.makarkondrayenkosalym.hollowechoes.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.util.RandomSource;

public final class WarPigEntity extends Pig implements RangedAttackMob {
    private int nextBarricadeTick;
    private int barricadesBuilt;

    public WarPigEntity(EntityType<? extends Pig> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new RangedAttackGoal(this, 1.0D, 42, 18.0F));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.78D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Monster.class, true));
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        if (this.level().isClientSide) {
            return;
        }

        Arrow arrow = new Arrow(this.level(), this);
        double dx = target.getX() - this.getX();
        double dy = target.getY(0.35D) - arrow.getY();
        double dz = target.getZ() - this.getZ();
        arrow.setBaseDamage(3.0D + distanceFactor * 1.4D);
        arrow.setKnockback(1);
        arrow.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.14D, dz, 1.65F, 10.0F);
        this.level().addFreshEntity(arrow);
        this.playSound(SoundEvents.CROSSBOW_SHOOT, 0.85F, 0.65F + this.getRandom().nextFloat() * 0.25F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel serverLevel)
                || this.getTarget() == null || !this.getTarget().isAlive()
                || this.tickCount < this.nextBarricadeTick || this.barricadesBuilt >= 8) {
            return;
        }

        this.nextBarricadeTick = this.tickCount + 100;
        Direction toward = Direction.getNearest(
                this.getTarget().getX() - this.getX(), 0.0D,
                this.getTarget().getZ() - this.getZ());
        BlockPos wallCenter = this.blockPosition().relative(toward, 2);
        Direction side = toward.getClockWise();
        int placed = 0;

        for (int lane = -1; lane <= 1 && this.barricadesBuilt < 8; lane++) {
            BlockPos wallPos = wallCenter.relative(side, lane);
            BlockPos floorPos = wallPos.below();
            if (!serverLevel.hasChunkAt(wallPos) || !serverLevel.isEmptyBlock(wallPos)
                    || !serverLevel.getFluidState(wallPos).isEmpty()
                    || !serverLevel.getBlockState(floorPos).isFaceSturdy(serverLevel, floorPos, Direction.UP)) {
                continue;
            }

            if (serverLevel.setBlock(wallPos, Blocks.OAK_FENCE.defaultBlockState(), 3)) {
                this.barricadesBuilt++;
                placed++;
            }
        }

        if (placed > 0) {
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_FENCE.defaultBlockState()),
                    wallCenter.getX() + 0.5D, wallCenter.getY() + 0.5D, wallCenter.getZ() + 0.5D,
                    8, 0.8D, 0.4D, 0.8D, 0.08D);
            this.playSound(SoundEvents.WOOD_PLACE, 0.8F, 0.85F);
            serverLevel.getPlayers(player -> player.distanceToSqr(wallCenter.getX(), wallCenter.getY(), wallCenter.getZ()) < 20.0D * 20.0D)
                    .forEach(player -> player.displayClientMessage(Component.translatable(
                            "event.hollowechoes.war_pig_builds"), true));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PIG_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PIG_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PIG_DEATH;
    }

    public static boolean checkSpawnRules(EntityType<WarPigEntity> type,
                                          ServerLevelAccessor level,
                                          net.minecraft.world.entity.MobSpawnType reason,
                                          BlockPos pos,
                                          RandomSource random) {
        BlockState ground = level.getBlockState(pos.below());
        return level.getFluidState(pos).isEmpty()
                && (ground.is(Blocks.GRASS_BLOCK) || ground.is(Blocks.DIRT)
                || ground.is(Blocks.COARSE_DIRT) || ground.is(Blocks.PODZOL)
                || ground.is(Blocks.MOSS_BLOCK) || ground.is(Blocks.RED_SAND)
                || ground.is(Blocks.TERRACOTTA) || ground.is(Blocks.STONE));
    }
}
