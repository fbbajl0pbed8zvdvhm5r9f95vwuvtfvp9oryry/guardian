package net.minecraft.unmapped;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_76407125 extends C_61403009 {
    public C_76407125(float f) {
        super(f);
    }

    @Override
    protected boolean m_97526978(ServerWorld serverWorld, LivingEntity livingEntity) {
        C_08779115 c_08779115 = serverWorld.m_94621343(new BlockPos(livingEntity));
        return c_08779115 != null && c_08779115.m_96431520() && super.m_97526978(serverWorld, livingEntity);
    }
}

