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
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * An occasional local parade. It borrows existing loaded mobs and never spawns
 * replacement creatures, changes blocks or touches unloaded chunks.
 */
@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AnimalParadeEvents {
    private static final Map<ServerLevel, Long> NEXT_CHECK = new WeakHashMap<>();
    private static final Map<ServerLevel, Long> NEXT_PARADE = new WeakHashMap<>();
    private static final int MAX_PARADE_MOBS = 16;

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || !player.isAlive() || player.tickCount % 100 != 0
                || !(player.level() instanceof ServerLevel level)
                || !level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)) {
            return;
        }

        long now = level.getGameTime();
        long timeOfDay = Math.floorMod(level.getDayTime(), 24_000L);
        if (timeOfDay < 1_000L || timeOfDay > 15_000L || !level.canSeeSky(player.blockPosition())) {
            return;
        }

        if (now < NEXT_PARADE.getOrDefault(level, 0L)
                || now < NEXT_CHECK.getOrDefault(level, 0L)) {
            return;
        }
        NEXT_CHECK.put(level, now + 3_600L + level.random.nextInt(5_000));
        if (level.random.nextInt(5) != 0) {
            return;
        }

        AABB area = player.getBoundingBox().inflate(30.0D, 12.0D, 30.0D);
        List<Mob> nearby = level.getEntitiesOfClass(Mob.class, area,
                        mob -> mob.isAlive() && !mob.isPassenger() && !mob.isVehicle())
                .stream()
                .sorted(Comparator.comparingDouble((Mob candidate) -> candidate.distanceToSqr(player)))
                .limit(MAX_PARADE_MOBS)
                .toList();
        if (nearby.size() < 3) {
            return;
        }

        Mob leader = nearby.stream()
                .filter(Goat.class::isInstance)
                .min(Comparator.comparingDouble(player::distanceToSqr))
                .orElse(nearby.get(0));

        NEXT_PARADE.put(level, now + 72_000L + level.random.nextInt(48_000));
        leader.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 16, 0, true, false));
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                leader.getX(), leader.getY() + leader.getBbHeight() + 0.3D, leader.getZ(),
                22, 0.5D, 0.3D, 0.5D, 0.04D);

        int dancers = 0;
        for (Mob mob : nearby) {
            mob.setTarget(null);
            mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 16, 1, true, false));
            mob.addEffect(new MobEffectInstance(MobEffects.JUMP, 20 * 12, 1, true, false));
            mob.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 5, 0, true, false));

            if (mob != leader) {
                mob.getNavigation().moveTo(leader, 1.35D);
            }

            if (level.random.nextInt(3) == 0) {
                double dx = (level.random.nextDouble() - 0.5D) * 0.62D;
                double dz = (level.random.nextDouble() - 0.5D) * 0.62D;
                double dy = 0.32D + level.random.nextDouble() * 0.35D;
                AABB destination = mob.getBoundingBox().move(dx, dy, dz);
                if (level.hasChunkAt(mob.blockPosition()) && level.noCollision(mob, destination)) {
                    mob.setDeltaMovement(mob.getDeltaMovement().add(dx, dy, dz));
                    mob.hasImpulse = true;
                }
            }

            level.sendParticles(ParticleTypes.NOTE,
                    mob.getX(), mob.getY() + mob.getBbHeight() + 0.15D, mob.getZ(),
                    5, 0.3D, 0.25D, 0.3D, 0.7D);
            if (++dancers >= MAX_PARADE_MOBS) {
                break;
            }
        }

        level.playSound(null, leader.blockPosition(), SoundEvents.NOTE_BLOCK_HARP.value(),
                SoundSource.NEUTRAL, 1.25F, 0.55F);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                leader.getX(), leader.getY() + 1.0D, leader.getZ(),
                30, 2.5D, 1.4D, 2.5D, 0.06D);
        player.displayClientMessage(Component.translatable("event.hollowechoes.animal_parade")
                .withStyle(ChatFormatting.GOLD), true);
    }

    private AnimalParadeEvents() {
    }
}
