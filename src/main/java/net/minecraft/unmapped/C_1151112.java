package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_1151112 extends C_2956943<LivingEntity> {
    public C_1151112(int i, int j) {
        super(ImmutableMap.of(), i, j);
    }

    @Override
    protected boolean m_8716717(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        return true;
    }
}

