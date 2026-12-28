package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.makarkondrayenkosalym.hollowechoes.HollowEchoesAchievements;
import com.makarkondrayenkosalym.hollowechoes.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class VanillaBellEchoEvent {
    private static final String NEXT_BELL_ECHO = "hollowechoes_next_bell_echo";
    private static final int NIGHT_START = 13_000;
    private static final int NIGHT_END = 23_000;

    @SubscribeEvent
    public static void onBellRung(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND
                || !(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof ServerPlayer player)
                || !level.getBlockState(event.getPos()).is(Blocks.BELL)) {
            return;
        }

        long timeOfDay = Math.floorMod(level.getDayTime(), 24_000L);
        if (timeOfDay < NIGHT_START || timeOfDay > NIGHT_END) {
            return;
        }

        long now = level.getGameTime();
        if (now < player.getPersistentData().getLong(NEXT_BELL_ECHO)) {
            return;
        }
        player.getPersistentData().putLong(NEXT_BELL_ECHO, now + 400L);
        if (level.random.nextInt(3) != 0) {
            return;
        }

        BlockPos bellPos = event.getPos();
        int marked = 0;
        AABB searchArea = new AABB(bellPos).inflate(20.0D);
        for (Mob mob : level.getEntitiesOfClass(Mob.class, searchArea,
                candidate -> candidate.isAlive() && candidate instanceof Enemy)) {
            mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 8));
            marked++;
        }

        boolean summoned = summonEchoMite(level, bellPos, player);
        level.sendParticles(ParticleTypes.ASH,
                bellPos.getX() + 0.5D, bellPos.getY() + 1.0D, bellPos.getZ() + 0.5D,
                28, 0.8D, 0.6D, 0.8D, 0.015D);
        level.playSound(null, bellPos, SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.AMBIENT, 0.9F, 0.52F);

        player.displayClientMessage(Component.translatable(
                summoned ? "event.hollowechoes.bell_answered" : "event.hollowechoes.bell_echoed",
                marked), true);
        HollowEchoesAchievements.award(player, "false_bell", "answered");
    }

    private static boolean summonEchoMite(ServerLevel level, BlockPos bellPos, ServerPlayer player) {
        double angle = level.random.nextDouble() * Math.PI * 2.0D;
        int distance = 7 + level.random.nextInt(4);
        int x = bellPos.getX() + (int) Math.round(Math.cos(angle) * distance);
        int z = bellPos.getZ() + (int) Math.round(Math.sin(angle) * distance);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos spawnPos = new BlockPos(x, y, z);

        if (!level.isEmptyBlock(spawnPos) || !level.isEmptyBlock(spawnPos.above())
                || !level.getBlockState(spawnPos.below()).isFaceSturdy(level, spawnPos.below(), Direction.UP)) {
            return false;
        }
        return ModEntities.ECHO_MITE.get().spawn(level, spawnPos, MobSpawnType.EVENT) != null;
    }

    private VanillaBellEchoEvent() {
    }
}
