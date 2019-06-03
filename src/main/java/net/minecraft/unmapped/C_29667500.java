package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;

public class C_29667500 extends C_87953623<VillagerEntity> {
    public C_29667500() {
        super(ImmutableMap.of());
    }

    protected boolean m_25595235(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return m_09351678(villagerEntity) || m_69743990(villagerEntity);
    }

    protected void m_72416057(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        if (m_09351678(villagerEntity) || m_69743990(villagerEntity)) {
            C_51222497<?> c_51222497 = villagerEntity.m_14073201();
            if (!c_51222497.m_84743287(C_39532271.PANIC)) {
                c_51222497.m_23697047(C_72847347.PATH);
                c_51222497.m_23697047(C_72847347.WALK_TARGET);
                c_51222497.m_23697047(C_72847347.LOOK_TARGET);
                c_51222497.m_23697047(C_72847347.BREED_TARGET);
                c_51222497.m_23697047(C_72847347.INTERACTION_TARGET);
            }

            c_51222497.m_21673066(C_39532271.PANIC);
        }
    }

    protected void m_64464940(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        if (l % 100L == 0L) {
            villagerEntity.m_94529002(l, 3, true);
        }
    }

    public static boolean m_69743990(LivingEntity livingEntity) {
        return livingEntity.m_14073201().m_04079643(C_72847347.NEAREST_HOSTILE);
    }

    public static boolean m_09351678(LivingEntity livingEntity) {
        return livingEntity.m_14073201().m_04079643(C_72847347.HURT_BY);
    }
}

