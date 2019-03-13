package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.Set;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;

public class C_9865051 extends C_2956943<VillagerEntity> {
    private boolean f_8332777;
    private int f_9989941;

    protected boolean m_0488171(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        return this.m_9571415(serverWorld.getTimeOfDay() % 24000L, villagerEntity.m_1086754());
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_0201124, C_6869777.f_0436064));
    }

    protected void m_9888843(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        this.f_8332777 = false;
        this.f_9989941 = 0;
    }

    protected void m_0616353(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        if (!this.f_8332777) {
            villagerEntity.m_6377127();
            this.f_8332777 = true;
            villagerEntity.m_1514908();
        }

        this.f_9989941++;
    }

    protected boolean m_8716717(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        C_9000156 c_9000156 = villagerEntity.m_2916169().m_4635818(C_9625670.f_0201124).get();
        return this.f_9989941 < 100
            && Objects.equals(c_9000156.m_2762688(), serverWorld.getDimension().getType())
            && villagerEntity.getSquaredDistanceTo(c_9000156.m_3536034()) <= 4.0;
    }

    private boolean m_9571415(long l, long m) {
        return m == 0L || l < m || l > m + 3500L;
    }
}

