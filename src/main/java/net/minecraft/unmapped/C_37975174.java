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
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        boolean bl = c_51222497.m_04079643(C_72847347.HURT_BY) && c_51222497.m_82945195(C_72847347.HURT_BY).isPresent();
        boolean bl2 = c_51222497.m_04079643(C_72847347.NEAREST_HOSTILE) && c_51222497.m_82945195(C_72847347.NEAREST_HOSTILE).isPresent();
        boolean bl3 = c_51222497.m_04079643(C_72847347.HURT_BY_ENTITY)
            && c_51222497.m_82945195(C_72847347.HURT_BY_ENTITY).isPresent()
            && c_51222497.m_82945195(C_72847347.HURT_BY_ENTITY).get().squaredDistanceTo(livingEntity) <= 36.0;
        if (!bl && !bl2 && !bl3) {
            c_51222497.m_23697047(C_72847347.HURT_BY);
            c_51222497.m_23697047(C_72847347.HURT_BY_ENTITY);
            c_51222497.m_06915433(serverWorld.getTimeOfDay());
        }
    }
}

