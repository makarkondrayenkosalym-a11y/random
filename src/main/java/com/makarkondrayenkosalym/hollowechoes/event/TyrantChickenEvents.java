package com.makarkondrayenkosalym.hollowechoes.event;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import com.makarkondrayenkosalym.hollowechoes.entity.ModEntities;
import com.makarkondrayenkosalym.hollowechoes.entity.TyrantChickenEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TyrantChickenEvents {
    private static final String TYRANT_NAME = "ТИРАНО-КУРИЦА";

    @SubscribeEvent
    public static void onChickenDamaged(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Chicken chicken)
                || chicken instanceof TyrantChickenEntity
                || chicken.isBaby()
                || chicken.level().isClientSide
                || !(chicken.level() instanceof ServerLevel level)
                || level.random.nextInt(5) != 0) {
            return;
        }

        if (level.getEntitiesOfClass(TyrantChickenEntity.class,
                chicken.getBoundingBox().inflate(48.0D)).size() >= 5) {
            return;
        }

        TyrantChickenEntity tyrant = ModEntities.TYRANT_CHICKEN.get().create(level);
        if (tyrant == null) {
            return;
        }

        tyrant.moveTo(chicken.getX(), chicken.getY(), chicken.getZ(),
                chicken.getYRot(), chicken.getXRot());
        tyrant.setHealth(72.0F);
        tyrant.setCustomName(Component.literal(TYRANT_NAME).withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
        tyrant.setCustomNameVisible(true);

        if (event.getSource().getEntity() instanceof LivingEntity attacker && attacker.isAlive()) {
            tyrant.setTarget(attacker);
        } else {
            Player closest = level.getNearestPlayer(tyrant, 28.0D);
            if (closest != null) {
                tyrant.setTarget(closest);
            }
        }

        event.setCanceled(true);
        chicken.discard();
        level.addFreshEntity(tyrant);

        tyrant.playSound(net.minecraft.sounds.SoundEvents.RAVAGER_ROAR, 1.8F, 0.52F);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION,
                tyrant.getX(), tyrant.getY() + 0.45D, tyrant.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,
                tyrant.getX(), tyrant.getY() + 0.7D, tyrant.getZ(),
                24, 0.7D, 0.7D, 0.7D, 0.055D);

        if (event.getSource().getEntity() instanceof Player player) {
            player.displayClientMessage(Component.literal("КУРИЦА ЭВОЛЮЦИОНИРОВАЛА В ТИРАННОЗАВРА. БЕГИ.")
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), true);
        }
    }

    private TyrantChickenEvents() {
    }
}
