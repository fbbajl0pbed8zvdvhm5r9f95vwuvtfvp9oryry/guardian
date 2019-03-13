package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_85071511 extends C_87953623<LivingEntity> {
    public C_85071511(int i, int j) {
        super(i, j);
    }

    @Override
    protected boolean m_37240958(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        return true;
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of();
    }
}

