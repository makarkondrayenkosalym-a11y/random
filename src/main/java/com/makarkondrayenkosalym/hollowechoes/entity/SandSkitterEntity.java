package com.makarkondrayenkosalym.hollowechoes.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public final class SandSkitterEntity extends OddityMonster {
    public SandSkitterEntity(EntityType<? extends SandSkitterEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public OddityKind oddityKind() {
        return OddityKind.SAND_SKITTER;
    }
}
