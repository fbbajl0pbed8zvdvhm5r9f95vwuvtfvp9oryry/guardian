package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;

public class C_9865051 extends C_2956943<VillagerEntity> {
    private int f_9989941;
    private boolean f_8332777;

    protected boolean m_0488171(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        return this.m_9571415(serverWorld.getTimeOfDay() % 24000L, villagerEntity.m_1086754());
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(
            Pair.of(C_9625670.f_0201124, C_6869777.f_0436064),
            Pair.of(C_9625670.f_9913996, C_6869777.f_5419773),
            Pair.of(C_9625670.f_9317649, C_6869777.f_5419773)
        );
    }

    protected void m_9888843(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        this.f_8332777 = false;
        this.f_9989941 = 0;
        villagerEntity.m_2916169().m_7753808(C_9625670.f_9913996);
    }

    protected void m_0616353(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        C_9009409<VillagerEntity> c_9009409 = villagerEntity.m_2916169();
        VillagerEntity.C_6449768 c_6449768 = c_9009409.m_4635818(C_9625670.f_9317649).orElseGet(VillagerEntity.C_6449768::new);
        c_6449768.m_7682066(l);
        c_9009409.m_4814735(C_9625670.f_9317649, c_6449768);
        if (!this.f_8332777) {
            villagerEntity.m_6377127();
            this.f_8332777 = true;
            villagerEntity.m_1514908();
            c_9009409.m_4635818(C_9625670.f_0201124).ifPresent(c_9000156 -> c_9009409.m_4814735(C_9625670.f_9913996, new C_9284621(c_9000156.m_3536034())));
        }

        this.f_9989941++;
    }

    protected boolean m_8716717(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        Optional<C_9000156> optional = villagerEntity.m_2916169().m_4635818(C_9625670.f_0201124);
        if (!optional.isPresent()) {
            return false;
        }

        C_9000156 c_9000156 = optional.get();
        return this.f_9989941 < 100
            && Objects.equals(c_9000156.m_2762688(), serverWorld.getDimension().getType())
            && c_9000156.m_3536034().m_6350174(villagerEntity.m_1784731(), 1.73);
    }

    private boolean m_9571415(long l, long m) {
        return m == 0L || l < m || l > m + 3500L;
    }
}

