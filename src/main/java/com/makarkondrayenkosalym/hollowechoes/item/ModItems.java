package com.makarkondrayenkosalym.hollowechoes.item;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.makarkondrayenkosalym.hollowechoes.block.ModBlocks;
import com.makarkondrayenkosalym.hollowechoes.entity.ModEntities;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, HollowEchoes.MOD_ID);

    public static final RegistryObject<Item> POLLEN = ITEMS.register("pollen", () ->
            new Item(new Item.Properties()));
    public static final RegistryObject<Item> POLLEN_CIGARETTE = ITEMS.register("pollen_cigarette", () ->
            new PollenCigaretteItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> ECHO_SHARD = ITEMS.register("echo_shard", () ->
            new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> KEEL_HEART = ITEMS.register("keel_heart", () ->
            new KeelHeartItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> STORM_PEARL = ITEMS.register("storm_pearl", () ->
            new StormPearlItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> STAR_FRAGMENT = ITEMS.register("star_fragment", () ->
            new StarFragmentItem(new Item.Properties().stacksTo(8).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> TEMPEST_CORE = ITEMS.register("tempest_core", () ->
            new TempestCoreItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> TUNING_FORK = ITEMS.register("tuning_fork", () ->
            new TuningForkItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> ECHO_LAMP = ITEMS.register("echo_lamp", () ->
            new BlockItem(ModBlocks.ECHO_LAMP.get(), new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> ECHO_ORE = ITEMS.register("echo_ore", () ->
            new BlockItem(ModBlocks.ECHO_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> DEEPSLATE_ECHO_ORE = ITEMS.register("deepslate_echo_ore", () ->
            new BlockItem(ModBlocks.DEEPSLATE_ECHO_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> WILD_MINT = ITEMS.register("wild_mint", () ->
            new BlockItem(ModBlocks.WILD_MINT.get(), new Item.Properties()));
    public static final RegistryObject<Item> SUNROOT_BLOOM = ITEMS.register("sunroot_bloom", () ->
            new BlockItem(ModBlocks.SUNROOT_BLOOM.get(), new Item.Properties()));
    public static final RegistryObject<Item> FROSTCAP = ITEMS.register("frostcap", () ->
            new BlockItem(ModBlocks.FROSTCAP.get(), new Item.Properties()));
    public static final RegistryObject<Item> CAMP_BEDROLL = ITEMS.register("camp_bedroll", () ->
            new BlockItem(ModBlocks.CAMP_BEDROLL.get(), new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> CAMP_LANTERN = ITEMS.register("camp_lantern", () ->
            new BlockItem(ModBlocks.CAMP_LANTERN.get(), new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> THORN_PATCH = ITEMS.register("thorn_patch", () ->
            new BlockItem(ModBlocks.THORN_PATCH.get(), new Item.Properties()));
    public static final RegistryObject<Item> BOUNCECAP = ITEMS.register("bouncecap", () ->
            new BlockItem(ModBlocks.BOUNCECAP.get(), new Item.Properties()));
    public static final RegistryObject<Item> SPORE_POD = ITEMS.register("spore_pod", () ->
            new BlockItem(ModBlocks.SPORE_POD.get(), new Item.Properties()));

    public static final RegistryObject<Item> MINT_INFUSION = ITEMS.register("mint_infusion", () ->
            herbalDrink(MobEffects.MOVEMENT_SPEED, 25, "tooltip.hollowechoes.mint_infusion"));
    public static final RegistryObject<Item> SUNROOT_TONIC = ITEMS.register("sunroot_tonic", () ->
            herbalDrink(MobEffects.FIRE_RESISTANCE, 15, "tooltip.hollowechoes.sunroot_tonic"));
    public static final RegistryObject<Item> FROSTCAP_BREW = ITEMS.register("frostcap_brew", () ->
            herbalDrink(MobEffects.NIGHT_VISION, 45, "tooltip.hollowechoes.frostcap_brew"));
    public static final RegistryObject<Item> TRAIL_RATION = ITEMS.register("trail_ration", () ->
            new TrailRationItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)
                    .food(new FoodProperties.Builder().nutrition(8).saturationMod(0.8F).build())));
    public static final RegistryObject<Item> ODD_OMEN = ITEMS.register("odd_omen", () ->
            new OddOmenItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> RUBBER_CHICKEN = ITEMS.register("rubber_chicken", () ->
            new RubberChickenItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> APRIL_FOOLS_BOX = ITEMS.register("april_fools_box", () ->
            new AprilFoolsBoxItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> LAND_SQUID_SPAWN_EGG = ITEMS.register("land_squid_spawn_egg", () ->
            new ForgeSpawnEggItem(ModEntities.LAND_SQUID, 0x7550A7, 0xD5B6E9, new Item.Properties()));
    public static final RegistryObject<Item> SAND_SKITTER_SPAWN_EGG = ITEMS.register("sand_skitter_spawn_egg", () ->
            new ForgeSpawnEggItem(ModEntities.SAND_SKITTER, 0xA65F2E, 0xE3B66F, new Item.Properties()));
    public static final RegistryObject<Item> ECHO_MITE_SPAWN_EGG = ITEMS.register("echo_mite_spawn_egg", () ->
            new ForgeSpawnEggItem(ModEntities.ECHO_MITE, 0x315A5D, 0x99D8B5, new Item.Properties()));
    public static final RegistryObject<Item> BOG_HOPPER_SPAWN_EGG = ITEMS.register("bog_hopper_spawn_egg", () ->
            new ForgeSpawnEggItem(ModEntities.BOG_HOPPER, 0x476E48, 0xC5D877, new Item.Properties()));
    public static final RegistryObject<Item> PANTRY_THIEF_SPAWN_EGG = ITEMS.register("pantry_thief_spawn_egg", () ->
            new ForgeSpawnEggItem(ModEntities.PANTRY_THIEF, 0x9B7048, 0xE7C28A, new Item.Properties()));
    public static final RegistryObject<Item> KEELWALKER_SPAWN_EGG = ITEMS.register("keelwalker_spawn_egg", () ->
            new ForgeSpawnEggItem(ModEntities.KEELWALKER, 0x59402F, 0x4FA3A1, new Item.Properties()));
    public static final RegistryObject<Item> SKY_MANTA_SPAWN_EGG = ITEMS.register("sky_manta_spawn_egg", () ->
            new ForgeSpawnEggItem(ModEntities.SKY_MANTA, 0x252A69, 0x5EF3DE, new Item.Properties()));
    public static final RegistryObject<Item> TEMPEST_LEVIATHAN_SPAWN_EGG = ITEMS.register("tempest_leviathan_spawn_egg", () ->
            new ForgeSpawnEggItem(ModEntities.TEMPEST_LEVIATHAN, 0x203D5D, 0x81E0D4, new Item.Properties()));
    public static final RegistryObject<Item> WAR_PIG_SPAWN_EGG = ITEMS.register("war_pig_spawn_egg", () ->
            new ForgeSpawnEggItem(ModEntities.WAR_PIG, 0x9B5B4C, 0x49312D, new Item.Properties()));
    public static final RegistryObject<Item> BARTER_ZOMBIE_SPAWN_EGG = ITEMS.register("barter_zombie_spawn_egg", () ->
            new ForgeSpawnEggItem(ModEntities.BARTER_ZOMBIE, 0x567D62, 0xB18B43, new Item.Properties()));
    public static final RegistryObject<Item> TYRANT_CHICKEN_SPAWN_EGG = ITEMS.register("tyrant_chicken_spawn_egg", () ->
            new ForgeSpawnEggItem(ModEntities.TYRANT_CHICKEN, 0x5C8137, 0xD66A28, new Item.Properties()));
    public static final RegistryObject<Item> HORIZON_TITAN_SPAWN_EGG = ITEMS.register("horizon_titan_spawn_egg", () ->
            new ForgeSpawnEggItem(ModEntities.HORIZON_TITAN, 0x27323A, 0xB58B52, new Item.Properties()));
    public static final RegistryObject<Item> WALKING_BOAT_SPAWN_EGG = ITEMS.register("walking_boat_spawn_egg", () ->
            new ForgeSpawnEggItem(ModEntities.WALKING_BOAT, 0x8B542E, 0xD6A75A, new Item.Properties()));

    private static Item herbalDrink(MobEffect effect, int durationSeconds, String tooltipKey) {
        FoodProperties food = new FoodProperties.Builder().nutrition(2).saturationMod(0.3F)
                .alwaysEat().effect(() -> new MobEffectInstance(effect, durationSeconds * 20), 1.0F).build();
        return new HerbalDrinkItem(tooltipKey, new Item.Properties()
                .stacksTo(16).rarity(Rarity.UNCOMMON).food(food));
    }

    private ModItems() {
    }
}
