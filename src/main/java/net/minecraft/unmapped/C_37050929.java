package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_37050929 extends C_87953623<LivingEntity> {
    private final int f_26127455;
    private int f_37733026;

    public C_37050929(int i) {
        this.f_26127455 = i * 20;
        this.f_37733026 = 0;
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.WALK_TARGET, C_10635490.VALUE_PRESENT), Pair.of(C_72847347.HEARD_BELL_TIME, C_10635490.VALUE_PRESENT));
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        Optional<Long> optional = c_51222497.m_55745361(C_72847347.HEARD_BELL_TIME);
        boolean bl = optional.get() + 15L <= l;
        if (this.f_37733026 <= this.f_26127455 && !bl) {
            BlockPos blockPos = c_51222497.m_55745361(C_72847347.WALK_TARGET).get().m_22040720().m_52161289();
            if (blockPos.m_53847091(new BlockPos(livingEntity), 4.0)) {
                this.f_37733026++;
            }
        } else {
            c_51222497.m_06915433(serverWorld.getTimeOfDay(), serverWorld.getTime());
            this.f_37733026 = 0;
        }
    }
}

