package com.makarkondrayenkosalym.hollowechoes.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public final class PantryThiefEntity extends OddityMonster {
    public PantryThiefEntity(EntityType<? extends PantryThiefEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public OddityKind oddityKind() {
        return OddityKind.PANTRY_THIEF;
    }
}
