package com.makarkondrayenkosalym.hollowechoes.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public final class LandSquidEntity extends OddityMonster {
    public LandSquidEntity(EntityType<? extends LandSquidEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public OddityKind oddityKind() {
        return OddityKind.LAND_SQUID;
    }
}
