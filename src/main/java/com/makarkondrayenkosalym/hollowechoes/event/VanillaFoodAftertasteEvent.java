package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.makarkondrayenkosalym.hollowechoes.HollowEchoesAchievements;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class VanillaFoodAftertasteEvent {
    @SubscribeEvent
    public static void onFoodFinished(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        ItemStack eaten = event.getItem();
        if (!eaten.isEdible()
                || !"minecraft".equals(BuiltInRegistries.ITEM.getKey(eaten.getItem()).getNamespace())) {
            return;
        }

        ServerLevel level = player.serverLevel();
        if (level.random.nextInt(10) != 0) {
            return;
        }

        int aftertaste = level.random.nextInt(8);
        switch (aftertaste) {
            case 0 -> {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 7));
                player.displayClientMessage(Component.translatable("event.hollowechoes.aftertaste.speed"), true);
            }
            case 1 -> {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 10));
                player.displayClientMessage(Component.translatable("event.hollowechoes.aftertaste.night_vision"), true);
            }
            case 2 -> {
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 20 * 5));
                player.displayClientMessage(Component.translatable("event.hollowechoes.aftertaste.nausea"), true);
            }
            case 3 -> {
                player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 5));
                player.displayClientMessage(Component.translatable("event.hollowechoes.aftertaste.glowing"), true);
            }
            case 4 -> {
                player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 20 * 2));
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 7));
                player.displayClientMessage(Component.translatable("event.hollowechoes.aftertaste.float"), true);
            }
            case 5 -> {
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 20 * 7, 2));
                player.displayClientMessage(Component.translatable("event.hollowechoes.aftertaste.jump"), true);
            }
            case 6 -> {
                player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 20 * 8));
                player.displayClientMessage(Component.translatable("event.hollowechoes.aftertaste.slippery"), true);
            }
            default -> {
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 9));
                player.displayClientMessage(Component.translatable("event.hollowechoes.aftertaste.feather"), true);
            }
        }

        level.sendParticles(ParticleTypes.ENCHANT,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                14, 0.35D, 0.45D, 0.35D, 0.4D);
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS, 0.55F, 1.2F);
        HollowEchoesAchievements.award(player, "strange_aftertaste", "aftertaste");
    }

    private VanillaFoodAftertasteEvent() {
    }
}
