package com.makarkondrayenkosalym.hollowechoes.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public final class EchoMiteEntity extends OddityMonster {
    public EchoMiteEntity(EntityType<? extends EchoMiteEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public OddityKind oddityKind() {
        return OddityKind.ECHO_MITE;
    }
}
