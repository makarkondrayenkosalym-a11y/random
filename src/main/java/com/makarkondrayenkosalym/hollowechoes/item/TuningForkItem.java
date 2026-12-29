package com.makarkondrayenkosalym.hollowechoes.item;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.makarkondrayenkosalym.hollowechoes.block.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public final class TuningForkItem extends Item {
    private static final int HORIZONTAL_RADIUS = 20;
    private static final int VERTICAL_RADIUS = 14;
    private static final int COOLDOWN_TICKS = 100;
    private static final String MODE_TAG = "HollowEchoesResonanceMode";
    private static final String[] MODES = {
            "message.hollowechoes.fork_mode.ores",
            "message.hollowechoes.fork_mode.treasure",
            "message.hollowechoes.fork_mode.creatures",
            "message.hollowechoes.fork_mode.oddities"
    };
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
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        if (player.isShiftKeyDown()) {
            int nextMode = (stack.getOrCreateTag().getInt(MODE_TAG) + 1) % MODES.length;
            stack.getOrCreateTag().putInt(MODE_TAG, nextMode);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 0.65F, 0.85F + nextMode * 0.25F);
            player.displayClientMessage(Component.translatable(
                    "message.hollowechoes.fork_mode_changed", Component.translatable(MODES[nextMode])
            ).withStyle(ChatFormatting.AQUA), true);
            return InteractionResultHolder.sidedSuccess(stack, false);
        }

        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        int mode = Math.floorMod(stack.getOrCreateTag().getInt(MODE_TAG), MODES.length);
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        BlockPos origin = player.blockPosition();

        if (mode == 2 || mode == 3) {
            Entity target = mode == 2
                    ? findNearestHostile(serverLevel, player)
                    : findNearestOddity(serverLevel, player);
            if (target == null) {
                playSilence(serverLevel, player);
                player.displayClientMessage(Component.translatable(
                        "message.hollowechoes.fork_silent", Component.translatable(MODES[mode]))
                        .withStyle(ChatFormatting.GRAY), true);
            } else {
                double dx = target.getX() - player.getX();
                double dz = target.getZ() - player.getZ();
                double dy = target.getY() - player.getY();
                int distance = (int) Math.round(player.distanceTo(target));
                String resultKey = mode == 2
                        ? "message.hollowechoes.fork_found_mob"
                        : "message.hollowechoes.fork_found_oddity";
                player.displayClientMessage(Component.translatable(
                        resultKey, target.getDisplayName(), distance,
                        Component.translatable(directionName(dx, dz)),
                        Component.translatable(verticalName(dy))
                ).withStyle(mode == 2 ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GOLD), true);
                player.displayClientMessage(Component.translatable(
                        "message.hollowechoes.fork_coordinates",
                        target.blockPosition().getX(), target.blockPosition().getY(),
                        target.blockPosition().getZ()
                ).withStyle(ChatFormatting.GRAY), false);
                if (target instanceof Boat) {
                    serverLevel.sendParticles(ParticleTypes.CLOUD,
                            target.getX(), target.getY() + 0.3D, target.getZ(),
                            12, 0.45D, 0.2D, 0.45D, 0.025D);
                    serverLevel.playSound(null, player.blockPosition(), SoundEvents.SLIME_JUMP,
                            SoundSource.PLAYERS, 0.7F, 0.7F);
                } else {
                    serverLevel.sendParticles(ParticleTypes.SOUL,
                            target.getX(), target.getY() + target.getBbHeight() * 0.6D, target.getZ(),
                            10, 0.25D, 0.35D, 0.25D, 0.025D);
                    serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                            SoundSource.PLAYERS, 0.85F, 1.25F);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, false);
        }

        ResonanceTarget target = findNearestBlock(serverLevel, origin, mode);
        if (target == null) {
            playSilence(serverLevel, player);
            player.displayClientMessage(Component.translatable("message.hollowechoes.fork_silent", Component.translatable(MODES[mode]))
                    .withStyle(ChatFormatting.GRAY), true);
        } else {
            double dx = target.pos().getX() - origin.getX();
            double dy = target.pos().getY() - origin.getY();
            double dz = target.pos().getZ() - origin.getZ();
            int distance = (int) Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz));
            player.displayClientMessage(Component.translatable(
                    "message.hollowechoes.fork_found", Component.translatable(target.nameKey()), distance,
                    Component.translatable(directionName(dx, dz)),
                    Component.translatable(verticalName(dy))
            ).withStyle(ChatFormatting.AQUA), true);
            player.displayClientMessage(Component.translatable(
                    "message.hollowechoes.fork_coordinates",
                    target.pos().getX(), target.pos().getY(), target.pos().getZ()
            ).withStyle(ChatFormatting.GRAY), false);
            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    target.pos().getX() + 0.5D, target.pos().getY() + 0.6D, target.pos().getZ() + 0.5D,
                    8, 0.22D, 0.3D, 0.22D, 0.018D);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 0.85F, Math.max(0.55F, 1.45F - distance / 65.0F));
        }

        serverLevel.sendParticles(ParticleTypes.END_ROD,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                10, 0.3D, 0.35D, 0.3D, 0.025D);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    private static void playSilence(ServerLevel level, Player player) {
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS, 0.45F, 0.55F);
    }

    private static ResonanceTarget findNearestBlock(ServerLevel level, BlockPos origin, int mode) {
        ResonanceTarget best = null;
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

                    BlockState state = level.getBlockState(cursor);
                    String targetName = mode == 0 ? oreName(state) : treasureName(state);
                    if (targetName != null) {
                        bestDistance = distanceSquared;
                        best = new ResonanceTarget(cursor.immutable(), targetName);
                    }
                }
            }
        }
        return best;
    }

    private static String oreName(BlockState state) {
        if (state.is(ModBlocks.ECHO_ORE.get()) || state.is(ModBlocks.DEEPSLATE_ECHO_ORE.get())) {
            return "message.hollowechoes.resonance.echo_ore";
        }
        if (state.is(BlockTags.DIAMOND_ORES)) return "message.hollowechoes.resonance.diamond";
        if (state.is(BlockTags.EMERALD_ORES)) return "message.hollowechoes.resonance.emerald";
        if (state.is(BlockTags.GOLD_ORES)) return "message.hollowechoes.resonance.gold";
        if (state.is(BlockTags.REDSTONE_ORES)) return "message.hollowechoes.resonance.redstone";
        if (state.is(BlockTags.LAPIS_ORES)) return "message.hollowechoes.resonance.lapis";
        if (state.is(BlockTags.IRON_ORES)) return "message.hollowechoes.resonance.iron";
        if (state.is(BlockTags.COPPER_ORES)) return "message.hollowechoes.resonance.copper";
        if (state.is(BlockTags.COAL_ORES)) return "message.hollowechoes.resonance.coal";
        if (state.is(Blocks.ANCIENT_DEBRIS)) return "message.hollowechoes.resonance.ancient_debris";
        if (state.is(Blocks.BUDDING_AMETHYST)) return "message.hollowechoes.resonance.amethyst";
        return null;
    }

    private static String treasureName(BlockState state) {
        if (state.is(Blocks.SPAWNER)) return "message.hollowechoes.resonance.spawner";
        if (state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST)) return "message.hollowechoes.resonance.chest";
        if (state.is(Blocks.BARREL)) return "message.hollowechoes.resonance.barrel";
        if (state.is(Blocks.ENDER_CHEST)) return "message.hollowechoes.resonance.ender_chest";
        return null;
    }

    private static Mob findNearestHostile(ServerLevel level, Player player) {
        AABB search = player.getBoundingBox().inflate(40.0D, 20.0D, 40.0D);
        return level.getEntitiesOfClass(Mob.class, search,
                mob -> mob.isAlive() && mob instanceof Enemy)
                .stream().min((a, b) -> Double.compare(player.distanceToSqr(a), player.distanceToSqr(b)))
                .orElse(null);
    }

    private static Entity findNearestOddity(ServerLevel level, Player player) {
        AABB search = player.getBoundingBox().inflate(40.0D, 20.0D, 40.0D);
        return level.getEntitiesOfClass(Entity.class, search,
                entity -> entity.isAlive() && (entity instanceof Boat || isHollowEchoesEntity(entity)))
                .stream().min((a, b) -> Double.compare(player.distanceToSqr(a), player.distanceToSqr(b)))
                .orElse(null);
    }

    private static boolean isHollowEchoesEntity(Entity entity) {
        var key = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        return key != null && key.getNamespace().equals(HollowEchoes.MOD_ID);
    }

    private static String verticalName(double dy) {
        if (dy > 2.0D) return "direction.hollowechoes.above";
        if (dy < -2.0D) return "direction.hollowechoes.below";
        return "direction.hollowechoes.level";
    }

    private static String directionName(double dx, double dz) {
        if (dx == 0.0D && dz == 0.0D) {
            return "direction.hollowechoes.north";
        }
        int octant = Math.floorMod((int) Math.round(Math.atan2(dz, dx) / (Math.PI / 4.0D)), 8);
        return DIRECTIONS[octant];
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hollowechoes.tuning_fork")
                .withStyle(ChatFormatting.DARK_AQUA));
        tooltip.add(Component.translatable("tooltip.hollowechoes.tuning_fork_modes")
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }

    private record ResonanceTarget(BlockPos pos, String nameKey) {
    }
}
