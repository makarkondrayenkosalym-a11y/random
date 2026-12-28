package com.makarkondrayenkosalym.hollowechoes.client;

import com.makarkondrayenkosalym.hollowechoes.HollowEchoes;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HollowEchoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class SkyAnomalyClientEvents {
    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !minecraft.level.dimension().equals(Level.OVERWORLD)) {
            return;
        }

        long day = Math.floorDiv(minecraft.level.getDayTime(), 24_000L);
        long timeOfDay = Math.floorMod(minecraft.level.getDayTime(), 24_000L);

        // The server starts the aurora on the same deterministic world-night.
        if (day % 7L == 3L && timeOfDay >= 12_800L && timeOfDay <= 22_800L) {
            float pulse = 0.5F + 0.5F * (float) Math.sin(minecraft.level.getDayTime() * 0.006D);
            float strength = 0.12F + pulse * 0.08F;
            event.setRed(Math.min(1.0F, event.getRed() * 0.58F + strength * 0.55F));
            event.setGreen(Math.min(1.0F, event.getGreen() * 0.72F + strength * 0.95F));
            event.setBlue(Math.min(1.0F, event.getBlue() * 0.72F + strength * 1.15F));
        }

        if (minecraft.level.isThundering()) {
            float storm = 0.035F;
            event.setRed(Math.max(0.0F, event.getRed() - storm * 0.45F));
            event.setGreen(Math.min(1.0F, event.getGreen() + storm * 0.2F));
            event.setBlue(Math.min(1.0F, event.getBlue() + storm));
        }
    }

    private SkyAnomalyClientEvents() {
    }
}
