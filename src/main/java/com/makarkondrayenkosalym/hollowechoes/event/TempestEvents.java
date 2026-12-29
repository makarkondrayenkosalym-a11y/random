package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.makarkondrayenkosalym.hollowechoes.HollowEchoesAchievements;
import com.makarkondrayenkosalym.hollowechoes.entity.ModEntities;
import com.makarkondrayenkosalym.hollowechoes.entity.TempestLeviathanEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TempestEvents {
    private static final Map<ServerLevel, TempestState> STATES = new WeakHashMap<>();
    private static final int EVENT_START = 13_000;
    private static final int EVENT_END = 22_900;
    private static final long EVENT_DURATION = 20L * 150L;

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)
                || !level.dimension().equals(Level.OVERWORLD)
                || level.getGameTime() % 5L != 0L) {
            return;
        }

        TempestState state = STATES.computeIfAbsent(level, ignored -> new TempestState());
        long timeOfDay = Math.floorMod(level.getDayTime(), 24_000L);
        long now = level.getGameTime();

        if (state.nextCycloneCheckAt == 0L) {
            state.nextCycloneCheckAt = now + 12_000L + level.random.nextInt(12_000);
        }
        if (level.isThundering() && timeOfDay >= EVENT_START && timeOfDay <= EVENT_END
                && now >= state.nextCycloneCheckAt && !level.players().isEmpty()) {
            beginTempest(level, state);
        }

        if (now < state.cycloneUntil) {
            tickCyclone(level, state);
        } else if (state.cycloneUntil != 0L) {
            finishTempest(level, state);
        }
    }

    private static void beginTempest(ServerLevel level, TempestState state) {
        long now = level.getGameTime();
        ServerPlayer witness = level.players().stream()
                .filter(player -> level.canSeeSky(player.blockPosition()))
                .findFirst().orElse(null);
        if (witness == null) {
            state.nextCycloneCheckAt = now + 4_000L;
            return;
        }

        BlockPos oceanSurface = findNearbyOcean(level, witness.blockPosition());
        if (oceanSurface == null) {
            state.nextCycloneCheckAt = now + 4_000L;
            return;
        }

        state.nextCycloneCheckAt = now + 48_000L + level.random.nextInt(48_000);
        state.cycloneUntil = now + EVENT_DURATION;
        state.center = oceanSurface;
        state.skywreck = new BlockPos(oceanSurface.getX(), Math.min(level.getMaxBuildHeight() - 34,
                Math.max(132, witness.blockPosition().getY() + 46)), oceanSurface.getZ());

        for (ServerPlayer player : level.players()) {
            player.displayClientMessage(Component.translatable("event.hollowechoes.tempest_begins"), true);
            level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER,
                    SoundSource.WEATHER, 1.2F, 0.58F);
        }

        buildSkywreck(level, state.skywreck);
        spawnLeviathan(level, state.skywreck);
        HollowEchoesAchievements.award(witness, "skywreck_found", "discovered");
    }

    private static BlockPos findNearbyOcean(ServerLevel level, BlockPos origin) {
        for (int attempt = 0; attempt < 36; attempt++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            int distance = 28 + level.random.nextInt(42);
            int x = origin.getX() + (int) Math.round(Math.cos(angle) * distance);
            int z = origin.getZ() + (int) Math.round(Math.sin(angle) * distance);
            BlockPos probe = new BlockPos(x, origin.getY(), z);
            if (!level.hasChunkAt(probe)) {
                continue;
            }
            int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            BlockPos surface = new BlockPos(x, surfaceY, z);
            if (level.hasChunkAt(surface) && level.getBiome(surface).is(BiomeTags.IS_OCEAN)
                    && surface.getY() > level.getMinBuildHeight() + 20) {
                return surface;
            }
        }
        return null;
    }

    private static void buildSkywreck(ServerLevel level, BlockPos center) {
        // A small, persistent floating island: a calcite crown over a tapered stone underside.
        for (int layer = -4; layer <= 0; layer++) {
            int radius = layer == 0 ? 6 : Math.max(2, 6 - (Math.abs(layer) + 1));
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz > radius * radius + 1) {
                        continue;
                    }
                    BlockPos pos = center.offset(dx, layer, dz);
                    if (!level.hasChunkAt(pos)) {
                        continue;
                    }
                    BlockState state = layer == 0
                            ? (Math.abs(dx) + Math.abs(dz) > 8 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState()
                            : Blocks.CALCITE.defaultBlockState())
                            : (layer < -2 ? Blocks.DEEPSLATE.defaultBlockState()
                            : Blocks.STONE.defaultBlockState());
                    level.setBlock(pos, state, 3);
                }
            }
        }

        // Broken airship deck, ribs and a snapped mast.
        for (int x = -5; x <= 5; x++) {
            for (int z = -2; z <= 2; z++) {
                if (Math.abs(x) == 5 && Math.abs(z) == 2 && level.random.nextBoolean()) {
                    continue;
                }
                BlockPos deck = center.offset(x, 1, z);
                if (level.hasChunkAt(deck)) {
                    level.setBlock(deck, Blocks.DARK_OAK_PLANKS.defaultBlockState(), 3);
                }
            }
        }

        for (int x : new int[]{-5, -3, 3, 5}) {
            for (int y = 2; y <= 4; y++) {
                BlockPos rib = center.offset(x, y, -2);
                if (level.hasChunkAt(rib)) {
                    level.setBlock(rib, Blocks.DARK_OAK_LOG.defaultBlockState(), 3);
                }
            }
        }

        for (int y = 2; y <= 8; y++) {
            BlockPos mast = center.offset(0, y, -1);
            if (level.hasChunkAt(mast)) {
                level.setBlock(mast, Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), 3);
            }
        }
        for (int x = -3; x <= 3; x++) {
            BlockPos sail = center.offset(x, 6, -1);
            if (level.hasChunkAt(sail)) {
                level.setBlock(sail, (x % 2 == 0 ? Blocks.CYAN_WOOL : Blocks.LIGHT_BLUE_WOOL)
                        .defaultBlockState(), 3);
            }
        }

        for (int x : new int[]{-4, 4}) {
            BlockPos chain = center.offset(x, 0, 0);
            BlockPos lantern = center.offset(x, -1, 0);
            if (level.hasChunkAt(chain)) {
                level.setBlock(chain, Blocks.CHAIN.defaultBlockState(), 3);
            }
            if (level.hasChunkAt(lantern)) {
                level.setBlock(lantern, Blocks.SOUL_LANTERN.defaultBlockState(), 3);
            }
        }

        BlockPos chestPos = center.offset(0, 2, 2);
        if (level.hasChunkAt(chestPos)) {
            level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
            if (level.getBlockEntity(chestPos) instanceof RandomizableContainerBlockEntity chest) {
                chest.setLootTable(new ResourceLocation(HollowEchoes.MOD_ID, "chests/skywreck_cache"),
                        level.random.nextLong());
            }
        }

        level.sendParticles(ParticleTypes.CLOUD,
                center.getX() + 0.5D, center.getY() + 3.0D, center.getZ() + 0.5D,
                70, 5.0D, 2.0D, 5.0D, 0.025D);
        level.sendParticles(ParticleTypes.END_ROD,
                center.getX() + 0.5D, center.getY() + 2.0D, center.getZ() + 0.5D,
                30, 4.0D, 1.2D, 4.0D, 0.04D);
    }

    private static void spawnLeviathan(ServerLevel level, BlockPos skywreck) {
        TempestLeviathanEntity leviathan = ModEntities.TEMPEST_LEVIATHAN.get().create(level);
        if (leviathan == null) {
            return;
        }
        leviathan.moveTo(skywreck.getX() + 0.5D, skywreck.getY() + 15.0D,
                skywreck.getZ() + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
        leviathan.setNoGravity(true);
        level.addFreshEntity(leviathan);
    }

    private static void tickCyclone(ServerLevel level, TempestState state) {
        if (state.center == null) {
            return;
        }

        long now = level.getGameTime();
        BlockPos center = state.center;

        // Rotating particle rings make the full height of the waterspout visible.
        if (now % 10L == 0L) {
            double phase = now * 0.16D;
            for (int ring = 0; ring < 6; ring++) {
                double y = center.getY() + 3.0D + ring * 7.5D;
                double radius = 2.8D + ring * 1.2D;
                for (int point = 0; point < 8; point++) {
                    double angle = phase + point * (Math.PI * 2.0D / 8.0D) + ring * 0.32D;
                    double x = center.getX() + 0.5D + Math.cos(angle) * radius;
                    double z = center.getZ() + 0.5D + Math.sin(angle) * radius;
                    level.sendParticles(ring % 2 == 0 ? ParticleTypes.CLOUD : ParticleTypes.SPLASH,
                            x, y, z, 2, 0.18D, 0.5D, 0.18D, 0.015D);
                }
            }
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    center.getX() + 0.5D, center.getY() + 36.0D, center.getZ() + 0.5D,
                    8, 2.0D, 1.0D, 2.0D, 0.08D);
        }

        AABB pullArea = new AABB(center).inflate(23.0D, 54.0D, 23.0D);
        for (Entity entity : level.getEntitiesOfClass(Entity.class, pullArea,
                candidate -> candidate.isAlive() && (candidate instanceof Player
                        || candidate instanceof net.minecraft.world.entity.Mob
                        || candidate instanceof Boat || candidate instanceof ItemEntity))) {
            if (entity instanceof Player player && (player.isCreative() || player.isSpectator()
                    || !level.canSeeSky(player.blockPosition()))) {
                continue;
            }

            double dx = center.getX() + 0.5D - entity.getX();
            double dz = center.getZ() + 0.5D - entity.getZ();
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance < 1.2D || distance > 23.0D) {
                continue;
            }

            double strength = 0.035D + (1.0D - distance / 23.0D) * 0.12D;
            double lift = entity instanceof Player ? 0.018D : 0.035D;
            entity.setDeltaMovement(entity.getDeltaMovement().add(
                    dx / distance * strength, lift, dz / distance * strength));
        }

        if (now % 100L == 0L) {
            for (ServerPlayer player : level.players()) {
                if (player.distanceToSqr(center.getX(), center.getY(), center.getZ()) < 50.0D * 50.0D) {
                    player.displayClientMessage(Component.translatable("event.hollowechoes.cyclone_warning"), true);
                }
            }
        }
    }

    private static void finishTempest(ServerLevel level, TempestState state) {
        state.cycloneUntil = 0L;
        for (ServerPlayer player : level.players()) {
            if (state.center != null && player.distanceToSqr(state.center.getX(),
                    state.center.getY(), state.center.getZ()) < 60.0D * 60.0D) {
                HollowEchoesAchievements.award(player, "tempest_survivor", "survived");
                player.displayClientMessage(Component.translatable("event.hollowechoes.tempest_fades"), true);
            }
        }
    }

    private static final class TempestState {
        private long nextCycloneCheckAt;
        private long cycloneUntil;
        private BlockPos center;
        private BlockPos skywreck;
    }

    private TempestEvents() {
    }
}
