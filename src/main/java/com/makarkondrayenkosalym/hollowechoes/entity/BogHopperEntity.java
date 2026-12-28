package com.makarkondrayenkosalym.hollowechoes.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public final class BogHopperEntity extends OddityMonster {
    public BogHopperEntity(EntityType<? extends BogHopperEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public OddityKind oddityKind() {
        return OddityKind.BOG_HOPPER;
    }
}
