package com.makarkondrayenkosalym.hollowechoes.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public final class BouncecapBlock extends BushBlock {
    public BouncecapBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.DIRT) || state.is(Blocks.MYCELIUM)
                || state.is(Blocks.MOSS_BLOCK) || super.mayPlaceOn(state, level, pos);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !(entity instanceof LivingEntity living)
                || !living.isAlive() || !entity.onGround() || entity.tickCount % 8 != 0) {
            return;
        }

        entity.setDeltaMovement(entity.getDeltaMovement().x * 1.08D, 0.88D,
                entity.getDeltaMovement().z * 1.08D);
        entity.hasImpulse = true;
        living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 45, 0));
        level.playSound(null, pos, SoundEvents.SLIME_BLOCK_FALL,
                SoundSource.BLOCKS, 0.85F, 0.75F + level.random.nextFloat() * 0.35F);
    }
}
