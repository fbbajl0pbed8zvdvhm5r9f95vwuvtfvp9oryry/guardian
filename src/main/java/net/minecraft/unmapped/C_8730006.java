package net.minecraft.unmapped;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_8730006 extends C_0668010 {
    public C_8730006(float f) {
        super(f);
    }

    @Override
    protected boolean m_0488171(ServerWorld serverWorld, LivingEntity livingEntity) {
        C_1227692 c_1227692 = serverWorld.m_9692470(new BlockPos(livingEntity));
        return c_1227692 != null && c_1227692.m_4752282() && super.m_0488171(serverWorld, livingEntity);
    }
}

