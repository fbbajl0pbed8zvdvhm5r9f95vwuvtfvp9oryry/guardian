package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;

public class C_37975174 extends C_87953623<VillagerEntity> {
    public C_37975174() {
        super(ImmutableMap.of());
    }

    protected void m_17359858(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        boolean bl = C_29667500.m_09351678(villagerEntity) || C_29667500.m_69743990(villagerEntity) || m_94691454(villagerEntity);
        if (!bl) {
            villagerEntity.m_14073201().m_23697047(C_72847347.HURT_BY);
            villagerEntity.m_14073201().m_23697047(C_72847347.HURT_BY_ENTITY);
            villagerEntity.m_14073201().m_06915433(serverWorld.getTimeOfDay(), serverWorld.getTime());
        }
    }

    private static boolean m_94691454(VillagerEntity villagerEntity) {
        return villagerEntity.m_14073201()
            .m_82945195(C_72847347.HURT_BY_ENTITY)
            .filter(livingEntity -> livingEntity.squaredDistanceTo(villagerEntity) <= 36.0)
            .isPresent();
    }
}

