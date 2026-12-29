package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.List;

/**
 * A rare local anomaly that puts nearby mobs into short, collision-aware orbits.
 * It only manipulates already-loaded entities in a small area: no spawning,
 * block changes, chunk loads or persistent changes to mob attributes.
 */
@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MobPlanetariumEvents {
    private static final String NEXT_CHECK = "hollowechoes_planetarium_next_check";
    private static final String NEXT_EVENT = "hollowechoes_planetarium_next_event";
    private static final String ORBIT_UNTIL = "hollowechoes_planetarium_until";

    private static final int MAX_ORBITERS = 12;
    private static final double SEARCH_RADIUS = 18.0D;
    private static final long ORBIT_DURATION = 20L * 14L;

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || !(event.player instanceof ServerPlayer player)
                || !player.isAlive() || player.isSpectator()
                || !(player.level() instanceof ServerLevel level)
                || !level.dimension().equals(Level.OVERWORLD)) {
            return;
        }

        long now = level.getGameTime();
        var data = player.getPersistentData();
        long orbitUntil = data.getLong(ORBIT_UNTIL);

        if (orbitUntil > now) {
            if (player.tickCount % 4 == 0) {
                orbitNearbyMobs(level, player, now);
            }
            return;
        }

        if (orbitUntil > 0L) {
            data.putLong(ORBIT_UNTIL, 0L);
            player.displayClientMessage(Component.translatable(
                    "event.hollowechoes.mob_planetarium_ends").withStyle(ChatFormatting.GRAY), true);
            level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT,
                    SoundSource.AMBIENT, 0.7F, 0.65F);
            level.sendParticles(ParticleTypes.END_ROD,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    20, 1.2D, 0.8D, 1.2D, 0.07D);
        }

        if (player.tickCount % 100 != 0 || now < data.getLong(NEXT_CHECK)) {
            return;
        }

        data.putLong(NEXT_CHECK, now + 1_800L + level.random.nextInt(2_400));
        if (!data.contains(NEXT_EVENT)) {
            data.putLong(NEXT_EVENT, now + 6_000L + level.random.nextInt(6_000));
            return;
        }
        if (now < data.getLong(NEXT_EVENT) || level.random.nextInt(4) != 0) {
            return;
        }

        List<Mob> nearby = nearbyMobs(level, player);
        if (nearby.size() < 3) {
            data.putLong(NEXT_EVENT, now + 2_400L);
            return;
        }

        data.putLong(ORBIT_UNTIL, now + ORBIT_DURATION);
        data.putLong(NEXT_EVENT, now + 20L * 60L * 18L + level.random.nextInt(20L * 60L * 7L));

        player.displayClientMessage(Component.translatable(
                "event.hollowechoes.mob_planetarium").withStyle(ChatFormatting.LIGHT_PURPLE), false);
        level.playSound(null, player.blockPosition(), SoundEvents.RESPAWN_ANCHOR_CHARGE,
                SoundSource.AMBIENT, 0.9F, 1.25F);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                36, 1.1D, 0.8D, 1.1D, 0.12D);

        orbitNearbyMobs(level, player, now);
    }

    private static List<Mob> nearbyMobs(ServerLevel level, ServerPlayer player) {
        return level.getEntitiesOfClass(Mob.class,
                        player.getBoundingBox().inflate(SEARCH_RADIUS, 10.0D, SEARCH_RADIUS),
                        mob -> mob.isAlive() && !mob.isPassenger() && !mob.isVehicle())
                .stream()
                .sorted(Comparator.comparingDouble((Mob mob) -> mob.distanceToSqr(player)))
                .limit(MAX_ORBITERS)
                .toList();
    }

    private static void orbitNearbyMobs(ServerLevel level, ServerPlayer player, long now) {
        List<Mob> orbiters = nearbyMobs(level, player);
        int count = orbiters.size();
        if (count == 0) {
            return;
        }

        for (int index = 0; index < count; index++) {
            Mob mob = orbiters.get(index);
            mob.setTarget(null);
            mob.getNavigation().stop();

            double angle = now * 0.075D + (Math.PI * 2.0D * index / count);
            double radius = 3.0D + (index % 3) * 0.8D;
            double targetX = player.getX() + Math.cos(angle) * radius;
            double targetZ = player.getZ() + Math.sin(angle) * radius;
            double targetY = player.getY() + 1.5D + (index % 4) * 0.55D;

            double dx = targetX - mob.getX();
            double dy = targetY - mob.getY();
            double dz = targetZ - mob.getZ();

            double vx = clamp(dx * 0.12D - Math.sin(angle) * 0.38D, -0.78D, 0.78D);
            double vy = clamp(dy * 0.12D + 0.035D, -0.28D, 0.32D);
            double vz = clamp(dz * 0.12D + Math.cos(angle) * 0.38D, -0.78D, 0.78D);

            double speed = Math.sqrt(vx * vx + vy * vy + vz * vz);
            if (speed > 0.9D) {
                double scale = 0.9D / speed;
                vx *= scale;
                vy *= scale;
                vz *= scale;
            }

            AABB destination = mob.getBoundingBox().move(vx, vy, vz);
            if (level.noCollision(mob, destination)) {
                mob.setDeltaMovement(vx, vy, vz);
                mob.hasImpulse = true;
            } else {
                mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.35D, 0.35D, 0.35D)
                        .add(0.0D, 0.08D, 0.0D));
                mob.hasImpulse = true;
            }

            if (now % 8L == 0L) {
                mob.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.GLOWING, 10, 0, true, false));
                level.sendParticles(ParticleTypes.END_ROD,
                        mob.getX(), mob.getY() + mob.getBbHeight() * 0.5D, mob.getZ(),
                        2, 0.12D, 0.16D, 0.12D, 0.012D);
            }
        }

        if (now % 12L == 0L) {
            level.sendParticles(ParticleTypes.PORTAL,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    12, 4.2D, 2.2D, 4.2D, 0.08D);
        }
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private MobPlanetariumEvents() {
    }
}
