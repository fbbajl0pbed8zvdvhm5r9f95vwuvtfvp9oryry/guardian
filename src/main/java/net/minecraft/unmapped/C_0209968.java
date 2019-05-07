package net.minecraft.unmapped;

import java.util.Random;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public abstract class C_0209968<E extends LivingEntity> {
    private static final Random f_5412823 = new Random();
    private final int f_0317200;
    private long f_3951183;

    public C_0209968(int i) {
        this.f_0317200 = i;
        this.f_3951183 = f_5412823.nextInt(i);
    }

    public C_0209968() {
        this(20);
    }

    public final void m_4171322(ServerWorld serverWorld, E livingEntity) {
        if (--this.f_3951183 <= 0L) {
            this.f_3951183 = this.f_0317200;
            this.m_6918443(serverWorld, livingEntity);
        }
    }

    protected abstract void m_6918443(ServerWorld serverWorld, E livingEntity);

    public abstract Set<C_9625670<?>> m_1475431();
}

