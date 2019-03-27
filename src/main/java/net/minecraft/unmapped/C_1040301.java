package net.minecraft.unmapped;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_1040301 extends C_3010919 {
    public C_1040301(int i, float f) {
        super(i, f, 1, true);
    }

    @Override
    protected boolean m_0488171(ServerWorld serverWorld, LivingEntity livingEntity) {
        C_1227692 c_1227692 = serverWorld.m_9692470(new BlockPos(livingEntity));
        return super.m_0488171(serverWorld, livingEntity) && c_1227692 != null && c_1227692.m_4055726() && !c_1227692.m_4752282() && !c_1227692.m_4848000();
    }
}

