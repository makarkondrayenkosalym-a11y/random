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
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.List;

/**
 * A short wildlife courtroom. One mob is selected as the accused; the others
 * gather around, stare and vote with particles before the whole group scatters.
 * Only nearby loaded mobs are affected and all temporary state is cleared.
 */
@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MobCourtEvents {
    private static final String PLAYER_NEXT_CHECK = "hollowechoes_mob_court_next_check";
    private static final String PLAYER_NEXT_EVENT = "hollowechoes_mob_court_next_event";

    private static final String MOB_UNTIL = "hollowechoes_mob_court_until";
    private static final String MOB_ROLE = "hollowechoes_mob_court_role";
    private static final String MOB_CENTER_X = "hollowechoes_mob_court_center_x";
    private static final String MOB_CENTER_Z = "hollowechoes_mob_court_center_z";

    private static final int WITNESS = 0;
    private static final int ACCUSED = 1;
    private static final int MAX_PARTICIPANTS = 12;
    private static final double SEARCH_RADIUS = 20.0D;
    private static final long COURT_DURATION = 20L * 7L;

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || !(event.player instanceof ServerPlayer player)
                || !player.isAlive() || player.isSpectator()
                || player.tickCount % 40 != 0
                || !(player.level() instanceof ServerLevel level)
                || !level.dimension().equals(Level.OVERWORLD)) {
            return;
        }

        long now = level.getGameTime();
        var data = player.getPersistentData();
        if (now < data.getLong(PLAYER_NEXT_CHECK)) {
            return;
        }
        data.putLong(PLAYER_NEXT_CHECK, now + 800L + level.random.nextInt(600));

        if (!data.contains(PLAYER_NEXT_EVENT)) {
            data.putLong(PLAYER_NEXT_EVENT, now + 1_600L + level.random.nextInt(1_600));
            return;
        }
        if (now < data.getLong(PLAYER_NEXT_EVENT) || level.random.nextInt(2) != 0) {
            return;
        }

        List<Mob> candidates = level.getEntitiesOfClass(Mob.class,
                        player.getBoundingBox().inflate(24.0D, 10.0D, 24.0D),
                        mob -> mob.isAlive() && !mob.isPassenger() && !mob.isVehicle()
                                && !mob.isNoAi()
                                && mob.getPersistentData().getLong(MOB_UNTIL) <= now
                                && mob.getPersistentData().getLong("hollowechoes_mob_strike_until") <= now)
                .stream()
                .sorted(Comparator.comparingDouble((Mob mob) -> mob.distanceToSqr(player)))
                .limit(MAX_PARTICIPANTS)
                .toList();

        if (candidates.size() < 4) {
            data.putLong(PLAYER_NEXT_EVENT, now + 2_400L);
            return;
        }

        Mob accused = candidates.get(level.random.nextInt(candidates.size()));
        double centerX = accused.getX();
        double centerZ = accused.getZ();

        data.putLong(PLAYER_NEXT_EVENT,
                now + 20L * 60L * 7L + level.random.nextInt(20 * 60 * 5));

        for (Mob mob : candidates) {
            var mobData = mob.getPersistentData();
            mobData.putLong(MOB_UNTIL, now + COURT_DURATION);
            mobData.putInt(MOB_ROLE, mob == accused ? ACCUSED : WITNESS);
            mobData.putDouble(MOB_CENTER_X, centerX);
            mobData.putDouble(MOB_CENTER_Z, centerZ);

            mob.setTarget(null);
            mob.getNavigation().stop();
            facePoint(mob, centerX, centerZ);

            if (mob == accused) {
                mob.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.GLOWING,
                        (int) COURT_DURATION, 0, true, false));
            }
        }

        for (ServerPlayer viewer : level.getPlayers(candidate ->
                candidate.distanceToSqr(player) <= 40.0D * 40.0D)) {
            viewer.displayClientMessage(Component.translatable(
                    "event.hollowechoes.mob_court_start", accused.getDisplayName())
                    .withStyle(ChatFormatting.DARK_PURPLE), false);
        }

        level.playSound(null, accused.blockPosition(), SoundEvents.NOTE_BLOCK_BASS.value(),
                SoundSource.NEUTRAL, 1.15F, 0.42F);
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                accused.getX(), accused.getY() + accused.getBbHeight() + 0.35D, accused.getZ(),
                18, 0.8D, 0.4D, 0.8D, 0.01D);
        level.sendParticles(ParticleTypes.ENCHANT,
                centerX, accused.getY() + 1.0D, centerZ,
                28, 2.3D, 0.8D, 2.3D, 0.04D);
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
        int role = data.getInt(MOB_ROLE);

        if (now < until) {
            mob.setTarget(null);
            if (role == ACCUSED) {
                mob.getNavigation().stop();
                mob.setYRot(mob.getYRot() + 18.0F);
                mob.setYHeadRot(mob.getYRot());
                var velocity = mob.getDeltaMovement();
                mob.setDeltaMovement(0.0D, velocity.y, 0.0D);
                if (now % 10L == 0L) {
                    level.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                            mob.getX(), mob.getY() + mob.getBbHeight() + 0.2D, mob.getZ(),
                            2, 0.12D, 0.12D, 0.12D, 0.01D);
                }
            } else {
                // Witnesses walk into a loose ring around the accused.
                double angle = mob.getId() * 2.399963229728653D;
                double radius = 2.1D + Math.floorMod(mob.getId(), 3) * 0.45D;
                double targetX = centerX + Math.cos(angle) * radius;
                double targetZ = centerZ + Math.sin(angle) * radius;
                facePoint(mob, centerX, centerZ);

                if (mob.distanceToSqr(targetX, mob.getY(), targetZ) > 1.15D * 1.15D) {
                    if (mob.getNavigation().isDone()) {
                        mob.getNavigation().moveTo(targetX, mob.getY(), targetZ, 1.05D);
                    }
                } else {
                    mob.getNavigation().stop();
                    var velocity = mob.getDeltaMovement();
                    mob.setDeltaMovement(0.0D, velocity.y, 0.0D);
                }

                if (now % 16L == 0L) {
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            mob.getX(), mob.getY() + mob.getBbHeight() + 0.12D, mob.getZ(),
                            1, 0.08D, 0.08D, 0.08D, 0.005D);
                }
            }
            mob.hasImpulse = true;
            return;
        }

        double dx = mob.getX() - centerX;
        double dz = mob.getZ() - centerZ;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 0.05D) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            dx = Math.cos(angle);
            dz = Math.sin(angle);
            length = 1.0D;
        }

        double speed = role == ACCUSED ? 1.18D : 0.72D + level.random.nextDouble() * 0.2D;
        double vx = dx / length * speed;
        double vz = dz / length * speed;
        double vy = role == ACCUSED ? 0.58D : 0.22D;

        mob.setDeltaMovement(vx, Math.max(vy, mob.getDeltaMovement().y), vz);
        mob.hasImpulse = true;
        mob.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 20 * 4,
                role == ACCUSED ? 2 : 1, true, false));

        level.sendParticles(ParticleTypes.POOF,
                mob.getX(), mob.getY() + 0.35D, mob.getZ(),
                role == ACCUSED ? 16 : 6, 0.28D, 0.2D, 0.28D, 0.045D);

        data.remove(MOB_UNTIL);
        data.remove(MOB_ROLE);
        data.remove(MOB_CENTER_X);
        data.remove(MOB_CENTER_Z);
    }

    private static void facePoint(Mob mob, double x, double z) {
        double dx = x - mob.getX();
        double dz = z - mob.getZ();
        float yaw = (float) (Math.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        mob.setYRot(yaw);
        mob.setYHeadRot(yaw);
    }

    private MobCourtEvents() {
    }
}
