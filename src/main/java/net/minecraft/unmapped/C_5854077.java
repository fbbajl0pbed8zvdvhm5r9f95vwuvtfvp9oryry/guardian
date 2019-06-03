package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;

public class C_5854077 extends C_2956943<VillagerEntity> {
    public C_5854077() {
        super(ImmutableMap.of());
    }

    protected boolean m_8716717(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return m_5830529(villagerEntity) || m_0005517(villagerEntity);
    }

    protected void m_2832564(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        if (m_5830529(villagerEntity) || m_0005517(villagerEntity)) {
            C_9009409<?> c_9009409 = villagerEntity.m_2916169();
            if (!c_9009409.m_4998852(C_2900586.f_5347650)) {
                c_9009409.m_7753808(C_9625670.f_7398453);
                c_9009409.m_7753808(C_9625670.f_4659237);
                c_9009409.m_7753808(C_9625670.f_9913996);
                c_9009409.m_7753808(C_9625670.f_8181158);
                c_9009409.m_7753808(C_9625670.f_6235287);
            }

            c_9009409.m_1050966(C_2900586.f_5347650);
        }
    }

    protected void m_0616353(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        if (l % 100L == 0L) {
            villagerEntity.m_6840446(l, 3, true);
        }
    }

    public static boolean m_0005517(LivingEntity livingEntity) {
        return livingEntity.m_2916169().m_4613318(C_9625670.f_8129931);
    }

    public static boolean m_5830529(LivingEntity livingEntity) {
        return livingEntity.m_2916169().m_4613318(C_9625670.f_0077127);
    }
}

