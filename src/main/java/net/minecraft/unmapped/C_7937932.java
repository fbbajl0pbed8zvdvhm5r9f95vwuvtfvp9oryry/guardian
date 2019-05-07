package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_7937932 extends C_2956943<LivingEntity> {
    public C_7937932() {
        super(ImmutableMap.of());
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        livingEntity.m_2916169().m_6065326(serverWorld.getTimeOfDay(), serverWorld.getTime());
    }
}

