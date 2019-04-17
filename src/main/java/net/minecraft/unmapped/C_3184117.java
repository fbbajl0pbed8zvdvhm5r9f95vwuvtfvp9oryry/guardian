package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;

public class C_3184117 extends C_2956943<VillagerEntity> {
    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_0201124, C_6869777.f_9124570));
    }

    protected boolean m_0488171(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        C_8673367 c_8673367 = villagerEntity.m_4252004();
        return c_8673367.m_9965113() != C_2686800.f_1799754
            && c_8673367.m_9965113() != C_2686800.f_8773640
            && villagerEntity.m_3942395() == 0
            && c_8673367.m_2418892() <= 1;
    }

    protected void m_2832564(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        villagerEntity.setProfession(villagerEntity.m_4252004().m_7252422(C_2686800.f_1799754));
        villagerEntity.m_6054394(serverWorld);
    }
}

