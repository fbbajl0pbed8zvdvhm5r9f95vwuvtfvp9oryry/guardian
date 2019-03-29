package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_8941124 extends C_2956943<LivingEntity> {
    private final int f_6225272;
    private final int f_8047852;
    private int f_4619818;

    public C_8941124(int i, int j) {
        this.f_8047852 = i * 20;
        this.f_4619818 = 0;
        this.f_6225272 = j;
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_8702981, C_6869777.f_0436064), Pair.of(C_9625670.f_6517305, C_6869777.f_0436064));
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        Optional<Long> optional = c_9009409.m_5688486(C_9625670.f_6517305);
        boolean bl = optional.get() + 300L <= l;
        if (this.f_4619818 <= this.f_8047852 && !bl) {
            BlockPos blockPos = c_9009409.m_5688486(C_9625670.f_8702981).get().m_3536034();
            if (blockPos.m_1062224(new BlockPos(livingEntity), this.f_6225272 + 1)) {
                this.f_4619818++;
            }
        } else {
            c_9009409.m_7753808(C_9625670.f_6517305);
            c_9009409.m_7753808(C_9625670.f_8702981);
            c_9009409.m_6065326(serverWorld.getTimeOfDay(), serverWorld.getTime());
            this.f_4619818 = 0;
        }
    }
}

