package net.minecraft.unmapped;

import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.server.world.ServerWorld;

public abstract class C_2956943<E extends LivingEntity> {
    private C_2956943.C_1099498 f_9309232 = C_2956943.C_1099498.f_4099688;
    private long f_2163765;
    private final int f_6248881;
    private final int f_3546487;

    public C_2956943() {
        this(60, 60);
    }

    public C_2956943(int i, int j) {
        this.f_6248881 = i;
        this.f_3546487 = j;
    }

    public C_2956943.C_1099498 m_4485686() {
        return this.f_9309232;
    }

    public final boolean m_8170809(ServerWorld serverWorld, E livingEntity, long l) {
        if (this.m_7086530().stream().allMatch(pair -> livingEntity.m_2916169().m_5561431(pair.getFirst(), pair.getSecond()))
            && this.m_0488171(serverWorld, livingEntity)) {
            this.f_9309232 = C_2956943.C_1099498.f_1230579;
            this.f_2163765 = l + this.f_6248881 + serverWorld.getRandom().nextInt(this.f_3546487 + 1 - this.f_6248881);
            this.m_2832564(serverWorld, livingEntity, l);
            return true;
        } else {
            return false;
        }
    }

    protected void m_2832564(ServerWorld serverWorld, E livingEntity, long l) {
    }

    public final boolean m_3754711(ServerWorld serverWorld, E livingEntity, long l) {
        if (!this.m_7346737(l) && this.m_8716717(serverWorld, livingEntity, l)) {
            this.m_0616353(serverWorld, livingEntity, l);
            return true;
        } else {
            this.m_9728186(serverWorld, livingEntity, l);
            return false;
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

    protected void m_4993200(LivingEntity livingEntity, LivingEntity livingEntity2) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        C_9009409<?> c_90094092 = livingEntity2.m_2916169();
        c_9009409.m_4814735(C_9625670.f_9913996, new C_1567809(livingEntity2));
        c_90094092.m_4814735(C_9625670.f_9913996, new C_1567809(livingEntity));
        c_9009409.m_4814735(
            C_9625670.f_4659237, new C_8555533(new C_1567809(livingEntity2), (float)livingEntity.getAttribute(EntityAttributes.MOVEMENT_SPEED).get(), 2)
        );
        c_90094092.m_4814735(
            C_9625670.f_4659237, new C_8555533(new C_1567809(livingEntity), (float)livingEntity2.getAttribute(EntityAttributes.MOVEMENT_SPEED).get(), 2)
        );
    }

    protected boolean m_1485638(C_9009409<?> c_9009409, C_9625670<? extends LivingEntity> c_9625670, EntityType<?> entityType) {
        if (c_9009409.m_4635818(c_9625670).isPresent() && c_9009409.m_4635818(C_9625670.f_7030087).isPresent()) {
            LivingEntity livingEntity = c_9009409.m_4635818(c_9625670).get();
            return livingEntity.getType() == entityType && livingEntity.isAlive() && c_9009409.m_4635818(C_9625670.f_7030087).get().contains(livingEntity);
        } else {
            return false;
        }
    }

    protected boolean m_0488171(ServerWorld serverWorld, E livingEntity) {
        return true;
    }

    protected abstract Set<Pair<C_9625670<?>, C_6869777>> m_7086530();

    public enum C_1099498 {
        f_4099688,
        f_1230579;
    }
}

