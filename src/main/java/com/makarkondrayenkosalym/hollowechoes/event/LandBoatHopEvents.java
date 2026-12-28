package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LandBoatHopEvents {
    private static final String NEXT_HOP_TAG = "hollowechoes_next_beach_hop";
    private static final long MIN_HOP_INTERVAL = 55L;
    private static final long HOP_VARIANCE = 85L;

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || !(event.level instanceof ServerLevel level)
                || !level.dimension().equals(Level.OVERWORLD)
                || level.getGameTime() % 10L != 0L
                || level.players().isEmpty()) {
            return;
        }

        for (ServerPlayer player : level.players()) {
            for (Boat boat : level.getEntitiesOfClass(Boat.class,
                    player.getBoundingBox().inflate(32.0D, 8.0D, 32.0D),
                    candidate -> candidate.isAlive() && candidate.getPassengers().isEmpty())) {
                tryHop(level, boat);
            }
        }
    }

    private static void tryHop(ServerLevel level, Boat boat) {
        if (boat.isInWaterOrBubble() || !boat.onGround() || boat.isPassenger()) {
            return;
        }

        BlockPos feet = boat.blockPosition();
        BlockPos groundPos = feet.below();
        if (!level.hasChunkAt(groundPos) || !isBeachGround(level.getBlockState(groundPos))) {
            return;
        }

        long now = level.getGameTime();
        long nextHop = boat.getPersistentData().getLong(NEXT_HOP_TAG);
        if (now < nextHop) {
            return;
        }

        boat.getPersistentData().putLong(NEXT_HOP_TAG,
                now + MIN_HOP_INTERVAL + level.random.nextInt((int) HOP_VARIANCE));

        double angle = level.random.nextDouble() * Math.PI * 2.0D;
        double impulse = 0.075D + level.random.nextDouble() * 0.09D;
        double lift = 0.34D + level.random.nextDouble() * 0.13D;
        boat.setDeltaMovement(
                boat.getDeltaMovement().x + Math.cos(angle) * impulse,
                Math.max(boat.getDeltaMovement().y, lift),
                boat.getDeltaMovement().z + Math.sin(angle) * impulse);
        boat.hasImpulse = true;

        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,
                        level.getBlockState(groundPos)),
                boat.getX(), boat.getY() + 0.05D, boat.getZ(),
                9, 0.65D, 0.08D, 0.65D, 0.08D);
        level.sendParticles(ParticleTypes.CLOUD,
                boat.getX(), boat.getY() + 0.1D, boat.getZ(),
                4, 0.45D, 0.05D, 0.45D, 0.02D);
        level.playSound(null, boat.blockPosition(), SoundEvents.SLIME_JUMP,
                SoundSource.NEUTRAL, 0.42F, 0.62F + level.random.nextFloat() * 0.24F);
    }

    private static boolean isBeachGround(BlockState state) {
        return state.is(Blocks.SAND) || state.is(Blocks.RED_SAND)
                || state.is(Blocks.GRAVEL) || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.PODZOL)
                || state.is(Blocks.STONE) || state.is(Blocks.ANDESITE)
                || state.is(Blocks.SNOW_BLOCK);
    }

    private LandBoatHopEvents() {
    }
}
