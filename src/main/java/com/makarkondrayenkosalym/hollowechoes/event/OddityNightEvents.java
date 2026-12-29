package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.makarkondrayenkosalym.hollowechoes.HollowEchoesAchievements;
import com.makarkondrayenkosalym.hollowechoes.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class OddityNightEvents {
    private static final String LAST_EVENT_NIGHT = "hollowechoes_last_odd_night";
    private static final String NEXT_ATTEMPT = "hollowechoes_next_odd_night_attempt";
    private static final int NIGHT_START = 13_000;
    private static final int NIGHT_END = 23_000;

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || !player.isAlive()) {
            return;
        }

        ServerLevel level = player.serverLevel();
        if (!level.dimension().equals(Level.OVERWORLD)) {
            return;
        }

        long dayTime = level.getDayTime();
        long timeOfDay = Math.floorMod(dayTime, 24_000L);
        if (timeOfDay < NIGHT_START || timeOfDay > NIGHT_END) {
            return;
        }

        long nightNumber = Math.floorDiv(dayTime, 24_000L);
        if (player.getPersistentData().getLong(LAST_EVENT_NIGHT) == nightNumber + 1L) {
            return;
        }

        long now = level.getGameTime();
        var data = player.getPersistentData();
        if (now < data.getLong(NEXT_ATTEMPT)) {
            return;
        }

        // Failed rolls no longer consume the entire night.
        data.putLong(NEXT_ATTEMPT, now + 1_200L + level.random.nextInt(600));
        if (level.random.nextInt(3) != 0) {
            return;
        }

        data.putLong(LAST_EVENT_NIGHT, nightNumber + 1L);
        triggerAmbush(level, player);
    }

    private static void triggerAmbush(ServerLevel level, ServerPlayer player) {
        player.displayClientMessage(Component.translatable("event.hollowechoes.wrong_night"), true);
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.AMBIENT, 1.0F, 0.58F);
        level.sendParticles(ParticleTypes.ASH,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                22, 0.6D, 0.5D, 0.6D, 0.018D);

        EntityType<? extends Mob> attacker = chooseAttacker(level, player);
        int spawned = 0;
        for (int attempt = 0; attempt < 10 && spawned < 2; attempt++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            int distance = 9 + level.random.nextInt(7);
            int x = player.blockPosition().getX() + (int) Math.round(Math.cos(angle) * distance);
            int z = player.blockPosition().getZ() + (int) Math.round(Math.sin(angle) * distance);
            BlockPos probe = new BlockPos(x, player.blockPosition().getY(), z);
            if (!level.hasChunkAt(probe)) {
                continue;
            }
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos spawnPos = new BlockPos(x, y, z);

            if (!level.getBlockState(spawnPos).isAir()
                    || !level.getBlockState(spawnPos.above()).isAir()
                    || !level.getBlockState(spawnPos.below())
                    .isFaceSturdy(level, spawnPos.below(), Direction.UP)) {
                continue;
            }

            if (attacker.spawn(level, spawnPos, MobSpawnType.EVENT) != null) {
                spawned++;
            }
        }

        if (spawned == 0) {
            player.displayClientMessage(Component.translatable("event.hollowechoes.no_ambush"), true);
        } else {
            HollowEchoesAchievements.award(player, "wrong_night", "ambushed");
        }
    }

    private static EntityType<? extends Mob> chooseAttacker(ServerLevel level, Player player) {
        var biome = level.getBiome(player.blockPosition());
        if (biome.is(Biomes.DESERT) || biome.is(Biomes.BADLANDS)
                || biome.is(Biomes.ERODED_BADLANDS) || biome.is(Biomes.WOODED_BADLANDS)) {
            return ModEntities.SAND_SKITTER.get();
        }
        if (biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP)) {
            return ModEntities.BOG_HOPPER.get();
        }
        if (player.getY() <= 48) {
            return ModEntities.ECHO_MITE.get();
        }
        return level.random.nextBoolean()
                ? ModEntities.LAND_SQUID.get()
                : ModEntities.PANTRY_THIEF.get();
    }

    private OddityNightEvents() {
    }
}
