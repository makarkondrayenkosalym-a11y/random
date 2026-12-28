package com.makarkondrayenkosalym.hollowechoes;

import com.makarkondrayenkosalym.hollowechoes.item.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CreativeTabEvents {
    private CreativeTabEvents() {
    }

    @SubscribeEvent
    public static void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.ECHO_SHARD.get());
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.TUNING_FORK.get());
            event.accept(ModItems.ODD_OMEN.get());
            event.accept(ModItems.RUBBER_CHICKEN.get());
        } else if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(ModItems.ECHO_ORE.get());
            event.accept(ModItems.DEEPSLATE_ECHO_ORE.get());
            event.accept(ModItems.WILD_MINT.get());
            event.accept(ModItems.SUNROOT_BLOOM.get());
            event.accept(ModItems.FROSTCAP.get());
        } else if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModItems.ECHO_LAMP.get());
            event.accept(ModItems.CAMP_BEDROLL.get());
            event.accept(ModItems.CAMP_LANTERN.get());
        } else if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(ModItems.MINT_INFUSION.get());
            event.accept(ModItems.SUNROOT_TONIC.get());
            event.accept(ModItems.FROSTCAP_BREW.get());
            event.accept(ModItems.TRAIL_RATION.get());
        }
    }
}
