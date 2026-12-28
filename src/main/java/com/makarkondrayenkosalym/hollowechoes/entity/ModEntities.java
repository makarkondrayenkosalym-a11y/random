package com.makarkondrayenkosalym.hollowechoes.entity;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.makarkondrayenkosalym.hollowechoes.entity.KeelwalkerEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, HollowEchoes.MOD_ID);

    public static final RegistryObject<EntityType<LandSquidEntity>> LAND_SQUID =
            ENTITY_TYPES.register("land_squid", () -> EntityType.Builder
                    .of(LandSquidEntity::new, MobCategory.MONSTER)
                    .sized(0.72F, 0.62F).clientTrackingRange(8).updateInterval(3)
                    .build("land_squid"));

    public static final RegistryObject<EntityType<SandSkitterEntity>> SAND_SKITTER =
            ENTITY_TYPES.register("sand_skitter", () -> EntityType.Builder
                    .of(SandSkitterEntity::new, MobCategory.MONSTER)
                    .sized(0.82F, 0.58F).clientTrackingRange(8).updateInterval(3)
                    .build("sand_skitter"));

    public static final RegistryObject<EntityType<EchoMiteEntity>> ECHO_MITE =
            ENTITY_TYPES.register("echo_mite", () -> EntityType.Builder
                    .of(EchoMiteEntity::new, MobCategory.MONSTER)
                    .sized(0.56F, 0.46F).clientTrackingRange(8).updateInterval(3)
                    .build("echo_mite"));

    public static final RegistryObject<EntityType<BogHopperEntity>> BOG_HOPPER =
            ENTITY_TYPES.register("bog_hopper", () -> EntityType.Builder
                    .of(BogHopperEntity::new, MobCategory.MONSTER)
                    .sized(0.82F, 0.76F).clientTrackingRange(8).updateInterval(3)
                    .build("bog_hopper"));

    public static final RegistryObject<EntityType<PantryThiefEntity>> PANTRY_THIEF =
            ENTITY_TYPES.register("pantry_thief", () -> EntityType.Builder
                    .of(PantryThiefEntity::new, MobCategory.MONSTER)
                    .sized(0.58F, 0.66F).clientTrackingRange(8).updateInterval(3)
                    .build("pantry_thief"));

    public static final RegistryObject<EntityType<KeelwalkerEntity>> KEELWALKER =
            ENTITY_TYPES.register("keelwalker", () -> EntityType.Builder
                    .of(KeelwalkerEntity::new, MobCategory.MONSTER)
                    .sized(1.82F, 2.7F).clientTrackingRange(10).updateInterval(2)
                    .build("keelwalker"));

    public static final RegistryObject<EntityType<SkyMantaEntity>> SKY_MANTA =
            ENTITY_TYPES.register("sky_manta", () -> EntityType.Builder
                    .of(SkyMantaEntity::new, MobCategory.MONSTER)
                    .sized(1.7F, 0.8F).clientTrackingRange(12).updateInterval(2)
                    .build("sky_manta"));

    public static final RegistryObject<EntityType<TempestLeviathanEntity>> TEMPEST_LEVIATHAN =
            ENTITY_TYPES.register("tempest_leviathan", () -> EntityType.Builder
                    .of(TempestLeviathanEntity::new, MobCategory.MONSTER)
                    .sized(4.4F, 2.8F).clientTrackingRange(16).updateInterval(2)
                    .build("tempest_leviathan"));

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(LAND_SQUID.get(), OddityMonster.createAttributes(14.0D, 0.29D, 3.0D).build());
        event.put(SAND_SKITTER.get(), OddityMonster.createAttributes(11.0D, 0.34D, 3.5D).build());
        event.put(ECHO_MITE.get(), OddityMonster.createAttributes(8.0D, 0.37D, 2.5D).build());
        event.put(BOG_HOPPER.get(), OddityMonster.createAttributes(18.0D, 0.31D, 3.2D).build());
        event.put(PANTRY_THIEF.get(), OddityMonster.createAttributes(9.0D, 0.38D, 1.8D).build());
        event.put(KEELWALKER.get(), KeelwalkerEntity.createAttributes().build());
        event.put(SKY_MANTA.get(), SkyMantaEntity.createAttributes().build());
        event.put(TEMPEST_LEVIATHAN.get(), TempestLeviathanEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            SpawnPlacements.register(LAND_SQUID.get(), SpawnPlacements.Type.ON_GROUND,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, OddityMonster::checkSurfaceSpawn);
            SpawnPlacements.register(SAND_SKITTER.get(), SpawnPlacements.Type.ON_GROUND,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, OddityMonster::checkSurfaceSpawn);
            SpawnPlacements.register(ECHO_MITE.get(), SpawnPlacements.Type.ON_GROUND,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, OddityMonster::checkCaveSpawn);
            SpawnPlacements.register(BOG_HOPPER.get(), SpawnPlacements.Type.ON_GROUND,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, OddityMonster::checkSurfaceSpawn);
            SpawnPlacements.register(PANTRY_THIEF.get(), SpawnPlacements.Type.ON_GROUND,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, OddityMonster::checkSurfaceSpawn);
            SpawnPlacements.register(KEELWALKER.get(), SpawnPlacements.Type.ON_GROUND,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, KeelwalkerEntity::checkSpawnRules);
        });
    }

    private ModEntities() {
    }
}
