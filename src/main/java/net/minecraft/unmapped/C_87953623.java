package net.minecraft.unmapped;

import java.util.Map;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public abstract class C_87953623<E extends LivingEntity> {
    private final Map<C_72847347<?>, C_10635490> f_41382651;
    private C_87953623.C_23805395 f_74842805 = C_87953623.C_23805395.STOPPED;
    private long f_17014691;
    private final int f_25606182;
    private final int f_68360520;

    public C_87953623(Map<C_72847347<?>, C_10635490> map) {
        this(map, 60);
    }

    public C_87953623(Map<C_72847347<?>, C_10635490> map, int i) {
        this(map, i, i);
    }

    public C_87953623(Map<C_72847347<?>, C_10635490> map, int i, int j) {
        this.f_25606182 = i;
        this.f_68360520 = j;
        this.f_41382651 = map;
    }

    public C_87953623.C_23805395 m_02292951() {
        return this.f_74842805;
    }

    public final boolean m_40767729(ServerWorld serverWorld, E livingEntity, long l) {
        if (this.m_18947944(livingEntity) && this.m_97526978(serverWorld, livingEntity)) {
            this.f_74842805 = C_87953623.C_23805395.RUNNING;
            int i = this.f_25606182 + serverWorld.getRandom().nextInt(this.f_68360520 + 1 - this.f_25606182);
            this.f_17014691 = l + i;
            this.m_71030287(serverWorld, livingEntity, l);
            return true;
        } else {
            return false;
        }
    }

    protected void m_71030287(ServerWorld serverWorld, E livingEntity, long l) {
    }

    public final void m_26808060(ServerWorld serverWorld, E livingEntity, long l) {
        if (!this.m_34518382(l) && this.m_37240958(serverWorld, livingEntity, l)) {
            this.m_10071510(serverWorld, livingEntity, l);
        } else {
            this.m_42205324(serverWorld, livingEntity, l);
        }
    }

    protected void m_10071510(ServerWorld serverWorld, E livingEntity, long l) {
    }

    public final void m_42205324(ServerWorld serverWorld, E livingEntity, long l) {
        this.f_74842805 = C_87953623.C_23805395.STOPPED;
        this.m_01223961(serverWorld, livingEntity, l);
    }

    protected void m_01223961(ServerWorld serverWorld, E livingEntity, long l) {
    }

    protected boolean m_37240958(ServerWorld serverWorld, E livingEntity, long l) {
        return false;
    }

    protected boolean m_34518382(long l) {
        return l > this.f_17014691;
    }

    protected boolean m_97526978(ServerWorld serverWorld, E livingEntity) {
        return true;
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName();
    }

    private boolean m_18947944(E livingEntity) {
        return this.f_41382651.entrySet().stream().allMatch(entry -> {
            C_72847347<?> c_72847347 = entry.getKey();
            C_10635490 c_10635490 = entry.getValue();
            return livingEntity.m_14073201().m_87756437(c_72847347, c_10635490);
        });
    }

    public enum C_23805395 {
        STOPPED,
        RUNNING;
    }
}

