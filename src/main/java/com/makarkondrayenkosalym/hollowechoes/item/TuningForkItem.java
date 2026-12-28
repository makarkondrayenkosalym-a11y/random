package com.makarkondrayenkosalym.hollowechoes.item;

import com.makarkondrayenkosalym.hollowechoes.block.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;

public final class TuningForkItem extends Item {
    private static final int HORIZONTAL_RADIUS = 18;
    private static final int VERTICAL_RADIUS = 12;
    private static final int COOLDOWN_TICKS = 100;
    private static final String[] DIRECTIONS = {
            "direction.hollowechoes.east", "direction.hollowechoes.south_east",
            "direction.hollowechoes.south", "direction.hollowechoes.south_west",
            "direction.hollowechoes.west", "direction.hollowechoes.north_west",
            "direction.hollowechoes.north", "direction.hollowechoes.north_east"
    };

    public TuningForkItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            BlockPos origin = player.blockPosition();
            BlockPos target = findNearestOre(level, origin);
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);

            if (target == null) {
                serverLevel.playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,
                        net.minecraft.sounds.SoundSource.PLAYERS, 0.55F, 0.65F);
                player.displayClientMessage(Component.translatable("message.hollowechoes.no_echo")
                        .withStyle(ChatFormatting.GRAY), true);
            } else {
                double dx = target.getX() - origin.getX();
                double dy = target.getY() - origin.getY();
                double dz = target.getZ() - origin.getZ();
                int distance = (int) Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz));
                String direction = directionName(dx, dz);

                serverLevel.playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,
                        net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 1.15F);
                serverLevel.sendParticles(ParticleTypes.END_ROD,
                        player.getX(), player.getY() + 1.0D, player.getZ(),
                        12, 0.38D, 0.42D, 0.38D, 0.025D);
                player.displayClientMessage(Component.translatable(
                        "message.hollowechoes.echo_found", distance, Component.translatable(direction)
                ).withStyle(ChatFormatting.AQUA), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static BlockPos findNearestOre(Level level, BlockPos origin) {
        BlockPos bestPos = null;
        double bestDistance = Double.MAX_VALUE;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int x = -HORIZONTAL_RADIUS; x <= HORIZONTAL_RADIUS; x++) {
            for (int y = -VERTICAL_RADIUS; y <= VERTICAL_RADIUS; y++) {
                for (int z = -HORIZONTAL_RADIUS; z <= HORIZONTAL_RADIUS; z++) {
                    double distanceSquared = (double) x * x + (double) y * y + (double) z * z;
                    if (distanceSquared == 0.0D || distanceSquared >= bestDistance) {
                        continue;
                    }
                    cursor.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
                    if (!level.hasChunkAt(cursor)) {
                        continue;
                    }
                    if (isResonantOre(level.getBlockState(cursor))) {
                        bestDistance = distanceSquared;
                        bestPos = cursor.immutable();
                    }
                }
            }
        }
        return bestPos;
    }

    private static boolean isResonantOre(BlockState state) {
        return state.is(ModBlocks.ECHO_ORE.get())
                || state.is(ModBlocks.DEEPSLATE_ECHO_ORE.get())
                || state.is(BlockTags.COAL_ORES)
                || state.is(BlockTags.IRON_ORES)
                || state.is(BlockTags.COPPER_ORES)
                || state.is(BlockTags.GOLD_ORES)
                || state.is(BlockTags.REDSTONE_ORES)
                || state.is(BlockTags.LAPIS_ORES)
                || state.is(BlockTags.DIAMOND_ORES)
                || state.is(BlockTags.EMERALD_ORES);
    }

    private static String directionName(double dx, double dz) {
        if (dx == 0.0D && dz == 0.0D) {
            return "direction.hollowechoes.north";
        }
        int octant = Math.floorMod((int) Math.round(Math.atan2(dz, dx) / (Math.PI / 4.0D)), 8);
        return DIRECTIONS[octant];
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, java.util.List<Component> tooltip,
                                net.minecraft.world.item.TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hollowechoes.tuning_fork")
                .withStyle(ChatFormatting.DARK_AQUA));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
