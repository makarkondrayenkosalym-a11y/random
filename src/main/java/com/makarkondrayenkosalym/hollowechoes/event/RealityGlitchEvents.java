package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Short, server-wide reality failures. They are disruptive but never delete items,
 * replace terrain, or force-load chunks.
 */
@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RealityGlitchEvents {
    private static final int DURATION = 20 * 30;
    private static final Map<ServerLevel, GlitchState> STATES = new WeakHashMap<>();

    private static final int HOTBAR_ROULETTE = 0;
    private static final int GRAVITY_SNEEZE = 1;
    private static final int ITEM_UPRISING = 2;
    private static final int FLOOR_TRAMPOLINE = 3;
    private static final int BLOCK_ECHO = 4;
    private static final int MOB_BLACKOUT = 5;
    private static final int CAMERA_SPIN = 6;
    private static final int SIDEWAYS_GRAVITY = 7;
    private static final int METEOR_PARTY = 8;
    private static final int CHEST_GOSSIP = 9;
    private static final int WORLD_WHISPERS = 10;
    private static final int BLOCK_CHOIR = 11;
    private static final int FAKE_FOOTSTEPS = 12;

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)
                || !level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)
                || level.getGameTime() % 20L != 0L) {
            return;
        }

        GlitchState state = STATES.computeIfAbsent(level, ignored -> new GlitchState());
        long now = level.getGameTime();
        if (state.active < 0) {
            if (state.nextStart < 0L) {
                state.nextStart = now + 20L * (15L + level.random.nextInt(16));
            }
            if (now >= state.nextStart && !level.players().isEmpty()) {
                begin(level, state, now);
            }
            return;
        }

        if (now >= state.until) {
            end(level, state);
            state.nextStart = now + 20L * (18L + level.random.nextInt(28));
            return;
        }

        tickGlitch(level, state, now);
    }

    private static void begin(ServerLevel level, GlitchState state, long now) {
        state.active = level.random.nextInt(13);
        state.until = now + DURATION;
        state.pulse = 0;

        Component name = Component.translatable("event.hollowechoes.reality_glitch.name." + state.active);
        for (ServerPlayer player : level.players()) {
            player.displayClientMessage(Component.translatable(
                    "event.hollowechoes.reality_glitch.begins", name), false);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    18, 0.65D, 0.55D, 0.65D, 0.08D);
        }

        ServerPlayer first = level.players().get(0);
        level.playSound(null, first.blockPosition(), SoundEvents.RESPAWN_ANCHOR_CHARGE,
                SoundSource.AMBIENT, 0.85F, 0.45F + level.random.nextFloat() * 0.45F);
    }

    private static void end(ServerLevel level, GlitchState state) {
        for (ServerPlayer player : level.players()) {
            player.displayClientMessage(Component.translatable(
                    "event.hollowechoes.reality_glitch.ends"), false);
            level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0D,
                    player.getZ(), 8, 0.35D, 0.4D, 0.35D, 0.025D);
        }
        state.active = -1;
        state.until = 0L;
    }

    private static void tickGlitch(ServerLevel level, GlitchState state, long now) {
        state.pulse++;
        for (ServerPlayer player : level.players()) {
            switch (state.active) {
                case HOTBAR_ROULETTE -> {
                    if (state.pulse % 5 == 0) {
                        shuffleHotbar(level, player);
                    }
                }
                case GRAVITY_SNEEZE -> {
                    if (state.pulse % 3 == 0) {
                        player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 14, 0, true, false));
                        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 65, 0, true, false));
                        level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.15D,
                                player.getZ(), 6, 0.28D, 0.12D, 0.28D, 0.025D);
                    }
                }
                case ITEM_UPRISING -> {
                    if (state.pulse % 2 == 0) {
                        flingNearbyItems(level, player);
                    }
                }
                case FLOOR_TRAMPOLINE -> {
                    if (state.pulse % 4 == 0 && player.onGround()) {
                        bounceFromFloor(level, player);
                    }
                }
                case BLOCK_ECHO -> {
                    if (state.pulse % 2 == 0) {
                        makeBlocksEcho(level, player);
                    }
                }
                case MOB_BLACKOUT -> {
                    if (state.pulse % 3 == 0) {
                        scrambleNearbyMobs(level, player);
                    }
                }
                case CAMERA_SPIN -> {
                    if (state.pulse % 2 == 0) {
                        player.setYRot(player.getYRot() + 95.0F);
                        player.setYHeadRot(player.getYRot());
                        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 45, 0, true, false));
                        level.sendParticles(ParticleTypes.PORTAL,
                                player.getX(), player.getY() + 1.0D, player.getZ(),
                                5, 0.25D, 0.45D, 0.25D, 0.04D);
                    }
                }
                case SIDEWAYS_GRAVITY -> {
                    if (state.pulse % 2 == 0) {
                        sidewaysGravity(level, player);
                    }
                }
                case METEOR_PARTY -> {
                    if (state.pulse % 1 == 0) {
                        fakeMeteorShower(level, player);
                    }
                }
                case CHEST_GOSSIP -> {
                    if (state.pulse % 2 == 0) {
                        makeChestsGossip(level, player);
                    }
                }
                case WORLD_WHISPERS -> {
                    if (state.pulse % 4 == 0) {
                        whisperToPlayer(level, player);
                    }
                }
                case BLOCK_CHOIR -> {
                    if (state.pulse % 2 == 0) {
                        startBlockChoir(level, player);
                    }
                }
                case FAKE_FOOTSTEPS -> {
                    if (state.pulse % 1 == 0) {
                        fakeFootsteps(level, player);
                    }
                }
                default -> {
                }
            }
        }
    }

    private static void shuffleHotbar(ServerLevel level, ServerPlayer player) {
        // Never rearrange the inventory while another menu is open.
        if (player.containerMenu != player.inventoryMenu || player.isSpectator()) {
            return;
        }

        int first = level.random.nextInt(9);
        int second = level.random.nextInt(8);
        if (second >= first) {
            second++;
        }
        Collections.swap(player.getInventory().items, first, second);
        player.getInventory().setChanged();
        player.inventoryMenu.broadcastChanges();
        level.sendParticles(ParticleTypes.ENCHANT,
                player.getX(), player.getY() + 0.3D, player.getZ(),
                3, 0.18D, 0.12D, 0.18D, 0.025D);
    }

    private static void flingNearbyItems(ServerLevel level, ServerPlayer player) {
        int count = 0;
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class,
                player.getBoundingBox().inflate(10.0D), ItemEntity::isAlive)) {
            if (count >= 14) {
                break;
            }
            double dx = item.getX() - player.getX();
            double dz = item.getZ() - player.getZ();
            item.setDeltaMovement(item.getDeltaMovement().multiply(0.35D, 0.4D, 0.35D)
                    .add(dx * 0.07D, 0.24D + level.random.nextDouble() * 0.24D, dz * 0.07D));
            item.hasImpulse = true;
            count++;
        }
        if (count > 0) {
            level.sendParticles(ParticleTypes.POOF,
                    player.getX(), player.getY() + 0.4D, player.getZ(),
                    Math.min(12, count), 0.5D, 0.2D, 0.5D, 0.035D);
        }
    }

    private static void bounceFromFloor(ServerLevel level, ServerPlayer player) {
        BlockPos floor = player.blockPosition().below();
        if (!level.hasChunkAt(floor)) {
            return;
        }
        BlockState state = level.getBlockState(floor);
        if (state.isAir() || !state.getFluidState().isEmpty()) {
            return;
        }
        player.setDeltaMovement(player.getDeltaMovement().multiply(0.82D, 0.2D, 0.82D)
                .add(0.0D, 0.72D + level.random.nextDouble() * 0.38D, 0.0D));
        player.hasImpulse = true;
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                player.getX(), player.getY() + 0.06D, player.getZ(),
                15, 0.35D, 0.08D, 0.35D, 0.08D);
        level.playSound(null, floor, SoundEvents.SLIME_BLOCK_FALL,
                SoundSource.PLAYERS, 0.65F, 0.9F + level.random.nextFloat() * 0.35F);
    }

    private static void makeBlocksEcho(ServerLevel level, ServerPlayer player) {
        for (int i = 0; i < 10; i++) {
            int dx = level.random.nextInt(17) - 8;
            int dy = level.random.nextInt(9) - 4;
            int dz = level.random.nextInt(17) - 8;
            BlockPos pos = player.blockPosition().offset(dx, dy, dz);
            if (!level.hasChunkAt(pos)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || !state.getFluidState().isEmpty()) {
                continue;
            }
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                    pos.getX() + 0.5D, pos.getY() + 0.65D, pos.getZ() + 0.5D,
                    6, 0.28D, 0.25D, 0.28D, 0.08D);
            if (level.random.nextInt(4) == 0) {
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.BLOCKS, 0.25F, 0.55F + level.random.nextFloat() * 1.4F);
            }
        }
    }

    private static void scrambleNearbyMobs(ServerLevel level, ServerPlayer player) {
        int count = 0;
        for (Mob mob : level.getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(18.0D), Mob::isAlive)) {
            if (count >= 18) {
                break;
            }
            switch (level.random.nextInt(4)) {
                case 0 -> mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, true, false));
                case 1 -> mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 2, true, false));
                case 2 -> mob.addEffect(new MobEffectInstance(MobEffects.JUMP, 60, 2, true, false));
                default -> mob.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false));
            }
            mob.setYRot(mob.getYRot() + level.random.nextInt(360));
            count++;
        }
        level.sendParticles(ParticleTypes.WITCH,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                Math.min(18, count), 0.7D, 0.5D, 0.7D, 0.05D);
    }

    private static void sidewaysGravity(ServerLevel level, ServerPlayer player) {
        double angle = level.random.nextDouble() * Math.PI * 2.0D;
        double dx = Math.cos(angle);
        double dz = Math.sin(angle);
        player.setDeltaMovement(player.getDeltaMovement().multiply(0.28D, 0.68D, 0.28D)
                .add(dx * 0.82D, player.onGround() ? 0.14D : 0.02D, dz * 0.82D));
        player.hasImpulse = true;

        int affected = 0;
        for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(12.0D), Mob::isAlive)) {
            if (affected >= 10) {
                break;
            }
            double mobAngle = level.random.nextDouble() * Math.PI * 2.0D;
            mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.3D, 0.7D, 0.3D)
                    .add(Math.cos(mobAngle) * 0.55D, 0.08D, Math.sin(mobAngle) * 0.55D));
            mob.hasImpulse = true;
            affected++;
        }
        level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                player.getX(), player.getY() + 0.8D, player.getZ(),
                14, 0.48D, 0.35D, 0.48D, 0.06D);
    }

    private static void fakeMeteorShower(ServerLevel level, ServerPlayer player) {
        for (int i = 0; i < 12; i++) {
            int x = player.blockPosition().getX() + level.random.nextInt(17) - 8;
            int z = player.blockPosition().getZ() + level.random.nextInt(17) - 8;
            int y = player.blockPosition().getY() + 7 + level.random.nextInt(8);
            BlockPos pos = new BlockPos(x, y, z);
            if (!level.hasChunkAt(pos)) {
                continue;
            }

            BlockState dust = level.random.nextBoolean()
                    ? net.minecraft.world.level.block.Blocks.SAND.defaultBlockState()
                    : net.minecraft.world.level.block.Blocks.GRAVEL.defaultBlockState();
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, dust),
                    x + 0.5D, y + 0.5D, z + 0.5D,
                    2, 0.08D, 0.18D, 0.08D, 0.035D);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.AMBIENT, 0.25F, 0.55F + level.random.nextFloat() * 1.2F);
    }

    private static void makeChestsGossip(ServerLevel level, ServerPlayer player) {
        for (int i = 0; i < 16; i++) {
            BlockPos pos = player.blockPosition().offset(
                    level.random.nextInt(17) - 8,
                    level.random.nextInt(7) - 3,
                    level.random.nextInt(17) - 8);
            if (!level.hasChunkAt(pos)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (!state.is(net.minecraft.world.level.block.Blocks.CHEST)
                    && !state.is(net.minecraft.world.level.block.Blocks.TRAPPED_CHEST)
                    && !state.is(net.minecraft.world.level.block.Blocks.BARREL)) {
                continue;
            }

            level.playSound(null, pos, SoundEvents.CHEST_OPEN,
                    SoundSource.BLOCKS, 0.35F, 0.65F + level.random.nextFloat() * 0.9F);
            level.sendParticles(ParticleTypes.ENCHANT,
                    pos.getX() + 0.5D, pos.getY() + 0.75D, pos.getZ() + 0.5D,
                    9, 0.28D, 0.25D, 0.28D, 0.025D);
            if (level.random.nextBoolean()) {
                level.playSound(null, pos, SoundEvents.CHEST_CLOSE,
                        SoundSource.BLOCKS, 0.28F, 1.0F + level.random.nextFloat() * 0.6F);
            }
        }
    }

    private static void whisperToPlayer(ServerLevel level, ServerPlayer player) {
        int line = level.random.nextInt(8);
        player.displayClientMessage(Component.translatable(
                "message.hollowechoes.reality_glitch.whisper." + line), true);
        double angle = level.random.nextDouble() * Math.PI * 2.0D;
        BlockPos source = BlockPos.containing(
                player.getX() + Math.cos(angle) * (4.0D + level.random.nextDouble() * 4.0D),
                player.getY(),
                player.getZ() + Math.sin(angle) * (4.0D + level.random.nextDouble() * 4.0D));
        if (level.hasChunkAt(source)) {
            level.playSound(null, source, SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.AMBIENT, 0.45F, 0.45F + level.random.nextFloat() * 1.5F);
            level.sendParticles(ParticleTypes.SCULK_SOUL,
                    source.getX() + 0.5D, source.getY() + 0.2D, source.getZ() + 0.5D,
                    6, 0.22D, 0.22D, 0.22D, 0.025D);
        }
    }

    private static void startBlockChoir(ServerLevel level, ServerPlayer player) {
        for (int i = 0; i < 6; i++) {
            BlockPos pos = player.blockPosition().offset(
                    level.random.nextInt(17) - 8,
                    level.random.nextInt(9) - 4,
                    level.random.nextInt(17) - 8);
            if (!level.hasChunkAt(pos)) {
                continue;
            }
            BlockState block = level.getBlockState(pos);
            if (block.isAir() || !block.getFluidState().isEmpty()) {
                continue;
            }
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, block),
                    pos.getX() + 0.5D, pos.getY() + 0.65D, pos.getZ() + 0.5D,
                    8, 0.25D, 0.22D, 0.25D, 0.05D);
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_HARP.value(),
                    SoundSource.BLOCKS, 0.28F, 0.45F + level.random.nextFloat() * 1.8F);
        }
    }

    private static void fakeFootsteps(ServerLevel level, ServerPlayer player) {
        double yaw = Math.toRadians(player.getYRot());
        BlockPos behind = BlockPos.containing(
                player.getX() + Math.sin(yaw) * 2.2D,
                player.getY(),
                player.getZ() - Math.cos(yaw) * 2.2D);
        if (!level.hasChunkAt(behind)) {
            return;
        }

        BlockState floor = level.getBlockState(behind.below());
        if (floor.isAir()) {
            return;
        }
        level.playSound(null, behind, SoundEvents.GRASS_STEP,
                SoundSource.AMBIENT, 0.7F, 0.75F + level.random.nextFloat() * 0.45F);
        level.sendParticles(ParticleTypes.CLOUD,
                behind.getX() + 0.5D, behind.getY() + 0.08D, behind.getZ() + 0.5D,
                3, 0.12D, 0.025D, 0.12D, 0.01D);
    }

    private static final class GlitchState {
        private int active = -1;
        private int pulse;
        private long until;
        private long nextStart = -1L;
    }

    private RealityGlitchEvents() {
    }
}
