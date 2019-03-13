package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_1151112 extends C_2956943<LivingEntity> {
    public C_1151112(int i, int j) {
        super(i, j);
    }

    @Override
    protected boolean m_8716717(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        return true;
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of();
    }
}

