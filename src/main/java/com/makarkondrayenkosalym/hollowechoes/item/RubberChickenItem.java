package com.makarkondrayenkosalym.hollowechoes.item;

import com.makarkondrayenkosalym.hollowechoes.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class RubberChickenItem extends Item {
    private static final int CHICKENS_PER_SQUEAK = 20;
    private static final int MAX_NEARBY_CHICKENS = 64;
    private static final int COOLDOWN_TICKS = 20 * 90;

    public RubberChickenItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            AABB nearbyArea = player.getBoundingBox().inflate(32.0D, 12.0D, 32.0D);
            int nearbyCount = serverLevel.getEntitiesOfClass(Chicken.class, nearbyArea, Chicken::isAlive).size();
            int allowance = Math.max(0, MAX_NEARBY_CHICKENS - nearbyCount);
            int toSpawn = Math.min(CHICKENS_PER_SQUEAK, allowance);
            int spawned = 0;

            for (int i = 0; i < toSpawn; i++) {
                BlockPos spawnPos = findSafeGround(serverLevel, player.blockPosition());
                if (spawnPos == null) {
                    break;
                }

                Chicken chicken = EntityType.CHICKEN.create(serverLevel);
                if (chicken == null) {
                    continue;
                }

                chicken.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D,
                        serverLevel.random.nextFloat() * 360.0F, 0.0F);
                chicken.setDeltaMovement(
                        (serverLevel.random.nextDouble() - 0.5D) * 0.34D,
                        0.16D + serverLevel.random.nextDouble() * 0.18D,
                        (serverLevel.random.nextDouble() - 0.5D) * 0.34D);
                if (serverLevel.addFreshEntity(chicken)) {
                    chicken.getNavigation().moveTo(player, 1.28D);
                    spawned++;
                }
            }

            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            serverLevel.playSound(null, player.blockPosition(), ModSounds.RUBBER_CHICKEN_SQUEAK.get(),
                    SoundSource.PLAYERS, 1.25F, 0.92F + serverLevel.random.nextFloat() * 0.16F);
            serverLevel.sendParticles(ParticleTypes.NOTE,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    12, 0.35D, 0.35D, 0.35D, 0.8D);

            player.displayClientMessage(Component.translatable(
                    spawned == 20 ? "message.hollowechoes.rubber_chicken_parade"
                            : "message.hollowechoes.rubber_chicken_limited", spawned
            ).withStyle(ChatFormatting.YELLOW), true);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static BlockPos findSafeGround(ServerLevel level, BlockPos center) {
        for (int attempt = 0; attempt < 18; attempt++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            int radius = 3 + level.random.nextInt(8);
            int x = center.getX() + (int) Math.round(Math.cos(angle) * radius);
            int z = center.getZ() + (int) Math.round(Math.sin(angle) * radius);
            if (!level.hasChunkAt(new BlockPos(x, center.getY(), z))) {
                continue;
            }

            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos feet = new BlockPos(x, y, z);
            if (y < level.getMinBuildHeight() + 1 || y >= level.getMaxBuildHeight() - 2
                    || !level.isEmptyBlock(feet) || !level.isEmptyBlock(feet.above())
                    || !level.getBlockState(feet.below()).isFaceSturdy(level, feet.below(), net.minecraft.core.Direction.UP)) {
                continue;
            }
            return feet;
        }
        return null;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hollowechoes.rubber_chicken")
                .withStyle(ChatFormatting.GOLD));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
