package net.minecraft.unmapped;

import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public abstract class C_0209968<E extends LivingEntity> {
    private final int f_0317200 = 10;
    protected long f_3951183;

    public boolean m_4171322(ServerWorld serverWorld, E livingEntity) {
        return serverWorld.getTime() - this.f_3951183 >= 10L;
    }

    public abstract void m_6918443(ServerWorld serverWorld, E livingEntity);

    public abstract Set<C_9625670<?>> m_1475431();
}

