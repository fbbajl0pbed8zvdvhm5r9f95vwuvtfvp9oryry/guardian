package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_9372869 extends C_0209968<LivingEntity> {
    @Override
    public void m_6918443(ServerWorld serverWorld, LivingEntity livingEntity) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        if (livingEntity.getLastDamageSource() != null) {
            c_9009409.m_4814735(C_9625670.f_0077127, livingEntity.getLastDamageSource());
            Entity entity = c_9009409.m_4635818(C_9625670.f_0077127).get().getAttacker();
            if (entity instanceof LivingEntity) {
                c_9009409.m_4814735(C_9625670.f_4674264, (LivingEntity)entity);
            }
        } else {
            c_9009409.m_7753808(C_9625670.f_0077127);
        }
    }

    @Override
    protected Set<C_9625670<?>> m_1475431() {
        return ImmutableSet.of(C_9625670.f_0077127, C_9625670.f_4674264);
    }
}

