package com.makarkondrayenkosalym.hollowechoes;

import com.makarkondrayenkosalym.hollowechoes.block.ModBlocks;
import com.makarkondrayenkosalym.hollowechoes.entity.ModEntities;
import com.makarkondrayenkosalym.hollowechoes.item.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(HollowEchoes.MOD_ID)
public final class HollowEchoes {
    public static final String MOD_ID = "hollowechoes";

    public HollowEchoes() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(modEventBus);
        ModSounds.SOUNDS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);
    }
}
