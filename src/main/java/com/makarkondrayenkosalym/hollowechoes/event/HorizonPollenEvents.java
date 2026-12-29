package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.makarkondrayenkosalym.hollowechoes.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class HorizonPollenEvents {
    private static final String NEXT_HARVEST = "hollowechoes_next_pollen_harvest";
    private static final String CLOUD_UNTIL = "hollowechoes_pollen_cloud_until";
    private static final String CLOUD_X = "hollowechoes_pollen_cloud_x";
    private static final String CLOUD_Y = "hollowechoes_pollen_cloud_y";
    private static final String CLOUD_Z = "hollowechoes_pollen_cloud_z";
    private static final String NEXT_AFFECT = "hollowechoes_pollen_next_affect";
    private static final int MAX_ACTIVE_CLOUDS = 3;

    @SubscribeEvent
    public static void onFlowerHarvest(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(player.level() instanceof ServerLevel level)
                || !event.getItemStack().isEmpty()
                || !event.getLevel().getBlockState(event.getPos()).is(BlockTags.FLOWERS)) {
            return;
        }

        long now = level.getGameTime();
        if (now < player.getPersistentData().getLong(NEXT_HARVEST)) {
            return;
        }
        player.getPersistentData().putLong(NEXT_HARVEST, now + 30L);

        int amount = 1 + level.random.nextInt(2);
        ItemStack pollen = new ItemStack(ModItems.POLLEN.get(), amount);
        if (!player.getInventory().add(pollen)) {
            player.drop(pollen, false);
        }

        BlockPos pos = event.getPos();
        level.sendParticles(ParticleTypes.WHITE_ASH,
                pos.getX() + 0.5D, pos.getY() + 0.7D, pos.getZ() + 0.5D,
                22, 0.3D, 0.35D, 0.3D, 0.035D);
        level.sendParticles(ParticleTypes.SNOWFLAKE,
                pos.getX() + 0.5D, pos.getY() + 0.85D, pos.getZ() + 0.5D,
                8, 0.2D, 0.2D, 0.2D, 0.015D);
        level.playSound(null, pos, SoundEvents.BEE_POLLINATE,
                SoundSource.BLOCKS, 0.5F, 0.8F + level.random.nextFloat() * 0.25F);
        player.displayClientMessage(Component.translatable("message.hollowechoes.pollen_gathered", amount), true);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    /** White pollen motes occasionally drift up from nearby flowers in daylight. */
    @SubscribeEvent
    public static void onPollenDrift(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || !player.isAlive() || player.tickCount % 100 != 0
                || !(player.level() instanceof ServerLevel level)) {
            return;
        }

        long timeOfDay = Math.floorMod(level.getDayTime(), 24_000L);
        if (timeOfDay < 1_000L || timeOfDay > 13_800L || !level.canSeeSky(player.blockPosition())) {
            return;
        }

        int emitted = 0;
        for (int attempt = 0; attempt < 36 && emitted < 4; attempt++) {
            int x = player.blockPosition().getX() + level.random.nextInt(25) - 12;
            int y = player.blockPosition().getY() + level.random.nextInt(9) - 4;
            int z = player.blockPosition().getZ() + level.random.nextInt(25) - 12;
            BlockPos pos = new BlockPos(x, y, z);
            if (!level.hasChunkAt(pos) || !level.getBlockState(pos).is(BlockTags.FLOWERS)) {
                continue;
            }

            level.sendParticles(ParticleTypes.WHITE_ASH,
                    x + 0.5D, y + 0.8D, z + 0.5D,
                    6 + level.random.nextInt(5), 0.25D, 0.25D, 0.25D, 0.012D);
            level.sendParticles(ParticleTypes.SNOWFLAKE,
                    x + 0.5D, y + 0.9D, z + 0.5D,
                    2, 0.15D, 0.2D, 0.15D, 0.008D);

            for (Bee bee : level.getEntitiesOfClass(Bee.class,
                    new AABB(pos).inflate(8.0D), candidate -> candidate.isAlive())) {
                if (level.random.nextInt(4) == 0) {
                    bee.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 70, 0, true, false));
                }
            }
            emitted++;
        }
    }

    /**
     * The cigarette leaves a short-lived white pollen cloud at the smoking spot.
     * Each nearby creature is affected only once every few seconds; no chunks are loaded.
     */
    @SubscribeEvent
    public static void onPollenCloudTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)
                || level.getGameTime() % 10L != 0L) {
            return;
        }

        long now = level.getGameTime();
        int activeClouds = 0;
        for (ServerPlayer source : level.players()) {
            var data = source.getPersistentData();
            if (data.getLong(CLOUD_UNTIL) <= now) {
                continue;
            }
            if (++activeClouds > MAX_ACTIVE_CLOUDS) {
                break;
            }

            double x = data.getDouble(CLOUD_X);
            double y = data.getDouble(CLOUD_Y);
            double z = data.getDouble(CLOUD_Z);
            BlockPos center = BlockPos.containing(x, y, z);
            if (!level.hasChunkAt(center)) {
                continue;
            }

            level.sendParticles(ParticleTypes.WHITE_ASH,
                    x, y, z, 32, 3.7D, 2.4D, 3.7D, 0.035D);
            level.sendParticles(ParticleTypes.CLOUD,
                    x, y + 0.1D, z, 10, 2.7D, 1.3D, 2.7D, 0.018D);
            if (now % 20L == 0L) {
                level.sendParticles(ParticleTypes.SNOWFLAKE,
                        x, y + 0.5D, z, 12, 3.2D, 2.3D, 3.2D, 0.02D);
            }

            if (now % 40L == 0L) {
                spreadPollenMadness(level, x, y, z);
            }
        }
    }

    private static void spreadPollenMadness(ServerLevel level, double x, double y, double z) {
        AABB area = new AABB(x - 14.0D, y - 8.0D, z - 14.0D,
                x + 14.0D, y + 8.0D, z + 14.0D);

        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area,
                candidate -> candidate.isAlive() && !candidate.isSpectator())) {
            if (entity.distanceToSqr(x, y, z) > 14.0D * 14.0D) {
                continue;
            }

            long now = level.getGameTime();
            if (entity.getPersistentData().getLong(NEXT_AFFECT) > now) {
                continue;
            }
            entity.getPersistentData().putLong(NEXT_AFFECT, now + 55L + level.random.nextInt(35));

            if (entity instanceof ServerPlayer nearbyPlayer) {
                nearbyPlayer.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 20 * 8, 0, false, false));
                if (level.random.nextInt(4) == 0) {
                    nearbyPlayer.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 22, 0, false, false));
                }
                if (level.random.nextInt(7) == 0) {
                    nearbyPlayer.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 18, 0));
                }
                continue;
            }

            if (!(entity instanceof Mob mob) || mob.isPassenger()) {
                continue;
            }

            int madness = level.random.nextInt(5);
            switch (madness) {
                case 0 -> {
                    mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 90, 2, true, false));
                    pollenDash(level, mob, 0.8D, 0.2D);
                }
                case 1 -> {
                    mob.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 22, 0, true, false));
                    mob.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 110, 0, true, false));
                    pollenDash(level, mob, 0.25D, 0.62D);
                }
                case 2 -> {
                    mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 55, 1, true, false));
                    pollenDash(level, mob, 0.45D, 0.16D);
                }
                case 3 -> {
                    mob.addEffect(new MobEffectInstance(MobEffects.JUMP, 100, 2, true, false));
                    pollenDash(level, mob, 0.3D, 0.72D);
                }
                default -> {
                    mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, true, false));
                    pollenDash(level, mob, 0.65D, 0.25D);
                }
            }

            if (mob instanceof Bee bee) {
                bee.getNavigation().moveTo(x, y + 1.5D, z, 1.8D);
                level.sendParticles(ParticleTypes.WHITE_ASH,
                        bee.getX(), bee.getY(), bee.getZ(), 8, 0.25D, 0.25D, 0.25D, 0.025D);
            } else if (mob instanceof Chicken) {
                mob.playSound(SoundEvents.CHICKEN_AMBIENT, 0.7F, 1.8F);
            } else if (mob instanceof Pig) {
                mob.playSound(SoundEvents.PIG_AMBIENT, 0.75F, 1.7F);
            } else if (mob instanceof Cow) {
                mob.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, true, false));
                mob.playSound(SoundEvents.COW_AMBIENT, 0.7F, 1.6F);
            } else if (mob instanceof Sheep sheep) {
                sheep.setColor(DyeColor.byId(level.random.nextInt(16)));
                mob.playSound(SoundEvents.SHEEP_AMBIENT, 0.7F, 1.65F);
            } else if (mob instanceof Villager) {
                mob.playSound(SoundEvents.VILLAGER_CELEBRATE, 0.55F, 1.7F);
            }

            level.sendParticles(ParticleTypes.WHITE_ASH,
                    mob.getX(), mob.getY() + mob.getBbHeight() * 0.5D, mob.getZ(),
                    12, 0.45D, 0.45D, 0.45D, 0.035D);
        }
    }

    private static void pollenDash(ServerLevel level, Entity entity, double horizontal, double vertical) {
        double angle = level.random.nextDouble() * Math.PI * 2.0D;
        double dx = Math.cos(angle) * horizontal;
        double dz = Math.sin(angle) * horizontal;
        double dy = vertical + level.random.nextDouble() * 0.12D;
        BlockPos destination = BlockPos.containing(entity.getX() + dx, entity.getY() + dy, entity.getZ() + dz);
        if (!level.hasChunkAt(destination) || !level.noCollision(entity, entity.getBoundingBox().move(dx, dy, dz))) {
            return;
        }
        entity.setDeltaMovement(entity.getDeltaMovement().add(dx, dy, dz));
        entity.hasImpulse = true;
    }

    private HorizonPollenEvents() {
    }
}
