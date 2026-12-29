package com.makarkondrayenkosalym.hollowechoes.client;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.makarkondrayenkosalym.hollowechoes.entity.ModEntities;
import com.makarkondrayenkosalym.hollowechoes.entity.HorizonTitanModel;
import com.makarkondrayenkosalym.hollowechoes.entity.HorizonTitanRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class HollowEchoesClientEvents {
    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(TyrantChickenModel.LAYER_LOCATION, TyrantChickenModel::createBodyLayer);
        event.registerLayerDefinition(HorizonTitanModel.LAYER_LOCATION, HorizonTitanModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.TYRANT_CHICKEN.get(), TyrantChickenRenderer::new);
        event.registerEntityRenderer(ModEntities.HORIZON_TITAN.get(), HorizonTitanRenderer::new);
    }

    private HollowEchoesClientEvents() {
    }
}
