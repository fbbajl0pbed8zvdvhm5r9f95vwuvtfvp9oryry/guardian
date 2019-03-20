package net.minecraft.unmapped;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;

public class C_3607982 {
    public static void m_9446254(LivingEntity livingEntity, LivingEntity livingEntity2) {
        m_6094770(livingEntity, livingEntity2);
        m_9078066(livingEntity, livingEntity2);
    }

    public static boolean m_9238732(C_9009409<?> c_9009409, LivingEntity livingEntity) {
        return c_9009409.m_5688486(C_9625670.f_7030087).filter(list -> list.contains(livingEntity)).isPresent();
    }

    public static boolean m_6428554(C_9009409<?> c_9009409, C_9625670<? extends LivingEntity> c_9625670, EntityType<?> entityType) {
        return c_9009409.m_5688486(c_9625670)
            .filter(livingEntity -> livingEntity.getType() == entityType)
            .filter(LivingEntity::isAlive)
            .filter(livingEntity -> m_9238732(c_9009409, livingEntity))
            .isPresent();
    }

    public static void m_6094770(LivingEntity livingEntity, LivingEntity livingEntity2) {
        m_2485472(livingEntity, livingEntity2);
        m_2485472(livingEntity2, livingEntity);
    }

    public static void m_2485472(LivingEntity livingEntity, LivingEntity livingEntity2) {
        livingEntity.m_2916169().m_4814735(C_9625670.f_9913996, new C_1567809(livingEntity2));
    }

    public static void m_9078066(LivingEntity livingEntity, LivingEntity livingEntity2) {
        m_1991712(livingEntity, livingEntity2);
        m_1991712(livingEntity2, livingEntity);
    }

    public static void m_1991712(LivingEntity livingEntity, LivingEntity livingEntity2) {
        float f = (float)livingEntity.getAttribute(EntityAttributes.MOVEMENT_SPEED).get();
        int i = 2;
        C_8555533 c_8555533 = new C_8555533(new C_1567809(livingEntity2), f, 2);
        livingEntity.m_2916169().m_4814735(C_9625670.f_4659237, c_8555533);
    }
}

