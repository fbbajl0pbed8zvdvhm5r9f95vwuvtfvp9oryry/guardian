package net.minecraft.unmapped;

import java.util.Map;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public abstract class C_2956943<E extends LivingEntity> {
    private final Map<C_9625670<?>, C_6869777> f_6977816;
    private C_2956943.C_1099498 f_9309232 = C_2956943.C_1099498.f_4099688;
    private long f_2163765;
    private final int f_6248881;
    private final int f_3546487;

    public C_2956943(Map<C_9625670<?>, C_6869777> map) {
        this(map, 60);
    }

    public C_2956943(Map<C_9625670<?>, C_6869777> map, int i) {
        this(map, i, i);
    }

    public C_2956943(Map<C_9625670<?>, C_6869777> map, int i, int j) {
        this.f_6248881 = i;
        this.f_3546487 = j;
        this.f_6977816 = map;
    }

    public C_2956943.C_1099498 m_4485686() {
        return this.f_9309232;
    }

    public final boolean m_8170809(ServerWorld serverWorld, E livingEntity, long l) {
        if (this.m_2095775(livingEntity) && this.m_0488171(serverWorld, livingEntity)) {
            this.f_9309232 = C_2956943.C_1099498.f_1230579;
            int i = this.f_6248881 + serverWorld.getRandom().nextInt(this.f_3546487 + 1 - this.f_6248881);
            this.f_2163765 = l + i;
            this.m_2832564(serverWorld, livingEntity, l);
            return true;
        } else {
            return false;
        }
    }

    protected void m_2832564(ServerWorld serverWorld, E livingEntity, long l) {
    }

    public final void m_3754711(ServerWorld serverWorld, E livingEntity, long l) {
        if (!this.m_7346737(l) && this.m_8716717(serverWorld, livingEntity, l)) {
            this.m_0616353(serverWorld, livingEntity, l);
        } else {
            this.m_9728186(serverWorld, livingEntity, l);
        }
    }

    protected void m_0616353(ServerWorld serverWorld, E livingEntity, long l) {
    }

    public final void m_9728186(ServerWorld serverWorld, E livingEntity, long l) {
        this.f_9309232 = C_2956943.C_1099498.f_4099688;
        this.m_9888843(serverWorld, livingEntity, l);
    }

    protected void m_9888843(ServerWorld serverWorld, E livingEntity, long l) {
    }

    protected boolean m_8716717(ServerWorld serverWorld, E livingEntity, long l) {
        return false;
    }

    protected boolean m_7346737(long l) {
        return l > this.f_2163765;
    }

    protected boolean m_0488171(ServerWorld serverWorld, E livingEntity) {
        return true;
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName();
    }

    private boolean m_2095775(E livingEntity) {
        return this.f_6977816.entrySet().stream().allMatch(entry -> {
            C_9625670<?> c_9625670 = entry.getKey();
            C_6869777 c_6869777 = entry.getValue();
            return livingEntity.m_2916169().m_5561431(c_9625670, c_6869777);
        });
    }

    public enum C_1099498 {
        f_4099688,
        f_1230579;
    }
}

