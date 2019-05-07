package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_04811859 extends C_87953623<LivingEntity> {
    public C_04811859() {
        super(ImmutableMap.of());
    }

    @Override
    protected boolean m_97526978(ServerWorld serverWorld, LivingEntity livingEntity) {
        return !livingEntity.m_14073201().m_84743287(C_39532271.REST) && livingEntity.isSleeping();
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        livingEntity.stopSleeping();
    }
}

