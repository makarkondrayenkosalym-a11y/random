package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.makarkondrayenkosalym.hollowechoes.HollowEchoesAchievements;
import com.makarkondrayenkosalym.hollowechoes.entity.ModEntities;
import com.makarkondrayenkosalym.hollowechoes.entity.SkyMantaEntity;
import com.makarkondrayenkosalym.hollowechoes.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SkyAnomalyEvents {
    private static final Map<ServerLevel, SkyState> STATES = new WeakHashMap<>();
    private static final int SKY_EVENT_START = 12_800;
    private static final int SKY_EVENT_END = 22_800;
    private static final int MAX_METEORS = 5;

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)
                || !level.dimension().equals(Level.OVERWORLD)
                || level.getGameTime() % 5L != 0L) {
            return;
        }

        SkyState state = STATES.computeIfAbsent(level, ignored -> new SkyState());
        long timeOfDay = Math.floorMod(level.getDayTime(), 24_000L);
        long now = level.getGameTime();

        if (state.nextAuroraEventAt == 0L) {
            state.nextAuroraEventAt = now + 8_000L + level.random.nextInt(8_000);
        }
        if (state.nextMeteorEventAt == 0L) {
            state.nextMeteorEventAt = now + 12_000L + level.random.nextInt(12_000);
        }
        if (state.nextGravityEventAt == 0L) {
            state.nextGravityEventAt = now + 10_000L + level.random.nextInt(10_000);
        }

        if (timeOfDay >= SKY_EVENT_START && timeOfDay <= SKY_EVENT_END
                && now >= state.nextAuroraEventAt && !level.players().isEmpty()) {
            state.auroraUntil = now + 20L * 150L;
            state.nextAuroraEventAt = now + 36_000L + level.random.nextInt(36_000);
            beginAurora(level);
        }

        if (timeOfDay >= 14_000L && timeOfDay <= SKY_EVENT_END
                && now >= state.nextMeteorEventAt && !level.players().isEmpty()) {
            state.meteorUntil = now + 20L * 75L;
            state.nextMeteorEventAt = now + 48_000L + level.random.nextInt(48_000);
            state.nextMeteorAt = now + 30L;
            state.meteorsSpawned = 0;
            state.meteorRewarded = false;
            beginMeteorShower(level);
        }

        if (level.isThundering() && timeOfDay >= 6_000L && timeOfDay <= SKY_EVENT_END
                && now >= state.nextGravityEventAt && !level.players().isEmpty()) {
            state.gravityUntil = now + 20L * 65L;
            state.nextGravityEventAt = now + 36_000L + level.random.nextInt(36_000);
            state.nextGravityWaveAt = now + 20L;
            beginGravityStorm(level);
        }

        if (now < state.auroraUntil) {
            tickAurora(level, state);
        }
        if (now < state.meteorUntil) {
            tickMeteorShower(level, state);
        }
        if (now < state.gravityUntil && level.isThundering()) {
            tickGravityStorm(level, state);
        } else if (now >= state.gravityUntil) {
            state.gravityUntil = 0L;
        }

        tickMeteors(level, state);
    }

    private static void beginAurora(ServerLevel level) {
        level.players().forEach(player -> {
            player.displayClientMessage(Component.translatable("event.hollowechoes.aurora_begins"), true);
            level.playSound(null, player.blockPosition(), SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM,
                    SoundSource.AMBIENT, 0.9F, 0.55F);
        });

        int spawned = 0;
        for (ServerPlayer player : level.players()) {
            if (spawned >= 3) {
                break;
            }
            if (!level.canSeeSky(player.blockPosition())) {
                continue;
            }

            SkyMantaEntity manta = ModEntities.SKY_MANTA.get().create(level);
            if (manta == null) {
                continue;
            }

            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            double distance = 24.0D + level.random.nextDouble() * 12.0D;
            double x = player.getX() + Math.cos(angle) * distance;
            double z = player.getZ() + Math.sin(angle) * distance;
            double y = Math.min(level.getMaxBuildHeight() - 14.0D,
                    Math.max(118.0D, player.getY() + 34.0D));
            manta.moveTo(x, y, z, level.random.nextFloat() * 360.0F, 0.0F);
            manta.setNoGravity(true);
            if (level.addFreshEntity(manta)) {
                spawned++;
            }
        }
    }

    private static void tickAurora(ServerLevel level, SkyState state) {
        long now = level.getGameTime();
        if (now % 20L != 0L) {
            return;
        }

        double phase = now * 0.018D;
        for (ServerPlayer player : level.players()) {
            if (!level.canSeeSky(player.blockPosition()) || player.getY() > level.getMaxBuildHeight() - 45) {
                continue;
            }

            double baseY = Math.min(level.getMaxBuildHeight() - 12.0D,
                    Math.max(player.getY() + 26.0D, 105.0D));
            for (int i = 0; i < 16; i++) {
                double along = i * 3.2D - 24.0D;
                double wave = Math.sin(i * 0.34D + phase) * 3.8D;
                double x = player.getX() + along;
                double z = player.getZ() + 34.0D + Math.cos(i * 0.2D + phase) * 4.0D;
                level.sendParticles(ParticleTypes.END_ROD, x, baseY + wave, z,
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
                level.sendParticles(ParticleTypes.WAX_ON, x, baseY + wave + 1.5D, z + 4.0D,
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, baseY + wave + 3.0D, z + 8.0D,
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }

        if (now % 100L == 0L) {
            for (ServerPlayer player : level.players()) {
                AABB nearby = player.getBoundingBox().inflate(22.0D, 14.0D, 22.0D);
                for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, nearby,
                        entity -> entity.isAlive() && !(entity instanceof Player) && level.random.nextInt(5) == 0)) {
                    living.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 22, 0));
                    living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 50, 0));
                }
            }
        }
    }

    private static void beginMeteorShower(ServerLevel level) {
        level.players().forEach(player -> {
            player.displayClientMessage(Component.translatable("event.hollowechoes.meteor_shower_begins"), true);
            level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER,
                    SoundSource.AMBIENT, 0.8F, 0.72F);
        });
    }

    private static void tickMeteorShower(ServerLevel level, SkyState state) {
        long now = level.getGameTime();
        if (state.meteorsSpawned >= MAX_METEORS || now < state.nextMeteorAt) {
            return;
        }

        state.nextMeteorAt = now + 20L * (7L + level.random.nextInt(5));
        ServerPlayer targetPlayer = level.players().get(level.random.nextInt(level.players().size()));
        spawnMeteor(level, state, targetPlayer);
    }

    private static void spawnMeteor(ServerLevel level, SkyState state, ServerPlayer player) {
        double angle = level.random.nextDouble() * Math.PI * 2.0D;
        int radius = 16 + level.random.nextInt(14);
        int targetX = player.blockPosition().getX() + (int) Math.round(Math.cos(angle) * radius);
        int targetZ = player.blockPosition().getZ() + (int) Math.round(Math.sin(angle) * radius);
        int targetY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, targetX, targetZ);
        BlockPos target = new BlockPos(targetX, targetY, targetZ);

        if (!level.hasChunkAt(target) || target.getY() < level.getMinBuildHeight() + 5) {
            return;
        }

        BlockPos spawnPos = target.above(40);
        if (spawnPos.getY() >= level.getMaxBuildHeight() - 2 || !level.isEmptyBlock(spawnPos)) {
            return;
        }

        var magma = Blocks.MAGMA_BLOCK.defaultBlockState();
        level.setBlock(spawnPos, magma, 3);
        FallingBlockEntity meteor = FallingBlockEntity.fall(level, spawnPos, magma);
        meteor.setHurtsEntities(5.0F, 3);
        meteor.disableDrop();
        meteor.setSecondsOnFire(6);
        meteor.setDeltaMovement(0.0D, -0.72D, 0.0D);
        state.meteors.put(meteor.getUUID(), new MeteorData(target, level.getGameTime()));
        state.meteorsSpawned++;

        level.sendParticles(ParticleTypes.FLAME,
                meteor.getX(), meteor.getY(), meteor.getZ(),
                22, 0.6D, 0.4D, 0.6D, 0.035D);
        for (ServerPlayer online : level.players()) {
            if (online.distanceToSqr(target.getX(), target.getY(), target.getZ()) < 50.0D * 50.0D) {
                online.displayClientMessage(Component.translatable("event.hollowechoes.meteor_incoming"), true);
            }
        }
    }

    private static void tickMeteors(ServerLevel level, SkyState state) {
        Iterator<Map.Entry<UUID, MeteorData>> iterator = state.meteors.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, MeteorData> entry = iterator.next();
            Entity entity = level.getEntity(entry.getKey());
            MeteorData data = entry.getValue();

            if (entity instanceof FallingBlockEntity meteor) {
                if (level.getGameTime() % 4L == 0L) {
                    level.sendParticles(ParticleTypes.FLAME,
                            meteor.getX(), meteor.getY() + 0.2D, meteor.getZ(),
                            3, 0.22D, 0.24D, 0.22D, 0.015D);
                    level.sendParticles(ParticleTypes.LARGE_SMOKE,
                            meteor.getX(), meteor.getY(), meteor.getZ(),
                            1, 0.1D, 0.1D, 0.1D, 0.005D);
                }

                if (meteor.onGround() || meteor.getY() <= data.target().getY() + 1.0D
                        || level.getGameTime() - data.startedAt() > 100L) {
                    BlockPos impact = BlockPos.containing(meteor.getX(), data.target().getY(), meteor.getZ());
                    meteor.discard();
                    triggerMeteorImpact(level, impact);
                    iterator.remove();
                }
            } else {
                triggerMeteorImpact(level, data.target());
                iterator.remove();
            }
        }

        if (!state.meteorRewarded && state.meteorsSpawned >= MAX_METEORS && state.meteors.isEmpty()) {
            state.meteorRewarded = true;
            level.players().forEach(player ->
                    HollowEchoesAchievements.award(player, "astral_weather", "survived"));
        }
    }

    private static void triggerMeteorImpact(ServerLevel level, BlockPos impact) {
        if (!level.hasChunkAt(impact)) {
            return;
        }

        if (level.getBlockState(impact).is(Blocks.MAGMA_BLOCK)) {
            level.destroyBlock(impact, false);
        }
        double x = impact.getX() + 0.5D;
        double y = impact.getY() + 0.25D;
        double z = impact.getZ() + 0.5D;
        level.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.sendParticles(ParticleTypes.LAVA, x, y, z, 18, 0.75D, 0.5D, 0.75D, 0.04D);
        level.sendParticles(ParticleTypes.FLAME, x, y, z, 30, 0.9D, 0.4D, 0.9D, 0.06D);
        level.explode(null, x, y, z, 1.45F, Level.ExplosionInteraction.BLOCK);

        if (level.random.nextInt(4) == 0) {
            ItemEntity fragment = new ItemEntity(level, x, y + 0.5D, z,
                    new net.minecraft.world.item.ItemStack(ModItems.STAR_FRAGMENT.get()));
            level.addFreshEntity(fragment);
        }

        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(x, y, z) < 30.0D * 30.0D) {
                player.displayClientMessage(Component.translatable("event.hollowechoes.meteor_impact"), true);
            }
        }
    }

    private static void beginGravityStorm(ServerLevel level) {
        level.players().forEach(player -> {
            player.displayClientMessage(Component.translatable("event.hollowechoes.gravity_storm_begins"), true);
            level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER,
                    SoundSource.WEATHER, 1.0F, 0.55F);
        });
    }

    private static void tickGravityStorm(ServerLevel level, SkyState state) {
        long now = level.getGameTime();
        if (now < state.nextGravityWaveAt) {
            return;
        }
        state.nextGravityWaveAt = now + 20L * 9L;

        for (ServerPlayer player : level.players()) {
            if (!level.canSeeSky(player.blockPosition())) {
                continue;
            }

            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            double distance = 8.0D + level.random.nextDouble() * 14.0D;
            double x = player.getX() + Math.cos(angle) * distance;
            double z = player.getZ() + Math.sin(angle) * distance;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) x, (int) z);
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) {
                bolt.moveTo(x, y, z);
                bolt.setVisualOnly(true);
                level.addFreshEntity(bolt);
            }

            AABB wave = new AABB(x, y - 2.0D, z, x, y, z).inflate(16.0D, 10.0D, 16.0D);
            for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, wave,
                    entity -> entity.isAlive())) {
                if (living instanceof Player playerEntity && (playerEntity.isCreative() || playerEntity.isSpectator())) {
                    continue;
                }
                if (level.random.nextInt(4) == 0) {
                    living.addEffect(new MobEffectInstance(MobEffects.LEVITATION,
                            living instanceof Player ? 24 : 55, 0));
                    living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,
                            living instanceof Player ? 100 : 80, 0));
                }
            }

            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y + 1.0D, z,
                    36, 1.8D, 1.0D, 1.8D, 0.1D);
            level.sendParticles(ParticleTypes.CLOUD, x, y + 0.2D, z,
                    18, 1.4D, 0.12D, 1.4D, 0.025D);
        }
    }

    private static final class SkyState {
        private long nextAuroraEventAt;
        private long nextMeteorEventAt;
        private long nextGravityEventAt;
        private long auroraUntil;
        private long meteorUntil;
        private long gravityUntil;
        private long nextMeteorAt;
        private long nextGravityWaveAt;
        private int meteorsSpawned;
        private boolean meteorRewarded;
        private final Map<UUID, MeteorData> meteors = new HashMap<>();
    }

    private record MeteorData(BlockPos target, long startedAt) {
    }

    private SkyAnomalyEvents() {
    }
}
