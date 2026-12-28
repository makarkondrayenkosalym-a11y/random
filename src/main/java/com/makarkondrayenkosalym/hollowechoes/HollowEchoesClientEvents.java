package com.makarkondrayenkosalym.hollowechoes;

import com.makarkondrayenkosalym.hollowechoes.block.ModBlocks;
import com.makarkondrayenkosalym.hollowechoes.entity.BogHopperEntity;
import com.makarkondrayenkosalym.hollowechoes.entity.EchoMiteEntity;
import com.makarkondrayenkosalym.hollowechoes.entity.LandSquidEntity;
import com.makarkondrayenkosalym.hollowechoes.entity.KeelwalkerModel;
import com.makarkondrayenkosalym.hollowechoes.entity.KeelwalkerRenderer;
import com.makarkondrayenkosalym.hollowechoes.entity.ModEntities;
import com.makarkondrayenkosalym.hollowechoes.entity.OddityModel;
import com.makarkondrayenkosalym.hollowechoes.entity.OddityRenderer;
import com.makarkondrayenkosalym.hollowechoes.entity.PantryThiefEntity;
import com.makarkondrayenkosalym.hollowechoes.entity.SandSkitterEntity;
import com.makarkondrayenkosalym.hollowechoes.entity.SkyMantaModel;
import com.makarkondrayenkosalym.hollowechoes.entity.SkyMantaRenderer;
import com.makarkondrayenkosalym.hollowechoes.entity.TempestLeviathanModel;
import com.makarkondrayenkosalym.hollowechoes.entity.TempestLeviathanRenderer;
import com.makarkondrayenkosalym.hollowechoes.entity.WarPigModel;
import com.makarkondrayenkosalym.hollowechoes.entity.WarPigRenderer;
import com.makarkondrayenkosalym.hollowechoes.entity.WalkingBoatModel;
import com.makarkondrayenkosalym.hollowechoes.entity.WalkingBoatRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class HollowEchoesClientEvents {
    @SubscribeEvent
    public static void setTransparentBlockRenderLayers(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // Use alpha cutout (not mipmapped cutout): tiny transparent pixels in cross-shaped and soft models
            // must remain crisp instead of creating coloured halos around every texture colour.
            RenderType cutout = RenderType.cutout();
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.WILD_MINT.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.SUNROOT_BLOOM.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.FROSTCAP.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.THORN_PATCH.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.BOUNCECAP.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.SPORE_POD.get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.CAMP_BEDROLL.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.CAMP_LANTERN.get(), RenderType.cutout());
        });
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(OddityModel.LAYER_LOCATION, OddityModel::createBodyLayer);
        event.registerLayerDefinition(KeelwalkerModel.LAYER_LOCATION, KeelwalkerModel::createBodyLayer);
        event.registerLayerDefinition(SkyMantaModel.LAYER_LOCATION, SkyMantaModel::createBodyLayer);
        event.registerLayerDefinition(TempestLeviathanModel.LAYER_LOCATION, TempestLeviathanModel::createBodyLayer);
        event.registerLayerDefinition(WarPigModel.LAYER_LOCATION, WarPigModel::createBodyLayer);
        event.registerLayerDefinition(WalkingBoatModel.LAYER_LOCATION, WalkingBoatModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.LAND_SQUID.get(), OddityRenderer<LandSquidEntity>::new);
        event.registerEntityRenderer(ModEntities.SAND_SKITTER.get(), OddityRenderer<SandSkitterEntity>::new);
        event.registerEntityRenderer(ModEntities.ECHO_MITE.get(), OddityRenderer<EchoMiteEntity>::new);
        event.registerEntityRenderer(ModEntities.BOG_HOPPER.get(), OddityRenderer<BogHopperEntity>::new);
        event.registerEntityRenderer(ModEntities.PANTRY_THIEF.get(), OddityRenderer<PantryThiefEntity>::new);
        event.registerEntityRenderer(ModEntities.KEELWALKER.get(), KeelwalkerRenderer::new);
        event.registerEntityRenderer(ModEntities.SKY_MANTA.get(), SkyMantaRenderer::new);
        event.registerEntityRenderer(ModEntities.TEMPEST_LEVIATHAN.get(), TempestLeviathanRenderer::new);
        event.registerEntityRenderer(ModEntities.WAR_PIG.get(), WarPigRenderer::new);
        event.registerEntityRenderer(ModEntities.WALKING_BOAT.get(), WalkingBoatRenderer::new);
        event.registerEntityRenderer(ModEntities.BARTER_ZOMBIE.get(), context -> new ZombieRenderer(context));
    }

    private HollowEchoesClientEvents() {
    }
}
