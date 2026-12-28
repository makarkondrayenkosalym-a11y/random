package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.List;

/**
 * Persistent, low-frequency absurd habits for the majority of vanilla mobs.
 * Nothing is replaced: each creature keeps its vanilla type, model, and normal spawn rules.
 */
@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MobMayhemEvents {
    private static final String CHECKED = "hollowechoes_mayhem_checked";
    private static final String KIND = "hollowechoes_mayhem_kind";
    private static final String NEXT = "hollowechoes_mayhem_next";

    private static final int ANIMAL = 0;
    private static final int MONSTER = 1;
    private static final int WATER = 2;
    private static final int FLYER = 3;
    private static final int VILLAGER = 4;
    private static final int SLIME_KIND = 5;
    private static final int OTHER = 6;

    @SubscribeEvent
    public static void onMobSpawn(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof Mob mob)
                || mob.getPersistentData().getBoolean(CHECKED)) {
            return;
        }

        mob.getPersistentData().putBoolean(CHECKED, true);
        int chance = mob instanceof Animal || mob instanceof WaterAnimal || mob instanceof FlyingMob ? 90
                : mob instanceof Villager ? 88
                : mob instanceof Monster ? 84 : 76;
        if (level.random.nextInt(100) >= chance) {
            return;
        }

        int kind;
        int variants;
        if (mob instanceof Slime) {
            kind = SLIME_KIND;
            variants = 2;
        } else if (mob instanceof WaterAnimal) {
            kind = WATER;
            variants = 2;
        } else if (mob instanceof Villager) {
            kind = VILLAGER;
            variants = 2;
        } else if (mob instanceof Animal) {
            kind = ANIMAL;
            variants = 4;
        } else if (mob instanceof Monster) {
            kind = MONSTER;
            variants = 4;
        } else if (mob instanceof FlyingMob) {
            kind = FLYER;
            variants = 2;
        } else {
            kind = OTHER;
            variants = 3;
        }

        mob.getPersistentData().putInt(KIND, kind * 10 + level.random.nextInt(variants));
        mob.getPersistentData().putLong(NEXT, level.getGameTime() + 80L + level.random.nextInt(220));
    }

    @SubscribeEvent
    public static void onMobTick(LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (entity.level().isClientSide || !(entity.level() instanceof ServerLevel level)
                || !(entity instanceof Mob mob)
                || !mob.getPersistentData().getBoolean(CHECKED)
                || !mob.getPersistentData().contains(KIND)
                || level.getGameTime() < mob.getPersistentData().getLong(NEXT)) {
            return;
        }

        mob.getPersistentData().putLong(NEXT, level.getGameTime() + 120L + level.random.nextInt(260));
        int kind = mob.getPersistentData().getInt(KIND);
        int group = Math.floorDiv(kind, 10);
        int variant = Math.floorMod(kind, 10);

        switch (group) {
            case ANIMAL -> animalNonsense(level, mob, variant);
            case MONSTER -> monsterNonsense(level, mob, variant);
            case WATER -> waterNonsense(level, mob, variant);
            case FLYER -> flyingNonsense(level, mob, variant);
            case VILLAGER -> villagerNonsense(level, mob, variant);
            case SLIME_KIND -> slimeNonsense(level, mob, variant);
            default -> genericNonsense(level, mob, variant);
        }
    }

    private static void animalNonsense(ServerLevel level, Mob mob, int variant) {
        switch (variant) {
            case 0 -> {
                randomBurst(mob, 0.72D, 0.28D);
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 1, true, false));
                puff(level, mob, ParticleTypes.CLOUD, 8);
            }
            case 1 -> {
                if (mob.onGround()) {
                    randomBurst(mob, 0.22D, 0.92D);
                } else {
                    randomBurst(mob, 0.46D, 0.18D);
                }
                mob.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 55, 0, true, false));
                puff(level, mob, ParticleTypes.POOF, 7);
            }
            case 2 -> {
                spin(mob, 155.0F + level.random.nextFloat() * 260.0F);
                puff(level, mob, ParticleTypes.HEART, 5);
            }
            default -> {
                mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 55, 0, true, false));
                puff(level, mob, ParticleTypes.HAPPY_VILLAGER, 6);
            }
        }
    }

    private static void monsterNonsense(ServerLevel level, Mob mob, int variant) {
        if (variant == 0) {
            Monster own = mob instanceof Monster monster ? monster : null;
            if (own != null) {
                List<Monster> rivals = level.getEntitiesOfClass(Monster.class,
                        mob.getBoundingBox().inflate(9.0D),
                        candidate -> candidate != own && candidate.isAlive()
                                && !candidate.isAlliedTo(own) && candidate.getType() != own.getType());
                if (!rivals.isEmpty()) {
                    Monster rival = rivals.get(level.random.nextInt(rivals.size()));
                    own.setTarget(rival);
                    puff(level, mob, ParticleTypes.ANGRY_VILLAGER, 5);
                    return;
                }
            }
            randomBurst(mob, 0.6D, 0.18D);
        } else if (variant == 1) {
            spin(mob, 250.0F);
            mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 50, 1, true, false));
            puff(level, mob, ParticleTypes.SMOKE, 7);
        } else if (variant == 2) {
            mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 65, 0, true, false));
            mob.addEffect(new MobEffectInstance(MobEffects.JUMP, 65, 1, true, false));
            puff(level, mob, ParticleTypes.CRIT, 8);
        } else {
            randomBurst(mob, 0.9D, mob.onGround() ? 0.32D : 0.05D);
            puff(level, mob, ParticleTypes.PORTAL, 8);
        }
    }

    private static void waterNonsense(ServerLevel level, Mob mob, int variant) {
        if (variant == 0) {
            mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.55D, 0.3D, 0.55D)
                    .add((level.random.nextDouble() - 0.5D) * 0.45D,
                            0.42D + level.random.nextDouble() * 0.18D,
                            (level.random.nextDouble() - 0.5D) * 0.45D));
            mob.hasImpulse = true;
            mob.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 55, 0, true, false));
            puff(level, mob, ParticleTypes.BUBBLE, 12);
        } else {
            mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 110, 2, true, false));
            spin(mob, 180.0F);
            puff(level, mob, ParticleTypes.BUBBLE_COLUMN_UP, 10);
        }
    }

    private static void flyingNonsense(ServerLevel level, Mob mob, int variant) {
        double angle = level.random.nextDouble() * Math.PI * 2.0D;
        double speed = variant == 0 ? 0.95D : 0.58D;
        mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.25D, 0.5D, 0.25D)
                .add(Math.cos(angle) * speed, 0.28D + level.random.nextDouble() * 0.34D,
                        Math.sin(angle) * speed));
        mob.hasImpulse = true;
        spin(mob, 90.0F + level.random.nextFloat() * 320.0F);
        puff(level, mob, variant == 0 ? ParticleTypes.END_ROD : ParticleTypes.PORTAL, 9);
    }

    private static void villagerNonsense(ServerLevel level, Mob mob, int variant) {
        if (variant == 0) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            mob.getNavigation().moveTo(mob.getX() + Math.cos(angle) * 9.0D,
                    mob.getY(), mob.getZ() + Math.sin(angle) * 9.0D, 1.65D);
            mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 90, 1, true, false));
            puff(level, mob, ParticleTypes.ANGRY_VILLAGER, 5);
        } else {
            spin(mob, 360.0F);
            mob.addEffect(new MobEffectInstance(MobEffects.JUMP, 70, 1, true, false));
            puff(level, mob, ParticleTypes.HAPPY_VILLAGER, 10);
        }
    }

    private static void slimeNonsense(ServerLevel level, Mob mob, int variant) {
        randomBurst(mob, variant == 0 ? 0.58D : 0.95D, variant == 0 ? 0.9D : 0.48D);
        puff(level, mob, ParticleTypes.ITEM_SLIME, 12);
        mob.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 45, 0, true, false));
    }

    private static void genericNonsense(ServerLevel level, Mob mob, int variant) {
        if (variant == 0) {
            spin(mob, 180.0F + level.random.nextFloat() * 360.0F);
            puff(level, mob, ParticleTypes.PORTAL, 8);
        } else if (variant == 1) {
            randomBurst(mob, 0.82D, 0.54D);
            puff(level, mob, ParticleTypes.POOF, 8);
        } else {
            mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 75, 0, true, false));
            mob.addEffect(new MobEffectInstance(MobEffects.JUMP, 75, 1, true, false));
            puff(level, mob, ParticleTypes.END_ROD, 8);
        }
    }

    private static void randomBurst(Mob mob, double horizontal, double vertical) {
        double angle = mob.getRandom().nextDouble() * Math.PI * 2.0D;
        mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.3D, 0.55D, 0.3D)
                .add(Math.cos(angle) * horizontal, vertical, Math.sin(angle) * horizontal));
        mob.hasImpulse = true;
    }

    private static void spin(Mob mob, float degrees) {
        mob.setYRot(mob.getYRot() + degrees);
        mob.setYHeadRot(mob.getYRot());
    }

    private static void puff(ServerLevel level, Mob mob,
                             net.minecraft.core.particles.ParticleOptions particle, int count) {
        level.sendParticles(particle, mob.getX(), mob.getY() + mob.getBbHeight() * 0.55D,
                mob.getZ(), count, 0.24D, 0.22D, 0.24D, 0.035D);
    }

    private MobMayhemEvents() {
    }
}
