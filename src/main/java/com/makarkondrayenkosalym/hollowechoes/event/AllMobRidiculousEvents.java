package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;

/**
 * The deliberately unreasonable side of Hollow Echoes.
 *
 * Every vanilla mob species gets an individual, persistent nonsense routine.
 * Actions run on the logical server, use short local searches, and never force
 * chunks to load. The cow architect is the one intentional block-changing
 * behaviour: it builds one tiny hut per cow, only in clear, flat space.
 */
@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AllMobRidiculousEvents {
    private static final String ASSIGNED = "hollowechoes_ridiculous_v1_assigned";
    private static final String QUIRK = "hollowechoes_ridiculous_v1_quirk";
    private static final String NEXT = "hollowechoes_ridiculous_v1_next";
    private static final String PIG_NEXT_SHOT = "hollowechoes_ridiculous_v1_pig_shot";
    private static final String COW_HOUSE_BUILT = "hollowechoes_ridiculous_v1_cow_house";
    private static final String COW_NEXT_HOUSE = "hollowechoes_ridiculous_v1_cow_house_next";
    private static final String COW_NEXT_FLIGHT = "hollowechoes_ridiculous_v1_cow_flight";

    private static final int OTHER = 0;
    private static final int PIG = 1;
    private static final int COW = 2;
    private static final int CHICKEN = 3;
    private static final int SHEEP = 4;
    private static final int GOAT = 5;
    private static final int WOLF = 6;
    private static final int FOX = 7;
    private static final int CAT = 8;
    private static final int RABBIT = 9;
    private static final int HORSE = 10;
    private static final int DONKEY = 11;
    private static final int MULE = 12;
    private static final int SKELETON_HORSE = 13;
    private static final int ZOMBIE_HORSE = 14;
    private static final int LLAMA = 15;
    private static final int TRADER_LLAMA = 16;
    private static final int CAMEL = 17;
    private static final int PARROT = 18;
    private static final int OCELOT = 19;
    private static final int PANDA = 20;
    private static final int POLAR_BEAR = 21;
    private static final int BEE = 22;
    private static final int BAT = 23;
    private static final int FROG = 24;
    private static final int TADPOLE = 25;
    private static final int AXOLOTL = 26;
    private static final int ALLAY = 27;
    private static final int SNIFFER = 28;
    private static final int DOLPHIN = 29;
    private static final int SQUID = 30;
    private static final int GLOW_SQUID = 31;
    private static final int TURTLE = 32;
    private static final int COD = 33;
    private static final int SALMON = 34;
    private static final int TROPICAL_FISH = 35;
    private static final int PUFFERFISH = 36;
    private static final int MOOSHROOM = 37;
    private static final int VILLAGER = 38;
    private static final int WANDERING_TRADER = 39;
    private static final int IRON_GOLEM = 40;
    private static final int SNOW_GOLEM = 41;
    private static final int ZOMBIE = 42;
    private static final int HUSK = 43;
    private static final int DROWNED = 44;
    private static final int ZOMBIE_VILLAGER = 45;
    private static final int ZOMBIFIED_PIGLIN = 46;
    private static final int SKELETON = 47;
    private static final int STRAY = 48;
    private static final int WITHER_SKELETON = 49;
    private static final int CREEPER = 50;
    private static final int SPIDER = 51;
    private static final int CAVE_SPIDER = 52;
    private static final int ENDERMAN = 53;
    private static final int ENDERMITE = 54;
    private static final int WITCH = 55;
    private static final int PILLAGER = 56;
    private static final int VINDICATOR = 57;
    private static final int EVOKER = 58;
    private static final int RAVAGER = 59;
    private static final int VEX = 60;
    private static final int SILVERFISH = 61;
    private static final int SLIME = 62;
    private static final int MAGMA_CUBE = 63;
    private static final int BLAZE = 64;
    private static final int GHAST = 65;
    private static final int PIGLIN = 66;
    private static final int PIGLIN_BRUTE = 67;
    private static final int HOGLIN = 68;
    private static final int ZOGLIN = 69;
    private static final int SHULKER = 70;
    private static final int STRIDER = 71;
    private static final int GUARDIAN = 72;
    private static final int ELDER_GUARDIAN = 73;
    private static final int PHANTOM = 74;
    private static final int WARDEN = 75;
    private static final int WITHER = 76;
    private static final int ENDER_DRAGON = 77;
    private static final int GIANT = 78;
    private static final int ILLUSIONER = 79;

    private static final DyeColor[] SHEEP_CHAOS_PALETTE = {
            DyeColor.RED, DyeColor.ORANGE, DyeColor.YELLOW, DyeColor.LIME,
            DyeColor.CYAN, DyeColor.LIGHT_BLUE, DyeColor.BLUE, DyeColor.PURPLE,
            DyeColor.MAGENTA, DyeColor.PINK
    };

    @SubscribeEvent
    public static void onMobJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof Mob mob)) {
            return;
        }
        assign(level, mob);
    }

    @SubscribeEvent
    public static void onMobTick(LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (entity.level().isClientSide || !(entity.level() instanceof ServerLevel level)
                || !(entity instanceof Mob mob) || mob.tickCount % 10 != 0) {
            return;
        }

        // Old worlds receive the new personality the first time their mobs tick.
        assign(level, mob);
        if (!mob.isAlive() || mob.isPassenger()
                || level.getGameTime() < mob.getPersistentData().getLong(NEXT)) {
            return;
        }

        mob.getPersistentData().putLong(NEXT,
                level.getGameTime() + 85L + level.random.nextInt(115));
        perform(level, mob, mob.getPersistentData().getInt(QUIRK));
    }

    private static void assign(ServerLevel level, Mob mob) {
        if (mob.getPersistentData().getBoolean(ASSIGNED)) {
            return;
        }
        mob.getPersistentData().putBoolean(ASSIGNED, true);
        mob.getPersistentData().putInt(QUIRK, quirkFor(mob));
        mob.getPersistentData().putLong(NEXT, level.getGameTime() + 40L + level.random.nextInt(120));
    }

    private static int quirkFor(Mob mob) {
        EntityType<?> type = mob.getType();
        if (type == EntityType.PIG) return PIG;
        if (type == EntityType.COW) return COW;
        if (type == EntityType.CHICKEN) return CHICKEN;
        if (type == EntityType.SHEEP) return SHEEP;
        if (type == EntityType.GOAT) return GOAT;
        if (type == EntityType.WOLF) return WOLF;
        if (type == EntityType.FOX) return FOX;
        if (type == EntityType.CAT) return CAT;
        if (type == EntityType.RABBIT) return RABBIT;
        if (type == EntityType.HORSE) return HORSE;
        if (type == EntityType.DONKEY) return DONKEY;
        if (type == EntityType.MULE) return MULE;
        if (type == EntityType.SKELETON_HORSE) return SKELETON_HORSE;
        if (type == EntityType.ZOMBIE_HORSE) return ZOMBIE_HORSE;
        if (type == EntityType.LLAMA) return LLAMA;
        if (type == EntityType.TRADER_LLAMA) return TRADER_LLAMA;
        if (type == EntityType.CAMEL) return CAMEL;
        if (type == EntityType.PARROT) return PARROT;
        if (type == EntityType.OCELOT) return OCELOT;
        if (type == EntityType.PANDA) return PANDA;
        if (type == EntityType.POLAR_BEAR) return POLAR_BEAR;
        if (type == EntityType.BEE) return BEE;
        if (type == EntityType.BAT) return BAT;
        if (type == EntityType.FROG) return FROG;
        if (type == EntityType.TADPOLE) return TADPOLE;
        if (type == EntityType.AXOLOTL) return AXOLOTL;
        if (type == EntityType.ALLAY) return ALLAY;
        if (type == EntityType.SNIFFER) return SNIFFER;
        if (type == EntityType.DOLPHIN) return DOLPHIN;
        if (type == EntityType.SQUID) return SQUID;
        if (type == EntityType.GLOW_SQUID) return GLOW_SQUID;
        if (type == EntityType.TURTLE) return TURTLE;
        if (type == EntityType.COD) return COD;
        if (type == EntityType.SALMON) return SALMON;
        if (type == EntityType.TROPICAL_FISH) return TROPICAL_FISH;
        if (type == EntityType.PUFFERFISH) return PUFFERFISH;
        if (type == EntityType.MOOSHROOM) return MOOSHROOM;
        if (type == EntityType.VILLAGER) return VILLAGER;
        if (type == EntityType.WANDERING_TRADER) return WANDERING_TRADER;
        if (type == EntityType.IRON_GOLEM) return IRON_GOLEM;
        if (type == EntityType.SNOW_GOLEM) return SNOW_GOLEM;
        if (type == EntityType.ZOMBIE) return ZOMBIE;
        if (type == EntityType.HUSK) return HUSK;
        if (type == EntityType.DROWNED) return DROWNED;
        if (type == EntityType.ZOMBIE_VILLAGER) return ZOMBIE_VILLAGER;
        if (type == EntityType.ZOMBIFIED_PIGLIN) return ZOMBIFIED_PIGLIN;
        if (type == EntityType.SKELETON) return SKELETON;
        if (type == EntityType.STRAY) return STRAY;
        if (type == EntityType.WITHER_SKELETON) return WITHER_SKELETON;
        if (type == EntityType.CREEPER) return CREEPER;
        if (type == EntityType.SPIDER) return SPIDER;
        if (type == EntityType.CAVE_SPIDER) return CAVE_SPIDER;
        if (type == EntityType.ENDERMAN) return ENDERMAN;
        if (type == EntityType.ENDERMITE) return ENDERMITE;
        if (type == EntityType.WITCH) return WITCH;
        if (type == EntityType.PILLAGER) return PILLAGER;
        if (type == EntityType.VINDICATOR) return VINDICATOR;
        if (type == EntityType.EVOKER) return EVOKER;
        if (type == EntityType.RAVAGER) return RAVAGER;
        if (type == EntityType.VEX) return VEX;
        if (type == EntityType.SILVERFISH) return SILVERFISH;
        if (type == EntityType.SLIME) return SLIME;
        if (type == EntityType.MAGMA_CUBE) return MAGMA_CUBE;
        if (type == EntityType.BLAZE) return BLAZE;
        if (type == EntityType.GHAST) return GHAST;
        if (type == EntityType.PIGLIN) return PIGLIN;
        if (type == EntityType.PIGLIN_BRUTE) return PIGLIN_BRUTE;
        if (type == EntityType.HOGLIN) return HOGLIN;
        if (type == EntityType.ZOGLIN) return ZOGLIN;
        if (type == EntityType.SHULKER) return SHULKER;
        if (type == EntityType.STRIDER) return STRIDER;
        if (type == EntityType.GUARDIAN) return GUARDIAN;
        if (type == EntityType.ELDER_GUARDIAN) return ELDER_GUARDIAN;
        if (type == EntityType.PHANTOM) return PHANTOM;
        if (type == EntityType.WARDEN) return WARDEN;
        if (type == EntityType.WITHER) return WITHER;
        if (type == EntityType.ENDER_DRAGON) return ENDER_DRAGON;
        if (type == EntityType.GIANT) return GIANT;
        if (type == EntityType.ILLUSIONER) return ILLUSIONER;
        return OTHER;
    }

    private static void perform(ServerLevel level, Mob mob, int quirk) {
        switch (quirk) {
            case PIG -> pigArcher(level, (Pig) mob);
            case COW -> cowArchitect(level, (Cow) mob);
            case CHICKEN -> chickenRocket(level, mob);
            case SHEEP -> sheepDisco(level, (Sheep) mob);
            case GOAT -> goatHeadbutt(level, mob);
            case WOLF -> wolfChoir(level, mob);
            case FOX -> foxPanic(level, mob);
            case CAT -> catMatrixDodge(level, mob);
            case RABBIT -> rabbitMoonJump(level, mob);
            case HORSE, SKELETON_HORSE, ZOMBIE_HORSE -> horseSupersonic(level, mob);
            case DONKEY, MULE -> donkeyKick(level, mob);
            case LLAMA, TRADER_LLAMA -> llamaSpitDance(level, mob);
            case CAMEL -> camelSandSneeze(level, mob);
            case PARROT -> parrotRadio(level, mob);
            case OCELOT -> ocelotPounce(level, mob);
            case PANDA -> pandaTumble(level, mob);
            case POLAR_BEAR -> polarBearBlizzard(level, mob);
            case BEE -> beeBuzzTornado(level, mob);
            case BAT -> batSonar(level, mob);
            case FROG -> frogVault(level, mob);
            case TADPOLE -> tadpoleBubble(level, mob);
            case AXOLOTL -> axolotlMedic(level, mob);
            case ALLAY -> allayDisco(level, mob);
            case SNIFFER -> snifferEarthquake(level, mob);
            case DOLPHIN -> dolphinTurbo(level, mob);
            case SQUID, GLOW_SQUID -> squidInkJet(level, mob);
            case TURTLE -> turtleFortress(level, mob);
            case COD, SALMON, TROPICAL_FISH -> fishSchool(level, mob);
            case PUFFERFISH -> pufferfishThreat(level, mob);
            case MOOSHROOM -> mooshroomSporeParty(level, mob);
            case VILLAGER -> villagerCongestion(level, mob);
            case WANDERING_TRADER -> traderDisappearingAct(level, mob);
            case IRON_GOLEM -> ironGolemMeteorStomp(level, mob);
            case SNOW_GOLEM -> snowGolemSniper(level, mob);
            case ZOMBIE, HUSK, DROWNED, ZOMBIE_VILLAGER, ZOMBIFIED_PIGLIN -> zombieCongaline(level, mob);
            case SKELETON, STRAY, WITHER_SKELETON -> skeletonArrowFan(level, mob);
            case CREEPER -> creeperSneezeRocket(level, mob);
            case SPIDER, CAVE_SPIDER -> spiderWallKick(level, mob);
            case ENDERMAN -> endermanFakeTeleport(level, mob);
            case ENDERMITE, SILVERFISH -> tinyPanic(level, mob);
            case WITCH -> witchPotionBurp(level, mob);
            case PILLAGER, VINDICATOR, ILLUSIONER -> illagerMarchingBand(level, mob);
            case EVOKER -> evokerFakeSummon(level, mob);
            case RAVAGER -> ravagerStadiumStomp(level, mob);
            case VEX -> vexZigzag(level, mob);
            case SLIME, MAGMA_CUBE -> cubeMoonBounce(level, mob);
            case BLAZE -> blazeFirework(level, mob);
            case GHAST -> ghastWobble(level, mob);
            case PIGLIN, PIGLIN_BRUTE -> piglinGoldFever(level, mob);
            case HOGLIN, ZOGLIN -> hoglinExpress(level, mob);
            case SHULKER -> shulkerPanicPulse(level, mob);
            case STRIDER -> striderSkate(level, mob);
            case GUARDIAN, ELDER_GUARDIAN -> guardianJet(level, mob);
            case PHANTOM -> phantomFlyby(level, mob);
            case WARDEN -> wardenBassDrop(level, mob);
            case WITHER -> witherCough(level, mob);
            case ENDER_DRAGON -> dragonTheatrics(level, mob);
            case GIANT -> giantStomp(level, mob);
            default -> unknownMobGlitch(level, mob);
        }
    }

    /** Every ordinary pig is now an enthusiastic anti-monster archer. */
    private static void pigArcher(ServerLevel level, Pig pig) {
        if (!pig.isAlive() || pig.isPassenger()
                || level.getGameTime() < pig.getPersistentData().getLong(PIG_NEXT_SHOT)) {
            return;
        }
        Monster target = nearestMonster(level, pig, 20.0D);
        if (target == null) {
            return;
        }

        pig.getPersistentData().putLong(PIG_NEXT_SHOT, level.getGameTime() + 105L + level.random.nextInt(75));
        Arrow arrow = new Arrow(level, pig);
        double dx = target.getX() - pig.getX();
        double dz = target.getZ() - pig.getZ();
        double dy = target.getY(0.35D) - arrow.getY();
        arrow.setBaseDamage(2.2D);
        arrow.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.16D,
                dz, 1.7F, 8.0F);
        level.addFreshEntity(arrow);
        pig.playSound(SoundEvents.CROSSBOW_SHOOT, 0.72F, 0.55F + level.random.nextFloat() * 0.18F);
        puff(level, pig, ParticleTypes.CRIT, 5);
        if (level.random.nextInt(5) == 0) {
            pig.playSound(SoundEvents.PIG_AMBIENT, 0.8F, 1.65F);
        }
    }

    /** Every cow gets a brief, slow-fall flight and can construct one tiny hut. */
    private static void cowArchitect(ServerLevel level, Cow cow) {
        long now = level.getGameTime();
        if (now >= cow.getPersistentData().getLong(COW_NEXT_FLIGHT) && !cow.isPassenger()) {
            cow.getPersistentData().putLong(COW_NEXT_FLIGHT, now + 360L + level.random.nextInt(420));
            safeImpulse(level, cow, (level.random.nextDouble() - 0.5D) * 0.28D,
                    0.78D + level.random.nextDouble() * 0.32D,
                    (level.random.nextDouble() - 0.5D) * 0.28D);
            cow.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 110, 0, true, false));
            cow.playSound(SoundEvents.COW_AMBIENT, 0.9F, 1.55F);
            puff(level, cow, ParticleTypes.CLOUD, 12);
            puff(level, cow, ParticleTypes.HAPPY_VILLAGER, 6);
        }

        if (cow.getPersistentData().getBoolean(COW_HOUSE_BUILT)
                || now < cow.getPersistentData().getLong(COW_NEXT_HOUSE)) {
            return;
        }
        cow.getPersistentData().putLong(COW_NEXT_HOUSE, now + 20L * 35L);
        ServerPlayer witness = nearestPlayer(level, cow, 36.0D);
        if (witness == null || cow.isPassenger() || level.random.nextInt(3) != 0) {
            return;
        }
        if (hasCowHouseNearby(level, cow)) {
            return;
        }

        BlockPos house = findHouseSite(level, cow);
        if (house == null) {
            return;
        }
        buildCowHouse(level, cow, house);
        cow.getPersistentData().putBoolean(COW_HOUSE_BUILT, true);
        witness.displayClientMessage(Component.literal("КОРОВА ПОСТРОИЛА СЕБЕ ДОМ. ОНА ТЕПЕРЬ АРЕНДОДАТЕЛЬ.")
                .withStyle(ChatFormatting.GREEN), true);
    }

    private static boolean hasCowHouseNearby(ServerLevel level, Cow cow) {
        return !level.getEntitiesOfClass(Cow.class, cow.getBoundingBox().inflate(28.0D),
                other -> other != cow && other.getPersistentData().getBoolean(COW_HOUSE_BUILT)).isEmpty();
    }

    private static BlockPos findHouseSite(ServerLevel level, Cow cow) {
        for (int attempt = 0; attempt < 20; attempt++) {
            int dx = (level.random.nextBoolean() ? 1 : -1) * (3 + level.random.nextInt(4));
            int dz = (level.random.nextBoolean() ? 1 : -1) * (3 + level.random.nextInt(4));
            BlockPos base = cow.blockPosition().offset(dx, 0, dz);
            boolean valid = true;

            for (int x = 0; x < 3 && valid; x++) {
                for (int z = 0; z < 3; z++) {
                    BlockPos floor = base.offset(x, -1, z);
                    if (!level.hasChunkAt(floor)
                            || !level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)) {
                        valid = false;
                        break;
                    }
                    BlockPos wallLow = base.offset(x, 1, z);
                    BlockPos wallHigh = base.offset(x, 2, z);
                    BlockPos roof = base.offset(x, 3, z);
                    boolean perimeter = x == 0 || x == 2 || z == 0 || z == 2;
                    boolean doorway = z == 0 && x == 1;
                    if ((perimeter && !doorway
                            && (!level.hasChunkAt(wallLow) || !level.isEmptyBlock(wallLow)
                            || !level.getFluidState(wallLow).isEmpty()
                            || !level.hasChunkAt(wallHigh) || !level.isEmptyBlock(wallHigh)
                            || !level.getFluidState(wallHigh).isEmpty()))
                            || !level.hasChunkAt(roof) || !level.isEmptyBlock(roof)
                            || !level.getFluidState(roof).isEmpty()) {
                        valid = false;
                        break;
                    }
                }
            }
            if (valid && cow.distanceToSqr(base.getX() + 1.5D, base.getY(), base.getZ() + 1.5D) >= 8.0D) {
                return base;
            }
        }
        return null;
    }

    private static void buildCowHouse(ServerLevel level, Cow cow, BlockPos base) {
        BlockState wall = switch (level.random.nextInt(5)) {
            case 0 -> Blocks.PINK_WOOL.defaultBlockState();
            case 1 -> Blocks.YELLOW_WOOL.defaultBlockState();
            case 2 -> Blocks.LIME_WOOL.defaultBlockState();
            case 3 -> Blocks.CYAN_WOOL.defaultBlockState();
            default -> Blocks.WHITE_WOOL.defaultBlockState();
        };
        BlockState roof = Blocks.HAY_BLOCK.defaultBlockState();
        int placed = 0;
        for (int x = 0; x < 3; x++) {
            for (int z = 0; z < 3; z++) {
                boolean perimeter = x == 0 || x == 2 || z == 0 || z == 2;
                boolean doorway = z == 0 && x == 1;
                if (perimeter && !doorway) {
                    BlockPos low = base.offset(x, 1, z);
                    BlockPos high = base.offset(x, 2, z);
                    if (level.setBlock(low, wall, 3)) placed++;
                    if (level.setBlock(high, wall, 3)) placed++;
                }
                if (level.setBlock(base.offset(x, 3, z), roof, 3)) placed++;
            }
        }
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, wall),
                base.getX() + 1.5D, base.getY() + 1.3D, base.getZ() + 1.5D,
                Math.min(32, placed * 2), 1.0D, 1.0D, 1.0D, 0.08D);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, roof),
                base.getX() + 1.5D, base.getY() + 3.0D, base.getZ() + 1.5D,
                18, 0.8D, 0.2D, 0.8D, 0.06D);
        level.playSound(null, base, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.1F, 0.65F);
        cow.playSound(SoundEvents.COW_AMBIENT, 1.0F, 1.8F);
    }

    private static void chickenRocket(ServerLevel level, Mob chicken) {
        safeImpulse(level, chicken, (level.random.nextDouble() - 0.5D) * 0.5D,
                0.72D + level.random.nextDouble() * 0.4D,
                (level.random.nextDouble() - 0.5D) * 0.5D);
        chicken.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 90, 0, true, false));
        puff(level, chicken, ParticleTypes.CLOUD, 8);
        puff(level, chicken, ParticleTypes.CRIT, 5);
        chicken.playSound(SoundEvents.CHICKEN_AMBIENT, 0.9F, 1.8F);
    }

    private static void sheepDisco(ServerLevel level, Sheep sheep) {
        sheep.setColor(SHEEP_CHAOS_PALETTE[level.random.nextInt(SHEEP_CHAOS_PALETTE.length)]);
        safeImpulse(level, sheep, (level.random.nextDouble() - 0.5D) * 0.8D, 0.28D,
                (level.random.nextDouble() - 0.5D) * 0.8D);
        puff(level, sheep, ParticleTypes.NOTE, 12);
        puff(level, sheep, ParticleTypes.HAPPY_VILLAGER, 8);
        sheep.playSound(SoundEvents.SHEEP_AMBIENT, 0.85F, 0.65F + level.random.nextFloat() * 1.2F);
    }

    private static void goatHeadbutt(ServerLevel level, Mob goat) {
        Monster target = nearestMonster(level, goat, 8.0D);
        if (target == null) {
            safeImpulse(level, goat, 0.0D, 0.5D, 0.0D);
            puff(level, goat, ParticleTypes.CLOUD, 7);
            return;
        }
        ramTarget(level, goat, target, 4.0F, 1.1D, 0.45D);
    }

    private static void wolfChoir(ServerLevel level, Mob wolf) {
        wolf.playSound(SoundEvents.WOLF_HOWL, 1.0F, 0.75F + level.random.nextFloat() * 0.45F);
        for (Mob pack : level.getEntitiesOfClass(Mob.class, wolf.getBoundingBox().inflate(16.0D),
                candidate -> candidate.getType() == EntityType.WOLF && candidate.isAlive())) {
            pack.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1, true, false));
            puff(level, pack, ParticleTypes.NOTE, 2);
        }
    }

    private static void foxPanic(ServerLevel level, Mob fox) {
        ServerPlayer player = nearestPlayer(level, fox, 12.0D);
        if (player == null) {
            safeImpulse(level, fox, (level.random.nextDouble() - 0.5D) * 0.9D, 0.18D,
                    (level.random.nextDouble() - 0.5D) * 0.9D);
        } else {
            double dx = fox.getX() - player.getX();
            double dz = fox.getZ() - player.getZ();
            double length = Math.max(0.001D, Math.sqrt(dx * dx + dz * dz));
            safeImpulse(level, fox, dx / length * 0.95D, 0.15D, dz / length * 0.95D);
        }
        puff(level, fox, ParticleTypes.POOF, 8);
        fox.playSound(SoundEvents.FOX_SCREECH, 0.6F, 1.4F);
    }

    private static void catMatrixDodge(ServerLevel level, Mob cat) {
        ServerPlayer player = nearestPlayer(level, cat, 10.0D);
        double dx = player == null ? 1.0D : player.getX() - cat.getX();
        double dz = player == null ? 0.0D : player.getZ() - cat.getZ();
        safeImpulse(level, cat, -Math.signum(dz == 0.0D ? 1.0D : dz) * 0.78D,
                0.22D, Math.signum(dx == 0.0D ? 1.0D : dx) * 0.78D);
        cat.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 50, 2, true, false));
        puff(level, cat, ParticleTypes.PORTAL, 10);
        cat.playSound(SoundEvents.CAT_HISS, 0.5F, 1.8F);
    }

    private static void rabbitMoonJump(ServerLevel level, Mob rabbit) {
        safeImpulse(level, rabbit, (level.random.nextDouble() - 0.5D) * 0.6D,
                0.95D + level.random.nextDouble() * 0.55D,
                (level.random.nextDouble() - 0.5D) * 0.6D);
        rabbit.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, true, false));
        puff(level, rabbit, ParticleTypes.CLOUD, 9);
        puff(level, rabbit, ParticleTypes.CRIT, 5);
    }

    private static void horseSupersonic(ServerLevel level, Mob horse) {
        horse.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 2, true, false));
        safeImpulse(level, horse, (level.random.nextDouble() - 0.5D) * 0.75D, 0.12D,
                (level.random.nextDouble() - 0.5D) * 0.75D);
        horse.playSound(SoundEvents.HORSE_GALLOP, 0.9F, 1.45F);
        puff(level, horse, ParticleTypes.CLOUD, 12);
    }

    private static void donkeyKick(ServerLevel level, Mob donkey) {
        Monster target = nearestMonster(level, donkey, 4.5D);
        if (target != null) {
            ramTarget(level, donkey, target, 3.0F, 0.72D, 0.32D);
        } else {
            safeImpulse(level, donkey, (level.random.nextDouble() - 0.5D) * 0.45D, 0.32D,
                    (level.random.nextDouble() - 0.5D) * 0.45D);
            puff(level, donkey, ParticleTypes.POOF, 7);
        }
        donkey.playSound(SoundEvents.DONKEY_ANGRY, 0.7F, 1.25F);
    }

    private static void llamaSpitDance(ServerLevel level, Mob llama) {
        Monster target = nearestMonster(level, llama, 14.0D);
        if (target != null) {
            fireArrow(level, llama, target, 0.8D, 2.0F, 10.0F);
        }
        safeImpulse(level, llama, (level.random.nextDouble() - 0.5D) * 0.45D, 0.16D,
                (level.random.nextDouble() - 0.5D) * 0.45D);
        llama.playSound(SoundEvents.LLAMA_SPIT, 0.8F, 0.75F);
        puff(level, llama, ParticleTypes.SPIT, 7);
    }

    private static void camelSandSneeze(ServerLevel level, Mob camel) {
        safeImpulse(level, camel, (level.random.nextDouble() - 0.5D) * 0.8D, 0.38D,
                (level.random.nextDouble() - 0.5D) * 0.8D);
        puff(level, camel, ParticleTypes.CLOUD, 22);
        puff(level, camel, ParticleTypes.CRIT, 8);
        camel.playSound(SoundEvents.CAMEL_SIT, 0.9F, 1.65F);
    }

    private static void parrotRadio(ServerLevel level, Mob parrot) {
        parrot.playSound(SoundEvents.NOTE_BLOCK_PLING.value(), 0.8F, 0.65F + level.random.nextFloat() * 1.6F);
        safeImpulse(level, parrot, (level.random.nextDouble() - 0.5D) * 0.45D, 0.35D,
                (level.random.nextDouble() - 0.5D) * 0.45D);
        puff(level, parrot, ParticleTypes.NOTE, 16);
        puff(level, parrot, ParticleTypes.HAPPY_VILLAGER, 6);
    }

    private static void ocelotPounce(ServerLevel level, Mob ocelot) {
        ServerPlayer player = nearestPlayer(level, ocelot, 15.0D);
        if (player == null) {
            safeImpulse(level, ocelot, (level.random.nextDouble() - 0.5D) * 0.7D, 0.48D,
                    (level.random.nextDouble() - 0.5D) * 0.7D);
        } else {
            double dx = player.getX() - ocelot.getX();
            double dz = player.getZ() - ocelot.getZ();
            double length = Math.max(0.001D, Math.sqrt(dx * dx + dz * dz));
            safeImpulse(level, ocelot, dx / length * 0.85D, 0.42D, dz / length * 0.85D);
        }
        puff(level, ocelot, ParticleTypes.POOF, 7);
    }

    private static void pandaTumble(ServerLevel level, Mob panda) {
        safeImpulse(level, panda, (level.random.nextDouble() - 0.5D) * 0.9D, 0.38D,
                (level.random.nextDouble() - 0.5D) * 0.9D);
        panda.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 36, 1, true, false));
        puff(level, panda, ParticleTypes.CLOUD, 14);
        panda.playSound(SoundEvents.PANDA_CANT_BREED, 0.75F, 1.6F);
    }

    private static void polarBearBlizzard(ServerLevel level, Mob bear) {
        bear.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 90, 1, true, false));
        safeImpulse(level, bear, (level.random.nextDouble() - 0.5D) * 0.5D, 0.24D,
                (level.random.nextDouble() - 0.5D) * 0.5D);
        puff(level, bear, ParticleTypes.SNOWFLAKE, 24);
        bear.playSound(SoundEvents.POLAR_BEAR_WARNING, 0.8F, 1.2F);
    }

    private static void beeBuzzTornado(ServerLevel level, Mob bee) {
        safeImpulse(level, bee, (level.random.nextDouble() - 0.5D) * 0.85D, 0.22D,
                (level.random.nextDouble() - 0.5D) * 0.85D);
        bee.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 1, true, false));
        puff(level, bee, ParticleTypes.HAPPY_VILLAGER, 9);
        puff(level, bee, ParticleTypes.WAX_ON, 8);
        bee.playSound(SoundEvents.BEE_LOOP, 0.55F, 1.65F);
    }

    private static void batSonar(ServerLevel level, Mob bat) {
        puff(level, bat, ParticleTypes.SONIC_BOOM, 1);
        puff(level, bat, ParticleTypes.PORTAL, 9);
        safeImpulse(level, bat, (level.random.nextDouble() - 0.5D) * 1.2D,
                (level.random.nextDouble() - 0.5D) * 0.8D,
                (level.random.nextDouble() - 0.5D) * 1.2D);
    }

    private static void frogVault(ServerLevel level, Mob frog) {
        safeImpulse(level, frog, (level.random.nextDouble() - 0.5D) * 0.5D,
                0.82D + level.random.nextDouble() * 0.4D,
                (level.random.nextDouble() - 0.5D) * 0.5D);
        puff(level, frog, ParticleTypes.ITEM_SLIME, 12);
        frog.playSound(SoundEvents.FROG_TONGUE, 0.75F, 1.4F);
    }

    private static void tadpoleBubble(ServerLevel level, Mob tadpole) {
        if (!tadpole.isInWater()) return;
        safeImpulse(level, tadpole, (level.random.nextDouble() - 0.5D) * 0.4D, 0.55D,
                (level.random.nextDouble() - 0.5D) * 0.4D);
        puff(level, tadpole, ParticleTypes.BUBBLE, 16);
        tadpole.playSound(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 0.45F, 1.7F);
    }

    private static void axolotlMedic(ServerLevel level, Mob axolotl) {
        if (!axolotl.isInWater()) return;
        int healed = 0;
        for (Mob nearby : level.getEntitiesOfClass(Mob.class, axolotl.getBoundingBox().inflate(8.0D),
                candidate -> candidate != axolotl && candidate.isInWater() && candidate.isAlive())) {
            nearby.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0, true, false));
            puff(level, nearby, ParticleTypes.HEART, 1);
            if (++healed >= 5) break;
        }
        puff(level, axolotl, ParticleTypes.BUBBLE, 10);
        axolotl.playSound(SoundEvents.AXOLOTL_IDLE_AIR, 0.6F, 1.5F);
    }

    private static void allayDisco(ServerLevel level, Mob allay) {
        allay.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, true, false));
        safeImpulse(level, allay, (level.random.nextDouble() - 0.5D) * 0.8D, 0.35D,
                (level.random.nextDouble() - 0.5D) * 0.8D);
        puff(level, allay, ParticleTypes.NOTE, 12);
        puff(level, allay, ParticleTypes.END_ROD, 6);
        allay.playSound(SoundEvents.ALLAY_AMBIENT_WITH_ITEM, 0.7F, 1.5F);
    }

    private static void snifferEarthquake(ServerLevel level, Mob sniffer) {
        puff(level, sniffer, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState()), 18);
        safeImpulse(level, sniffer, (level.random.nextDouble() - 0.5D) * 0.38D, 0.3D,
                (level.random.nextDouble() - 0.5D) * 0.38D);
        sniffer.playSound(SoundEvents.SNIFFER_SNIFFING, 0.9F, 0.7F);
    }

    private static void dolphinTurbo(ServerLevel level, Mob dolphin) {
        if (!dolphin.isInWater()) return;
        safeImpulse(level, dolphin, (level.random.nextDouble() - 0.5D) * 0.7D, 0.24D,
                (level.random.nextDouble() - 0.5D) * 0.7D);
        dolphin.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 100, 0, true, false));
        puff(level, dolphin, ParticleTypes.BUBBLE, 18);
        dolphin.playSound(SoundEvents.DOLPHIN_PLAY, 0.7F, 1.5F);
    }

    private static void squidInkJet(ServerLevel level, Mob squid) {
        if (!squid.isInWater()) return;
        puff(level, squid, ParticleTypes.SQUID_INK, 24);
        safeImpulse(level, squid, (level.random.nextDouble() - 0.5D) * 1.2D, 0.08D,
                (level.random.nextDouble() - 0.5D) * 1.2D);
        squid.playSound(SoundEvents.SQUID_SQUIRT, 0.8F, 1.4F);
    }

    private static void turtleFortress(ServerLevel level, Mob turtle) {
        turtle.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 2, true, false));
        if (turtle.isInWater()) safeImpulse(level, turtle, 0.0D, 0.26D, 0.0D);
        puff(level, turtle, ParticleTypes.BUBBLE, 10);
        puff(level, turtle, ParticleTypes.CRIT, 4);
    }

    private static void fishSchool(ServerLevel level, Mob fish) {
        if (!fish.isInWater()) return;
        int count = 0;
        for (Mob other : level.getEntitiesOfClass(Mob.class, fish.getBoundingBox().inflate(7.0D),
                candidate -> candidate != fish && candidate.getType() == fish.getType()
                        && candidate.isInWater() && candidate.isAlive())) {
            double dx = fish.getX() - other.getX();
            double dz = fish.getZ() - other.getZ();
            safeImpulse(level, other, dx * 0.035D, 0.025D, dz * 0.035D);
            if (++count >= 8) break;
        }
        safeImpulse(level, fish, (level.random.nextDouble() - 0.5D) * 0.45D, 0.12D,
                (level.random.nextDouble() - 0.5D) * 0.45D);
        puff(level, fish, ParticleTypes.BUBBLE, 7);
    }

    private static void pufferfishThreat(ServerLevel level, Mob fish) {
        if (!fish.isInWater()) return;
        puff(level, fish, ParticleTypes.BUBBLE, 14);
        puff(level, fish, ParticleTypes.POOF, 6);
        for (Monster monster : level.getEntitiesOfClass(Monster.class, fish.getBoundingBox().inflate(3.0D),
                candidate -> candidate.isAlive())) {
            monster.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 0));
        }
        safeImpulse(level, fish, 0.0D, 0.22D, 0.0D);
    }

    private static void mooshroomSporeParty(ServerLevel level, Mob mooshroom) {
        puff(level, mooshroom, ParticleTypes.MYCELIUM, 20);
        puff(level, mooshroom, ParticleTypes.HAPPY_VILLAGER, 6);
        safeImpulse(level, mooshroom, (level.random.nextDouble() - 0.5D) * 0.45D, 0.16D,
                (level.random.nextDouble() - 0.5D) * 0.45D);
        mooshroom.playSound(SoundEvents.MOOSHROOM_CONVERT, 0.75F, 1.3F);
    }

    private static void villagerCongestion(ServerLevel level, Mob villager) {
        villager.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 2, true, false));
        safeImpulse(level, villager, (level.random.nextDouble() - 0.5D) * 0.55D, 0.28D,
                (level.random.nextDouble() - 0.5D) * 0.55D);
        puff(level, villager, ParticleTypes.HAPPY_VILLAGER, 16);
        villager.playSound(SoundEvents.VILLAGER_CELEBRATE, 0.8F, 0.75F + level.random.nextFloat() * 0.8F);
    }

    private static void traderDisappearingAct(ServerLevel level, Mob trader) {
        puff(level, trader, ParticleTypes.PORTAL, 22);
        safeImpulse(level, trader, (level.random.nextDouble() - 0.5D) * 0.65D, 0.18D,
                (level.random.nextDouble() - 0.5D) * 0.65D);
        trader.playSound(SoundEvents.WANDERING_TRADER_YES, 0.7F, 1.8F);
    }

    private static void ironGolemMeteorStomp(ServerLevel level, Mob golem) {
        puff(level, golem, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.IRON_BLOCK.defaultBlockState()), 14);
        for (Monster monster : level.getEntitiesOfClass(Monster.class, golem.getBoundingBox().inflate(5.0D),
                candidate -> candidate.isAlive())) {
            double dx = monster.getX() - golem.getX();
            double dz = monster.getZ() - golem.getZ();
            safeImpulse(level, monster, dx * 0.12D, 0.42D, dz * 0.12D);
        }
        golem.playSound(SoundEvents.IRON_GOLEM_DAMAGE, 0.9F, 0.65F);
    }

    private static void snowGolemSniper(ServerLevel level, Mob golem) {
        Monster target = nearestMonster(level, golem, 18.0D);
        if (target == null) {
            safeImpulse(level, golem, (level.random.nextDouble() - 0.5D) * 0.5D, 0.2D,
                    (level.random.nextDouble() - 0.5D) * 0.5D);
            puff(level, golem, ParticleTypes.SNOWFLAKE, 10);
            return;
        }
        Snowball snowball = new Snowball(level, golem);
        double dx = target.getX() - golem.getX();
        double dz = target.getZ() - golem.getZ();
        snowball.shoot(dx, target.getY(0.4D) - snowball.getY()
                + Math.sqrt(dx * dx + dz * dz) * 0.12D, dz, 1.5F, 4.0F);
        level.addFreshEntity(snowball);
        golem.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 0.8F, 0.8F);
        puff(level, golem, ParticleTypes.SNOWFLAKE, 8);
    }

    private static void zombieCongaline(ServerLevel level, Mob zombie) {
        zombie.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1, true, false));
        safeImpulse(level, zombie, (level.random.nextDouble() - 0.5D) * 0.45D, 0.14D,
                (level.random.nextDouble() - 0.5D) * 0.45D);
        for (Mob nearby : level.getEntitiesOfClass(Mob.class, zombie.getBoundingBox().inflate(11.0D),
                candidate -> candidate != zombie && candidate.getType() == zombie.getType()
                        && candidate.isAlive())) {
            nearby.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 70, 0, true, false));
            puff(level, nearby, ParticleTypes.ANGRY_VILLAGER, 1);
        }
        zombie.playSound(SoundEvents.ZOMBIE_AMBIENT, 0.65F, 1.5F);
    }

    private static void skeletonArrowFan(ServerLevel level, Mob skeleton) {
        Monster target = nearestMonster(level, skeleton, 18.0D);
        if (target == null) {
            safeImpulse(level, skeleton, (level.random.nextDouble() - 0.5D) * 0.45D, 0.15D,
                    (level.random.nextDouble() - 0.5D) * 0.45D);
            puff(level, skeleton, ParticleTypes.CRIT, 6);
            return;
        }
        fireArrow(level, skeleton, target, -0.10D, 1.5F, 12.0F);
        fireArrow(level, skeleton, target, 0.0D, 1.5F, 5.0F);
        fireArrow(level, skeleton, target, 0.10D, 1.5F, 12.0F);
        skeleton.playSound(SoundEvents.SKELETON_SHOOT, 0.8F, 0.7F);
        puff(level, skeleton, ParticleTypes.CRIT, 10);
    }

    private static void creeperSneezeRocket(ServerLevel level, Mob creeper) {
        if (creeper.getPersistentData().getBoolean("hollowechoes_ridiculous_v1_creeper_fuse_guard")) return;
        safeImpulse(level, creeper, (level.random.nextDouble() - 0.5D) * 0.45D, 0.62D,
                (level.random.nextDouble() - 0.5D) * 0.45D);
        creeper.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, true, false));
        puff(level, creeper, ParticleTypes.CLOUD, 16);
        creeper.playSound(SoundEvents.CREEPER_HURT, 0.7F, 1.9F);
    }

    private static void spiderWallKick(ServerLevel level, Mob spider) {
        Monster target = nearestMonster(level, spider, 9.0D);
        if (target == null) {
            safeImpulse(level, spider, (level.random.nextDouble() - 0.5D) * 0.9D, 0.28D,
                    (level.random.nextDouble() - 0.5D) * 0.9D);
        } else {
            double dx = target.getX() - spider.getX();
            double dz = target.getZ() - spider.getZ();
            double length = Math.max(0.001D, Math.sqrt(dx * dx + dz * dz));
            safeImpulse(level, spider, dx / length * 0.82D, 0.36D, dz / length * 0.82D);
        }
        puff(level, spider, ParticleTypes.POOF, 9);
    }

    private static void endermanFakeTeleport(ServerLevel level, Mob enderman) {
        puff(level, enderman, ParticleTypes.PORTAL, 28);
        safeImpulse(level, enderman, (level.random.nextDouble() - 0.5D) * 1.0D, 0.2D,
                (level.random.nextDouble() - 0.5D) * 1.0D);
        enderman.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 70, 1, true, false));
        enderman.playSound(SoundEvents.ENDERMAN_TELEPORT, 0.65F, 1.5F);
    }

    private static void tinyPanic(ServerLevel level, Mob tiny) {
        puff(level, tiny, ParticleTypes.POOF, 8);
        safeImpulse(level, tiny, (level.random.nextDouble() - 0.5D) * 1.15D, 0.18D,
                (level.random.nextDouble() - 0.5D) * 1.15D);
    }

    private static void witchPotionBurp(ServerLevel level, Mob witch) {
        puff(level, witch, ParticleTypes.WITCH, 24);
        witch.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 70, 0, true, false));
        safeImpulse(level, witch, (level.random.nextDouble() - 0.5D) * 0.42D, 0.25D,
                (level.random.nextDouble() - 0.5D) * 0.42D);
        witch.playSound(SoundEvents.WITCH_CELEBRATE, 0.8F, 1.5F);
    }

    private static void illagerMarchingBand(ServerLevel level, Mob illager) {
        illager.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1, true, false));
        safeImpulse(level, illager, (level.random.nextDouble() - 0.5D) * 0.6D, 0.18D,
                (level.random.nextDouble() - 0.5D) * 0.6D);
        puff(level, illager, ParticleTypes.ANGRY_VILLAGER, 8);
        illager.playSound(SoundEvents.PILLAGER_AMBIENT, 0.8F, 1.45F);
    }

    private static void evokerFakeSummon(ServerLevel level, Mob evoker) {
        puff(level, evoker, ParticleTypes.SOUL, 14);
        puff(level, evoker, ParticleTypes.WITCH, 14);
        safeImpulse(level, evoker, (level.random.nextDouble() - 0.5D) * 0.55D, 0.3D,
                (level.random.nextDouble() - 0.5D) * 0.55D);
        evoker.playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 0.7F, 1.5F);
    }

    private static void ravagerStadiumStomp(ServerLevel level, Mob ravager) {
        puff(level, ravager, ParticleTypes.CLOUD, 18);
        for (Monster monster : level.getEntitiesOfClass(Monster.class, ravager.getBoundingBox().inflate(6.0D),
                candidate -> candidate != ravager && candidate.isAlive())) {
            double dx = monster.getX() - ravager.getX();
            double dz = monster.getZ() - ravager.getZ();
            safeImpulse(level, monster, dx * 0.14D, 0.5D, dz * 0.14D);
        }
        ravager.playSound(SoundEvents.RAVAGER_ROAR, 0.9F, 0.7F);
    }

    private static void vexZigzag(ServerLevel level, Mob vex) {
        safeImpulse(level, vex, (level.random.nextDouble() - 0.5D) * 1.25D,
                (level.random.nextDouble() - 0.5D) * 0.85D,
                (level.random.nextDouble() - 0.5D) * 1.25D);
        puff(level, vex, ParticleTypes.SOUL, 8);
        vex.playSound(SoundEvents.VEX_CHARGE, 0.6F, 1.4F);
    }

    private static void cubeMoonBounce(ServerLevel level, Mob cube) {
        safeImpulse(level, cube, (level.random.nextDouble() - 0.5D) * 0.85D,
                0.95D + level.random.nextDouble() * 0.45D,
                (level.random.nextDouble() - 0.5D) * 0.85D);
        puff(level, cube, ParticleTypes.ITEM_SLIME, 16);
        cube.playSound(SoundEvents.SLIME_JUMP, 0.85F, 0.7F + level.random.nextFloat() * 0.45F);
    }

    private static void blazeFirework(ServerLevel level, Mob blaze) {
        puff(level, blaze, ParticleTypes.FLAME, 22);
        puff(level, blaze, ParticleTypes.SMOKE, 10);
        safeImpulse(level, blaze, (level.random.nextDouble() - 0.5D) * 0.5D, 0.28D,
                (level.random.nextDouble() - 0.5D) * 0.5D);
        blaze.playSound(SoundEvents.BLAZE_SHOOT, 0.75F, 1.4F);
    }

    private static void ghastWobble(ServerLevel level, Mob ghast) {
        puff(level, ghast, ParticleTypes.CLOUD, 26);
        safeImpulse(level, ghast, (level.random.nextDouble() - 0.5D) * 0.72D,
                (level.random.nextDouble() - 0.5D) * 0.45D,
                (level.random.nextDouble() - 0.5D) * 0.72D);
        ghast.playSound(SoundEvents.GHAST_AMBIENT, 0.75F, 1.7F);
    }

    private static void piglinGoldFever(ServerLevel level, Mob piglin) {
        piglin.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1, true, false));
        safeImpulse(level, piglin, (level.random.nextDouble() - 0.5D) * 0.8D, 0.25D,
                (level.random.nextDouble() - 0.5D) * 0.8D);
        puff(level, piglin, ParticleTypes.HAPPY_VILLAGER, 14);
        puff(level, piglin, ParticleTypes.CRIT, 5);
        piglin.playSound(SoundEvents.PIGLIN_ADMIRING_ITEM, 0.7F, 1.3F);
    }

    private static void hoglinExpress(ServerLevel level, Mob hoglin) {
        Monster target = nearestMonster(level, hoglin, 9.0D);
        if (target != null) {
            ramTarget(level, hoglin, target, 4.0F, 1.05D, 0.4D);
        } else {
            safeImpulse(level, hoglin, (level.random.nextDouble() - 0.5D) * 0.9D, 0.28D,
                    (level.random.nextDouble() - 0.5D) * 0.9D);
            puff(level, hoglin, ParticleTypes.CLOUD, 12);
        }
    }

    private static void shulkerPanicPulse(ServerLevel level, Mob shulker) {
        shulker.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 2, true, false));
        puff(level, shulker, ParticleTypes.END_ROD, 18);
        puff(level, shulker, ParticleTypes.PORTAL, 18);
        shulker.playSound(SoundEvents.SHULKER_OPEN, 0.8F, 1.7F);
    }

    private static void striderSkate(ServerLevel level, Mob strider) {
        if (!strider.isInLava()) return;
        safeImpulse(level, strider, (level.random.nextDouble() - 0.5D) * 1.05D, 0.18D,
                (level.random.nextDouble() - 0.5D) * 1.05D);
        puff(level, strider, ParticleTypes.FLAME, 12);
        puff(level, strider, ParticleTypes.SMOKE, 8);
        strider.playSound(SoundEvents.STRIDER_HAPPY, 0.8F, 1.5F);
    }

    private static void guardianJet(ServerLevel level, Mob guardian) {
        if (!guardian.isInWater()) return;
        safeImpulse(level, guardian, (level.random.nextDouble() - 0.5D) * 1.2D, 0.25D,
                (level.random.nextDouble() - 0.5D) * 1.2D);
        puff(level, guardian, ParticleTypes.BUBBLE, 18);
        guardian.playSound(SoundEvents.GUARDIAN_AMBIENT, 0.65F, 1.6F);
    }

    private static void phantomFlyby(ServerLevel level, Mob phantom) {
        ServerPlayer player = nearestPlayer(level, phantom, 24.0D);
        if (player != null) {
            double dx = player.getX() - phantom.getX();
            double dz = player.getZ() - phantom.getZ();
            double length = Math.max(0.001D, Math.sqrt(dx * dx + dz * dz));
            safeImpulse(level, phantom, dx / length * 0.55D, -0.08D, dz / length * 0.55D);
        }
        puff(level, phantom, ParticleTypes.MYCELIUM, 12);
        phantom.playSound(SoundEvents.PHANTOM_FLAP, 0.65F, 1.8F);
    }

    private static void wardenBassDrop(ServerLevel level, Mob warden) {
        puff(level, warden, ParticleTypes.SONIC_BOOM, 1);
        puff(level, warden, ParticleTypes.SCULK_SOUL, 18);
        for (Monster monster : level.getEntitiesOfClass(Monster.class, warden.getBoundingBox().inflate(9.0D),
                candidate -> candidate != warden && candidate.isAlive())) {
            double dx = monster.getX() - warden.getX();
            double dz = monster.getZ() - warden.getZ();
            safeImpulse(level, monster, dx * 0.1D, 0.32D, dz * 0.1D);
        }
        warden.playSound(SoundEvents.WARDEN_SONIC_BOOM, 0.6F, 0.8F);
    }

    private static void witherCough(ServerLevel level, Mob wither) {
        puff(level, wither, ParticleTypes.SMOKE, 24);
        puff(level, wither, ParticleTypes.SOUL, 12);
        safeImpulse(level, wither, (level.random.nextDouble() - 0.5D) * 0.6D, 0.2D,
                (level.random.nextDouble() - 0.5D) * 0.6D);
        wither.playSound(SoundEvents.WITHER_AMBIENT, 0.75F, 1.7F);
    }

    private static void dragonTheatrics(ServerLevel level, Mob dragon) {
        puff(level, dragon, ParticleTypes.DRAGON_BREATH, 28);
        puff(level, dragon, ParticleTypes.FLAME, 12);
        safeImpulse(level, dragon, (level.random.nextDouble() - 0.5D) * 0.32D,
                (level.random.nextDouble() - 0.5D) * 0.25D,
                (level.random.nextDouble() - 0.5D) * 0.32D);
        dragon.playSound(SoundEvents.ENDER_DRAGON_GROWL, 0.7F, 1.5F);
    }

    private static void giantStomp(ServerLevel level, Mob giant) {
        puff(level, giant, ParticleTypes.CLOUD, 22);
        safeImpulse(level, giant, (level.random.nextDouble() - 0.5D) * 0.55D, 0.35D,
                (level.random.nextDouble() - 0.5D) * 0.55D);
        giant.playSound(SoundEvents.ZOMBIE_AMBIENT, 0.9F, 0.55F);
    }

    private static void unknownMobGlitch(ServerLevel level, Mob mob) {
        // Modded mobs also get a harmless, generic glitch instead of being ignored.
        safeImpulse(level, mob, (level.random.nextDouble() - 0.5D) * 0.65D, 0.22D,
                (level.random.nextDouble() - 0.5D) * 0.65D);
        puff(level, mob, ParticleTypes.PORTAL, 5);
        mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 45, 0, true, false));
    }

    private static void fireArrow(ServerLevel level, Mob shooter, LivingEntity target,
                                  double verticalOffset, float speed, float inaccuracy) {
        Arrow arrow = new Arrow(level, shooter);
        double dx = target.getX() - shooter.getX();
        double dz = target.getZ() - shooter.getZ();
        double dy = target.getY(0.35D) - arrow.getY();
        arrow.setBaseDamage(1.7D);
        arrow.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.14D + verticalOffset,
                dz, speed, inaccuracy);
        level.addFreshEntity(arrow);
    }

    private static void ramTarget(ServerLevel level, Mob attacker, LivingEntity target,
                                  float damage, double horizontal, double vertical) {
        double dx = target.getX() - attacker.getX();
        double dz = target.getZ() - attacker.getZ();
        double length = Math.max(0.001D, Math.sqrt(dx * dx + dz * dz));
        target.hurt(level.damageSources().mobAttack(attacker), damage);
        safeImpulse(level, target, dx / length * horizontal, vertical, dz / length * horizontal);
        safeImpulse(level, attacker, -dx / length * 0.12D, 0.08D, -dz / length * 0.12D);
        puff(level, target, ParticleTypes.CRIT, 10);
        attacker.playSound(SoundEvents.GOAT_RAM_IMPACT, 0.8F, 0.7F + level.random.nextFloat() * 0.3F);
    }

    private static Monster nearestMonster(ServerLevel level, Mob mob, double range) {
        return level.getEntitiesOfClass(Monster.class, mob.getBoundingBox().inflate(range),
                        candidate -> candidate.isAlive() && candidate != mob
                                && !candidate.isAlliedTo(mob) && mob.hasLineOfSight(candidate))
                .stream().min(Comparator.comparingDouble(mob::distanceToSqr)).orElse(null);
    }

    private static ServerPlayer nearestPlayer(ServerLevel level, Entity entity, double range) {
        return level.getPlayers(player -> player.isAlive()
                        && player.distanceToSqr(entity) <= range * range)
                .stream().min(Comparator.comparingDouble(player -> player.distanceToSqr(entity)))
                .orElse(null);
    }

    private static void safeImpulse(ServerLevel level, Entity entity,
                                    double dx, double dy, double dz) {
        if (!entity.isAlive() || !level.hasChunkAt(BlockPos.containing(
                entity.getX() + dx, entity.getY() + dy, entity.getZ() + dz))) {
            return;
        }
        AABB destination = entity.getBoundingBox().move(dx, dy, dz);
        if (!level.noCollision(entity, destination)) {
            return;
        }
        entity.setDeltaMovement(entity.getDeltaMovement().add(dx, dy, dz));
        entity.hasImpulse = true;
    }

    private static void puff(ServerLevel level, Entity entity,
                             net.minecraft.core.particles.ParticleOptions particle, int count) {
        level.sendParticles(particle, entity.getX(), entity.getY() + entity.getBbHeight() * 0.55D,
                entity.getZ(), count, Math.min(0.65D, entity.getBbWidth() * 0.32D),
                Math.min(0.6D, entity.getBbHeight() * 0.22D),
                Math.min(0.65D, entity.getBbWidth() * 0.32D), 0.035D);
    }

    private AllMobRidiculousEvents() {
    }
}
