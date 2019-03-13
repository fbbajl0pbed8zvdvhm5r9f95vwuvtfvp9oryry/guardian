package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_8116862 extends C_2956943<LivingEntity> {
    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of();
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        boolean bl = c_9009409.m_4613318(C_9625670.f_0077127) && c_9009409.m_4635818(C_9625670.f_0077127).isPresent();
        boolean bl2 = c_9009409.m_4613318(C_9625670.f_8129931) && c_9009409.m_4635818(C_9625670.f_8129931).isPresent();
        boolean bl3 = c_9009409.m_4613318(C_9625670.f_4674264)
            && c_9009409.m_4635818(C_9625670.f_4674264).isPresent()
            && c_9009409.m_4635818(C_9625670.f_4674264).get().squaredDistanceTo(livingEntity) <= 36.0;
        if (!bl && !bl2 && !bl3) {
            c_9009409.m_7753808(C_9625670.f_0077127);
            c_9009409.m_7753808(C_9625670.f_4674264);
            c_9009409.m_6065326(serverWorld.getTimeOfDay());
        }
    }
}

