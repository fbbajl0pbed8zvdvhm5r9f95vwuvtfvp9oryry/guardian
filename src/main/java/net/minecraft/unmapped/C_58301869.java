package net.minecraft.unmapped;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_58301869 extends C_19240402 {
    public C_58301869(int i, float f) {
        super(i, f, 1, true);
    }

    @Override
    protected boolean m_97526978(ServerWorld serverWorld, LivingEntity livingEntity) {
        C_08779115 c_08779115 = serverWorld.m_94621343(new BlockPos(livingEntity));
        return super.m_97526978(serverWorld, livingEntity)
            && c_08779115 != null
            && c_08779115.m_91540410()
            && !c_08779115.m_96431520()
            && !c_08779115.m_57992708();
    }
}

