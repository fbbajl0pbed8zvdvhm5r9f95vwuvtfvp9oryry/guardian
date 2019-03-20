package net.minecraft.unmapped;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;

public class C_79291064 {
    public static void m_44178858(LivingEntity livingEntity, LivingEntity livingEntity2) {
        m_33939731(livingEntity, livingEntity2);
        m_56928486(livingEntity, livingEntity2);
    }

    public static boolean m_24823162(C_51222497<?> c_51222497, LivingEntity livingEntity) {
        return c_51222497.m_55745361(C_72847347.VISIBLE_MOBS).filter(list -> list.contains(livingEntity)).isPresent();
    }

    public static boolean m_78010715(C_51222497<?> c_51222497, C_72847347<? extends LivingEntity> c_72847347, EntityType<?> entityType) {
        return c_51222497.m_55745361(c_72847347)
            .filter(livingEntity -> livingEntity.getType() == entityType)
            .filter(LivingEntity::isAlive)
            .filter(livingEntity -> m_24823162(c_51222497, livingEntity))
            .isPresent();
    }

    public static void m_33939731(LivingEntity livingEntity, LivingEntity livingEntity2) {
        m_66133186(livingEntity, livingEntity2);
        m_66133186(livingEntity2, livingEntity);
    }

    public static void m_66133186(LivingEntity livingEntity, LivingEntity livingEntity2) {
        livingEntity.m_14073201().m_67864849(C_72847347.LOOK_TARGET, new C_12775526(livingEntity2));
    }

    public static void m_56928486(LivingEntity livingEntity, LivingEntity livingEntity2) {
        m_47425565(livingEntity, livingEntity2);
        m_47425565(livingEntity2, livingEntity);
    }

    public static void m_47425565(LivingEntity livingEntity, LivingEntity livingEntity2) {
        float f = (float)livingEntity.getAttribute(EntityAttributes.MOVEMENT_SPEED).get();
        int i = 2;
        C_13556111 c_13556111 = new C_13556111(new C_12775526(livingEntity2), f, 2);
        livingEntity.m_14073201().m_67864849(C_72847347.WALK_TARGET, c_13556111);
    }
}

