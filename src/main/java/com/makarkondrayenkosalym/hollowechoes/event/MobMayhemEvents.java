package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.List;

/**
 * Species-specific personality quirks. A rabbit hops, a wolf rallies its pack,
 * a creeper sneezes without priming, and so on. Every action is checked against
 * the mob's physical environment before applying movement.
 */
@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MobMayhemEvents {
    private static final String ASSIGNED = "hollowechoes_species_quirk_v3_assigned";
    private static final String QUIRK = "hollowechoes_species_quirk_v3";
    private static final String NEXT = "hollowechoes_species_quirk_v3_next";

    private static final int RABBIT = 0;
    private static final int FOX = 1;
    private static final int WOLF = 2;
    private static final int CAT = 3;
    private static final int HORSE = 4;
    private static final int CREEPER = 5;
    private static final int SKELETON = 6;
    private static final int ZOMBIE = 7;
    private static final int SPIDER = 8;
    private static final int ENDERMAN = 9;
    private static final int WITCH = 10;
    private static final int DOLPHIN = 11;
    private static final int SQUID = 12;
    private static final int BEE = 13;
    private static final int BAT = 14;
    private static final int VILLAGER = 15;
    private static final int IRON_GOLEM = 16;
    private static final int PHANTOM = 17;
    private static final int PILLAGER = 18;
    private static final int GUARDIAN = 19;
    private static final int EVOKER = 20;
    private static final int SNOW_GOLEM = 21;

    @SubscribeEvent
    public static void onMobSpawn(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof Mob mob)) {
            return;
        }
        assignSpeciesQuirk(level, mob);
    }

    @SubscribeEvent
    public static void onMobTick(LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (entity.level().isClientSide || !(entity.level() instanceof ServerLevel level)
                || !(entity instanceof Mob mob) || mob.tickCount % 20 != 0) {
            return;
        }

        // Also assigns traits to existing mobs when old chunks are loaded.
        assignSpeciesQuirk(level, mob);
        if (!mob.getPersistentData().contains(QUIRK)
                || level.getGameTime() < mob.getPersistentData().getLong(NEXT)
                || !mob.isAlive() || mob.isPassenger() || mob.isVehicle()) {
            return;
        }

        mob.getPersistentData().putLong(NEXT, level.getGameTime() + 180L + level.random.nextInt(260));
        int quirk = mob.getPersistentData().getInt(QUIRK);

        switch (quirk) {
            case RABBIT -> rabbitHop(level, mob);
            case FOX -> foxShadowDash(level, mob);
            case WOLF -> wolfPackHowl(level, mob);
            case CAT -> catSideStep(level, mob);
            case HORSE -> horseGallop(level, mob);
            case CREEPER -> creeperSneeze(level, mob);
            case SKELETON -> skeletonFumble(level, mob);
            case ZOMBIE -> zombieHordeCall(level, mob);
            case SPIDER -> spiderWallKick(level, mob);
            case ENDERMAN -> endermanFalseBlink(level, mob);
            case WITCH -> witchPotionSneeze(level, mob);
            case DOLPHIN -> dolphinBubbleBoost(level, mob);
            case SQUID -> squidInkBurst(level, mob);
            case BEE -> beePollenSpiral(level, mob);
            case BAT -> batCorkscrew(level, mob);
            case VILLAGER -> villagerEmergencyMeeting(level, mob);
            case IRON_GOLEM -> ironGolemStomp(level, mob);
            case PHANTOM -> phantomDive(level, mob);
            case PILLAGER -> pillagerBackstep(level, mob);
            case GUARDIAN -> guardianJetTurn(level, mob);
            case EVOKER -> evokerIllusion(level, mob);
            case SNOW_GOLEM -> snowGolemSnowdance(level, mob);
            default -> {
            }
        }
    }

    private static void assignSpeciesQuirk(ServerLevel level, Mob mob) {
        if (mob.getPersistentData().getBoolean(ASSIGNED)) {
            return;
        }

        int quirk = speciesQuirk(mob);
        if (quirk < 0) {
            return; // Do not alter unrelated modded mobs.
        }

        mob.getPersistentData().putBoolean(ASSIGNED, true);
        // A strong majority get the signature trait; the rest remain vanilla-oddly normal.
        if (level.random.nextInt(100) >= 72) {
            return;
        }

        mob.getPersistentData().putInt(QUIRK, quirk);
        mob.getPersistentData().putLong(NEXT,
                level.getGameTime() + 100L + level.random.nextInt(260));
    }

    private static int speciesQuirk(Mob mob) {
        EntityType<?> type = mob.getType();
        if (type == EntityType.RABBIT) return RABBIT;
        if (type == EntityType.FOX) return FOX;
        if (type == EntityType.WOLF) return WOLF;
        if (type == EntityType.CAT) return CAT;
        if (type == EntityType.HORSE || type == EntityType.DONKEY
                || type == EntityType.MULE || type == EntityType.LLAMA) return HORSE;
        if (type == EntityType.CREEPER) return CREEPER;
        if (type == EntityType.SKELETON || type == EntityType.STRAY
                || type == EntityType.WITHER_SKELETON) return SKELETON;
        if (type == EntityType.ZOMBIE || type == EntityType.HUSK
                || type == EntityType.DROWNED) return ZOMBIE;
        if (type == EntityType.SPIDER || type == EntityType.CAVE_SPIDER) return SPIDER;
        if (type == EntityType.ENDERMAN) return ENDERMAN;
        if (type == EntityType.WITCH) return WITCH;
        if (type == EntityType.DOLPHIN) return DOLPHIN;
        if (type == EntityType.SQUID || type == EntityType.GLOW_SQUID) return SQUID;
        if (type == EntityType.BEE) return BEE;
        if (type == EntityType.BAT) return BAT;
        if (type == EntityType.VILLAGER) return VILLAGER;
        if (type == EntityType.IRON_GOLEM) return IRON_GOLEM;
        if (type == EntityType.PHANTOM) return PHANTOM;
        if (type == EntityType.PILLAGER) return PILLAGER;
        if (type == EntityType.GUARDIAN || type == EntityType.ELDER_GUARDIAN) return GUARDIAN;
        if (type == EntityType.EVOKER) return EVOKER;
        if (type == EntityType.SNOW_GOLEM) return SNOW_GOLEM;
        return -1;
    }

    private static void rabbitHop(ServerLevel level, Mob mob) {
        if (!mob.onGround() || !hasClearSpace(level, mob, 0.0D, 1.15D, 0.0D)) return;
        safeImpulse(mob, (level.random.nextDouble() - 0.5D) * 0.6D,
                0.9D + level.random.nextDouble() * 0.25D,
                (level.random.nextDouble() - 0.5D) * 0.6D);
        puff(level, mob, ParticleTypes.POOF, 5);
    }

    private static void foxShadowDash(ServerLevel level, Mob mob) {
        if (!mob.onGround()) return;
        ServerPlayer player = nearestPlayer(level, mob, 8.0D);
        if (player == null) return;
        double dx = mob.getX() - player.getX();
        double dz = mob.getZ() - player.getZ();
        double len = Math.max(0.001D, Math.sqrt(dx * dx + dz * dz));
        double x = dx / len * 0.95D;
        double z = dz / len * 0.95D;
        if (hasClearSpace(level, mob, x, 0.0D, z)) {
            safeImpulse(mob, x, 0.18D, z);
            puff(level, mob, ParticleTypes.PORTAL, 8);
        }
    }

    private static void wolfPackHowl(ServerLevel level, Mob mob) {
        mob.playSound(SoundEvents.WOLF_GROWL, 0.75F, 0.55F + level.random.nextFloat() * 0.25F);
        List<Mob> pack = level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(13.0D),
                candidate -> candidate != mob && candidate.getType() == EntityType.WOLF && candidate.isAlive());
        int count = 0;
        for (Mob wolf : pack) {
            if (count++ >= 5) break;
            wolf.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 5, 1, true, false));
            puff(level, wolf, ParticleTypes.ANGRY_VILLAGER, 2);
        }
        puff(level, mob, ParticleTypes.NOTE, 5);
    }

    private static void catSideStep(ServerLevel level, Mob mob) {
        if (!mob.onGround()) return;
        ServerPlayer player = nearestPlayer(level, mob, 6.0D);
        if (player == null) return;
        double dx = mob.getX() - player.getX();
        double dz = mob.getZ() - player.getZ();
        double len = Math.max(0.001D, Math.sqrt(dx * dx + dz * dz));
        // Cats do not flee in a straight line. They make an abrupt sideways dodge.
        double sideX = -dz / len * 0.62D;
        double sideZ = dx / len * 0.62D;
        if (level.random.nextBoolean()) {
            sideX = -sideX;
            sideZ = -sideZ;
        }
        if (hasClearSpace(level, mob, sideX, 0.0D, sideZ)) {
            safeImpulse(mob, sideX, 0.12D, sideZ);
            puff(level, mob, ParticleTypes.CRIT, 4);
        }
    }

    private static void horseGallop(ServerLevel level, Mob mob) {
        if (!mob.onGround()) return;
        double yaw = Math.toRadians(mob.getYRot());
        double x = -Math.sin(yaw) * 0.72D;
        double z = Math.cos(yaw) * 0.72D;
        if (hasClearSpace(level, mob, x, 0.0D, z)) {
            safeImpulse(mob, x, 0.28D, z);
            mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 65, 1, true, false));
            puff(level, mob, ParticleTypes.CLOUD, 7);
        }
    }

    private static void creeperSneeze(ServerLevel level, Mob mob) {
        if (!(mob instanceof Creeper creeper) || !mob.onGround()
                || creeper.getSwellDir() > 0 || creeper.isIgnited() || creeper.isPowered()
                || !hasClearSpace(level, mob, 0.0D, 0.75D, 0.0D)) return;
        safeImpulse(mob, (level.random.nextDouble() - 0.5D) * 0.24D, 0.32D,
                (level.random.nextDouble() - 0.5D) * 0.24D);
        puff(level, mob, ParticleTypes.CLOUD, 9);
        mob.playSound(SoundEvents.CREEPER_HURT, 0.35F, 1.7F);
    }

    private static void skeletonFumble(ServerLevel level, Mob mob) {
        mob.setYRot(mob.getYRot() + 115.0F);
        mob.setYHeadRot(mob.getYRot());
        mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 22, 0, true, false));
        puff(level, mob, ParticleTypes.CRIT, 7);
    }

    private static void zombieHordeCall(ServerLevel level, Mob mob) {
        mob.playSound(SoundEvents.ZOMBIE_AMBIENT, 0.55F, 0.7F);
        List<Zombie> horde = level.getEntitiesOfClass(Zombie.class, mob.getBoundingBox().inflate(11.0D),
                candidate -> candidate != mob && candidate.isAlive() && candidate.getTarget() != null);
        int count = 0;
        for (Zombie zombie : horde) {
            if (count++ >= 6) break;
            zombie.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 4, 0, true, false));
            puff(level, zombie, ParticleTypes.ANGRY_VILLAGER, 2);
        }
        puff(level, mob, ParticleTypes.SMOKE, 6);
    }

    private static void spiderWallKick(ServerLevel level, Mob mob) {
        if (mob.horizontalCollision) {
            safeImpulse(mob, (level.random.nextDouble() - 0.5D) * 0.2D,
                    0.48D, (level.random.nextDouble() - 0.5D) * 0.2D);
            puff(level, mob, ParticleTypes.CRIT, 6);
            return;
        }
        if (mob.onGround() && mob.getTarget() != null) {
            Entity target = mob.getTarget();
            double dx = target.getX() - mob.getX();
            double dz = target.getZ() - mob.getZ();
            double len = Math.max(0.001D, Math.sqrt(dx * dx + dz * dz));
            double x = dx / len * 0.62D;
            double z = dz / len * 0.62D;
            if (hasClearSpace(level, mob, x, 0.0D, z)) {
                safeImpulse(mob, x, 0.45D, z);
                puff(level, mob, ParticleTypes.CRIT, 7);
            }
        }
    }

    private static void endermanFalseBlink(ServerLevel level, Mob mob) {
        if (!mob.onGround() || !hasClearSpace(level, mob, 0.0D, 0.2D, 0.0D)) return;
        puff(level, mob, ParticleTypes.PORTAL, 16);
        mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 45, 1, true, false));
        // This is a visual fake-out: no teleport into walls, water, or player builds.
    }

    private static void witchPotionSneeze(ServerLevel level, Mob mob) {
        mob.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 55, 0, true, false));
        puff(level, mob, ParticleTypes.WITCH, 12);
        puff(level, mob, ParticleTypes.SPELL, 7);
    }

    private static void dolphinBubbleBoost(ServerLevel level, Mob mob) {
        if (!(mob instanceof Dolphin) || !mob.isInWaterOrBubble()) return;
        double yaw = Math.toRadians(mob.getYRot());
        safeImpulse(mob, -Math.sin(yaw) * 0.58D,
                0.14D, Math.cos(yaw) * 0.58D);
        mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 65, 1, true, false));
        puff(level, mob, ParticleTypes.BUBBLE_COLUMN_UP, 11);
    }

    private static void squidInkBurst(ServerLevel level, Mob mob) {
        if (!(mob instanceof Squid) || !mob.isInWaterOrBubble()) return;
        safeImpulse(mob, (level.random.nextDouble() - 0.5D) * 0.7D,
                (level.random.nextDouble() - 0.5D) * 0.4D,
                (level.random.nextDouble() - 0.5D) * 0.7D);
        puff(level, mob, ParticleTypes.SQUID_INK, 18);
        puff(level, mob, ParticleTypes.BUBBLE, 9);
    }

    private static void beePollenSpiral(ServerLevel level, Mob mob) {
        if (!(mob instanceof Bee bee) || !bee.hasNectar()) return;
        puff(level, mob, ParticleTypes.HAPPY_VILLAGER, 8);
        puff(level, mob, ParticleTypes.HEART, 3);
        bee.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 50, 0, true, false));
    }

    private static void batCorkscrew(ServerLevel level, Mob mob) {
        if (mob.onGround() || mob.isInWaterOrBubble()) return;
        double angle = level.random.nextDouble() * Math.PI * 2.0D;
        safeImpulse(mob, Math.cos(angle) * 0.46D, 0.12D,
                Math.sin(angle) * 0.46D);
        mob.setYRot(mob.getYRot() + 145.0F);
        mob.setYHeadRot(mob.getYRot());
        puff(level, mob, ParticleTypes.SMOKE, 5);
    }

    private static void villagerEmergencyMeeting(ServerLevel level, Mob mob) {
        List<Villager> villagers = level.getEntitiesOfClass(Villager.class,
                mob.getBoundingBox().inflate(12.0D),
                candidate -> candidate != mob && candidate.isAlive());
        if (villagers.isEmpty()) {
            mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 55, 1, true, false));
            puff(level, mob, ParticleTypes.ANGRY_VILLAGER, 4);
            return;
        }
        Villager meeting = villagers.get(level.random.nextInt(Math.min(villagers.size(), 3)));
        mob.getNavigation().moveTo(meeting, 1.5D);
        puff(level, mob, ParticleTypes.HAPPY_VILLAGER, 7);
    }

    private static void ironGolemStomp(ServerLevel level, Mob mob) {
        if (!mob.onGround()) return;
        puff(level, mob, ParticleTypes.CLOUD, 14);
        puff(level, mob, ParticleTypes.CRIT, 5);
        mob.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 45, 0, true, false));
        mob.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.7F, 0.55F);
    }

    private static void phantomDive(ServerLevel level, Mob mob) {
        ServerPlayer player = nearestPlayer(level, mob, 18.0D);
        if (player == null || !level.isNight()) return;
        double dx = player.getX() - mob.getX();
        double dy = player.getY(0.7D) - mob.getY();
        double dz = player.getZ() - mob.getZ();
        double len = Math.max(0.001D, Math.sqrt(dx * dx + dy * dy + dz * dz));
        safeImpulse(mob, dx / len * 0.68D, dy / len * 0.4D, dz / len * 0.68D);
        puff(level, mob, ParticleTypes.PORTAL, 8);
    }

    private static void pillagerBackstep(ServerLevel level, Mob mob) {
        ServerPlayer player = nearestPlayer(level, mob, 9.0D);
        if (player == null) return;
        double dx = mob.getX() - player.getX();
        double dz = mob.getZ() - player.getZ();
        double len = Math.max(0.001D, Math.sqrt(dx * dx + dz * dz));
        double x = dx / len * 0.52D;
        double z = dz / len * 0.52D;
        if (hasClearSpace(level, mob, x, 0.0D, z)) {
            safeImpulse(mob, x, 0.12D, z);
            puff(level, mob, ParticleTypes.CRIT, 4);
        }
    }

    private static void guardianJetTurn(ServerLevel level, Mob mob) {
        if (!mob.isInWaterOrBubble()) return;
        double angle = Math.toRadians(mob.getYRot() + 90.0F);
        safeImpulse(mob, Math.cos(angle) * 0.72D, 0.05D,
                Math.sin(angle) * 0.72D);
        puff(level, mob, ParticleTypes.BUBBLE_COLUMN_UP, 8);
    }

    private static void evokerIllusion(ServerLevel level, Mob mob) {
        mob.setYRot(mob.getYRot() + 180.0F);
        mob.setYHeadRot(mob.getYRot());
        puff(level, mob, ParticleTypes.SOUL, 7);
        puff(level, mob, ParticleTypes.WITCH, 5);
    }

    private static void snowGolemSnowdance(ServerLevel level, Mob mob) {
        if (!mob.onGround()) return;
        mob.setYRot(mob.getYRot() + 90.0F + level.random.nextFloat() * 90.0F);
        mob.setYHeadRot(mob.getYRot());
        puff(level, mob, ParticleTypes.SNOWFLAKE, 12);
        mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 50, 0, true, false));
    }

    private static boolean hasClearSpace(ServerLevel level, Mob mob, double dx, double dy, double dz) {
        AABB destination = mob.getBoundingBox().move(dx, dy, dz);
        return level.hasChunkAt(mob.blockPosition())
                && level.noCollision(mob, destination);
    }

    private static void safeImpulse(Mob mob, double dx, double dy, double dz) {
        mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.35D, 0.55D, 0.35D)
                .add(dx, dy, dz));
        mob.hasImpulse = true;
    }

    private static void puff(ServerLevel level, Mob mob, ParticleOptions particle, int count) {
        level.sendParticles(particle, mob.getX(), mob.getY() + mob.getBbHeight() * 0.55D,
                mob.getZ(), count, 0.24D, 0.22D, 0.24D, 0.035D);
    }

    private static ServerPlayer nearestPlayer(ServerLevel level, Entity entity, double range) {
        return level.getPlayers(player -> player.isAlive()
                        && player.distanceToSqr(entity) <= range * range)
                .stream().min(Comparator.comparingDouble(player -> player.distanceToSqr(entity)))
                .orElse(null);
    }

    private MobMayhemEvents() {
    }
}
