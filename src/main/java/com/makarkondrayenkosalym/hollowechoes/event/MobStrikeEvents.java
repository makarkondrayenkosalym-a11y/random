package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.List;

/**
 * Nearby wildlife occasionally stages a short, synchronized strike.
 * Participants face the player, pause briefly, then scatter in different
 * directions. Only existing loaded mobs are touched; no terrain or items change.
 */
@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MobStrikeEvents {
    private static final String PLAYER_NEXT_CHECK = "hollowechoes_mob_strike_next_check";
    private static final String PLAYER_NEXT_EVENT = "hollowechoes_mob_strike_next_event";

    private static final String MOB_UNTIL = "hollowechoes_mob_strike_until";
    private static final String MOB_STARTED = "hollowechoes_mob_strike_started";
    private static final String MOB_CENTER_X = "hollowechoes_mob_strike_center_x";
    private static final String MOB_CENTER_Z = "hollowechoes_mob_strike_center_z";

    private static final int MAX_PARTICIPANTS = 14;
    private static final double SEARCH_RADIUS = 22.0D;
    private static final long STRIKE_DURATION = 20L * 3L;

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || !(event.player instanceof ServerPlayer player)
                || !player.isAlive() || player.isSpectator()
                || player.tickCount % 100 != 0
                || !(player.level() instanceof ServerLevel level)
                || !level.dimension().equals(Level.OVERWORLD)) {
            return;
        }

        long now = level.getGameTime();
        var data = player.getPersistentData();
        if (now < data.getLong(PLAYER_NEXT_CHECK)) {
            return;
        }

        data.putLong(PLAYER_NEXT_CHECK, now + 1_800L + level.random.nextInt(2_400));
        if (!data.contains(PLAYER_NEXT_EVENT)) {
            data.putLong(PLAYER_NEXT_EVENT, now + 5_000L + level.random.nextInt(6_000));
            return;
        }
        if (now < data.getLong(PLAYER_NEXT_EVENT) || level.random.nextInt(4) != 0) {
            return;
        }

        List<Mob> participants = level.getEntitiesOfClass(Mob.class,
                        player.getBoundingBox().inflate(SEARCH_RADIUS, 10.0D, SEARCH_RADIUS),
                        mob -> mob.isAlive() && !mob.isPassenger() && !mob.isVehicle()
                                && !mob.isNoAi() && mob.getPersistentData().getLong(MOB_UNTIL) <= now)
                .stream()
                .sorted(Comparator.comparingDouble((Mob mob) -> mob.distanceToSqr(player)))
                .limit(MAX_PARTICIPANTS)
                .toList();

        if (participants.size() < 4) {
            data.putLong(PLAYER_NEXT_EVENT, now + 2_400L);
            return;
        }

        data.putLong(PLAYER_NEXT_EVENT,
                now + 20L * 60L * 13L + level.random.nextInt(20 * 60 * 8));

        for (Mob mob : participants) {
            var mobData = mob.getPersistentData();
            mobData.putLong(MOB_STARTED, now);
            mobData.putLong(MOB_UNTIL, now + STRIKE_DURATION);
            mobData.putDouble(MOB_CENTER_X, player.getX());
            mobData.putDouble(MOB_CENTER_Z, player.getZ());

            mob.setTarget(null);
            mob.getNavigation().stop();
            facePoint(mob, player.getX(), player.getZ());

            level.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                    mob.getX(), mob.getY() + mob.getBbHeight() + 0.2D, mob.getZ(),
                    2, 0.18D, 0.16D, 0.18D, 0.01D);
        }

        for (ServerPlayer viewer : level.getPlayers(candidate ->
                candidate.distanceToSqr(player) <= 36.0D * 36.0D)) {
            viewer.displayClientMessage(Component.translatable(
                    "event.hollowechoes.mob_strike_start").withStyle(ChatFormatting.GOLD), false);
        }

        level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BASS.value(),
                SoundSource.AMBIENT, 1.0F, 0.45F);
        level.sendParticles(ParticleTypes.CLOUD,
                player.getX(), player.getY() + 0.2D, player.getZ(),
                24, 2.5D, 0.25D, 2.5D, 0.08D);
    }

    @SubscribeEvent
    public static void onMobTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide
                || !(mob.level() instanceof ServerLevel level) || mob.tickCount % 5 != 0) {
            return;
        }

        var data = mob.getPersistentData();
        long until = data.getLong(MOB_UNTIL);
        if (until <= 0L) {
            return;
        }

        long now = level.getGameTime();
        double centerX = data.getDouble(MOB_CENTER_X);
        double centerZ = data.getDouble(MOB_CENTER_Z);

        if (now < until) {
            mob.setTarget(null);
            mob.getNavigation().stop();
            facePoint(mob, centerX, centerZ);

            var velocity = mob.getDeltaMovement();
            mob.setDeltaMovement(0.0D, velocity.y, 0.0D);
            mob.hasImpulse = true;

            if (now % 10L == 0L) {
                level.sendParticles(ParticleTypes.SMOKE,
                        mob.getX(), mob.getY() + mob.getBbHeight() * 0.65D, mob.getZ(),
                        2, 0.12D, 0.16D, 0.12D, 0.008D);
            }
            return;
        }

        double dx = mob.getX() - centerX;
        double dz = mob.getZ() - centerZ;
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance < 0.05D) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            dx = Math.cos(angle);
            dz = Math.sin(angle);
            distance = 1.0D;
        }

        double speed = 0.58D + level.random.nextDouble() * 0.24D;
        double vx = dx / distance * speed;
        double vz = dz / distance * speed;
        mob.setDeltaMovement(vx, Math.max(0.14D, mob.getDeltaMovement().y), vz);
        mob.hasImpulse = true;
        mob.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 20 * 4, 1, true, false));

        level.sendParticles(ParticleTypes.POOF,
                mob.getX(), mob.getY() + 0.35D, mob.getZ(),
                7, 0.22D, 0.18D, 0.22D, 0.045D);

        data.remove(MOB_UNTIL);
        data.remove(MOB_STARTED);
        data.remove(MOB_CENTER_X);
        data.remove(MOB_CENTER_Z);
    }

    private static void facePoint(Mob mob, double x, double z) {
        double dx = x - mob.getX();
        double dz = z - mob.getZ();
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        mob.setYRot(yaw);
        mob.setYHeadRot(yaw);
    }

    private MobStrikeEvents() {
    }
}
