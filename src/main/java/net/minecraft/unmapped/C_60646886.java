package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_60646886 extends C_87953623<LivingEntity> {
    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of();
    }

    @Override
    protected boolean m_97526978(ServerWorld serverWorld, LivingEntity livingEntity) {
        return serverWorld.random.nextInt(20) == 0;
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        C_08779115 c_08779115 = serverWorld.m_94621343(new BlockPos(livingEntity));
        if (c_08779115 != null) {
            if (c_08779115.m_28425560() && !c_08779115.m_41165452()) {
                c_51222497.m_49923402(C_39532271.RAID);
                c_51222497.m_21673066(C_39532271.RAID);
            } else {
                c_51222497.m_49923402(C_39532271.PRE_RAID);
                c_51222497.m_21673066(C_39532271.PRE_RAID);
            }
        }
    }
}

