package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_2732112 extends C_2956943<LivingEntity> {
    public C_2732112() {
        super(ImmutableMap.of());
    }

    @Override
    protected boolean m_0488171(ServerWorld serverWorld, LivingEntity livingEntity) {
        return !livingEntity.m_2916169().m_4998852(C_2900586.f_1089227) && livingEntity.isSleeping();
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        livingEntity.stopSleeping();
    }
}

