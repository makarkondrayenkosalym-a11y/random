package com.makarkondrayenkosalym.hollowechoes.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class CampLanternBlock extends Block {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final int BURN_TIME_TICKS = 20 * 60 * 5;
    private static final VoxelShape SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 12.0D, 13.0D);

    public CampLanternBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                        CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (state.getValue(LIT)) {
            player.displayClientMessage(Component.translatable("message.hollowechoes.lantern_already_lit"), true);
            return InteractionResult.CONSUME;
        }

        ItemStack fuel = player.getItemInHand(hand);
        if (!fuel.is(Items.COAL) && !fuel.is(Items.CHARCOAL)) {
            player.displayClientMessage(Component.translatable("message.hollowechoes.lantern_needs_fuel"), true);
            return InteractionResult.FAIL;
        }

        if (!player.getAbilities().instabuild) {
            fuel.shrink(1);
        }

        level.setBlock(pos, state.setValue(LIT, true), 3);
        level.scheduleTick(pos, this, BURN_TIME_TICKS);
        player.displayClientMessage(Component.translatable("message.hollowechoes.lantern_lit"), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT)) {
            level.setBlock(pos, state.setValue(LIT, false), 3);
            level.levelEvent(1009, pos, 0);
        }
    }
}
