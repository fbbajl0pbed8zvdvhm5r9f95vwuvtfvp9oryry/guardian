package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public class C_42211010 extends C_87953623<PathFinderMobEntity> {
    private final C_72847347<C_64984079> f_19139837;
    private long f_79578719;
    private final int f_98030465;

    public C_42211010(C_72847347<C_64984079> c_72847347, int i) {
        this.f_19139837 = c_72847347;
        this.f_98030465 = i;
    }

    protected boolean m_77398403(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity) {
        Optional<C_64984079> optional = pathFinderMobEntity.m_14073201().m_55745361(this.f_19139837);
        return optional.isPresent()
            && Objects.equals(serverWorld.getDimension().getType(), optional.get().m_23827134())
            && optional.get().m_98408279().m_69706092(pathFinderMobEntity.m_91583273(), this.f_98030465);
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.WALK_TARGET, C_10635490.REGISTERED), Pair.of(this.f_19139837, C_10635490.VALUE_PRESENT));
    }

    protected void m_57298530(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity, long l) {
        if (l > this.f_79578719) {
            Optional<Vec3d> optional = Optional.ofNullable(TargetFinder.getTargetOnLand(pathFinderMobEntity, 8, 6));
            pathFinderMobEntity.m_14073201().m_08908582(C_72847347.WALK_TARGET, optional.map(vec3d -> new C_13556111(vec3d, 0.4F, 1)));
            this.f_79578719 = l + 180L;
        }
    }
}

