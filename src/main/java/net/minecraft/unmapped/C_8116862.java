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
        boolean bl = C_5854077.m_5830529(livingEntity) || C_5854077.m_0005517(livingEntity) || m_6589981(livingEntity);
        if (!bl) {
            livingEntity.m_2916169().m_7753808(C_9625670.f_0077127);
            livingEntity.m_2916169().m_7753808(C_9625670.f_4674264);
            livingEntity.m_2916169().m_6065326(serverWorld.getTimeOfDay(), serverWorld.getTime());
        }
    }

    private static boolean m_6589981(LivingEntity livingEntity) {
        return livingEntity.m_2916169()
            .m_4635818(C_9625670.f_4674264)
            .filter(livingEntity2 -> livingEntity2.squaredDistanceTo(livingEntity) <= 36.0)
            .isPresent();
    }
}

