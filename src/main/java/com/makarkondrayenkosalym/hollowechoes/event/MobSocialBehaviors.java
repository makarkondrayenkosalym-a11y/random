package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.npc.Villager;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.List;

/**
 * Always-on local social routines. The world does not wait for global events:
 * chickens raise alarms, pigs rally their herds and villagers applaud golems.
 */
@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MobSocialBehaviors {
    private static final String NEXT_SOCIAL_ACTION = "hollowechoes_social_next_action";
    private static final String CREEPER_ALERT_COOLDOWN = "hollowechoes_social_chicken_alert";
    private static final String PIG_RALLY_COOLDOWN = "hollowechoes_social_pig_rally";
    private static final String GOLEM_OVATION_COOLDOWN = "hollowechoes_social_golem_ovation";

    @SubscribeEvent
    public static void onMobTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide
                || !(mob.level() instanceof ServerLevel level) || !mob.isAlive()
                || mob.isNoAi() || mob.isPassenger() || mob.tickCount % 20 != 0) {
            return;
        }

        long now = level.getGameTime();
        var data = mob.getPersistentData();
        if (now < data.getLong(NEXT_SOCIAL_ACTION)) {
            return;
        }
        data.putLong(NEXT_SOCIAL_ACTION, now + 70L + level.random.nextInt(90));

        if (mob instanceof Chicken chicken) {
            chickenAlarm(level, chicken, now);
        } else if (mob instanceof Pig pig) {
            pigHerdRally(level, pig, now);
        } else if (mob instanceof IronGolem golem) {
            villageOvation(level, golem, now);
        }
    }

    private static void chickenAlarm(ServerLevel level, Chicken chicken, long now) {
        Creeper threat = level.getEntitiesOfClass(Creeper.class,
                        chicken.getBoundingBox().inflate(11.0D),
                        creeper -> creeper.isAlive() && !creeper.isIgnited()
                                && creeper.getSwellDir() <= 0 && !creeper.isPowered())
                .stream().min(Comparator.comparingDouble((Creeper candidate) -> chicken.distanceToSqr(candidate))).orElse(null);
        if (threat == null || now < threat.getPersistentData().getLong(CREEPER_ALERT_COOLDOWN)) {
            return;
        }

        List<Animal> panicking = level.getEntitiesOfClass(Animal.class,
                        threat.getBoundingBox().inflate(10.0D),
                        animal -> animal.isAlive() && !animal.isPassenger())
                .stream().limit(8).toList();
        if (panicking.size() < 2) {
            return;
        }

        threat.getPersistentData().putLong(CREEPER_ALERT_COOLDOWN, now + 20L * 18L);
        for (Animal animal : panicking) {
            double dx = animal.getX() - threat.getX();
            double dz = animal.getZ() - threat.getZ();
            double length = Math.max(0.001D, Math.sqrt(dx * dx + dz * dz));
            nudge(level, animal, dx / length * 0.34D, 0.12D, dz / length * 0.34D);
            animal.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 5, 1, true, false));
            level.sendParticles(ParticleTypes.CLOUD,
                    animal.getX(), animal.getY() + 0.18D, animal.getZ(),
                    3, 0.14D, 0.08D, 0.14D, 0.018D);
        }

        chicken.playSound(SoundEvents.CHICKEN_AMBIENT, 1.0F, 1.9F);
        level.playSound(null, threat.blockPosition(), SoundEvents.CREEPER_HURT,
                SoundSource.NEUTRAL, 0.7F, 0.65F);
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                chicken.getX(), chicken.getY() + chicken.getBbHeight() + 0.25D,
                chicken.getZ(), 8, 0.24D, 0.2D, 0.24D, 0.015D);
    }

    private static void pigHerdRally(ServerLevel level, Pig pig, long now) {
        List<Pig> herd = level.getEntitiesOfClass(Pig.class, pig.getBoundingBox().inflate(10.0D),
                        candidate -> candidate.isAlive() && !candidate.isPassenger())
                .stream()
                .sorted(Comparator.comparingInt((Pig candidate) -> candidate.getId()))
                .limit(8)
                .toList();
        if (herd.size() < 3 || herd.get(0) != pig
                || now < pig.getPersistentData().getLong(PIG_RALLY_COOLDOWN)) {
            return;
        }

        pig.getPersistentData().putLong(PIG_RALLY_COOLDOWN, now + 20L * 16L);
        for (Pig member : herd) {
            member.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 6, 1, true, false));
            member.addEffect(new MobEffectInstance(MobEffects.JUMP, 20 * 3, 1, true, false));
            if (member != pig && member.distanceToSqr(pig) > 3.0D * 3.0D) {
                member.getNavigation().moveTo(pig, 1.12D);
            } else if (member == pig) {
                member.setDeltaMovement(member.getDeltaMovement().add(
                        (level.random.nextDouble() - 0.5D) * 0.26D, 0.24D,
                        (level.random.nextDouble() - 0.5D) * 0.26D));
                member.hasImpulse = true;
            }
            level.sendParticles(ParticleTypes.NOTE,
                    member.getX(), member.getY() + member.getBbHeight() + 0.12D,
                    member.getZ(), 3, 0.16D, 0.12D, 0.16D, 0.65D);
        }

        pig.playSound(SoundEvents.PIG_AMBIENT, 1.0F, 1.65F);
        for (ServerPlayer viewer : level.getPlayers(player ->
                player.distanceToSqr(pig) <= 24.0D * 24.0D)) {
            viewer.displayClientMessage(Component.translatable(
                    "event.hollowechoes.pig_herd_rally"), true);
        }
    }

    private static void villageOvation(ServerLevel level, IronGolem golem, long now) {
        if (now < golem.getPersistentData().getLong(GOLEM_OVATION_COOLDOWN)) {
            return;
        }
        List<Villager> villagers = level.getEntitiesOfClass(Villager.class,
                        golem.getBoundingBox().inflate(12.0D),
                        villager -> villager.isAlive() && !villager.isSleeping())
                .stream()
                .sorted(Comparator.comparingDouble((Villager candidate) -> golem.distanceToSqr(candidate)))
                .limit(6)
                .toList();
        if (villagers.size() < 2) {
            return;
        }

        golem.getPersistentData().putLong(GOLEM_OVATION_COOLDOWN, now + 20L * 75L);
        golem.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 5, 0, true, false));
        golem.setDeltaMovement(golem.getDeltaMovement().x,
                Math.max(golem.getDeltaMovement().y, 0.38D), golem.getDeltaMovement().z);
        golem.hasImpulse = true;

        for (Villager villager : villagers) {
            villager.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 4, 1, true, false));
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    villager.getX(), villager.getY() + villager.getBbHeight() + 0.15D,
                    villager.getZ(), 6, 0.25D, 0.22D, 0.25D, 0.035D);
            if (level.random.nextInt(3) == 0) {
                villager.playSound(SoundEvents.VILLAGER_CELEBRATE, 0.65F,
                        0.8F + level.random.nextFloat() * 0.5F);
            }
        }

        level.sendParticles(ParticleTypes.HEART,
                golem.getX(), golem.getY() + golem.getBbHeight() + 0.35D, golem.getZ(),
                12, 0.5D, 0.4D, 0.5D, 0.02D);
        golem.playSound(SoundEvents.IRON_GOLEM_STEP, 1.0F, 1.5F);
        for (ServerPlayer viewer : level.getPlayers(player ->
                player.distanceToSqr(golem) <= 28.0D * 28.0D)) {
            viewer.displayClientMessage(Component.translatable(
                    "event.hollowechoes.golem_ovation"), true);
        }
    }

    private static void nudge(ServerLevel level, Mob mob, double dx, double dy, double dz) {
        BlockPos destination = BlockPos.containing(
                mob.getX() + dx, mob.getY() + dy, mob.getZ() + dz);
        if (!level.hasChunkAt(destination) || !level.noCollision(mob, mob.getBoundingBox().move(dx, dy, dz))) {
            return;
        }
        mob.setDeltaMovement(mob.getDeltaMovement().add(dx, dy, dz));
        mob.hasImpulse = true;
    }

    private MobSocialBehaviors() {
    }
}
