package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_3051738 extends C_2956943<LivingEntity> {
    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_6517305, C_6869777.f_0436064));
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        C_1227692 c_1227692 = serverWorld.m_9692470(new BlockPos(livingEntity));
        if (c_1227692 == null) {
            c_9009409.m_1050966(C_2900586.f_7977071);
        }

        c_9009409.m_7753808(C_9625670.f_6517305);
    }
}

