package net.minecraft.unmapped;

import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public abstract class C_49935367<E extends LivingEntity> {
    private final int f_95336272 = 10;
    protected long f_81753025 = 0L;

    public boolean m_72548938(ServerWorld serverWorld, E livingEntity) {
        return serverWorld.getTime() - this.f_81753025 >= 10L && this.m_70018758().stream().anyMatch(livingEntity.m_14073201()::m_04079643);
    }

    public abstract void m_18266863(ServerWorld serverWorld, E livingEntity);

    protected abstract Set<C_72847347<?>> m_70018758();
}

