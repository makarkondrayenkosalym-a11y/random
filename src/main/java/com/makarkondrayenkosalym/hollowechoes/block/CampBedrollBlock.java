package com.makarkondrayenkosalym.hollowechoes.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Optional;

public final class CampBedrollBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D);

    public CampBedrollBlock(BlockBehaviour.Properties properties) {
        super(properties);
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
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }

        Optional<Vec3> safeSpawn = getRespawnPosition(state, EntityType.PLAYER,
                level, pos, player.getYRot(), player);
        if (safeSpawn.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.hollowechoes.bedroll_blocked"), true);
            return InteractionResult.FAIL;
        }

        // The block itself supplies the exact spawn location through Forge's respawn hook.
        // This keeps the spawn point tied to the bedroll, rather than to an arbitrary air block.
        serverPlayer.setRespawnPosition(level.dimension(), pos, player.getYRot(), false, true);
        player.displayClientMessage(Component.translatable("message.hollowechoes.camp_set"), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public Optional<Vec3> getRespawnPosition(BlockState state, EntityType<?> type,
                                             LevelReader levelReader, BlockPos pos,
                                             float orientation, LivingEntity entity) {
        BlockPos feetSpace = pos.above();
        BlockPos headSpace = feetSpace.above();
        if (!levelReader.getBlockState(feetSpace).getCollisionShape(levelReader, feetSpace).isEmpty()
                || !levelReader.getBlockState(headSpace).getCollisionShape(levelReader, headSpace).isEmpty()) {
            return Optional.empty();
        }

        // The bedroll is only two pixels high, so spawn just above its fabric surface.
        return Optional.of(new Vec3(pos.getX() + 0.5D, pos.getY() + 0.135D, pos.getZ() + 0.5D));
    }
}
