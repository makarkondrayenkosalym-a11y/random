package com.makarkondrayenkosalym.hollowechoes.item;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.makarkondrayenkosalym.hollowechoes.block.ModBlocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, HollowEchoes.MOD_ID);

    public static final RegistryObject<Item> ECHO_SHARD = ITEMS.register("echo_shard", () ->
            new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> TUNING_FORK = ITEMS.register("tuning_fork", () ->
            new TuningForkItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> ECHO_LAMP = ITEMS.register("echo_lamp", () ->
            new BlockItem(ModBlocks.ECHO_LAMP.get(), new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> ECHO_ORE = ITEMS.register("echo_ore", () ->
            new BlockItem(ModBlocks.ECHO_ORE.get(), new Item.Properties()));

    public static final RegistryObject<Item> DEEPSLATE_ECHO_ORE = ITEMS.register("deepslate_echo_ore", () ->
            new BlockItem(ModBlocks.DEEPSLATE_ECHO_ORE.get(), new Item.Properties()));

    private ModItems() {
    }
}
