package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_8730006 extends C_0668010 {
    public C_8730006(float f) {
        super(f);
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_4659237, C_6869777.f_9124570));
    }

    @Override
    protected boolean m_0488171(ServerWorld serverWorld, LivingEntity livingEntity) {
        C_1227692 c_1227692 = serverWorld.m_9692470(new BlockPos(livingEntity));
        return c_1227692 != null && c_1227692.m_4752282() && super.m_0488171(serverWorld, livingEntity);
    }
}

