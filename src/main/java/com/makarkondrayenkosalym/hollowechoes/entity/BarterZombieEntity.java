package com.makarkondrayenkosalym.hollowechoes.entity;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoesAchievements;
import com.makarkondrayenkosalym.hollowechoes.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.util.RandomSource;

public final class BarterZombieEntity extends Zombie {
    private static final String TRADE_COUNT_TAG = "HollowEchoesTradeCount";
    private static final int MAX_TRADES = 4;

    public BarterZombieEntity(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
        this.xpReward = 5;
        this.setBaby(false);
        this.setPersistenceRequired();
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
        this.setDropChance(EquipmentSlot.HEAD, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.19D)
                .add(Attributes.FOLLOW_RANGE, 18.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, 0.58D));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override
    protected boolean isSunSensitive() {
        // A wandering merchant should not burn away before a player can trade with it.
        return false;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack offer = player.getItemInHand(hand);
        if (this.level().isClientSide) {
            return InteractionResult.sidedSuccess(true);
        }

        int completed = this.getPersistentData().getInt(TRADE_COUNT_TAG);
        if (completed >= MAX_TRADES) {
            player.displayClientMessage(Component.translatable("message.hollowechoes.barter_zombie.finished")
                    .withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.CONSUME;
        }

        ItemStack reward;
        String tradeKey;
        if (offer.is(Items.ROTTEN_FLESH)) {
            reward = new ItemStack(Items.EMERALD, 1 + this.getRandom().nextInt(2));
            tradeKey = "message.hollowechoes.barter_zombie.rotten_flesh";
        } else if (offer.is(Items.GOLD_INGOT)) {
            int roll = this.getRandom().nextInt(3);
            reward = switch (roll) {
                case 0 -> new ItemStack(Items.IRON_INGOT, 4);
                case 1 -> new ItemStack(Items.ARROW, 8);
                default -> new ItemStack(Items.EMERALD, 2);
            };
            tradeKey = "message.hollowechoes.barter_zombie.gold";
        } else if (offer.is(Items.EMERALD)) {
            int roll = this.getRandom().nextInt(12);
            reward = switch (roll) {
                case 0 -> new ItemStack(Items.DIAMOND, 1);
                case 1 -> new ItemStack(ModItems.ECHO_SHARD.get(), 2);
                case 2, 3, 4 -> new ItemStack(Items.ENDER_PEARL, 2);
                default -> new ItemStack(Items.GOLD_INGOT, 3);
            };
            tradeKey = "message.hollowechoes.barter_zombie.emerald";
        } else if (offer.is(Items.COPPER_INGOT)) {
            int roll = this.getRandom().nextInt(3);
            reward = switch (roll) {
                case 0 -> new ItemStack(Items.IRON_NUGGET, 4 + this.getRandom().nextInt(3));
                case 1 -> new ItemStack(Items.ARROW, 6);
                default -> new ItemStack(Items.COOKED_PORKCHOP, 2);
            };
            tradeKey = "message.hollowechoes.barter_zombie.copper";
        } else if (offer.is(Items.AMETHYST_SHARD)) {
            int roll = this.getRandom().nextInt(4);
            reward = switch (roll) {
                case 0 -> new ItemStack(ModItems.ECHO_SHARD.get(), 1);
                case 1 -> new ItemStack(Items.GLOWSTONE_DUST, 2);
                case 2 -> new ItemStack(Items.GOLD_NUGGET, 3);
                default -> new ItemStack(Items.PHANTOM_MEMBRANE, 1);
            };
            tradeKey = "message.hollowechoes.barter_zombie.amethyst";
        } else if (offer.is(Items.IRON_INGOT)) {
            int roll = this.getRandom().nextInt(3);
            reward = switch (roll) {
                case 0 -> new ItemStack(Items.ARROW, 8);
                case 1 -> new ItemStack(Items.BREAD, 2);
                default -> new ItemStack(Items.GOLD_NUGGET, 4);
            };
            tradeKey = "message.hollowechoes.barter_zombie.iron";
        } else {
            player.displayClientMessage(Component.translatable("message.hollowechoes.barter_zombie.offer")
                    .withStyle(ChatFormatting.YELLOW), true);
            return InteractionResult.CONSUME;
        }

        offer.shrink(1);
        if (!player.getInventory().add(reward)) {
            player.drop(reward, false);
        }
        completed++;
        this.getPersistentData().putInt(TRADE_COUNT_TAG, completed);
        this.level().playSound(null, this.blockPosition(), SoundEvents.VILLAGER_YES,
                SoundSource.NEUTRAL, 0.8F, 0.75F + this.getRandom().nextFloat() * 0.35F);
        player.displayClientMessage(Component.translatable(tradeKey, reward.getCount(),
                reward.getHoverName()).withStyle(ChatFormatting.GREEN), true);
        player.displayClientMessage(Component.translatable(
                "message.hollowechoes.barter_zombie.remaining", MAX_TRADES - completed
        ).withStyle(ChatFormatting.GRAY), true);
        if (player instanceof ServerPlayer serverPlayer) {
            HollowEchoesAchievements.award(serverPlayer, "first_barter", "traded");
        }
        return InteractionResult.CONSUME;
    }

    public static boolean checkSpawnRules(EntityType<BarterZombieEntity> type,
                                          ServerLevelAccessor level,
                                          MobSpawnType reason,
                                          BlockPos pos,
                                          RandomSource random) {
        return Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ZOMBIE_HURT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }
}
