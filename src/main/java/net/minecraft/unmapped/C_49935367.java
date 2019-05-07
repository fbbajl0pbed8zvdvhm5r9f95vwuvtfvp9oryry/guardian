package net.minecraft.unmapped;

import java.util.Random;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public abstract class C_49935367<E extends LivingEntity> {
    private static final Random f_46373269 = new Random();
    private final int f_95336272;
    private long f_81753025;

    public C_49935367(int i) {
        this.f_95336272 = i;
        this.f_81753025 = f_46373269.nextInt(i);
    }

    public C_49935367() {
        this(20);
    }

    public final void m_72548938(ServerWorld serverWorld, E livingEntity) {
        if (--this.f_81753025 <= 0L) {
            this.f_81753025 = this.f_95336272;
            this.m_18266863(serverWorld, livingEntity);
        }
    }

    protected abstract void m_18266863(ServerWorld serverWorld, E livingEntity);

    public abstract Set<C_72847347<?>> m_70018758();
}

