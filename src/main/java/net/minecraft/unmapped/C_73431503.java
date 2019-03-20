package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public class C_73431503 extends C_87953623<PathFinderMobEntity> {
    private final float f_46897134;

    public C_73431503(float f) {
        this.f_46897134 = f;
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.WALK_TARGET, C_10635490.VALUE_ABSENT));
    }

    protected void m_97608291(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity, long l) {
        Optional<Vec3d> optional = Optional.ofNullable(TargetFinder.getTargetOnLand(pathFinderMobEntity, 10, 7));
        pathFinderMobEntity.m_14073201().m_08908582(C_72847347.WALK_TARGET, optional.map(vec3d -> new C_13556111(vec3d, this.f_46897134, 0)));
    }
}

