package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;

public class C_28091158 extends C_87953623<VillagerEntity> {
    private long f_22482421;

    public C_28091158() {
        super(ImmutableMap.of(C_72847347.JOB_SITE, C_10635490.VALUE_PRESENT, C_72847347.LOOK_TARGET, C_10635490.REGISTERED));
    }

    protected boolean m_97099878(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        if (serverWorld.getTime() - this.f_22482421 < 300L) {
            return false;
        }

        if (serverWorld.random.nextInt(2) != 0) {
            return false;
        }

        this.f_22482421 = serverWorld.getTime();
        C_64984079 c_64984079 = villagerEntity.m_14073201().m_82945195(C_72847347.JOB_SITE).get();
        return Objects.equals(c_64984079.m_23827134(), serverWorld.getDimension().getType())
            && c_64984079.m_98408279().m_69706092(villagerEntity.m_91583273(), 1.73);
    }

    protected void m_05270283(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        C_51222497<VillagerEntity> c_51222497 = villagerEntity.m_14073201();
        c_51222497.m_67864849(C_72847347.LAST_WORKED_AT_POI, C_56668520.m_03540289(l));
        c_51222497.m_82945195(C_72847347.JOB_SITE)
            .ifPresent(c_64984079 -> c_51222497.m_67864849(C_72847347.LOOK_TARGET, new C_86404415(c_64984079.m_98408279())));
        villagerEntity.m_02230648();
        if (villagerEntity.m_88931703()) {
            villagerEntity.m_24026368();
        }
    }
}

