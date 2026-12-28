package com.makarkondrayenkosalym.hollowechoes.block;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, HollowEchoes.MOD_ID);

    public static final RegistryObject<Block> ECHO_ORE = BLOCKS.register("echo_ore", () ->
            new DropExperienceBlock(
                    BlockBehaviour.Properties.copy(Blocks.IRON_ORE)
                            .strength(3.0F, 3.0F)
                            .requiresCorrectToolForDrops(),
                    UniformInt.of(2, 5)
            ));

    public static final RegistryObject<Block> DEEPSLATE_ECHO_ORE = BLOCKS.register("deepslate_echo_ore", () ->
            new DropExperienceBlock(
                    BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_IRON_ORE)
                            .strength(4.5F, 3.0F)
                            .requiresCorrectToolForDrops(),
                    UniformInt.of(3, 6)
            ));

    public static final RegistryObject<Block> ECHO_LAMP = BLOCKS.register("echo_lamp", () ->
            new EchoLampBlock(
                    BlockBehaviour.Properties.copy(Blocks.AMETHYST_BLOCK)
                            .strength(2.0F, 4.0F)
                            .lightLevel(state -> 12)
            ));

    // Wild herbs are real placeable blocks: gather them in their native biomes,
    // or replant them as small garden decorations near home.
    public static final RegistryObject<Block> WILD_MINT = BLOCKS.register("wild_mint", () ->
            new WildHerbBlock(MobEffects.MOVEMENT_SPEED, 8, false,
                    BlockBehaviour.Properties.copy(Blocks.POPPY)));

    public static final RegistryObject<Block> SUNROOT_BLOOM = BLOCKS.register("sunroot_bloom", () ->
            new WildHerbBlock(MobEffects.FIRE_RESISTANCE, 6, true,
                    BlockBehaviour.Properties.copy(Blocks.POPPY)));

    public static final RegistryObject<Block> FROSTCAP = BLOCKS.register("frostcap", () ->
            new WildHerbBlock(MobEffects.NIGHT_VISION, 6, false,
                    BlockBehaviour.Properties.copy(Blocks.POPPY)));

    private ModBlocks() {
    }
}
