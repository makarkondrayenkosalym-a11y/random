package com.makarkondrayenkosalym.hollowechoes.item;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoesAchievements;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public final class OddOmenItem extends Item {
    private static final int COOLDOWN_TICKS = 20 * 30;
    private static final int CHICKEN_RAIN_COUNT = 20;
    private static final String[] OMEN_MESSAGES = {
            "message.hollowechoes.oracle.speed",
            "message.hollowechoes.oracle.jump",
            "message.hollowechoes.oracle.slow_fall",
            "message.hollowechoes.oracle.luck",
            "message.hollowechoes.oracle.glowing",
            "message.hollowechoes.oracle.nausea",
            "message.hollowechoes.oracle.slowness",
            "message.hollowechoes.oracle.night_vision",
            "message.hollowechoes.oracle.weakness",
            "message.hollowechoes.oracle.chicken_rain",
            "message.hollowechoes.oracle.bat_party",
            "message.hollowechoes.oracle.frog_parade",
            "message.hollowechoes.oracle.rainbow_sheep",
            "message.hollowechoes.oracle.pig_parade",
            "message.hollowechoes.oracle.potato_rain",
            "message.hollowechoes.oracle.mob_glow",
            "message.hollowechoes.oracle.gravity_hiccup",
            "message.hollowechoes.oracle.hostile_updraft",
            "message.hollowechoes.oracle.mob_parade",
            "message.hollowechoes.oracle.emerald_hiccup"
    };

    public OddOmenItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            int omen = serverLevel.random.nextInt(OMEN_MESSAGES.length);
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            player.displayClientMessage(Component.translatable(OMEN_MESSAGES[omen])
                    .withStyle(ChatFormatting.LIGHT_PURPLE), true);

            switch (omen) {
                case 0 -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 10));
                case 1 -> player.addEffect(new MobEffectInstance(MobEffects.JUMP, 20 * 10));
                case 2 -> player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 12));
                case 3 -> player.addEffect(new MobEffectInstance(MobEffects.LUCK, 20 * 20));
                case 4 -> player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 7));
                case 5 -> player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 20 * 5));
                case 6 -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20 * 7));
                case 7 -> player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 15));
                case 8 -> player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 20 * 9));
                case 9 -> {
                    int spawned = spawnChickenShower(serverLevel, player);
                    if (spawned > 0) {
                        if (player instanceof ServerPlayer serverPlayer) {
                            HollowEchoesAchievements.award(serverPlayer, "sky_chickens", "chicken_rain");
                        }
                        player.displayClientMessage(Component.translatable(
                                "message.hollowechoes.oracle.chickens_arrived", spawned)
                                .withStyle(ChatFormatting.GOLD), true);
                    } else {
                        player.displayClientMessage(Component.translatable("message.hollowechoes.oracle.chickens_blocked")
                                .withStyle(ChatFormatting.GRAY), true);
                    }
                }
                case 10 -> {
                    int spawned = spawnMobParty(serverLevel, player, EntityType.BAT, 8, true, false);
                    reportSummon(player, "message.hollowechoes.oracle.bats_arrived", spawned);
                }
                case 11 -> {
                    int spawned = spawnMobParty(serverLevel, player, EntityType.FROG, 6, false, false);
                    reportSummon(player, "message.hollowechoes.oracle.frogs_arrived", spawned);
                }
                case 12 -> {
                    int spawned = spawnMobParty(serverLevel, player, EntityType.SHEEP, 4, false, true);
                    reportSummon(player, "message.hollowechoes.oracle.sheep_arrived", spawned);
                }
                case 13 -> {
                    int spawned = spawnMobParty(serverLevel, player, EntityType.PIG, 4, false, false);
                    reportSummon(player, "message.hollowechoes.oracle.pigs_arrived", spawned);
                }
                case 14 -> {
                    int dropped = dropPotatoRain(serverLevel, player);
                    player.displayClientMessage(Component.translatable(
                            "message.hollowechoes.oracle.potatoes_arrived", dropped)
                            .withStyle(ChatFormatting.GOLD), true);
                }
                case 15 -> {
                    int affected = 0;
                    for (Mob mob : serverLevel.getEntitiesOfClass(Mob.class,
                            player.getBoundingBox().inflate(24.0D), Mob::isAlive)) {
                        mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 12, 0));
                        affected++;
                    }
                    player.displayClientMessage(Component.translatable(
                            "message.hollowechoes.oracle.glowing_mobs", affected)
                            .withStyle(ChatFormatting.AQUA), true);
                }
                case 16 -> {
                    player.addEffect(new MobEffectInstance(MobEffects.JUMP, 20 * 12, 1));
                    player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 12, 0));
                }
                case 17 -> {
                    int affected = 0;
                    for (Mob mob : serverLevel.getEntitiesOfClass(Mob.class,
                            player.getBoundingBox().inflate(18.0D, 10.0D, 18.0D),
                            candidate -> candidate.isAlive() && candidate instanceof net.minecraft.world.entity.monster.Enemy)) {
                        mob.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 20 * 3, 0));
                        affected++;
                    }
                    player.displayClientMessage(Component.translatable(
                            "message.hollowechoes.oracle.hostiles_lifted", affected)
                            .withStyle(ChatFormatting.LIGHT_PURPLE), true);
                }
                case 18 -> {
                    int affected = 0;
                    for (Mob mob : serverLevel.getEntitiesOfClass(Mob.class,
                            player.getBoundingBox().inflate(20.0D), candidate ->
                                    candidate.isAlive() && !(candidate instanceof net.minecraft.world.entity.monster.Enemy))) {
                        mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 10, 1));
                        affected++;
                    }
                    player.displayClientMessage(Component.translatable(
                            "message.hollowechoes.oracle.critters_racing", affected)
                            .withStyle(ChatFormatting.GREEN), true);
                }
                case 19 -> {
                    ItemEntity emerald = new ItemEntity(serverLevel, player.getX(), player.getY() + 1.4D,
                            player.getZ(), new net.minecraft.world.item.ItemStack(Items.EMERALD,
                            1 + serverLevel.random.nextInt(3)));
                    emerald.setDeltaMovement((serverLevel.random.nextDouble() - 0.5D) * 0.2D,
                            0.18D, (serverLevel.random.nextDouble() - 0.5D) * 0.2D);
                    serverLevel.addFreshEntity(emerald);
                }
                default -> {
                }
            }

            serverLevel.sendParticles(ParticleTypes.ENCHANT,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    24, 0.55D, 0.55D, 0.55D, 0.7D);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 0.85F, 0.65F + serverLevel.random.nextFloat() * 0.7F);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static int spawnChickenShower(ServerLevel level, Player player) {
        int nearby = level.getEntitiesOfClass(Chicken.class,
                player.getBoundingBox().inflate(32.0D, 12.0D, 32.0D), Chicken::isAlive).size();
        int allowance = Math.max(0, 64 - nearby);
        int spawned = 0;

        for (int i = 0; i < Math.min(CHICKEN_RAIN_COUNT, allowance); i++) {
            for (int attempt = 0; attempt < 8; attempt++) {
                double angle = level.random.nextDouble() * Math.PI * 2.0D;
                int radius = 3 + level.random.nextInt(8);
                int x = player.blockPosition().getX() + (int) Math.round(Math.cos(angle) * radius);
                int z = player.blockPosition().getZ() + (int) Math.round(Math.sin(angle) * radius);
                if (!level.hasChunkAt(new BlockPos(x, player.blockPosition().getY(), z))) {
                    continue;
                }

                int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                BlockPos spawnPos = new BlockPos(x, y, z);
                if (y >= level.getMaxBuildHeight() - 2 || !level.isEmptyBlock(spawnPos)
                        || !level.isEmptyBlock(spawnPos.above())
                        || !level.getBlockState(spawnPos.below()).isFaceSturdy(level, spawnPos.below(), Direction.UP)) {
                    continue;
                }

                Chicken chicken = EntityType.CHICKEN.create(level);
                if (chicken == null) {
                    break;
                }
                chicken.moveTo(x + 0.5D, y, z + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
                chicken.setDeltaMovement(
                        (level.random.nextDouble() - 0.5D) * 0.26D,
                        0.22D + level.random.nextDouble() * 0.25D,
                        (level.random.nextDouble() - 0.5D) * 0.26D);
                if (level.addFreshEntity(chicken)) {
                    spawned++;
                }
                break;
            }
        }
        return spawned;
    }

    private static void reportSummon(Player player, String messageKey, int spawned) {
        player.displayClientMessage(Component.translatable(messageKey, spawned)
                .withStyle(spawned > 0 ? ChatFormatting.GREEN : ChatFormatting.GRAY), true);
    }

    private static int spawnMobParty(ServerLevel level, Player player, EntityType<? extends Mob> type,
                                     int count, boolean airborne, boolean prismSheep) {
        int nearby = level.getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(28.0D, 14.0D, 28.0D), Mob::isAlive).size();
        int allowance = Math.max(0, 56 - nearby);
        int spawned = 0;
        for (int i = 0; i < Math.min(count, allowance); i++) {
            BlockPos feet = findSafeGround(level, player.blockPosition(), airborne);
            if (feet == null) break;
            Mob mob = type.create(level);
            if (mob == null) continue;
            int y = feet.getY() + (airborne ? 2 : 0);
            mob.moveTo(feet.getX() + 0.5D, y, feet.getZ() + 0.5D,
                    level.random.nextFloat() * 360.0F, 0.0F);
            if (prismSheep && mob instanceof Sheep sheep) {
                sheep.setColor(DyeColor.values()[level.random.nextInt(DyeColor.values().length)]);
                sheep.setCustomName(Component.translatable("entity.hollowechoes.prism_sheep"));
                sheep.setCustomNameVisible(true);
                sheep.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 8, 0));
            }
            mob.setDeltaMovement((level.random.nextDouble() - 0.5D) * 0.24D,
                    airborne ? 0.06D : 0.12D,
                    (level.random.nextDouble() - 0.5D) * 0.24D);
            if (level.addFreshEntity(mob)) spawned++;
        }
        return spawned;
    }

    private static BlockPos findSafeGround(ServerLevel level, BlockPos center, boolean airborne) {
        for (int attempt = 0; attempt < 20; attempt++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            int radius = 3 + level.random.nextInt(8);
            int x = center.getX() + (int) Math.round(Math.cos(angle) * radius);
            int z = center.getZ() + (int) Math.round(Math.sin(angle) * radius);
            BlockPos probe = new BlockPos(x, center.getY(), z);
            if (!level.hasChunkAt(probe)) continue;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            int offset = airborne ? 2 : 0;
            BlockPos groundFeet = new BlockPos(x, y, z);
            BlockPos spawnFeet = groundFeet.above(offset);
            if (y < level.getMinBuildHeight() + 1 || y >= level.getMaxBuildHeight() - 4
                    || !level.isEmptyBlock(spawnFeet) || !level.isEmptyBlock(spawnFeet.above())
                    || (airborne && (!level.isEmptyBlock(spawnFeet.above(2))
                    || !level.isEmptyBlock(spawnFeet.above(3))))
                    || !level.getBlockState(groundFeet.below())
                    .isFaceSturdy(level, groundFeet.below(), Direction.UP)) {
                continue;
            }
            return groundFeet;
        }
        return null;
    }

    private static int dropPotatoRain(ServerLevel level, Player player) {
        int dropped = 0;
        for (int i = 0; i < 12; i++) {
            double x = player.getX() + (level.random.nextDouble() - 0.5D) * 7.0D;
            double z = player.getZ() + (level.random.nextDouble() - 0.5D) * 7.0D;
            ItemEntity potato = new ItemEntity(level, x, player.getY() + 5.0D + level.random.nextDouble() * 2.0D,
                    z, new net.minecraft.world.item.ItemStack(Items.BAKED_POTATO));
            potato.setDeltaMovement((level.random.nextDouble() - 0.5D) * 0.12D,
                    -0.12D, (level.random.nextDouble() - 0.5D) * 0.12D);
            if (level.addFreshEntity(potato)) dropped++;
        }
        return dropped;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hollowechoes.odd_omen")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
