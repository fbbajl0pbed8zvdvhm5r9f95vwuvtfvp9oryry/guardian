package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.Set;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;

public class C_28091158 extends C_87953623<VillagerEntity> {
    private boolean f_06670101;
    private int f_21808669;

    protected boolean m_93501659(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        return this.m_79654048(serverWorld.getTimeOfDay() % 24000L, villagerEntity.m_72630976());
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.JOB_SITE, C_10635490.SET));
    }

    protected void m_02058541(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        this.f_06670101 = false;
        this.f_21808669 = 0;
    }

    protected void m_99708176(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        if (!this.f_06670101) {
            villagerEntity.m_24026368();
            this.f_06670101 = true;
            villagerEntity.m_02230648();
        }

        this.f_21808669++;
    }

    protected boolean m_46427385(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        C_64984079 c_64984079 = villagerEntity.m_14073201().m_82945195(C_72847347.JOB_SITE).get();
        return this.f_21808669 < 100
            && Objects.equals(c_64984079.m_23827134(), serverWorld.getDimension().getType())
            && villagerEntity.getSquaredDistanceTo(c_64984079.m_98408279()) <= 4.0;
    }

    private boolean m_79654048(long l, long m) {
        return m == 0L || l < m || l > m + 3500L;
    }
}

