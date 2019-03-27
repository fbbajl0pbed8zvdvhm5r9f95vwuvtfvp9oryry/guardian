package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_9153818 extends C_2956943<VillagerEntity> {
    private final C_9625670<C_9000156> f_9777660;
    private final float f_6125066;
    private final int f_4308653;
    private final int f_8411791;

    public C_9153818(C_9625670<C_9000156> c_9625670, float f, int i, int j) {
        this.f_9777660 = c_9625670;
        this.f_6125066 = f;
        this.f_4308653 = i;
        this.f_8411791 = j;
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_4659237, C_6869777.f_9124570), Pair.of(this.f_9777660, C_6869777.f_0436064));
    }

    protected void m_2832564(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        C_9009409<?> c_9009409 = villagerEntity.m_2916169();
        c_9009409.m_5688486(this.f_9777660).ifPresent(c_9000156 -> {
            if (this.m_3669810(serverWorld, villagerEntity, c_9000156)) {
                villagerEntity.m_6232024(this.f_9777660);
                c_9009409.m_7753808(this.f_9777660);
            } else if (!this.m_0012412(serverWorld, villagerEntity, c_9000156)) {
                c_9009409.m_4814735(C_9625670.f_4659237, new C_8555533(c_9000156.m_3536034(), this.f_6125066, this.f_4308653));
            }
        });
    }

    private boolean m_3669810(ServerWorld serverWorld, VillagerEntity villagerEntity, C_9000156 c_9000156) {
        return c_9000156.m_2762688() != serverWorld.getDimension().getType() || c_9000156.m_3536034().m_8908606(new BlockPos(villagerEntity)) > this.f_8411791;
    }

    private boolean m_0012412(ServerWorld serverWorld, VillagerEntity villagerEntity, C_9000156 c_9000156) {
        return c_9000156.m_2762688() == serverWorld.getDimension().getType() && c_9000156.m_3536034().m_8908606(new BlockPos(villagerEntity)) <= this.f_4308653;
    }
}

