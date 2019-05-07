package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;

public class C_95703459 extends C_87953623<MobEntity> {
    private final float f_01943511;
    private final float f_30378981;

    public C_95703459(float f, float g) {
        super(ImmutableMap.of());
        this.f_01943511 = f;
        this.f_30378981 = g;
    }

    protected boolean m_09536966(ServerWorld serverWorld, MobEntity mobEntity) {
        return mobEntity.isInWater() && mobEntity.m_02485546() > this.f_01943511 || mobEntity.isInLava();
    }

    protected boolean m_65404629(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        return this.m_09536966(serverWorld, mobEntity);
    }

    protected void m_46181141(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        if (mobEntity.getRandom().nextFloat() < this.f_30378981) {
            mobEntity.getJumpControl().setActive();
        }
    }
}

