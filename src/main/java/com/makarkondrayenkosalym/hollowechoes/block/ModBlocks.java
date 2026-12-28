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
            new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.IRON_ORE)
                    .strength(3.0F, 3.0F).requiresCorrectToolForDrops(), UniformInt.of(2, 5)));

    public static final RegistryObject<Block> DEEPSLATE_ECHO_ORE = BLOCKS.register("deepslate_echo_ore", () ->
            new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_IRON_ORE)
                    .strength(4.5F, 3.0F).requiresCorrectToolForDrops(), UniformInt.of(3, 6)));

    public static final RegistryObject<Block> ECHO_LAMP = BLOCKS.register("echo_lamp", () ->
            new EchoLampBlock(BlockBehaviour.Properties.copy(Blocks.AMETHYST_BLOCK)
                    .strength(2.0F, 4.0F).lightLevel(state -> 12)));

    public static final RegistryObject<Block> WILD_MINT = BLOCKS.register("wild_mint", () ->
            new WildHerbBlock(MobEffects.MOVEMENT_SPEED, 8, false, false,
                    BlockBehaviour.Properties.copy(Blocks.POPPY)));

    public static final RegistryObject<Block> SUNROOT_BLOOM = BLOCKS.register("sunroot_bloom", () ->
            new WildHerbBlock(MobEffects.FIRE_RESISTANCE, 6, true, false,
                    BlockBehaviour.Properties.copy(Blocks.POPPY)));

    public static final RegistryObject<Block> FROSTCAP = BLOCKS.register("frostcap", () ->
            new WildHerbBlock(MobEffects.NIGHT_VISION, 6, false, true,
                    BlockBehaviour.Properties.copy(Blocks.POPPY)));

    public static final RegistryObject<Block> CAMP_BEDROLL = BLOCKS.register("camp_bedroll", () ->
            new CampBedrollBlock(BlockBehaviour.Properties.copy(Blocks.WHITE_WOOL)
                    .strength(0.5F).noOcclusion()));

    public static final RegistryObject<Block> CAMP_LANTERN = BLOCKS.register("camp_lantern", () ->
            new CampLanternBlock(BlockBehaviour.Properties.copy(Blocks.LANTERN)
                    .strength(2.0F, 3.0F).requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(CampLanternBlock.LIT) ? 14 : 0)));

    public static final RegistryObject<Block> THORN_PATCH = BLOCKS.register("thorn_patch", () ->
            new ThornPatchBlock(BlockBehaviour.Properties.copy(Blocks.DEAD_BUSH)
                    .noCollission().instabreak()));

    public static final RegistryObject<Block> BOUNCECAP = BLOCKS.register("bouncecap", () ->
            new BouncecapBlock(BlockBehaviour.Properties.copy(Blocks.RED_MUSHROOM)
                    .noCollission().instabreak()));

    public static final RegistryObject<Block> SPORE_POD = BLOCKS.register("spore_pod", () ->
            new SporePodBlock(BlockBehaviour.Properties.copy(Blocks.BROWN_MUSHROOM)
                    .noCollission().instabreak()));

    private ModBlocks() {
    }
}
