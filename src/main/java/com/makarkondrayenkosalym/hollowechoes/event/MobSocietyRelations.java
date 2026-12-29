package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * Direct, local relationships between mobs:
 * - sheep share danger and flee as a flock when one is attacked;
 * - nearby bees defend a nestmate against monsters.
 *
 * No global timer, mob spawning, block edits or chunk loading is involved.
 */
@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MobSocietyRelations {
    private static final String SHEEP_FLEE_UNTIL = "hollowechoes_society_sheep_flee_until";
    private static final String SHEEP_THREAT_X = "hollowechoes_society_sheep_threat_x";
    private static final String SHEEP_THREAT_Z = "hollowechoes_society_sheep_threat_z";
    private static final String SHEEP_ALARM_COOLDOWN = "hollowechoes_society_sheep_alarm_cooldown";
    private static final String BEE_ALERT_COOLDOWN = "hollowechoes_society_bee_alert_cooldown";
    private static final String BEE_LAST_ALARM = "hollowechoes_society_bee_last_alarm";

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getAmount() <= 0.0F || !(event.getEntity().level() instanceof ServerLevel level)) {
            return;
        }

        LivingEntity victim = event.getEntity();
        Entity source = event.getSource().getEntity();
        if (victim instanceof Sheep sheep) {
            startSheepStampede(level, sheep, source);
        } else if (victim instanceof Bee bee && source instanceof Monster monster
                && monster.isAlive()) {
            rallyBees(level, bee, monster);
        }
    }

    private static void startSheepStampede(ServerLevel level, Sheep struck, Entity attacker) {
        long now = level.getGameTime();
        var struckData = struck.getPersistentData();
        if (now < struckData.getLong(SHEEP_ALARM_COOLDOWN)) {
            return;
        }

        double threatX = attacker == null ? struck.getX() : attacker.getX();
        double threatZ = attacker == null ? struck.getZ() : attacker.getZ();

        List<Sheep> flock = level.getEntitiesOfClass(Sheep.class,
                        struck.getBoundingBox().inflate(14.0D, 7.0D, 14.0D),
                        sheep -> sheep.isAlive() && !sheep.isPassenger())
                .stream().limit(12).toList();
        if (flock.size() < 2) {
            return;
        }

        struckData.putLong(SHEEP_ALARM_COOLDOWN, now + 20L * 12L);
        for (Sheep sheep : flock) {
            var data = sheep.getPersistentData();
            if (data.getLong(SHEEP_FLEE_UNTIL) > now) {
                continue;
            }
            data.putLong(SHEEP_FLEE_UNTIL, now + 20L * 5L);
            data.putDouble(SHEEP_THREAT_X, threatX);
            data.putDouble(SHEEP_THREAT_Z, threatZ);
            sheep.getNavigation().stop();
            sheep.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 5, 1, true, false));
            level.sendParticles(ParticleTypes.CLOUD,
                    sheep.getX(), sheep.getY() + 0.2D, sheep.getZ(),
                    3, 0.18D, 0.1D, 0.18D, 0.018D);
        }

        struck.playSound(SoundEvents.SHEEP_AMBIENT, 1.0F, 1.75F);
        level.playSound(null, struck.blockPosition(), SoundEvents.GOAT_SCREAMING_AMBIENT,
                SoundSource.NEUTRAL, 0.45F, 1.5F);
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                struck.getX(), struck.getY() + struck.getBbHeight() + 0.2D, struck.getZ(),
                7, 0.28D, 0.2D, 0.28D, 0.01D);

        for (ServerPlayer viewer : level.getPlayers(player ->
                player.distanceToSqr(struck) <= 28.0D * 28.0D)) {
            viewer.displayClientMessage(
                    net.minecraft.network.chat.Component.translatable("event.hollowechoes.sheep_stampede"),
                    true);
        }
    }

    @SubscribeEvent
    public static void onMobTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Sheep sheep) || sheep.level().isClientSide
                || !(sheep.level() instanceof ServerLevel level) || !sheep.isAlive()
                || sheep.tickCount % 4 != 0) {
            return;
        }

        var data = sheep.getPersistentData();
        long until = data.getLong(SHEEP_FLEE_UNTIL);
        if (until <= 0L) {
            return;
        }

        long now = level.getGameTime();
        if (now >= until) {
            data.remove(SHEEP_FLEE_UNTIL);
            data.remove(SHEEP_THREAT_X);
            data.remove(SHEEP_THREAT_Z);
            return;
        }

        double dx = sheep.getX() - data.getDouble(SHEEP_THREAT_X);
        double dz = sheep.getZ() - data.getDouble(SHEEP_THREAT_Z);
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance < 0.05D) {
            double angle = (sheep.getId() * 2.399963229728653D) + now * 0.07D;
            dx = Math.cos(angle);
            dz = Math.sin(angle);
            distance = 1.0D;
        }

        double spread = Math.floorMod(sheep.getId(), 5) * 0.035D;
        double vx = dx / distance * (0.32D + spread);
        double vz = dz / distance * (0.32D + spread);
        AABB nextBox = sheep.getBoundingBox().move(vx, 0.0D, vz);
        if (level.hasChunkAt(sheep.blockPosition()) && level.noCollision(sheep, nextBox)) {
            sheep.setDeltaMovement(sheep.getDeltaMovement().multiply(0.35D, 1.0D, 0.35D)
                    .add(vx, 0.025D, vz));
            sheep.hasImpulse = true;
        }

        if (now % 10L == 0L) {
            level.sendParticles(ParticleTypes.CLOUD,
                    sheep.getX(), sheep.getY() + 0.18D, sheep.getZ(),
                    2, 0.12D, 0.07D, 0.12D, 0.012D);
        }
    }

    private static void rallyBees(ServerLevel level, Bee victim, Monster attacker) {
        long now = level.getGameTime();
        var attackerData = attacker.getPersistentData();
        if (now < attackerData.getLong(BEE_ALERT_COOLDOWN)
                || now < victim.getPersistentData().getLong(BEE_LAST_ALARM)) {
            return;
        }

        List<Bee> defenders = level.getEntitiesOfClass(Bee.class,
                        victim.getBoundingBox().inflate(13.0D, 8.0D, 13.0D),
                        bee -> bee.isAlive() && !bee.isPassenger() && !bee.hasStung())
                .stream().limit(8).toList();
        if (defenders.isEmpty()) {
            return;
        }

        attackerData.putLong(BEE_ALERT_COOLDOWN, now + 20L * 10L);
        victim.getPersistentData().putLong(BEE_LAST_ALARM, now + 20L * 10L);
        for (Bee bee : defenders) {
            bee.setTarget(attacker);
            bee.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 7, 1, true, false));
            bee.getPersistentData().putLong(BEE_LAST_ALARM, now + 20L * 10L);
            level.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                    bee.getX(), bee.getY() + bee.getBbHeight() + 0.15D, bee.getZ(),
                    2, 0.12D, 0.12D, 0.12D, 0.01D);
        }

        victim.playSound(SoundEvents.BEE_HURT, 0.85F, 1.7F);
        level.playSound(null, victim.blockPosition(), SoundEvents.BEE_LOOP_AGGRESSIVE,
                SoundSource.NEUTRAL, 0.75F, 0.8F);
        level.sendParticles(ParticleTypes.CRIT,
                victim.getX(), victim.getY() + 0.6D, victim.getZ(),
                12, 0.3D, 0.25D, 0.3D, 0.04D);

        for (ServerPlayer viewer : level.getPlayers(player ->
                player.distanceToSqr(victim) <= 30.0D * 30.0D)) {
            viewer.displayClientMessage(
                    net.minecraft.network.chat.Component.translatable("event.hollowechoes.bees_defend"),
                    true);
        }
    }

    private MobSocietyRelations() {
    }
}
