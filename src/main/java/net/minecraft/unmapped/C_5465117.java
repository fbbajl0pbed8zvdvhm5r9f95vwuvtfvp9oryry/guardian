package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public class C_5465117 extends C_2956943<MobEntity> {
    public C_5465117(int i, int j) {
        super(i, j);
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_9913996, C_6869777.f_0436064));
    }

    protected boolean m_8716717(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        Optional<C_6780151> optional = mobEntity.m_2916169().m_4635818(C_9625670.f_9913996);
        return optional.isPresent() && optional.get().m_6323424(mobEntity);
    }

    protected void m_9888843(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        mobEntity.m_2916169().m_7753808(C_9625670.f_9913996);
    }

    protected void m_0616353(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        mobEntity.m_2916169().m_4635818(C_9625670.f_9913996).ifPresent(c_6780151 -> {
            Vec3d vec3d = c_6780151.m_6506125();
            mobEntity.getLookControl().lookAt(vec3d.x, vec3d.y, vec3d.z, mobEntity.getMaxHeadRotation(), mobEntity.getLookPitchSpeed());
        });
    }
}

