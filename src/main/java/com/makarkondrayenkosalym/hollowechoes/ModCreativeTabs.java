package com.makarkondrayenkosalym.hollowechoes;

import com.makarkondrayenkosalym.hollowechoes.item.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, HollowEchoes.MOD_ID);

    public static final RegistryObject<CreativeModeTab> HOLLOW_ECHOES =
            CREATIVE_TABS.register("hollow_echoes", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.hollowechoes"))
                    .icon(() -> new ItemStack(ModItems.ECHO_MITE_SPAWN_EGG.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.ECHO_ORE.get());
                        output.accept(ModItems.DEEPSLATE_ECHO_ORE.get());
                        output.accept(ModItems.ECHO_LAMP.get());
                        output.accept(ModItems.WILD_MINT.get());
                        output.accept(ModItems.SUNROOT_BLOOM.get());
                        output.accept(ModItems.FROSTCAP.get());
                        output.accept(ModItems.CAMP_BEDROLL.get());
                        output.accept(ModItems.CAMP_LANTERN.get());
                        output.accept(ModItems.THORN_PATCH.get());
                        output.accept(ModItems.BOUNCECAP.get());
                        output.accept(ModItems.SPORE_POD.get());
                        output.accept(ModItems.LAND_SQUID_SPAWN_EGG.get());
                        output.accept(ModItems.SAND_SKITTER_SPAWN_EGG.get());
                        output.accept(ModItems.ECHO_MITE_SPAWN_EGG.get());
                        output.accept(ModItems.BOG_HOPPER_SPAWN_EGG.get());
                        output.accept(ModItems.PANTRY_THIEF_SPAWN_EGG.get());
                        output.accept(ModItems.KEELWALKER_SPAWN_EGG.get());
                        output.accept(ModItems.SKY_MANTA_SPAWN_EGG.get());
                        output.accept(ModItems.TEMPEST_LEVIATHAN_SPAWN_EGG.get());
                        output.accept(ModItems.HORIZON_TITAN_SPAWN_EGG.get());
                        output.accept(ModItems.TYRANT_CHICKEN_SPAWN_EGG.get());
                    }).build());

    public static final RegistryObject<CreativeModeTab> HOLLOW_ECHOES_ITEMS =
            CREATIVE_TABS.register("hollow_echoes_items", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.hollowechoes_items"))
                    .icon(() -> new ItemStack(ModItems.ODD_OMEN.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.ECHO_SHARD.get());
                        output.accept(ModItems.KEEL_HEART.get());
                        output.accept(ModItems.STORM_PEARL.get());
                        output.accept(ModItems.STAR_FRAGMENT.get());
                        output.accept(ModItems.TEMPEST_CORE.get());
                        output.accept(ModItems.TUNING_FORK.get());
                        output.accept(ModItems.MINT_INFUSION.get());
                        output.accept(ModItems.SUNROOT_TONIC.get());
                        output.accept(ModItems.FROSTCAP_BREW.get());
                        output.accept(ModItems.TRAIL_RATION.get());
                        output.accept(ModItems.ODD_OMEN.get());
                        output.accept(ModItems.RUBBER_CHICKEN.get());
                        output.accept(ModItems.APRIL_FOOLS_BOX.get());
                        output.accept(ModItems.POLLEN.get());
                        output.accept(ModItems.POLLEN_CIGARETTE.get());
                    }).build());

    private ModCreativeTabs() {
    }
}
