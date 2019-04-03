package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_66450966 extends C_49935367<LivingEntity> {
    @Override
    protected void m_18266863(ServerWorld serverWorld, LivingEntity livingEntity) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        if (livingEntity.getLastDamageSource() != null) {
            c_51222497.m_67864849(C_72847347.HURT_BY, livingEntity.getLastDamageSource());
            Entity entity = c_51222497.m_82945195(C_72847347.HURT_BY).get().getAttacker();
            if (entity instanceof LivingEntity) {
                c_51222497.m_67864849(C_72847347.HURT_BY_ENTITY, (LivingEntity)entity);
            }
        } else {
            c_51222497.m_23697047(C_72847347.HURT_BY);
        }
    }

    @Override
    public Set<C_72847347<?>> m_70018758() {
        return ImmutableSet.of(C_72847347.HURT_BY, C_72847347.HURT_BY_ENTITY);
    }
}

