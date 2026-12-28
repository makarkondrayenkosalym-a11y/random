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
            "message.hollowechoes.oracle.chicken_rain"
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

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hollowechoes.odd_omen")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
