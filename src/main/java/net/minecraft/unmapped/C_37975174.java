package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_37975174 extends C_87953623<LivingEntity> {
    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of();
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        boolean bl = C_29667500.m_09351678(livingEntity) || C_29667500.m_69743990(livingEntity) || m_94691454(livingEntity);
        if (!bl) {
            livingEntity.m_14073201().m_23697047(C_72847347.HURT_BY);
            livingEntity.m_14073201().m_23697047(C_72847347.HURT_BY_ENTITY);
            livingEntity.m_14073201().m_06915433(serverWorld.getTimeOfDay(), serverWorld.getTime());
        }
    }

    private static boolean m_94691454(LivingEntity livingEntity) {
        return livingEntity.m_14073201()
            .m_82945195(C_72847347.HURT_BY_ENTITY)
            .filter(livingEntity2 -> livingEntity2.squaredDistanceTo(livingEntity) <= 36.0)
            .isPresent();
    }
}

