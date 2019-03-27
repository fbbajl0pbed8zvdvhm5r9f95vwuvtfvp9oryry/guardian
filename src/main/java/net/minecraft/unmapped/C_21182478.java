package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_21182478 extends C_87953623<LivingEntity> {
    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.HEARD_BELL_TIME, C_10635490.VALUE_PRESENT));
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        C_08779115 c_08779115 = serverWorld.m_94621343(new BlockPos(livingEntity));
        if (c_08779115 == null) {
            c_51222497.m_21673066(C_39532271.HIDE);
        }

        c_51222497.m_23697047(C_72847347.HEARD_BELL_TIME);
    }
}

