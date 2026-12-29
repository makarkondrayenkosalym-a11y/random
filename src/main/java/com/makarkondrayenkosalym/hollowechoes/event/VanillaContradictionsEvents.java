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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Everyday vanilla-rule contradictions. Ordinary actions sometimes behave
 * incorrectly on purpose: blocks echo, blocks answer clicks, mobs refuse to
 * die, and the floor occasionally forgets how gravity works.
 *
 * The effects are server-authoritative, local, temporary and never replace
 * terrain or delete/duplicate player inventory.
 */
@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class VanillaContradictionsEvents {
    private static final String NEXT_BLOCK_ECHO = "hollowechoes_contradiction_block_echo";
    private static final String NEXT_BLOCK_ANSWER = "hollowechoes_contradiction_block_answer";
    private static final String NEXT_FLOOR_BETRAYAL = "hollowechoes_contradiction_floor_betrayal";
    private static final String DEATH_REFUSED = "hollowechoes_contradiction_death_refused";

    @SubscribeEvent
    public static void onBlockBroken(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)
                || !(player.level() instanceof ServerLevel level)) {
            return;
        }

        long now = level.getGameTime();
        var data = player.getPersistentData();
        if (now < data.getLong(NEXT_BLOCK_ECHO) || level.random.nextInt(11) != 0) {
            return;
        }
        data.putLong(NEXT_BLOCK_ECHO, now + 14L);

        BlockPos broken = event.getPos();
        BlockState state = event.getState();
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                broken.getX() + 0.5D, broken.getY() + 0.45D, broken.getZ() + 0.5D,
                22, 0.32D, 0.28D, 0.32D, 0.09D);

        int dx = level.random.nextInt(13) - 6;
        int dy = level.random.nextInt(7) - 3;
        int dz = level.random.nextInt(13) - 6;
        BlockPos echo = broken.offset(dx, dy, dz);
        if (level.hasChunkAt(echo)) {
            BlockState echoState = level.getBlockState(echo);
            if (!echoState.isAir() && echoState.getFluidState().isEmpty()) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, echoState),
                        echo.getX() + 0.5D, echo.getY() + 0.55D, echo.getZ() + 0.5D,
                        14, 0.28D, 0.24D, 0.28D, 0.07D);
                level.playSound(null, echo, SoundEvents.NOTE_BLOCK_HARP.value(),
                        SoundSource.BLOCKS, 0.55F, 0.45F + level.random.nextFloat() * 1.65F);
            }
        }

        player.displayClientMessage(
                Component.translatable("event.hollowechoes.block_echo"), true);
    }

    @SubscribeEvent
    public static void onBlockClicked(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND
                || !(event.getEntity() instanceof ServerPlayer player)
                || !(player.level() instanceof ServerLevel level)
                || player.isSpectator()) {
            return;
        }

        long now = level.getGameTime();
        var data = player.getPersistentData();
        if (now < data.getLong(NEXT_BLOCK_ANSWER) || level.random.nextInt(17) != 0) {
            return;
        }
        data.putLong(NEXT_BLOCK_ANSWER, now + 20L * 12L);

        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                pos.getX() + 0.5D, pos.getY() + 0.75D, pos.getZ() + 0.5D,
                18, 0.25D, 0.2D, 0.25D, 0.055D);
        level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BELL.value(),
                SoundSource.BLOCKS, 0.75F, 0.55F + level.random.nextFloat() * 1.5F);

        switch (level.random.nextInt(4)) {
            case 0 -> {
                player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 18, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 70, 0, true, false));
                level.sendParticles(ParticleTypes.CLOUD,
                        player.getX(), player.getY() + 0.2D, player.getZ(),
                        12, 0.3D, 0.12D, 0.3D, 0.035D);
            }
            case 1 -> {
                int lifted = 0;
                for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class,
                        player.getBoundingBox().inflate(9.0D), ItemEntity::isAlive)) {
                    if (lifted >= 10) {
                        break;
                    }
                    item.setDeltaMovement(item.getDeltaMovement().multiply(0.35D, 0.4D, 0.35D)
                            .add(0.0D, 0.42D + level.random.nextDouble() * 0.18D, 0.0D));
                    item.hasImpulse = true;
                    lifted++;
                }
            }
            case 2 -> {
                int confused = 0;
                for (Mob mob : level.getEntitiesOfClass(Mob.class,
                        player.getBoundingBox().inflate(12.0D), Mob::isAlive)) {
                    if (confused >= 8) {
                        break;
                    }
                    mob.addEffect(new MobEffectInstance(MobEffects.JUMP, 80, 2, true, false));
                    mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 1, true, false));
                    mob.setYRot(mob.getYRot() + 135.0F);
                    confused++;
                }
            }
            default -> {
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 20 * 4, 0, true, false));
                player.setDeltaMovement(player.getDeltaMovement().multiply(0.25D, 1.0D, 0.25D)
                        .add(0.0D, 0.28D, 0.0D));
                player.hasImpulse = true;
            }
        }

        player.displayClientMessage(
                Component.translatable("event.hollowechoes.block_answer"), true);
    }

    @SubscribeEvent
    public static void onMobDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Mob mob)
                || !(mob.level() instanceof ServerLevel level)
                || mob.getPersistentData().getBoolean(DEATH_REFUSED)
                || mob.isRemoved()) {
            return;
        }

        if (level.random.nextInt(10) != 0) {
            return;
        }

        event.setCanceled(true);
        mob.getPersistentData().putBoolean(DEATH_REFUSED, true);
        mob.setHealth(1.0F);
        mob.setTarget(null);
        mob.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 28, 0, true, false));
        mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 4, 0, true, false));

        double angle = level.random.nextDouble() * Math.PI * 2.0D;
        mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.25D, 0.35D, 0.25D)
                .add(Math.cos(angle) * 0.38D, 0.52D, Math.sin(angle) * 0.38D));
        mob.hasImpulse = true;

        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                mob.getX(), mob.getY() + mob.getBbHeight() * 0.55D, mob.getZ(),
                18, 0.28D, 0.38D, 0.28D, 0.055D);
        level.playSound(null, mob.blockPosition(), SoundEvents.TOTEM_USE,
                SoundSource.NEUTRAL, 0.8F, 0.8F + level.random.nextFloat() * 0.5F);

        for (ServerPlayer viewer : level.getPlayers(player ->
                player.distanceToSqr(mob) <= 30.0D * 30.0D)) {
            viewer.displayClientMessage(
                    Component.translatable("event.hollowechoes.death_refused"), true);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || !(event.player instanceof ServerPlayer player)
                || !player.isAlive() || player.isSpectator() || player.isPassenger()
                || player.isSleeping() || player.isFallFlying()
                || player.isInWaterOrBubble() || !player.onGround()
                || player.tickCount % 20 != 0) {
            return;
        }

        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        var data = player.getPersistentData();
        if (now < data.getLong(NEXT_FLOOR_BETRAYAL) || level.random.nextInt(38) != 0) {
            return;
        }

        data.putLong(NEXT_FLOOR_BETRAYAL, now + 20L * 24L);
        BlockPos floor = player.blockPosition().below();
        if (!level.hasChunkAt(floor)) {
            return;
        }
        BlockState state = level.getBlockState(floor);
        if (state.isAir() || !state.getFluidState().isEmpty()) {
            return;
        }

        player.setDeltaMovement(player.getDeltaMovement().multiply(0.8D, 0.1D, 0.8D)
                .add(0.0D, 0.78D + level.random.nextDouble() * 0.22D, 0.0D));
        player.hasImpulse = true;
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                player.getX(), player.getY() + 0.06D, player.getZ(),
                20, 0.36D, 0.08D, 0.36D, 0.08D);
        level.playSound(null, floor, SoundEvents.SLIME_BLOCK_FALL,
                SoundSource.PLAYERS, 0.8F, 0.72F + level.random.nextFloat() * 0.45F);
        player.displayClientMessage(
                Component.translatable("event.hollowechoes.floor_betrayal"), true);
    }

    private VanillaContradictionsEvents() {
    }
}
