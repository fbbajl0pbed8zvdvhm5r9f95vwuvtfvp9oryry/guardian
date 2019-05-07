package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_21648890 extends C_87953623<LivingEntity> {
    public C_21648890() {
        super(ImmutableMap.of());
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        livingEntity.m_14073201().m_06915433(serverWorld.getTimeOfDay(), serverWorld.getTime());
    }
}

