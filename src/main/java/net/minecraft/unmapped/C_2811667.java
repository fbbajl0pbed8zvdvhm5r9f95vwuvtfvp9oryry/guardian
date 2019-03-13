package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_2811667 extends C_0209968<LivingEntity> {
    @Override
    public boolean m_4171322(ServerWorld serverWorld, LivingEntity livingEntity) {
        return false;
    }

    @Override
    public void m_6918443(ServerWorld serverWorld, LivingEntity livingEntity) {
    }

    @Override
    protected Set<C_9625670<?>> m_1475431() {
        return ImmutableSet.of();
    }
}

