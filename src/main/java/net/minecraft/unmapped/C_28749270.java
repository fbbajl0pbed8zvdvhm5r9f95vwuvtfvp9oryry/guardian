package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;

public class C_28749270 extends C_87953623<VillagerEntity> {
    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.JOB_SITE, C_10635490.VALUE_ABSENT));
    }

    protected boolean m_25695702(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        C_56505508 c_56505508 = villagerEntity.m_18826860();
        return c_56505508.m_90064816() != C_12106340.NONE
            && c_56505508.m_90064816() != C_12106340.NITWIT
            && villagerEntity.m_34899738() == 0
            && c_56505508.m_10860073() <= 1;
    }

    protected void m_24791457(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        villagerEntity.setProfession(villagerEntity.m_18826860().m_68879866(C_12106340.NONE));
        villagerEntity.m_81978877(serverWorld);
    }
}

