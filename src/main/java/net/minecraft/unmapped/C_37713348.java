package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_37713348 extends C_49935367<LivingEntity> {
    @Override
    public boolean m_72548938(ServerWorld serverWorld, LivingEntity livingEntity) {
        return false;
    }

    @Override
    public void m_18266863(ServerWorld serverWorld, LivingEntity livingEntity) {
    }

    @Override
    protected Set<C_72847347<?>> m_70018758() {
        return ImmutableSet.of();
    }
}

