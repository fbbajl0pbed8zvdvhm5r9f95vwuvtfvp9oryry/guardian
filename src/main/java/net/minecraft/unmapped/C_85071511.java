package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_85071511 extends C_87953623<LivingEntity> {
    public C_85071511(int i, int j) {
        super(ImmutableMap.of(), i, j);
    }

    @Override
    protected boolean m_37240958(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        return true;
    }
}

