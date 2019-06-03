package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;

public class C_8116862 extends C_2956943<VillagerEntity> {
    public C_8116862() {
        super(ImmutableMap.of());
    }

    protected void m_2832564(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        boolean bl = C_5854077.m_5830529(villagerEntity) || C_5854077.m_0005517(villagerEntity) || m_6589981(villagerEntity);
        if (!bl) {
            villagerEntity.m_2916169().m_7753808(C_9625670.f_0077127);
            villagerEntity.m_2916169().m_7753808(C_9625670.f_4674264);
            villagerEntity.m_2916169().m_6065326(serverWorld.getTimeOfDay(), serverWorld.getTime());
        }
    }

    private static boolean m_6589981(VillagerEntity villagerEntity) {
        return villagerEntity.m_2916169()
            .m_4635818(C_9625670.f_4674264)
            .filter(livingEntity -> livingEntity.squaredDistanceTo(villagerEntity) <= 36.0)
            .isPresent();
    }
}

