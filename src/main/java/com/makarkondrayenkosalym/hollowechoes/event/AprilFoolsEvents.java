package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.makarkondrayenkosalym.hollowechoes.HollowEchoesAchievements;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AprilFoolsEvents {
    private static final String DISCO_UNTIL = "hollowechoes_april_disco_until";
    private static final int EVENT_DURATION = 20 * 120;
    private static final int BOING = 0;
    private static final int CHICKEN_RAIN = 1;
    private static final int MOB_DISCO = 2;
    private static final int POTATO_WEATHER = 3;
    private static final int SUGAR_RUSH = 4;
    private static final int INVERTED_GROVE = 5;
    private static final Map<ServerLevel, DailyState> STATES = new WeakHashMap<>();

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)
                || !level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)
                || level.getGameTime() % 20L != 0L) {
            return;
        }

        DailyState state = STATES.computeIfAbsent(level, ignored -> new DailyState());
        long day = Math.floorDiv(level.getDayTime(), 24_000L);
        long now = level.getGameTime();

        if (state.lastDay == Long.MIN_VALUE) {
            state.lastDay = day;
        } else if (day != state.lastDay) {
            state.lastDay = day;
            if (state.activeEvent < 0 && !level.players().isEmpty() && level.random.nextInt(4) == 0) {
                beginDailyEvent(level, state);
            }
        }

        if (state.activeEvent < 0) {
            return;
        }
        if (now >= state.activeUntil) {
            state.activeEvent = -1;
            for (ServerPlayer player : level.players()) {
                player.displayClientMessage(Component.translatable("event.hollowechoes.april_fools.ends"), false);
            }
            return;
        }

        tickDailyEvent(level, state, now);
    }

    private static void beginDailyEvent(ServerLevel level, DailyState state) {
        state.activeEvent = level.random.nextInt(6);
        state.activeUntil = level.getGameTime() + EVENT_DURATION;
        state.spawnedCount = 0;

        Component name = Component.translatable("event.hollowechoes.april_fools.name." + state.activeEvent);
        Component message = Component.translatable("event.hollowechoes.april_fools.begins", name);
        for (ServerPlayer player : level.players()) {
            player.displayClientMessage(message, false);
            HollowEchoesAchievements.award(player, "april_fools", "prank");
        }

        level.playSound(null, level.players().get(0).blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.AMBIENT, 0.9F, 0.75F + level.random.nextFloat() * 0.5F);
        for (ServerPlayer player : level.players()) {
            level.sendParticles(ParticleTypes.FIREWORK, player.getX(), player.getY() + 1.0D, player.getZ(),
                    12, 0.7D, 0.5D, 0.7D, 0.025D);
        }

        if (state.activeEvent == INVERTED_GROVE) {
            // One or two strange trees per entire event, never replacing existing blocks.
            for (ServerPlayer player : level.players()) {
                if (state.spawnedCount >= 2) {
                    break;
                }
                state.spawnedCount += spawnInvertedTree(level, player);
            }
        }
    }

    private static void tickDailyEvent(ServerLevel level, DailyState state, long now) {
        for (ServerPlayer player : level.players()) {
            switch (state.activeEvent) {
                case BOING -> {
                    if (now % 100L == 0L) {
                        applyGravityHiccup(level, player, 18.0D, 80);
                    }
                }
                case CHICKEN_RAIN -> {
                    if (now % 60L == 0L && state.spawnedCount < 16
                            && spawnChicken(level, player)) {
                        state.spawnedCount++;
                    }
                }
                case MOB_DISCO -> {
                    if (now % 20L == 0L) {
                        markDisco(level, player, 24.0D, 35, 40);
                    }
                }
                case POTATO_WEATHER -> {
                    if (now % 45L == 0L && state.spawnedCount < 14
                            && spawnPotato(level, player)) {
                        state.spawnedCount++;
                    }
                }
                case SUGAR_RUSH -> {
                    if (now % 100L == 0L) {
                        applySugarRush(level, player, 26.0D);
                        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 0));
                        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                                player.getX(), player.getY() + 1.0D, player.getZ(),
                                5, 0.45D, 0.5D, 0.45D, 0.04D);
                    }
                }
                case INVERTED_GROVE -> {
                    if (now % 80L == 0L) {
                        applyGravityHiccup(level, player, 22.0D, 100);
                        level.sendParticles(ParticleTypes.PORTAL,
                                player.getX(), player.getY() + 1.0D, player.getZ(),
                                14, 0.8D, 0.55D, 0.8D, 0.08D);
                    }
                }
                default -> {
                }
            }
        }
    }

    private static int spawnInvertedTree(ServerLevel level, ServerPlayer player) {
        for (int attempt = 0; attempt < 18; attempt++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            int distance = 12 + level.random.nextInt(13);
            int x = player.blockPosition().getX() + (int) Math.round(Math.cos(angle) * distance);
            int z = player.blockPosition().getZ() + (int) Math.round(Math.sin(angle) * distance);
            if (!level.hasChunkAt(new BlockPos(x, player.blockPosition().getY(), z))) {
                continue;
            }

            int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos ground = new BlockPos(x, surfaceY - 1, z);
            BlockState groundState = level.getBlockState(ground);
            if (!(groundState.is(Blocks.GRASS_BLOCK) || groundState.is(Blocks.DIRT)
                    || groundState.is(Blocks.PODZOL) || groundState.is(Blocks.MYCELIUM)
                    || groundState.is(Blocks.MOSS_BLOCK))
                    || player.distanceToSqr(x + 0.5D, surfaceY, z + 0.5D) < 10.0D * 10.0D
                    || surfaceY + 10 >= level.getMaxBuildHeight()) {
                continue;
            }

            boolean clear = true;
            for (int dx = -2; dx <= 2 && clear; dx++) {
                for (int dz = -2; dz <= 2 && clear; dz++) {
                    for (int dy = 0; dy <= 10; dy++) {
                        BlockPos check = new BlockPos(x + dx, surfaceY + dy, z + dz);
                        if (!level.hasChunkAt(check) || !level.isEmptyBlock(check)
                                || !level.getFluidState(check).isEmpty()) {
                            clear = false;
                            break;
                        }
                    }
                }
            }
            if (!clear) {
                continue;
            }

            BlockState log = switch (level.random.nextInt(3)) {
                case 0 -> Blocks.OAK_LOG.defaultBlockState();
                case 1 -> Blocks.BIRCH_LOG.defaultBlockState();
                default -> Blocks.DARK_OAK_LOG.defaultBlockState();
            };
            BlockState leaves = switch (log.getBlock().toString()) {
                case "Block{minecraft:birch_log}" -> Blocks.BIRCH_LEAVES.defaultBlockState();
                case "Block{minecraft:dark_oak_log}" -> Blocks.DARK_OAK_LEAVES.defaultBlockState();
                default -> Blocks.OAK_LEAVES.defaultBlockState();
            };
            leaves = leaves.setValue(LeavesBlock.PERSISTENT, true);

            // The canopy grows at the bottom, while the trunk and root-like branches point skyward.
            for (int dy = 0; dy <= 2; dy++) {
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        int score = dx * dx + dz * dz + (dy - 1) * (dy - 1);
                        if (score <= 5 && (level.random.nextInt(5) != 0 || score <= 2)) {
                            level.setBlock(new BlockPos(x + dx, surfaceY + dy, z + dz), leaves, 3);
                        }
                    }
                }
            }

            for (int y = surfaceY + 2; y <= surfaceY + 8; y++) {
                level.setBlock(new BlockPos(x, y, z), log, 3);
            }

            BlockPos root = new BlockPos(x, surfaceY + 8, z);
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockState sidewaysLog = log.setValue(RotatedPillarBlock.AXIS, direction.getAxis());
                level.setBlock(root.relative(direction), sidewaysLog, 3);
                if (level.random.nextBoolean()) {
                    level.setBlock(root.relative(direction, 2), sidewaysLog, 3);
                }
            }
            level.setBlock(root.above(), log, 3);
            level.setBlock(root.above(2), log, 3);

            level.sendParticles(ParticleTypes.PORTAL, x + 0.5D, surfaceY + 4.0D, z + 0.5D,
                    45, 2.1D, 3.0D, 2.1D, 0.12D);
            level.sendParticles(ParticleTypes.END_ROD, x + 0.5D, surfaceY + 8.0D, z + 0.5D,
                    10, 0.65D, 0.45D, 0.65D, 0.025D);
            level.playSound(null, new BlockPos(x, surfaceY, z), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.AMBIENT, 0.9F, 0.55F + level.random.nextFloat() * 0.25F);
            for (ServerPlayer viewer : level.getPlayers(p ->
                    p.distanceToSqr(x + 0.5D, surfaceY, z + 0.5D) < 40.0D * 40.0D)) {
                viewer.displayClientMessage(Component.translatable("event.hollowechoes.april_fools.inverted_tree"),
                        true);
            }
            return 1;
        }
        return 0;
    }

    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level) || entity.isFallFlying()
                || entity.isPassenger()) {
            return;
        }

        DailyState state = STATES.get(level);
        if (state == null || state.activeEvent != BOING || level.getGameTime() >= state.activeUntil
                || event.getDistance() < 2.5F) {
            return;
        }

        event.setDamageMultiplier(0.0F);
        double bounce = Math.max(0.72D, Math.min(1.65D, 0.45D + event.getDistance() * 0.105D));
        entity.setDeltaMovement(entity.getDeltaMovement().x * 0.85D, bounce,
                entity.getDeltaMovement().z * 0.85D);
        entity.hasImpulse = true;
        level.sendParticles(ParticleTypes.CLOUD, entity.getX(), entity.getY() + 0.08D, entity.getZ(),
                9, 0.35D, 0.08D, 0.35D, 0.025D);
        level.playSound(null, entity.blockPosition(), SoundEvents.SLIME_BLOCK_FALL,
                SoundSource.NEUTRAL, 0.65F, 0.85F + level.random.nextFloat() * 0.45F);

        if (entity instanceof ServerPlayer player) {
            HollowEchoesAchievements.award(player, "april_fools", "prank");
        }
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide
                || mob.tickCount % 8 != 0) {
            return;
        }

        long until = mob.getPersistentData().getLong(DISCO_UNTIL);
        if (until <= 0L) {
            return;
        }

        if (mob.level().getGameTime() > until) {
            mob.getPersistentData().remove(DISCO_UNTIL);
            return;
        }

        mob.setYRot(mob.getYRot() + 45.0F);
        if (mob.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.NOTE, mob.getX(), mob.getY() + mob.getBbHeight() * 0.65D,
                    mob.getZ(), 1, 0.25D, 0.12D, 0.25D, 0.0D);
        }
    }

    public static void usePrankBox(ServerLevel level, ServerPlayer player) {
        HollowEchoesAchievements.award(player, "april_fools", "prank");
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS, 0.9F, 1.0F + level.random.nextFloat() * 0.6F);

        int prank = level.random.nextInt(6);
        switch (prank) {
            case 0 -> {
                int count = 0;
                for (int i = 0; i < 8; i++) {
                    if (spawnChicken(level, player)) {
                        count++;
                    }
                }
                player.displayClientMessage(Component.translatable(
                        "message.hollowechoes.april_box.chickens", count), true);
            }
            case 1 -> {
                int count = 0;
                for (int i = 0; i < 12; i++) {
                    if (spawnPotato(level, player)) {
                        count++;
                    }
                }
                player.displayClientMessage(Component.translatable(
                        "message.hollowechoes.april_box.potatoes", count), true);
            }
            case 2 -> {
                int count = markDisco(level, player, 22.0D, 45, 20);
                player.displayClientMessage(Component.translatable(
                        "message.hollowechoes.april_box.disco", count), true);
            }
            case 3 -> {
                int count = glowParty(level, player, 22.0D);
                player.displayClientMessage(Component.translatable(
                        "message.hollowechoes.april_box.glow", count), true);
            }
            case 4 -> {
                int count = applyGravityHiccup(level, player, 15.0D, 20 * 8);
                player.displayClientMessage(Component.translatable(
                        "message.hollowechoes.april_box.gravity", count), true);
            }
            case 5 -> {
                int count = applySugarRush(level, player, 24.0D);
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 8, 1));
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 20 * 8, 1));
                player.displayClientMessage(Component.translatable(
                        "message.hollowechoes.april_box.sugar", count), true);
            }
            default -> {
            }
        }

        level.sendParticles(ParticleTypes.FIREWORK, player.getX(), player.getY() + 1.0D,
                player.getZ(), 24, 0.7D, 0.55D, 0.7D, 0.035D);
    }

    private static boolean spawnChicken(ServerLevel level, ServerPlayer player) {
        if (level.getEntitiesOfClass(Chicken.class, player.getBoundingBox().inflate(24.0D),
                Chicken::isAlive).size() >= 22) {
            return false;
        }

        for (int attempt = 0; attempt < 8; attempt++) {
            int x = player.blockPosition().getX() + level.random.nextInt(17) - 8;
            int z = player.blockPosition().getZ() + level.random.nextInt(17) - 8;
            if (!level.hasChunkAt(new BlockPos(x, player.blockPosition().getY(), z))) {
                continue;
            }

            int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            int y = surfaceY + 2 + level.random.nextInt(4);
            BlockPos spawnPos = new BlockPos(x, y, z);
            if (!level.hasChunkAt(spawnPos) || !level.getBlockState(spawnPos).isAir()
                    || !level.getBlockState(spawnPos.above()).isAir()) {
                continue;
            }

            Chicken chicken = EntityType.CHICKEN.create(level);
            if (chicken == null) {
                return false;
            }
            chicken.moveTo(x + 0.5D, y, z + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
            if (!level.noCollision(chicken)) {
                continue;
            }
            chicken.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 8, 0));
            level.addFreshEntity(chicken);
            level.sendParticles(ParticleTypes.CLOUD, chicken.getX(), chicken.getY() + 0.2D,
                    chicken.getZ(), 4, 0.2D, 0.15D, 0.2D, 0.025D);
            return true;
        }
        return false;
    }

    private static boolean spawnPotato(ServerLevel level, ServerPlayer player) {
        if (level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(24.0D),
                ItemEntity::isAlive).size() >= 24) {
            return false;
        }
        int x = player.blockPosition().getX() + level.random.nextInt(13) - 6;
        int z = player.blockPosition().getZ() + level.random.nextInt(13) - 6;
        if (!level.hasChunkAt(new BlockPos(x, player.blockPosition().getY(), z))) {
            return false;
        }

        int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        int y = surfaceY + 5;
        BlockPos spawnPos = new BlockPos(x, y, z);
        if (!level.hasChunkAt(spawnPos)) {
            return false;
        }

        ItemEntity potato = new ItemEntity(level, x + 0.5D, y, z + 0.5D,
                new ItemStack(Items.BAKED_POTATO, 1));
        potato.setDefaultPickUpDelay();
        potato.setDeltaMovement((level.random.nextDouble() - 0.5D) * 0.12D,
                -0.02D, (level.random.nextDouble() - 0.5D) * 0.12D);
        return level.addFreshEntity(potato);
    }

    private static int markDisco(ServerLevel level, ServerPlayer player, double radius,
                                 int durationTicks, int maxMobs) {
        int count = 0;
        for (Mob mob : level.getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(radius), Mob::isAlive)) {
            if (count >= maxMobs) {
                break;
            }
            mob.getPersistentData().putLong(DISCO_UNTIL, level.getGameTime() + durationTicks);
            count++;
        }
        return count;
    }

    private static int glowParty(ServerLevel level, ServerPlayer player, double radius) {
        int count = 0;
        for (Mob mob : level.getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(radius), Mob::isAlive)) {
            if (count >= 40) {
                break;
            }
            mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 8, 0));
            count++;
        }
        return count;
    }

    private static int applyGravityHiccup(ServerLevel level, ServerPlayer player,
                                           double radius, int durationTicks) {
        int count = 0;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(radius), LivingEntity::isAlive)) {
            entity.addEffect(new MobEffectInstance(MobEffects.JUMP, durationTicks, 1));
            entity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, durationTicks, 0));
            count++;
        }
        return count;
    }

    private static int applySugarRush(ServerLevel level, ServerPlayer player, double radius) {
        int count = 0;
        for (Mob mob : level.getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(radius), Mob::isAlive)) {
            mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 8, 1));
            mob.addEffect(new MobEffectInstance(MobEffects.JUMP, 20 * 8, 1));
            count++;
        }
        return count;
    }

    private static final class DailyState {
        private long lastDay = Long.MIN_VALUE;
        private long activeUntil;
        private int activeEvent = -1;
        private int spawnedCount;
    }

    private AprilFoolsEvents() {
    }
}
