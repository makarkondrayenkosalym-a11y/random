package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.makarkondrayenkosalym.hollowechoes.entity.HorizonTitanEntity;
import com.makarkondrayenkosalym.hollowechoes.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class HorizonTitanEvents {
    private static final String NEXT_TITAN_CHECK = "hollowechoes_next_horizon_titan_check";

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || !player.isAlive() || player.tickCount % 60 != 0) {
            return;
        }

        ServerLevel level = player.serverLevel();
        if (!level.dimension().equals(Level.OVERWORLD) || !level.canSeeSky(player.blockPosition())) {
            return;
        }

        long timeOfDay = Math.floorMod(level.getDayTime(), 24_000L);
        if (timeOfDay < 1_000L || timeOfDay > 13_500L) {
            return;
        }

        long now = level.getGameTime();
        long next = player.getPersistentData().getLong(NEXT_TITAN_CHECK);
        if (next == 0L) {
            player.getPersistentData().putLong(NEXT_TITAN_CHECK,
                    now + 24_000L + level.random.nextInt(32_000));
            return;
        }
        if (now < next) {
            return;
        }
        player.getPersistentData().putLong(NEXT_TITAN_CHECK,
                now + 24_000L + level.random.nextInt(48_000));

        if (level.random.nextInt(3) != 0) {
            return;
        }
        if (!level.getEntitiesOfClass(HorizonTitanEntity.class,
                player.getBoundingBox().inflate(720.0D), entity -> entity.isAlive()).isEmpty()) {
            return;
        }

        spawnOnHorizon(level, player);
    }

    private static void spawnOnHorizon(ServerLevel level, ServerPlayer player) {
        double yaw = Math.toRadians(player.getYRot());
        double forwardX = -Math.sin(yaw);
        double forwardZ = Math.cos(yaw);
        double sideX = -forwardZ;
        double sideZ = forwardX;

        for (int attempt = 0; attempt < 12; attempt++) {
            double distance = 138.0D + level.random.nextDouble() * 34.0D;
            double offset = (level.random.nextDouble() - 0.5D) * 62.0D;
            int x = MthFloor(player.getX() + forwardX * distance + sideX * offset);
            int z = MthFloor(player.getZ() + forwardZ * distance + sideZ * offset);
            BlockPos column = new BlockPos(x, player.blockPosition().getY(), z);
            if (!level.hasChunkAt(column)) {
                continue;
            }

            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos spawnPos = new BlockPos(x, y, z);
            if (y <= level.getMinBuildHeight() + 2 || y >= level.getMaxBuildHeight() - 120
                    || level.getFluidState(spawnPos.below()).isEmpty() == false) {
                continue;
            }

            HorizonTitanEntity titan = ModEntities.HORIZON_TITAN.get().create(level);
            if (titan == null) {
                return;
            }

            titan.moveTo(x + 0.5D, y, z + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
            titan.setVariant(level.random.nextInt(3));
            boolean startsHunting = level.random.nextInt(5) == 0;
            titan.setAggressiveMode(startsHunting);

            double travelX = sideX * (level.random.nextBoolean() ? 1.0D : -1.0D);
            double travelZ = sideZ * (level.random.nextBoolean() ? 1.0D : -1.0D);
            titan.setWanderDirection(travelX, travelZ);

            Component name = Component.translatable("entity.hollowechoes.horizon_titan.variant."
                    + titan.getVariant());
            titan.setCustomName(name);
            titan.setCustomNameVisible(false);

            if (level.addFreshEntity(titan)) {
                level.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL,
                        SoundSource.AMBIENT, 2.8F, 0.48F + level.random.nextFloat() * 0.16F);
                level.sendParticles(ParticleTypes.ASH,
                        player.getX() + forwardX * 25.0D, player.getY() + 2.0D,
                        player.getZ() + forwardZ * 25.0D,
                        14, 2.0D, 0.6D, 2.0D, 0.02D);
                player.displayClientMessage(Component.translatable(
                        startsHunting ? "event.hollowechoes.titan_hunting" : "event.hollowechoes.titan_horizon")
                        , true);
            }
            return;
        }
    }

    private static int MthFloor(double value) {
        return (int) Math.floor(value);
    }

    private HorizonTitanEvents() {
    }
}
