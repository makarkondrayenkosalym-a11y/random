package com.makarkondrayenkosalym.hollowechoes.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class TyrantChickenEntity extends PathfinderMob {
    private static final int ROAR_INTERVAL = 90;
    private static final int SMASH_INTERVAL = 12;

    public TyrantChickenEntity(EntityType<? extends TyrantChickenEntity> type, Level level) {
        super(type, level);
        this.xpReward = 12;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 72.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.39D)
                .add(Attributes.FOLLOW_RANGE, 36.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.42D, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 22.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !this.isAlive()) {
            return;
        }

        if (this.tickCount % ROAR_INTERVAL == 0) {
            roar();
        }
        if (this.tickCount % SMASH_INTERVAL == 0) {
            smashPath();
        }

        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive() && this.distanceToSqr(target) < 3.0D) {
            this.setAggressive(true);
        }
    }

    private void roar() {
        this.level().playSound(null, this.blockPosition(), SoundEvents.RAVAGER_ROAR,
                SoundSource.HOSTILE, 1.65F, 0.48F + this.level().random.nextFloat() * 0.12F);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                    this.getX(), this.getY() + this.getBbHeight() * 0.72D, this.getZ(),
                    14, 0.65D, 0.5D, 0.65D, 0.02D);
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    this.getX(), this.getY() + 0.15D, this.getZ(),
                    12, 0.45D, 0.08D, 0.45D, 0.04D);
        }
    }

    private void smashPath() {
        if (!(this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel)
                || !serverLevel.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                || this.getTarget() == null) {
            return;
        }

        Vec3 direction = this.getTarget().position().subtract(this.position());
        if (direction.horizontalDistanceSqr() < 0.0001D) {
            return;
        }
        direction = direction.normalize();
        int dx = (int) Math.round(direction.x * 1.35D);
        int dz = (int) Math.round(direction.z * 1.35D);
        if (dx == 0 && dz == 0) {
            dx = direction.x >= 0.0D ? 1 : -1;
        }

        int smashed = 0;
        for (int height = 0; height <= 1 && smashed < 2; height++) {
            BlockPos pos = this.blockPosition().offset(dx, height, dz);
            if (!serverLevel.hasChunkAt(pos)) {
                continue;
            }
            BlockState state = serverLevel.getBlockState(pos);
            float hardness = state.getDestroySpeed(serverLevel, pos);
            if (state.isAir() || !state.getFluidState().isEmpty() || state.hasBlockEntity()
                    || hardness < 0.0F || hardness > 5.0F) {
                continue;
            }
            if (state.is(net.minecraft.world.level.block.Blocks.BEDROCK)
                    || state.is(net.minecraft.world.level.block.Blocks.BARRIER)
                    || state.is(net.minecraft.world.level.block.Blocks.OBSIDIAN)
                    || state.is(net.minecraft.world.level.block.Blocks.CRYING_OBSIDIAN)
                    || state.is(net.minecraft.world.level.block.Blocks.REINFORCED_DEEPSLATE)
                    || state.is(net.minecraft.world.level.block.Blocks.END_PORTAL_FRAME)
                    || state.is(net.minecraft.world.level.block.Blocks.END_PORTAL)
                    || state.is(net.minecraft.world.level.block.Blocks.END_GATEWAY)
                    || state.is(net.minecraft.world.level.block.Blocks.NETHER_PORTAL)
                    || state.is(net.minecraft.world.level.block.Blocks.COMMAND_BLOCK)
                    || state.is(net.minecraft.world.level.block.Blocks.CHAIN_COMMAND_BLOCK)
                    || state.is(net.minecraft.world.level.block.Blocks.REPEATING_COMMAND_BLOCK)
                    || state.is(net.minecraft.world.level.block.Blocks.STRUCTURE_BLOCK)
                    || state.is(net.minecraft.world.level.block.Blocks.JIGSAW)) {
                continue;
            }
            if (serverLevel.destroyBlock(pos, true, this)) {
                smashed++;
            }
        }

        if (smashed > 0) {
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE,
                    SoundSource.HOSTILE, 0.45F, 1.35F);
            serverLevel.sendParticles(ParticleTypes.POOF,
                    this.getX() + dx * 0.5D, this.getY() + 0.6D, this.getZ() + dz * 0.5D,
                    10, 0.35D, 0.35D, 0.35D, 0.04D);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!(target instanceof LivingEntity living)) {
            return false;
        }
        boolean hurt = living.hurt(this.damageSources().mobAttack(this), 12.0F);
        if (hurt) {
            living.knockback(1.75D, this.getX() - living.getX(), this.getZ() - living.getZ());
            this.level().playSound(null, this.blockPosition(), SoundEvents.RAVAGER_ATTACK,
                    SoundSource.HOSTILE, 1.0F, 0.62F);
        }
        return hurt;
    }
}
