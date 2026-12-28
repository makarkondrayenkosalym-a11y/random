package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.makarkondrayenkosalym.hollowechoes.HollowEchoesAchievements;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Low-frequency, server-authoritative oddities for familiar vanilla mobs.
 * Every spawned item is capped per pig; this event never edits terrain.
 */
@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class VanillaMobOdditiesEvent {
    private static final String PRISM_SHEEP_TAG = "hollowechoes_prism_sheep";
    private static final String PRISM_TICK_TAG = "hollowechoes_prism_tick";
    private static final String TREASURE_PIG_TAG = "hollowechoes_treasure_pig";
    private static final String TREASURE_PIG_DIGS_TAG = "hollowechoes_treasure_pig_digs";
    private static final String TREASURE_PIG_NEXT_DIG_TAG = "hollowechoes_treasure_pig_next_dig";

    private static final DyeColor[] PRISM_PALETTE = {
            DyeColor.RED, DyeColor.ORANGE, DyeColor.YELLOW, DyeColor.LIME,
            DyeColor.CYAN, DyeColor.LIGHT_BLUE, DyeColor.BLUE, DyeColor.PURPLE,
            DyeColor.MAGENTA, DyeColor.PINK
    };

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        if (event.getEntity() instanceof Sheep sheep
                && !sheep.getPersistentData().getBoolean(PRISM_SHEEP_TAG)
                && level.random.nextInt(4200) == 0) {
            sheep.getPersistentData().putBoolean(PRISM_SHEEP_TAG, true);
            sheep.getPersistentData().putInt(PRISM_TICK_TAG, 0);
            sheep.setColor(PRISM_PALETTE[level.random.nextInt(PRISM_PALETTE.length)]);
            sheep.setCustomName(Component.translatable("entity.hollowechoes.prism_sheep"));
            sheep.setCustomNameVisible(true);
            sheep.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 5, 0));
            level.sendParticles(ParticleTypes.END_ROD, sheep.getX(), sheep.getY() + 0.7D, sheep.getZ(),
                    14, 0.35D, 0.4D, 0.35D, 0.035D);
            level.playSound(null, sheep.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.NEUTRAL, 0.75F, 1.55F);
        }

        if (event.getEntity() instanceof Pig pig
                && !pig.getPersistentData().getBoolean(TREASURE_PIG_TAG)
                && level.random.nextInt(1800) == 0) {
            pig.getPersistentData().putBoolean(TREASURE_PIG_TAG, true);
            pig.getPersistentData().putInt(TREASURE_PIG_DIGS_TAG, 0);
            pig.getPersistentData().putLong(TREASURE_PIG_NEXT_DIG_TAG,
                    level.getGameTime() + 120L + level.random.nextInt(160));
            pig.setCustomName(Component.translatable("entity.hollowechoes.treasure_pig"));
            pig.setCustomNameVisible(true);
            pig.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 4, 0));
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    pig.getX(), pig.getY() + 0.65D, pig.getZ(), 8, 0.28D, 0.3D, 0.28D, 0.02D);
            level.playSound(null, pig.blockPosition(), SoundEvents.ITEM_PICKUP,
                    SoundSource.NEUTRAL, 0.55F, 0.7F);
        }
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (entity.level().isClientSide || !(entity.level() instanceof ServerLevel level)
                || entity.tickCount % 80 != 0) {
            return;
        }

        if (entity instanceof Sheep sheep
                && sheep.getPersistentData().getBoolean(PRISM_SHEEP_TAG)) {
            int index = sheep.getPersistentData().getInt(PRISM_TICK_TAG);
            sheep.setColor(PRISM_PALETTE[Math.floorMod(index, PRISM_PALETTE.length)]);
            sheep.getPersistentData().putInt(PRISM_TICK_TAG, index + 1);
            if (index % 2 == 0) {
                level.sendParticles(ParticleTypes.END_ROD, sheep.getX(), sheep.getY() + 0.65D, sheep.getZ(),
                        2, 0.18D, 0.25D, 0.18D, 0.012D);
            }
            return;
        }

        if (entity instanceof Pig pig
                && pig.getPersistentData().getBoolean(TREASURE_PIG_TAG)) {
            tickTreasurePig(level, pig);
            return;
        }

        if (entity instanceof Creeper creeper && creeper.isAlive()
                && creeper.getSwellDir() <= 0 && !creeper.isIgnited() && !creeper.isPowered()
                && level.random.nextInt(34) == 0) {
            // A harmless sneeze: never triggers or accelerates the creeper's fuse.
            creeper.setDeltaMovement(creeper.getDeltaMovement().add(0.0D, 0.13D, 0.0D));
            creeper.hasImpulse = true;
            level.sendParticles(ParticleTypes.CLOUD, creeper.getX(), creeper.getY() + 1.25D, creeper.getZ(),
                    9, 0.28D, 0.12D, 0.28D, 0.025D);
            level.playSound(null, creeper.blockPosition(), SoundEvents.CREEPER_HURT,
                    SoundSource.HOSTILE, 0.45F, 1.8F);
            return;
        }

        if (entity instanceof Skeleton skeleton && skeleton.isAlive()
                && skeleton.getTarget() != null && level.random.nextInt(32) == 0) {
            // The skeleton briefly fumbles its bow. This is a tiny window, not a stun-lock.
            skeleton.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 14, 0));
            level.sendParticles(ParticleTypes.CRIT, skeleton.getX(), skeleton.getY() + 1.25D, skeleton.getZ(),
                    6, 0.18D, 0.2D, 0.18D, 0.025D);
            level.playSound(null, skeleton.blockPosition(), SoundEvents.CROSSBOW_SHOOT,
                    SoundSource.HOSTILE, 0.35F, 0.55F);
        }
    }

    private static void tickTreasurePig(ServerLevel level, Pig pig) {
        if (!pig.isAlive() || !pig.onGround() || pig.isPassenger()
                || pig.getPersistentData().getInt(TREASURE_PIG_DIGS_TAG) >= 3
                || level.getGameTime() < pig.getPersistentData().getLong(TREASURE_PIG_NEXT_DIG_TAG)
                || level.random.nextInt(4) != 0) {
            return;
        }

        BlockPos groundPos = pig.blockPosition().below();
        if (!level.hasChunkAt(groundPos)) {
            return;
        }
        BlockState ground = level.getBlockState(groundPos);
        if (!ground.is(Blocks.DIRT) && !ground.is(Blocks.GRASS_BLOCK)
                && !ground.is(Blocks.COARSE_DIRT) && !ground.is(Blocks.ROOTED_DIRT)
                && !ground.is(Blocks.SAND) && !ground.is(Blocks.GRAVEL)) {
            pig.getPersistentData().putLong(TREASURE_PIG_NEXT_DIG_TAG, level.getGameTime() + 80L);
            return;
        }

        pig.getPersistentData().putInt(TREASURE_PIG_DIGS_TAG,
                pig.getPersistentData().getInt(TREASURE_PIG_DIGS_TAG) + 1);
        pig.getPersistentData().putLong(TREASURE_PIG_NEXT_DIG_TAG,
                level.getGameTime() + 200L + level.random.nextInt(200));

        int roll = level.random.nextInt(20);
        ItemStack treasure = switch (roll) {
            case 0, 1, 2, 3, 4 -> new ItemStack(Items.IRON_NUGGET, 2 + level.random.nextInt(3));
            case 5, 6, 7, 8 -> new ItemStack(Items.CARROT, 1 + level.random.nextInt(2));
            case 9, 10, 11, 12 -> new ItemStack(Items.FLINT, 1 + level.random.nextInt(2));
            case 13, 14, 15 -> new ItemStack(Items.COPPER_INGOT, 1);
            case 16, 17, 18 -> new ItemStack(Items.GOLD_NUGGET, 1 + level.random.nextInt(2));
            default -> new ItemStack(Items.EMERALD, 1);
        };

        ItemEntity drop = new ItemEntity(level, pig.getX(), pig.getY() + 0.25D, pig.getZ(), treasure);
        drop.setDefaultPickUpDelay();
        drop.setDeltaMovement((level.random.nextDouble() - 0.5D) * 0.18D,
                0.13D, (level.random.nextDouble() - 0.5D) * 0.18D);
        level.addFreshEntity(drop);

        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground),
                pig.getX(), pig.getY() + 0.1D, pig.getZ(),
                12, 0.22D, 0.12D, 0.22D, 0.06D);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                pig.getX(), pig.getY() + 0.65D, pig.getZ(),
                3, 0.2D, 0.22D, 0.2D, 0.015D);
        level.playSound(null, pig.blockPosition(), SoundEvents.GRAVEL_BREAK,
                SoundSource.NEUTRAL, 0.65F, 0.65F + level.random.nextFloat() * 0.3F);

        for (ServerPlayer viewer : level.getPlayers(player ->
                player.distanceToSqr(pig) <= 16.0D * 16.0D)) {
            HollowEchoesAchievements.award(viewer, "treasure_pig", "found");
        }

        if (pig.getPersistentData().getInt(TREASURE_PIG_DIGS_TAG) >= 3) {
            pig.setCustomName(Component.translatable("entity.hollowechoes.treasure_pig.finished"));
        }
    }

    private VanillaMobOdditiesEvent() {
    }
}
