package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_5854077 extends C_2956943<LivingEntity> {
    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of();
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        if (m_5830529(livingEntity) || m_0005517(livingEntity)) {
            C_9009409<?> c_9009409 = livingEntity.m_2916169();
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

    public static boolean m_0005517(LivingEntity livingEntity) {
        return livingEntity.m_2916169().m_4613318(C_9625670.f_8129931);
    }

    public static boolean m_5830529(LivingEntity livingEntity) {
        return livingEntity.m_2916169().m_4613318(C_9625670.f_0077127);
    }
}

