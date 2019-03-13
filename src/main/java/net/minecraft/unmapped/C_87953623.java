package net.minecraft.unmapped;

import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.server.world.ServerWorld;

public abstract class C_87953623<E extends LivingEntity> {
    private C_87953623.C_23805395 f_74842805 = C_87953623.C_23805395.STOPPED;
    private long f_17014691;
    private final int f_25606182;
    private final int f_68360520;

    public C_87953623() {
        this(60, 60);
    }

    public C_87953623(int i, int j) {
        this.f_25606182 = i;
        this.f_68360520 = j;
    }

    public C_87953623.C_23805395 m_02292951() {
        return this.f_74842805;
    }

    public final boolean m_40767729(ServerWorld serverWorld, E livingEntity, long l) {
        if (this.m_29932944().stream().allMatch(pair -> livingEntity.m_14073201().m_87756437(pair.getFirst(), pair.getSecond()))
            && this.m_97526978(serverWorld, livingEntity)) {
            this.f_74842805 = C_87953623.C_23805395.RUNNING;
            this.f_17014691 = l + this.f_25606182 + serverWorld.getRandom().nextInt(this.f_68360520 + 1 - this.f_25606182);
            this.m_71030287(serverWorld, livingEntity, l);
            return true;
        } else {
            return false;
        }
    }

    protected void m_71030287(ServerWorld serverWorld, E livingEntity, long l) {
    }

    public final boolean m_26808060(ServerWorld serverWorld, E livingEntity, long l) {
        if (!this.m_34518382(l) && this.m_37240958(serverWorld, livingEntity, l)) {
            this.m_10071510(serverWorld, livingEntity, l);
            return true;
        } else {
            this.m_42205324(serverWorld, livingEntity, l);
            return false;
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

    protected void m_46554185(LivingEntity livingEntity, LivingEntity livingEntity2) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        C_51222497<?> c_512224972 = livingEntity2.m_14073201();
        c_51222497.m_67864849(C_72847347.LOOK_TARGET, new C_12775526(livingEntity2));
        c_512224972.m_67864849(C_72847347.LOOK_TARGET, new C_12775526(livingEntity));
        c_51222497.m_67864849(
            C_72847347.WALK_TARGET, new C_13556111(new C_12775526(livingEntity2), (float)livingEntity.getAttribute(EntityAttributes.MOVEMENT_SPEED).get(), 2)
        );
        c_512224972.m_67864849(
            C_72847347.WALK_TARGET, new C_13556111(new C_12775526(livingEntity), (float)livingEntity2.getAttribute(EntityAttributes.MOVEMENT_SPEED).get(), 2)
        );
    }

    protected boolean m_18830142(C_51222497<?> c_51222497, C_72847347<? extends LivingEntity> c_72847347, EntityType<?> entityType) {
        if (c_51222497.m_82945195(c_72847347).isPresent() && c_51222497.m_82945195(C_72847347.VISIBLE_MOBS).isPresent()) {
            LivingEntity livingEntity = c_51222497.m_82945195(c_72847347).get();
            return livingEntity.getType() == entityType
                && livingEntity.isAlive()
                && c_51222497.m_82945195(C_72847347.VISIBLE_MOBS).get().contains(livingEntity);
        } else {
            return false;
        }
    }

    protected boolean m_97526978(ServerWorld serverWorld, E livingEntity) {
        return true;
    }

    protected abstract Set<Pair<C_72847347<?>, C_10635490>> m_29932944();

    public enum C_23805395 {
        STOPPED,
        RUNNING;
    }
}

