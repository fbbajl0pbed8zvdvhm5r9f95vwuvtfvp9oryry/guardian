package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public class C_58348797 extends C_87953623<MobEntity> {
    public C_58348797(int i, int j) {
        super(i, j);
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.LOOK_TARGET, C_10635490.SET));
    }

    protected boolean m_33510557(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        Optional<C_85554347> optional = mobEntity.m_14073201().m_82945195(C_72847347.LOOK_TARGET);
        return optional.isPresent() && optional.get().m_67566560(mobEntity);
    }

    protected void m_42216200(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        mobEntity.m_14073201().m_23697047(C_72847347.LOOK_TARGET);
    }

    protected void m_37526905(ServerWorld serverWorld, MobEntity mobEntity, long l) {
        mobEntity.m_14073201().m_82945195(C_72847347.LOOK_TARGET).ifPresent(c_85554347 -> {
            Vec3d vec3d = c_85554347.m_10158610();
            mobEntity.getLookControl().lookAt(vec3d.x, vec3d.y, vec3d.z, mobEntity.getMaxHeadRotation(), mobEntity.getLookPitchSpeed());
        });
    }
}

