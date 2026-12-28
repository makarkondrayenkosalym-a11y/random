package com.makarkondrayenkosalym.hollowechoes.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public final class WildHerbBlock extends FlowerBlock {
    private final boolean acceptsSand;

    public WildHerbBlock(MobEffect touchEffect, int effectSeconds, boolean acceptsSand,
                         BlockBehaviour.Properties properties) {
        super(touchEffect, effectSeconds, properties);
        this.acceptsSand = acceptsSand;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(state, level, pos)
                || (acceptsSand && (state.is(Blocks.SAND) || state.is(Blocks.RED_SAND)));
    }
}
