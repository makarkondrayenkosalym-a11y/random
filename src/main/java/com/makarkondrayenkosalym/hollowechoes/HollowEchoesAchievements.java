package com.makarkondrayenkosalym.hollowechoes;

import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class HollowEchoesAchievements {
    public static void award(ServerPlayer player, String advancementPath, String criterion) {
        ResourceLocation id = new ResourceLocation(HollowEchoes.MOD_ID, advancementPath);
        Advancement advancement = player.serverLevel().getServer().getAdvancements().getAdvancement(id);
        if (advancement != null) {
            player.getAdvancements().award(advancement, criterion);
        }
    }

    private HollowEchoesAchievements() {
    }
}
