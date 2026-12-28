package com.makarkondrayenkosalym.hollowechoes;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, HollowEchoes.MOD_ID);

    public static final RegistryObject<SoundEvent> RUBBER_CHICKEN_SQUEAK =
            SOUNDS.register("rubber_chicken_squeak", () ->
                    SoundEvent.createVariableRangeEvent(new ResourceLocation(HollowEchoes.MOD_ID, "rubber_chicken_squeak")));

    private ModSounds() {
    }
}
