package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.makarkondrayenkosalym.hollowechoes.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class HorizonPollenEvents {
    private static final String NEXT_HARVEST = "hollowechoes_next_pollen_harvest";

    @SubscribeEvent
    public static void onFlowerHarvest(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(player.level() instanceof ServerLevel level)
                || !event.getItemStack().isEmpty()
                || !event.getLevel().getBlockState(event.getPos()).is(BlockTags.FLOWERS)) {
            return;
        }

        long now = level.getGameTime();
        if (now < player.getPersistentData().getLong(NEXT_HARVEST)) {
            return;
        }
        player.getPersistentData().putLong(NEXT_HARVEST, now + 30L);

        int amount = 1 + level.random.nextInt(2);
        ItemStack pollen = new ItemStack(ModItems.POLLEN.get(), amount);
        if (!player.getInventory().add(pollen)) {
            player.drop(pollen, false);
        }

        BlockPos pos = event.getPos();
        level.sendParticles(ParticleTypes.WAX_ON,
                pos.getX() + 0.5D, pos.getY() + 0.7D, pos.getZ() + 0.5D,
                12, 0.25D, 0.3D, 0.25D, 0.025D);
        level.playSound(null, pos, SoundEvents.BEE_POLLINATE,
                SoundSource.BLOCKS, 0.45F, 1.0F + level.random.nextFloat() * 0.25F);
        player.displayClientMessage(Component.translatable("message.hollowechoes.pollen_gathered", amount), true);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    @SubscribeEvent
    public static void onPollenDrift(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || !player.isAlive() || player.tickCount % 100 != 0
                || !(player.level() instanceof ServerLevel level)) {
            return;
        }

        long timeOfDay = Math.floorMod(level.getDayTime(), 24_000L);
        if (timeOfDay < 1_000L || timeOfDay > 13_800L || !level.canSeeSky(player.blockPosition())) {
            return;
        }

        int emitted = 0;
        for (int attempt = 0; attempt < 36 && emitted < 4; attempt++) {
            int x = player.blockPosition().getX() + level.random.nextInt(25) - 12;
            int y = player.blockPosition().getY() + level.random.nextInt(9) - 4;
            int z = player.blockPosition().getZ() + level.random.nextInt(25) - 12;
            BlockPos pos = new BlockPos(x, y, z);
            if (!level.hasChunkAt(pos) || !level.getBlockState(pos).is(BlockTags.FLOWERS)) {
                continue;
            }

            level.sendParticles(ParticleTypes.WAX_ON,
                    x + 0.5D, y + 0.8D, z + 0.5D,
                    4 + level.random.nextInt(4), 0.2D, 0.18D, 0.2D, 0.015D);
            if (level.random.nextInt(3) == 0) {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        x + 0.5D, y + 0.85D, z + 0.5D,
                        1, 0.1D, 0.12D, 0.1D, 0.01D);
            }

            for (Bee bee : level.getEntitiesOfClass(Bee.class,
                    new AABB(pos).inflate(8.0D), candidate -> candidate.isAlive())) {
                if (level.random.nextInt(4) == 0) {
                    bee.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 70, 0, true, false));
                }
            }
            emitted++;
        }
    }

    private HorizonPollenEvents() {
    }
}
