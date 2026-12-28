package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.makarkondrayenkosalym.hollowechoes.HollowEchoesAchievements;
import com.makarkondrayenkosalym.hollowechoes.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;

/**
 * Small, server-authoritative personality behaviours for vanilla mobs.
 * Special variants keep their original vanilla entity type and model.
 */
@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class VanillaMobOdditiesEvent {
    private static final String PRISM_SHEEP_TAG = "hollowechoes_prism_sheep";
    private static final String PRISM_TICK_TAG = "hollowechoes_prism_tick";

    private static final String TREASURE_PIG_TAG = "hollowechoes_treasure_pig";
    private static final String TREASURE_PIG_DIGS_TAG = "hollowechoes_treasure_pig_digs";
    private static final String TREASURE_PIG_NEXT_DIG_TAG = "hollowechoes_treasure_pig_next_dig";

    private static final String GUARD_PIG_TAG = "hollowechoes_guard_pig";
    private static final String GUARD_PIG_FENCES_TAG = "hollowechoes_guard_pig_fences";
    private static final String GUARD_PIG_NEXT_SHOT_TAG = "hollowechoes_guard_pig_next_shot";
    private static final String GUARD_PIG_NEXT_BUILD_TAG = "hollowechoes_guard_pig_next_build";

    private static final String GARDENER_COW_TAG = "hollowechoes_gardener_cow";
    private static final String GARDENER_COW_PLANTED_TAG = "hollowechoes_gardener_cow_planted";
    private static final String GARDENER_COW_NEXT_PLANT_TAG = "hollowechoes_gardener_cow_next_plant";
    private static final String GARDENER_COW_NEXT_TALK_TAG = "hollowechoes_gardener_cow_next_talk";

    private static final String TRADER_ZOMBIE_TAG = "hollowechoes_trader_zombie";
    private static final String TRADER_CHECKED_TAG = "hollowechoes_trader_checked";
    private static final String TRADER_TRADE_COUNT_TAG = "hollowechoes_trader_trade_count";
    private static final int MAX_TRADES = 4;

    private static final String WOLF_WARNING_NEXT_TAG = "hollowechoes_wolf_warning_next";

    private static final String PHILOSOPHER_VILLAGER_TAG = "hollowechoes_philosopher_villager";
    private static final String PHILOSOPHER_NEXT_TALK_TAG = "hollowechoes_philosopher_next_talk";
    private static final String RAM_GOAT_TAG = "hollowechoes_ram_goat";
    private static final String RAM_GOAT_NEXT_TAG = "hollowechoes_ram_goat_next";
    private static final String POLLEN_BEE_TAG = "hollowechoes_pollen_bee";
    private static final String POLLEN_BEE_NEXT_TAG = "hollowechoes_pollen_bee_next";

    private static final String PIG_DEFENSE_TARGET_TAG = "hollowechoes_pig_defense_target";
    private static final String PIG_DEFENSE_UNTIL_TAG = "hollowechoes_pig_defense_until";
    private static final String PIG_DEFENSE_NEXT_HIT_TAG = "hollowechoes_pig_defense_next_hit";
    private static final String COW_FLIGHT_CHECKED_TAG = "hollowechoes_cow_flight_checked";
    private static final String COW_FLIGHT_TAG = "hollowechoes_cow_flight";
    private static final String COW_FLIGHT_NEXT_TAG = "hollowechoes_cow_flight_next";
    private static final String SHEEP_STAMPEDE_NEXT_TAG = "hollowechoes_sheep_stampede_next";
    private static final String CHICKEN_ROCKET_CHECKED_TAG = "hollowechoes_chicken_rocket_checked";
    private static final String CHICKEN_ROCKET_TAG = "hollowechoes_chicken_rocket";
    private static final String CHICKEN_ROCKET_NEXT_TAG = "hollowechoes_chicken_rocket_next";
    private static final String GOAT_COUNTER_NEXT_TAG = "hollowechoes_goat_counter_next";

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
            sheep.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.GLOWING, 20 * 5, 0));
            level.sendParticles(ParticleTypes.END_ROD, sheep.getX(), sheep.getY() + 0.7D, sheep.getZ(),
                    14, 0.35D, 0.4D, 0.35D, 0.035D);
            level.playSound(null, sheep.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.NEUTRAL, 0.75F, 1.55F);
        }

        if (event.getEntity() instanceof Pig pig) {
            if (!pig.getPersistentData().getBoolean(GUARD_PIG_TAG)
                    && level.random.nextInt(280) == 0) {
                pig.getPersistentData().putBoolean(GUARD_PIG_TAG, true);
                pig.getPersistentData().putInt(GUARD_PIG_FENCES_TAG, 0);
                pig.getPersistentData().putLong(GUARD_PIG_NEXT_SHOT_TAG, level.getGameTime() + 40L);
                pig.getPersistentData().putLong(GUARD_PIG_NEXT_BUILD_TAG, level.getGameTime() + 100L);
                pig.setCustomName(Component.translatable("entity.hollowechoes.guard_pig"));
                pig.setCustomNameVisible(true);
                level.sendParticles(ParticleTypes.CRIT, pig.getX(), pig.getY() + 0.7D, pig.getZ(),
                        8, 0.3D, 0.25D, 0.3D, 0.04D);
                level.playSound(null, pig.blockPosition(), SoundEvents.CROSSBOW_LOADING_END,
                        SoundSource.NEUTRAL, 0.7F, 0.75F);
            }

            if (!pig.getPersistentData().getBoolean(TREASURE_PIG_TAG)
                    && level.random.nextInt(1800) == 0) {
                pig.getPersistentData().putBoolean(TREASURE_PIG_TAG, true);
                pig.getPersistentData().putInt(TREASURE_PIG_DIGS_TAG, 0);
                pig.getPersistentData().putLong(TREASURE_PIG_NEXT_DIG_TAG,
                        level.getGameTime() + 120L + level.random.nextInt(160));
                pig.setCustomName(Component.translatable("entity.hollowechoes.treasure_pig"));
                pig.setCustomNameVisible(true);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        pig.getX(), pig.getY() + 0.65D, pig.getZ(), 8, 0.28D, 0.3D, 0.28D, 0.02D);
                level.playSound(null, pig.blockPosition(), SoundEvents.ITEM_PICKUP,
                        SoundSource.NEUTRAL, 0.55F, 0.7F);
            }
        }

        if (event.getEntity() instanceof Cow cow) {
            if (!cow.getPersistentData().getBoolean(COW_FLIGHT_CHECKED_TAG)) {
                cow.getPersistentData().putBoolean(COW_FLIGHT_CHECKED_TAG, true);
                // Half of all ordinary cows are born with the completely unreasonable escape response.
                cow.getPersistentData().putBoolean(COW_FLIGHT_TAG, level.random.nextBoolean());
            }

            if (!cow.getPersistentData().getBoolean(GARDENER_COW_TAG)
                    && level.random.nextInt(300) == 0) {
                cow.getPersistentData().putBoolean(GARDENER_COW_TAG, true);
                cow.getPersistentData().putInt(GARDENER_COW_PLANTED_TAG, 0);
                cow.getPersistentData().putLong(GARDENER_COW_NEXT_PLANT_TAG, level.getGameTime() + 100L);
                cow.getPersistentData().putLong(GARDENER_COW_NEXT_TALK_TAG, level.getGameTime() + 160L);
                cow.setCustomName(Component.translatable("entity.hollowechoes.gardener_cow"));
                cow.setCustomNameVisible(true);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        cow.getX(), cow.getY() + 1.0D, cow.getZ(), 7, 0.3D, 0.35D, 0.3D, 0.02D);
                level.playSound(null, cow.blockPosition(), SoundEvents.VILLAGER_YES,
                        SoundSource.NEUTRAL, 0.55F, 0.9F);
            }
        }

        if (event.getEntity() instanceof Chicken chicken
                && !chicken.getPersistentData().getBoolean(CHICKEN_ROCKET_CHECKED_TAG)) {
            chicken.getPersistentData().putBoolean(CHICKEN_ROCKET_CHECKED_TAG, true);
            chicken.getPersistentData().putBoolean(CHICKEN_ROCKET_TAG, level.random.nextBoolean());
        }

        if (event.getEntity() instanceof Zombie zombie
                && zombie.getType() == net.minecraft.world.entity.EntityType.ZOMBIE
                && !zombie.isBaby()
                && !zombie.getPersistentData().getBoolean(TRADER_CHECKED_TAG)) {
            zombie.getPersistentData().putBoolean(TRADER_CHECKED_TAG, true);
            // One in five ordinary zombies becomes a trader without changing its entity type.
            if (level.random.nextInt(5) == 0) {
                markAsTrader(zombie, level);
            }
        }

        if (event.getEntity() instanceof Villager villager && !villager.isBaby()
                && !villager.getPersistentData().getBoolean(PHILOSOPHER_VILLAGER_TAG)
                && level.random.nextInt(340) == 0) {
            villager.getPersistentData().putBoolean(PHILOSOPHER_VILLAGER_TAG, true);
            villager.getPersistentData().putLong(PHILOSOPHER_NEXT_TALK_TAG, level.getGameTime() + 100L);
            villager.setCustomName(Component.translatable("entity.hollowechoes.philosopher_villager"));
            villager.setCustomNameVisible(true);
            level.sendParticles(ParticleTypes.ENCHANT,
                    villager.getX(), villager.getY() + 1.4D, villager.getZ(),
                    10, 0.3D, 0.25D, 0.3D, 0.04D);
        }

        if (event.getEntity() instanceof Goat goat
                && !goat.getPersistentData().getBoolean(RAM_GOAT_TAG)
                && level.random.nextInt(220) == 0) {
            goat.getPersistentData().putBoolean(RAM_GOAT_TAG, true);
            goat.getPersistentData().putLong(RAM_GOAT_NEXT_TAG, level.getGameTime() + 60L);
            goat.setCustomName(Component.translatable("entity.hollowechoes.ram_goat"));
            goat.setCustomNameVisible(true);
            level.sendParticles(ParticleTypes.CRIT,
                    goat.getX(), goat.getY() + 0.7D, goat.getZ(),
                    9, 0.28D, 0.25D, 0.28D, 0.035D);
            level.playSound(null, goat.blockPosition(), SoundEvents.GOAT_AMBIENT,
                    SoundSource.NEUTRAL, 0.65F, 1.45F);
        }

        if (event.getEntity() instanceof Bee bee
                && !bee.getPersistentData().getBoolean(POLLEN_BEE_TAG)
                && level.random.nextInt(180) == 0) {
            bee.getPersistentData().putBoolean(POLLEN_BEE_TAG, true);
            bee.getPersistentData().putLong(POLLEN_BEE_NEXT_TAG, level.getGameTime() + 300L);
            bee.setCustomName(Component.translatable("entity.hollowechoes.pollen_bee"));
            bee.setCustomNameVisible(true);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    bee.getX(), bee.getY() + 0.2D, bee.getZ(),
                    7, 0.22D, 0.25D, 0.22D, 0.02D);
        }
    }

    private static void markAsTrader(Zombie zombie, ServerLevel level) {
        zombie.getPersistentData().putBoolean(TRADER_ZOMBIE_TAG, true);
        zombie.getPersistentData().putInt(TRADER_TRADE_COUNT_TAG, 0);
        zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
        zombie.setDropChance(EquipmentSlot.HEAD, 0.0F);
        zombie.setCustomName(Component.translatable("entity.hollowechoes.barter_zombie"));
        zombie.setCustomNameVisible(true);
        zombie.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE, 20 * 60 * 10, 0));
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                zombie.getX(), zombie.getY() + 1.0D, zombie.getZ(), 10, 0.35D, 0.45D, 0.35D, 0.02D);
        level.playSound(null, zombie.blockPosition(), SoundEvents.VILLAGER_AMBIENT,
                SoundSource.NEUTRAL, 0.85F, 0.75F);
    }

    @SubscribeEvent
    public static void onTraderTargetChange(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof Zombie zombie
                && zombie.getPersistentData().getBoolean(TRADER_ZOMBIE_TAG)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onTraderInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Zombie zombie)
                || !zombie.getPersistentData().getBoolean(TRADER_ZOMBIE_TAG)) {
            return;
        }

        event.setCancellationResult(InteractionResult.CONSUME);
        event.setCanceled(true);
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        tradeWithZombie(player, zombie, event.getHand());
    }

    private static void tradeWithZombie(ServerPlayer player, Zombie zombie, InteractionHand hand) {
        ItemStack offer = player.getItemInHand(hand);
        int completed = zombie.getPersistentData().getInt(TRADER_TRADE_COUNT_TAG);
        if (completed >= MAX_TRADES) {
            player.displayClientMessage(Component.translatable("message.hollowechoes.barter_zombie.finished")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }

        ItemStack reward;
        String tradeKey;
        if (offer.is(Items.ROTTEN_FLESH)) {
            reward = new ItemStack(Items.EMERALD, 1 + zombie.getRandom().nextInt(2));
            tradeKey = "message.hollowechoes.barter_zombie.rotten_flesh";
        } else if (offer.is(Items.GOLD_INGOT)) {
            int roll = zombie.getRandom().nextInt(3);
            reward = switch (roll) {
                case 0 -> new ItemStack(Items.IRON_INGOT, 4);
                case 1 -> new ItemStack(Items.ARROW, 8);
                default -> new ItemStack(Items.EMERALD, 2);
            };
            tradeKey = "message.hollowechoes.barter_zombie.gold";
        } else if (offer.is(Items.EMERALD)) {
            int roll = zombie.getRandom().nextInt(12);
            reward = switch (roll) {
                case 0 -> new ItemStack(Items.DIAMOND, 1);
                case 1 -> new ItemStack(ModItems.ECHO_SHARD.get(), 2);
                case 2, 3, 4 -> new ItemStack(Items.ENDER_PEARL, 2);
                default -> new ItemStack(Items.GOLD_INGOT, 3);
            };
            tradeKey = "message.hollowechoes.barter_zombie.emerald";
        } else if (offer.is(Items.COPPER_INGOT)) {
            int roll = zombie.getRandom().nextInt(3);
            reward = switch (roll) {
                case 0 -> new ItemStack(Items.IRON_NUGGET, 4 + zombie.getRandom().nextInt(3));
                case 1 -> new ItemStack(Items.ARROW, 6);
                default -> new ItemStack(Items.COOKED_PORKCHOP, 2);
            };
            tradeKey = "message.hollowechoes.barter_zombie.copper";
        } else if (offer.is(Items.AMETHYST_SHARD)) {
            int roll = zombie.getRandom().nextInt(4);
            reward = switch (roll) {
                case 0 -> new ItemStack(ModItems.ECHO_SHARD.get(), 1);
                case 1 -> new ItemStack(Items.GLOWSTONE_DUST, 2);
                case 2 -> new ItemStack(Items.GOLD_NUGGET, 3);
                default -> new ItemStack(Items.PHANTOM_MEMBRANE, 1);
            };
            tradeKey = "message.hollowechoes.barter_zombie.amethyst";
        } else if (offer.is(Items.IRON_INGOT)) {
            int roll = zombie.getRandom().nextInt(3);
            reward = switch (roll) {
                case 0 -> new ItemStack(Items.ARROW, 8);
                case 1 -> new ItemStack(Items.BREAD, 2);
                default -> new ItemStack(Items.GOLD_NUGGET, 4);
            };
            tradeKey = "message.hollowechoes.barter_zombie.iron";
        } else {
            player.displayClientMessage(Component.translatable("message.hollowechoes.barter_zombie.offer")
                    .withStyle(ChatFormatting.YELLOW), true);
            return;
        }

        if (!player.getAbilities().instabuild) {
            offer.shrink(1);
        }
        if (!player.getInventory().add(reward)) {
            player.drop(reward, false);
        }
        completed++;
        zombie.getPersistentData().putInt(TRADER_TRADE_COUNT_TAG, completed);
        zombie.level().playSound(null, zombie.blockPosition(), SoundEvents.VILLAGER_YES,
                SoundSource.NEUTRAL, 0.8F, 0.75F + zombie.getRandom().nextFloat() * 0.35F);
        player.displayClientMessage(Component.translatable(tradeKey, reward.getCount(),
                reward.getHoverName()).withStyle(ChatFormatting.GREEN), true);
        player.displayClientMessage(Component.translatable(
                "message.hollowechoes.barter_zombie.remaining", MAX_TRADES - completed
        ).withStyle(ChatFormatting.GRAY), true);
        HollowEchoesAchievements.award(player, "first_barter", "traded");
    }

    @SubscribeEvent
    public static void onAnimalHurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide || !(victim.level() instanceof ServerLevel level)) {
            return;
        }

        Entity source = event.getSource().getEntity();
        LivingEntity attacker = source instanceof LivingEntity living && living.isAlive() ? living : null;
        long now = level.getGameTime();

        // Every ordinary pig joins the defence of the herd when one pig is attacked.
        if (victim instanceof Pig pig && attacker != null && attacker != pig && !(attacker instanceof Pig)) {
            rallyPigHerd(level, pig, attacker, now);
        }

        // Half of all cows launch themselves away when hurt. The slow-fall makes the absurd escape visible.
        if (victim instanceof Cow cow && cow.getPersistentData().getBoolean(COW_FLIGHT_TAG)
                && attacker != null && now >= cow.getPersistentData().getLong(COW_FLIGHT_NEXT_TAG)) {
            launchCow(level, cow, attacker, now);
        }

        // Sheep panic as a herd rather than politely running one at a time.
        if (victim instanceof Sheep sheep && attacker != null) {
            triggerSheepStampede(level, sheep, attacker, now);
        }

        // Half of chickens have developed a highly unreliable emergency flight system.
        if (victim instanceof Chicken chicken && chicken.getPersistentData().getBoolean(CHICKEN_ROCKET_TAG)
                && now >= chicken.getPersistentData().getLong(CHICKEN_ROCKET_NEXT_TAG)) {
            launchChicken(level, chicken, attacker, now);
        }

        // Goats now consider being hit an invitation to headbutt the offender.
        if (victim instanceof Goat goat && attacker != null && attacker != goat
                && now >= goat.getPersistentData().getLong(GOAT_COUNTER_NEXT_TAG)) {
            goat.getPersistentData().putLong(GOAT_COUNTER_NEXT_TAG, now + 20L * 5L);
            attacker.hurt(level.damageSources().mobAttack(goat), 2.0F);
            shoveAwayFrom(goat, attacker, 0.55D, 0.22D);
            goat.playSound(SoundEvents.GOAT_RAM_IMPACT, 0.8F, 1.25F);
            level.sendParticles(ParticleTypes.CRIT, attacker.getX(),
                    attacker.getY() + attacker.getBbHeight() * 0.5D, attacker.getZ(),
                    7, 0.22D, 0.2D, 0.22D, 0.035D);
        }
    }

    private static void rallyPigHerd(ServerLevel level, Pig injured, LivingEntity attacker, long now) {
        int rallied = 0;
        for (Pig pig : level.getEntitiesOfClass(Pig.class, injured.getBoundingBox().inflate(14.0D),
                candidate -> candidate.isAlive() && !candidate.isPassenger())) {
            if (rallied >= 12) {
                break;
            }
            pig.getPersistentData().putUUID(PIG_DEFENSE_TARGET_TAG, attacker.getUUID());
            pig.getPersistentData().putLong(PIG_DEFENSE_UNTIL_TAG, now + 20L * 8L);
            pig.getPersistentData().putLong(PIG_DEFENSE_NEXT_HIT_TAG, now + 8L + level.random.nextInt(8));
            pig.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 90, 1, true, false));
            pig.getNavigation().moveTo(attacker, 1.35D);
        }

        injured.playSound(SoundEvents.PIG_HURT, 0.8F, 0.75F + level.random.nextFloat() * 0.3F);
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                injured.getX(), injured.getY() + 0.65D, injured.getZ(), 5, 0.3D, 0.25D, 0.3D, 0.02D);
    }

    private static void tickDefensivePig(ServerLevel level, Pig pig) {
        if (!pig.getPersistentData().contains(PIG_DEFENSE_TARGET_TAG) || !pig.isAlive() || pig.isPassenger()) {
            return;
        }

        long now = level.getGameTime();
        if (now > pig.getPersistentData().getLong(PIG_DEFENSE_UNTIL_TAG)) {
            clearPigDefence(pig);
            return;
        }

        Entity entity = level.getEntity(pig.getPersistentData().getUUID(PIG_DEFENSE_TARGET_TAG));
        if (!(entity instanceof LivingEntity target) || !target.isAlive()
                || pig.distanceToSqr(target) > 24.0D * 24.0D) {
            clearPigDefence(pig);
            return;
        }

        if (pig.distanceToSqr(target) > 2.8D * 2.8D) {
            pig.getNavigation().moveTo(target, 1.35D);
            return;
        }

        if (now < pig.getPersistentData().getLong(PIG_DEFENSE_NEXT_HIT_TAG)) {
            return;
        }

        pig.getPersistentData().putLong(PIG_DEFENSE_NEXT_HIT_TAG, now + 24L);
        target.hurt(level.damageSources().mobAttack(pig), 3.0F);
        shoveAwayFrom(pig, target, 0.72D, 0.28D);
        pig.playSound(SoundEvents.PIG_HURT, 0.8F, 1.35F);
        level.sendParticles(ParticleTypes.CRIT, target.getX(),
                target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                6, 0.2D, 0.2D, 0.2D, 0.03D);
    }

    private static void clearPigDefence(Pig pig) {
        pig.getPersistentData().remove(PIG_DEFENSE_TARGET_TAG);
        pig.getPersistentData().remove(PIG_DEFENSE_UNTIL_TAG);
        pig.getNavigation().stop();
    }

    private static void launchCow(ServerLevel level, Cow cow, LivingEntity attacker, long now) {
        cow.getPersistentData().putLong(COW_FLIGHT_NEXT_TAG, now + 20L * 5L);
        shoveAwayFrom(attacker, cow, 0.85D, 1.25D + level.random.nextDouble() * 0.35D);
        cow.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.SLOW_FALLING, 90, 0, true, false));
        cow.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 60, 1, true, false));
        cow.playSound(SoundEvents.COW_HURT, 0.9F, 1.65F);
        level.sendParticles(ParticleTypes.CLOUD, cow.getX(), cow.getY() + 0.5D, cow.getZ(),
                14, 0.32D, 0.2D, 0.32D, 0.045D);
        level.sendParticles(ParticleTypes.POOF, cow.getX(), cow.getY() + 0.6D, cow.getZ(),
                6, 0.3D, 0.25D, 0.3D, 0.025D);
    }

    private static void triggerSheepStampede(ServerLevel level, Sheep injured, LivingEntity attacker, long now) {
        if (now < injured.getPersistentData().getLong(SHEEP_STAMPEDE_NEXT_TAG)) {
            return;
        }

        int stampeded = 0;
        for (Sheep sheep : level.getEntitiesOfClass(Sheep.class, injured.getBoundingBox().inflate(9.0D),
                candidate -> candidate.isAlive() && !candidate.isPassenger())) {
            if (stampeded >= 10) {
                break;
            }
            if (now < sheep.getPersistentData().getLong(SHEEP_STAMPEDE_NEXT_TAG)) {
                continue;
            }

            sheep.getPersistentData().putLong(SHEEP_STAMPEDE_NEXT_TAG, now + 20L * 4L);
            sheep.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 75, 1, true, false));
            shoveAwayFrom(attacker, sheep, 0.62D + level.random.nextDouble() * 0.28D,
                    0.20D + level.random.nextDouble() * 0.12D);
            sheep.playSound(SoundEvents.SHEEP_AMBIENT, 0.55F, 1.35F + level.random.nextFloat() * 0.45F);
            level.sendParticles(ParticleTypes.CLOUD, sheep.getX(), sheep.getY() + 0.55D, sheep.getZ(),
                    4, 0.22D, 0.18D, 0.22D, 0.025D);
            stampeded++;
        }
    }

    private static void launchChicken(ServerLevel level, Chicken chicken, LivingEntity attacker, long now) {
        chicken.getPersistentData().putLong(CHICKEN_ROCKET_NEXT_TAG, now + 20L * 4L);
        if (attacker != null) {
            shoveAwayFrom(attacker, chicken, 0.35D, 1.15D + level.random.nextDouble() * 0.3D);
        } else {
            chicken.setDeltaMovement(chicken.getDeltaMovement().add(0.0D, 1.3D, 0.0D));
            chicken.hasImpulse = true;
        }
        chicken.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.SLOW_FALLING, 70, 0, true, false));
        chicken.playSound(SoundEvents.CHICKEN_HURT, 0.65F, 1.7F);
        level.sendParticles(ParticleTypes.CLOUD, chicken.getX(), chicken.getY() + 0.25D, chicken.getZ(),
                7, 0.2D, 0.15D, 0.2D, 0.035D);
        level.sendParticles(ParticleTypes.POOF, chicken.getX(), chicken.getY() + 0.4D, chicken.getZ(),
                9, 0.22D, 0.2D, 0.22D, 0.06D);
    }

    private static void shoveAwayFrom(Entity origin, Entity target, double horizontal, double vertical) {
        double dx = target.getX() - origin.getX();
        double dz = target.getZ() - origin.getZ();
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 0.001D) {
            // Exact overlaps are rare; use a stable diagonal fallback instead of a random Entity API.
            dx = 0.1D;
            dz = 0.1D;
            length = Math.sqrt(dx * dx + dz * dz);
        }
        target.setDeltaMovement(target.getDeltaMovement().multiply(0.25D, 0.5D, 0.25D)
                .add(dx / length * horizontal, vertical, dz / length * horizontal));
        target.hasImpulse = true;
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (entity.level().isClientSide || !(entity.level() instanceof ServerLevel level)) {
            return;
        }

        if (entity instanceof Zombie zombie && zombie.getPersistentData().getBoolean(TRADER_ZOMBIE_TAG)
                && entity.tickCount % 40 == 0) {
            tickTraderZombie(level, zombie);
        }
        if (entity instanceof Pig pig && entity.tickCount % 10 == 0) {
            tickDefensivePig(level, pig);
        }
        if (entity instanceof Pig pig && pig.getPersistentData().getBoolean(GUARD_PIG_TAG)
                && entity.tickCount % 20 == 0) {
            tickGuardPig(level, pig);
        }
        if (entity instanceof Cow cow && cow.getPersistentData().getBoolean(GARDENER_COW_TAG)
                && entity.tickCount % 40 == 0) {
            tickGardenerCow(level, cow);
        }
        if (entity instanceof Wolf wolf && entity.tickCount % 40 == 0) {
            tickWolfWarning(level, wolf);
        }
        if (entity instanceof Villager villager && villager.getPersistentData().getBoolean(PHILOSOPHER_VILLAGER_TAG)
                && entity.tickCount % 40 == 0) {
            tickPhilosopherVillager(level, villager);
        }
        if (entity instanceof Goat goat && goat.getPersistentData().getBoolean(RAM_GOAT_TAG)
                && entity.tickCount % 20 == 0) {
            tickRamGoat(level, goat);
        }
        if (entity instanceof Bee bee && bee.getPersistentData().getBoolean(POLLEN_BEE_TAG)
                && entity.tickCount % 80 == 0) {
            tickPollenBee(level, bee);
        }

        if (entity.tickCount % 80 != 0) {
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
            skeleton.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 14, 0));
            level.sendParticles(ParticleTypes.CRIT, skeleton.getX(), skeleton.getY() + 1.25D, skeleton.getZ(),
                    6, 0.18D, 0.2D, 0.18D, 0.025D);
            level.playSound(null, skeleton.blockPosition(), SoundEvents.CROSSBOW_SHOOT,
                    SoundSource.HOSTILE, 0.35F, 0.55F);
        }
    }

    private static void tickTraderZombie(ServerLevel level, Zombie zombie) {
        zombie.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE, 20 * 3, 0, true, false));
        if (zombie.isOnFire() && level.isDay() && level.canSeeSky(zombie.blockPosition())) {
            zombie.clearFire();
        }
        if (zombie.getTarget() != null) {
            zombie.setTarget(null);
        }
    }

    private static void tickGuardPig(ServerLevel level, Pig pig) {
        if (!pig.isAlive() || pig.isPassenger()) {
            return;
        }

        Monster target = null;
        double bestDistance = 16.0D * 16.0D;
        for (Monster candidate : level.getEntitiesOfClass(Monster.class,
                pig.getBoundingBox().inflate(16.0D), mob -> mob.isAlive() && !mob.isAlliedTo(pig))) {
            double distance = pig.distanceToSqr(candidate);
            if (distance < bestDistance && pig.hasLineOfSight(candidate)) {
                target = candidate;
                bestDistance = distance;
            }
        }
        if (target == null) {
            return;
        }

        long now = level.getGameTime();
        if (now >= pig.getPersistentData().getLong(GUARD_PIG_NEXT_SHOT_TAG)) {
            pig.getPersistentData().putLong(GUARD_PIG_NEXT_SHOT_TAG, now + 54L);
            Arrow arrow = new Arrow(level, pig);
            double dx = target.getX() - pig.getX();
            double dz = target.getZ() - pig.getZ();
            double dy = target.getY(0.35D) - arrow.getY();
            arrow.setBaseDamage(2.6D);
            arrow.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.13D,
                    dz, 1.45F, 9.0F);
            level.addFreshEntity(arrow);
            pig.playSound(SoundEvents.CROSSBOW_SHOOT, 0.7F,
                    0.7F + level.random.nextFloat() * 0.25F);
            level.sendParticles(ParticleTypes.CRIT, pig.getX(), pig.getY() + 0.65D, pig.getZ(),
                    3, 0.15D, 0.12D, 0.15D, 0.03D);
        }

        if (now >= pig.getPersistentData().getLong(GUARD_PIG_NEXT_BUILD_TAG)
                && pig.getPersistentData().getInt(GUARD_PIG_FENCES_TAG) < 6) {
            pig.getPersistentData().putLong(GUARD_PIG_NEXT_BUILD_TAG, now + 180L);
            buildPigBarricade(level, pig, target);
        }
    }

    private static void buildPigBarricade(ServerLevel level, Pig pig, Monster target) {
        Direction toward = Direction.getNearest(
                target.getX() - pig.getX(), 0.0D, target.getZ() - pig.getZ());
        BlockPos center = pig.blockPosition().relative(toward, 2);
        Direction side = toward.getClockWise();
        int placed = 0;

        for (int lane = -1; lane <= 1
                && pig.getPersistentData().getInt(GUARD_PIG_FENCES_TAG) < 6; lane++) {
            BlockPos wallPos = center.relative(side, lane);
            BlockPos floorPos = wallPos.below();
            if (!level.hasChunkAt(wallPos) || !level.isEmptyBlock(wallPos)
                    || !level.getFluidState(wallPos).isEmpty()
                    || !level.getBlockState(floorPos).isFaceSturdy(level, floorPos, Direction.UP)) {
                continue;
            }

            if (level.setBlock(wallPos, Blocks.OAK_FENCE.defaultBlockState(), 3)) {
                pig.getPersistentData().putInt(GUARD_PIG_FENCES_TAG,
                        pig.getPersistentData().getInt(GUARD_PIG_FENCES_TAG) + 1);
                placed++;
            }
        }

        if (placed > 0) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_FENCE.defaultBlockState()),
                    center.getX() + 0.5D, center.getY() + 0.5D, center.getZ() + 0.5D,
                    8, 0.8D, 0.4D, 0.8D, 0.08D);
            pig.playSound(SoundEvents.WOOD_PLACE, 0.8F, 0.85F);
            for (ServerPlayer viewer : level.getPlayers(player ->
                    player.distanceToSqr(pig) <= 18.0D * 18.0D)) {
                viewer.displayClientMessage(Component.translatable("event.hollowechoes.guard_pig_builds"), true);
            }
        }
    }

    private static void tickGardenerCow(ServerLevel level, Cow cow) {
        if (!cow.isAlive() || cow.isPassenger()) {
            return;
        }

        ServerPlayer nearby = nearestPlayer(level, cow, 12.0D);
        if (nearby == null) {
            return;
        }

        long now = level.getGameTime();
        if (now >= cow.getPersistentData().getLong(GARDENER_COW_NEXT_TALK_TAG)
                && level.random.nextInt(5) == 0) {
            cow.getPersistentData().putLong(GARDENER_COW_NEXT_TALK_TAG, now + 20L * 35L);
            nearby.displayClientMessage(Component.translatable(
                    "message.hollowechoes.gardener_cow.say." + level.random.nextInt(6))
                    .withStyle(ChatFormatting.GREEN), true);
            cow.playSound(SoundEvents.COW_AMBIENT, 0.65F, 0.85F + level.random.nextFloat() * 0.25F);
        }

        if (cow.getPersistentData().getInt(GARDENER_COW_PLANTED_TAG) >= 8
                || now < cow.getPersistentData().getLong(GARDENER_COW_NEXT_PLANT_TAG)
                || level.random.nextInt(3) != 0) {
            return;
        }

        BlockPos plot = findEmptyFarmland(level, nearby);
        cow.getPersistentData().putLong(GARDENER_COW_NEXT_PLANT_TAG, now + 20L * 18L);
        if (plot == null) {
            return;
        }

        BlockState crop = switch (level.random.nextInt(4)) {
            case 0 -> Blocks.CARROTS.defaultBlockState();
            case 1 -> Blocks.POTATOES.defaultBlockState();
            case 2 -> Blocks.BEETROOTS.defaultBlockState();
            default -> Blocks.WHEAT.defaultBlockState();
        };
        if (!crop.canSurvive(level, plot) || !level.isEmptyBlock(plot)) {
            return;
        }

        if (level.setBlock(plot, crop, 3)) {
            cow.getPersistentData().putInt(GARDENER_COW_PLANTED_TAG,
                    cow.getPersistentData().getInt(GARDENER_COW_PLANTED_TAG) + 1);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    plot.getX() + 0.5D, plot.getY() + 0.6D, plot.getZ() + 0.5D,
                    6, 0.22D, 0.2D, 0.22D, 0.015D);
            cow.playSound(SoundEvents.CROP_PLANTED, 0.6F, 0.85F + level.random.nextFloat() * 0.3F);
            nearby.displayClientMessage(Component.translatable("message.hollowechoes.gardener_cow.planted")
                    .withStyle(ChatFormatting.GREEN), true);
        }
    }

    private static BlockPos findEmptyFarmland(ServerLevel level, ServerPlayer player) {
        BlockPos origin = player.blockPosition();
        for (int attempt = 0; attempt < 36; attempt++) {
            int x = origin.getX() + level.random.nextInt(9) - 4;
            int y = origin.getY() + level.random.nextInt(3) - 1;
            int z = origin.getZ() + level.random.nextInt(9) - 4;
            BlockPos cropPos = new BlockPos(x, y, z);
            BlockPos soilPos = cropPos.below();
            if (!level.hasChunkAt(cropPos) || !level.hasChunkAt(soilPos)
                    || !level.getBlockState(soilPos).is(Blocks.FARMLAND)
                    || !level.isEmptyBlock(cropPos)) {
                continue;
            }
            return cropPos;
        }
        return null;
    }

    private static void tickWolfWarning(ServerLevel level, Wolf wolf) {
        if (!wolf.isTame() || !(wolf.getOwner() instanceof ServerPlayer owner)
                || owner.distanceToSqr(wolf) > 24.0D * 24.0D
                || level.getGameTime() < wolf.getPersistentData().getLong(WOLF_WARNING_NEXT_TAG)) {
            return;
        }

        Monster closest = null;
        double bestDistance = 12.0D * 12.0D;
        for (Monster monster : level.getEntitiesOfClass(Monster.class,
                wolf.getBoundingBox().inflate(12.0D), Mob -> Mob.isAlive())) {
            double distance = wolf.distanceToSqr(monster);
            if (distance < bestDistance) {
                closest = monster;
                bestDistance = distance;
            }
        }
        if (closest != null) {
            wolf.getPersistentData().putLong(WOLF_WARNING_NEXT_TAG, level.getGameTime() + 20L * 25L);
            wolf.playSound(SoundEvents.WOLF_GROWL, 0.8F, 0.9F);
            owner.displayClientMessage(Component.translatable("message.hollowechoes.wolf_warning")
                    .withStyle(ChatFormatting.YELLOW), true);
        }
    }

    private static void tickPhilosopherVillager(ServerLevel level, Villager villager) {
        long now = level.getGameTime();
        if (now < villager.getPersistentData().getLong(PHILOSOPHER_NEXT_TALK_TAG)
                || level.random.nextInt(4) != 0) {
            return;
        }
        ServerPlayer player = nearestPlayer(level, villager, 10.0D);
        if (player == null) {
            return;
        }

        villager.getPersistentData().putLong(PHILOSOPHER_NEXT_TALK_TAG, now + 20L * 35L);
        int thought = level.random.nextInt(8);
        player.displayClientMessage(Component.translatable(
                "message.hollowechoes.philosopher_villager." + thought)
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
        villager.playSound(SoundEvents.VILLAGER_AMBIENT, 0.55F,
                0.75F + level.random.nextFloat() * 0.35F);
        level.sendParticles(ParticleTypes.ENCHANT,
                villager.getX(), villager.getY() + 1.35D, villager.getZ(),
                5, 0.2D, 0.2D, 0.2D, 0.04D);
    }

    private static void tickRamGoat(ServerLevel level, Goat goat) {
        long now = level.getGameTime();
        if (now < goat.getPersistentData().getLong(RAM_GOAT_NEXT_TAG)
                || goat.isPassenger() || !goat.isAlive()) {
            return;
        }

        Monster target = null;
        double bestDistance = 8.0D * 8.0D;
        for (Monster candidate : level.getEntitiesOfClass(Monster.class,
                goat.getBoundingBox().inflate(8.0D), mob -> mob.isAlive() && !mob.isAlliedTo(goat))) {
            double distance = goat.distanceToSqr(candidate);
            if (distance < bestDistance && goat.hasLineOfSight(candidate)) {
                target = candidate;
                bestDistance = distance;
            }
        }
        if (target == null) {
            return;
        }

        goat.getPersistentData().putLong(RAM_GOAT_NEXT_TAG, now + 20L * 12L);
        double dx = target.getX() - goat.getX();
        double dz = target.getZ() - goat.getZ();
        double length = Math.max(0.001D, Math.sqrt(dx * dx + dz * dz));
        double pushX = dx / length;
        double pushZ = dz / length;

        target.hurt(level.damageSources().mobAttack(goat), 4.0F);
        target.setDeltaMovement(target.getDeltaMovement().add(pushX * 0.9D, 0.38D, pushZ * 0.9D));
        target.hasImpulse = true;
        goat.setDeltaMovement(goat.getDeltaMovement().add(-pushX * 0.12D, 0.08D, -pushZ * 0.12D));
        goat.playSound(SoundEvents.GOAT_RAM_IMPACT, 0.9F,
                0.75F + level.random.nextFloat() * 0.25F);
        level.sendParticles(ParticleTypes.CRIT,
                target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                10, 0.28D, 0.25D, 0.28D, 0.035D);
    }

    private static void tickPollenBee(ServerLevel level, Bee bee) {
        if (!bee.isAlive() || !bee.hasNectar()
                || level.getGameTime() < bee.getPersistentData().getLong(POLLEN_BEE_NEXT_TAG)) {
            return;
        }

        BlockPos origin = bee.blockPosition();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = -1; dy <= 2; dy++) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (!level.hasChunkAt(pos)) {
                        continue;
                    }
                    BlockState state = level.getBlockState(pos);
                    if (!(state.getBlock() instanceof CropBlock crop)) {
                        continue;
                    }

                    int age = crop.getAge(state);
                    if (age >= crop.getMaxAge()) {
                        continue;
                    }

                    level.setBlock(pos, crop.getStateForAge(age + 1), 2);
                    bee.getPersistentData().putLong(POLLEN_BEE_NEXT_TAG, level.getGameTime() + 20L * 50L);
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            pos.getX() + 0.5D, pos.getY() + 0.7D, pos.getZ() + 0.5D,
                            7, 0.2D, 0.2D, 0.2D, 0.025D);
                    level.playSound(null, pos, SoundEvents.CROP_PLANTED,
                            SoundSource.NEUTRAL, 0.35F, 1.3F);
                    return;
                }
            }
        }

        bee.getPersistentData().putLong(POLLEN_BEE_NEXT_TAG, level.getGameTime() + 100L);
    }

    private static ServerPlayer nearestPlayer(ServerLevel level, Entity entity, double range) {
        return level.getPlayers(player -> player.isAlive()
                        && player.distanceToSqr(entity) <= range * range)
                .stream().min(Comparator.comparingDouble(player -> player.distanceToSqr(entity)))
                .orElse(null);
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
                pig.getX(), pig.getY() + 0.1D, pig.getZ(), 12, 0.22D, 0.12D, 0.22D, 0.06D);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                pig.getX(), pig.getY() + 0.65D, pig.getZ(), 3, 0.2D, 0.22D, 0.2D, 0.015D);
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
