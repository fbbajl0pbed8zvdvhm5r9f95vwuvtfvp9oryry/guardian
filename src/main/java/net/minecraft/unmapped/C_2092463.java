package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;

public class C_2092463 extends C_2956943<MobEntity> {
    private final float f_7649631;
    private final float f_7352150;

    public C_2092463(float f, float g) {
        this.f_7649631 = f;
        this.f_7352150 = g;
    }

    protected boolean m_0488171(ServerWorld serverWorld, MobEntity mobEntity) {
        return mobEntity.isInWater() && mobEntity.m_7604535() > this.f_7649631 || mobEntity.isInLava();
    }

    protected boolean m_8716717(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        return this.m_0488171(serverWorld, mobEntity);
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of();
    }

    protected void m_0616353(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        if (mobEntity.getRandom().nextFloat() < this.f_7352150) {
            mobEntity.getJumpControl().setActive();
        }
    }
}

