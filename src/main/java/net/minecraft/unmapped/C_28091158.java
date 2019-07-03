package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;

public class C_28091158 extends C_87953623<VillagerEntity> {
    private int f_21808669;
    private long f_22482421;
    private boolean f_06670101;

    public C_28091158() {
        super(ImmutableMap.of(C_72847347.JOB_SITE, C_10635490.VALUE_PRESENT, C_72847347.LOOK_TARGET, C_10635490.REGISTERED));
    }

    protected boolean m_93501659(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        if (serverWorld.getTime() - this.f_22482421 < 40L) {
            return false;
        }

        this.f_22482421 = serverWorld.getTime();
        return villagerEntity.m_88931703();
    }

    protected void m_20052348(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        this.f_06670101 = false;
        this.f_21808669 = 0;
        villagerEntity.m_14073201().m_23697047(C_72847347.LOOK_TARGET);
    }

    protected void m_99708176(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        C_51222497<VillagerEntity> c_51222497 = villagerEntity.m_14073201();
        c_51222497.m_67864849(C_72847347.LAST_WORKED_AT_POI, C_56668520.m_03540289(l));
        if (!this.f_06670101) {
            villagerEntity.m_24026368();
            this.f_06670101 = true;
            villagerEntity.m_02230648();
            c_51222497.m_82945195(C_72847347.JOB_SITE)
                .ifPresent(c_64984079 -> c_51222497.m_67864849(C_72847347.LOOK_TARGET, new C_86404415(c_64984079.m_98408279())));
        }

        this.f_21808669++;
    }

    protected boolean m_46427385(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        Optional<C_64984079> optional = villagerEntity.m_14073201().m_82945195(C_72847347.JOB_SITE);
        if (!optional.isPresent()) {
            return false;
        }

        C_64984079 c_64984079 = optional.get();
        return this.f_21808669 < 100
            && Objects.equals(c_64984079.m_23827134(), serverWorld.getDimension().getType())
            && c_64984079.m_98408279().m_69706092(villagerEntity.m_91583273(), 1.73);
    }
}

