package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_7954522 extends C_2956943<LivingEntity> {
    private final float f_8984331;
    private final int f_1250904;

    public C_7954522(float f, int i) {
        this.f_8984331 = f;
        this.f_1250904 = i;
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_4659237, C_6869777.f_9124570), Pair.of(C_9625670.f_9913996, C_6869777.f_0436064));
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        C_6780151 c_6780151 = c_9009409.m_4635818(C_9625670.f_9913996).get();
        c_9009409.m_4814735(C_9625670.f_4659237, new C_8555533(c_6780151, this.f_8984331, this.f_1250904));
    }
}

