package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.makarkondrayenkosalym.hollowechoes.HollowEchoesAchievements;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class VanillaBoatHopEvents {
    private static final String NEXT_HOP_TAG = "HollowEchoesNextBeachHop";
    private static final int SEARCH_RADIUS = 14;

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || !(event.level instanceof ServerLevel level)
                || !level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)
                || level.getGameTime() % 10L != 0L
                || level.players().isEmpty()) {
            return;
        }

        for (ServerPlayer player : level.players()) {
            AABB nearby = player.getBoundingBox().inflate(36.0D, 18.0D, 36.0D);
            for (Boat boat : level.getEntitiesOfClass(Boat.class, nearby,
                    candidate -> candidate.isAlive() && candidate.onGround()
                            && candidate.getPassengers().isEmpty()
                            && !candidate.isInWaterOrBubble())) {
                tryHop(level, boat);
            }
        }
    }

    private static void tryHop(ServerLevel level, Boat boat) {
        long now = level.getGameTime();
        long nextHop = boat.getPersistentData().getLong(NEXT_HOP_TAG);
        if (now < nextHop || !isBeachGround(level, boat.blockPosition().below())) {
            return;
        }

        Vec3 towardWater = findNearestWaterDirection(level, boat.blockPosition());
        if (towardWater.lengthSqr() < 0.0001D) {
            return;
        }
        towardWater = towardWater.normalize();

        double sideways = (level.random.nextDouble() - 0.5D) * 0.13D;
        Vec3 side = new Vec3(-towardWater.z, 0.0D, towardWater.x);
        Vec3 impulse = towardWater.scale(0.10D).add(side.scale(sideways))
                .add(0.0D, 0.38D + level.random.nextDouble() * 0.11D, 0.0D);

        boat.setDeltaMovement(boat.getDeltaMovement().scale(0.35D).add(impulse));
        boat.hasImpulse = true;
        boat.getPersistentData().putLong(NEXT_HOP_TAG, now + 68L + level.random.nextInt(63));

        level.sendParticles(ParticleTypes.CLOUD,
                boat.getX(), boat.getY() + 0.12D, boat.getZ(),
                5, 0.34D, 0.08D, 0.34D, 0.015D);
        level.sendParticles(ParticleTypes.SPLASH,
                boat.getX(), boat.getY() + 0.1D, boat.getZ(),
                3, 0.2D, 0.05D, 0.2D, 0.02D);
        level.playSound(null, boat.blockPosition(), SoundEvents.SLIME_JUMP,
                SoundSource.NEUTRAL, 0.36F, 0.62F + level.random.nextFloat() * 0.18F);

        for (ServerPlayer viewer : level.getPlayers(player ->
                player.distanceToSqr(boat) < 18.0D * 18.0D)) {
            if (!viewer.getPersistentData().getBoolean("hollowechoes_vanilla_boat_seen")) {
                viewer.getPersistentData().putBoolean("hollowechoes_vanilla_boat_seen", true);
                viewer.displayClientMessage(Component.translatable("event.hollowechoes.vanilla_boat_hop"), true);
                HollowEchoesAchievements.award(viewer, "first_walking_boat", "discovered");
            }
        }
    }

    private static boolean isBeachGround(ServerLevel level, BlockPos pos) {
        BlockState ground = level.getBlockState(pos);
        return ground.is(Blocks.SAND) || ground.is(Blocks.RED_SAND)
                || ground.is(Blocks.GRAVEL) || ground.is(Blocks.GRASS_BLOCK)
                || ground.is(Blocks.DIRT) || ground.is(Blocks.COARSE_DIRT)
                || ground.is(Blocks.PODZOL) || ground.is(Blocks.STONE)
                || ground.is(Blocks.ANDESITE);
    }

    private static Vec3 findNearestWaterDirection(ServerLevel level, BlockPos origin) {
        int bestDistance = SEARCH_RADIUS * SEARCH_RADIUS + 1;
        BlockPos best = null;

        for (int x = -SEARCH_RADIUS; x <= SEARCH_RADIUS; x++) {
            for (int z = -SEARCH_RADIUS; z <= SEARCH_RADIUS; z++) {
                int distance = x * x + z * z;
                if (distance == 0 || distance >= bestDistance) {
                    continue;
                }

                for (int dy = -2; dy <= 2; dy++) {
                    BlockPos candidate = origin.offset(x, dy, z);
                    if (!level.hasChunkAt(candidate)
                            || !level.getFluidState(candidate).is(FluidTags.WATER)) {
                        continue;
                    }
                    bestDistance = distance;
                    best = candidate;
                }
            }
        }

        if (best == null) {
            return Vec3.ZERO;
        }
        return new Vec3(best.getX() - origin.getX(), 0.0D, best.getZ() - origin.getZ());
    }

    private VanillaBoatHopEvents() {
    }
}
