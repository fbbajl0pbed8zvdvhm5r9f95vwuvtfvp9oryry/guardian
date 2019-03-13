package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_29667500 extends C_87953623<LivingEntity> {
    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of();
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        boolean bl = c_51222497.m_04079643(C_72847347.HURT_BY) && c_51222497.m_82945195(C_72847347.HURT_BY).isPresent();
        boolean bl2 = c_51222497.m_04079643(C_72847347.NEAREST_HOSTILE) && c_51222497.m_82945195(C_72847347.NEAREST_HOSTILE).isPresent();
        if (bl || bl2) {
            if (!c_51222497.m_84743287(C_39532271.f_11008149)) {
                c_51222497.m_23697047(C_72847347.PATH);
                c_51222497.m_23697047(C_72847347.WALK_TARGET);
                c_51222497.m_23697047(C_72847347.LOOK_TARGET);
                c_51222497.m_23697047(C_72847347.BREED_TARGET);
                c_51222497.m_23697047(C_72847347.INTERACTION_TARGET);
            }

            c_51222497.m_21673066(C_39532271.f_11008149);
        }
    }
}

