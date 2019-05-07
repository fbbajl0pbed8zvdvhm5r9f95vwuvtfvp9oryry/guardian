package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_9318395 extends C_2956943<LivingEntity> {
    public C_9318395() {
        super(ImmutableMap.of());
    }

    @Override
    protected boolean m_0488171(ServerWorld serverWorld, LivingEntity livingEntity) {
        return serverWorld.random.nextInt(20) == 0;
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        C_1227692 c_1227692 = serverWorld.m_9692470(new BlockPos(livingEntity));
        if (c_1227692 != null) {
            if (c_1227692.m_0494107() && !c_1227692.m_3343330()) {
                c_9009409.m_3814462(C_2900586.f_1879907);
                c_9009409.m_1050966(C_2900586.f_1879907);
            } else {
                c_9009409.m_3814462(C_2900586.f_3907432);
                c_9009409.m_1050966(C_2900586.f_3907432);
            }
        }
    }
}

