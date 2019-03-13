package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public class C_98302246 extends C_87953623<PathFinderMobEntity> {
    private final C_72847347<? extends Entity> f_25129558;
    private final float f_56570988;

    public C_98302246(C_72847347<? extends Entity> c_72847347, float f) {
        this.f_25129558 = c_72847347;
        this.f_56570988 = f;
    }

    protected boolean m_70790908(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity) {
        return pathFinderMobEntity.squaredDistanceTo(pathFinderMobEntity.m_14073201().m_82945195(this.f_25129558).get()) < 16.0;
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.WALK_TARGET, C_10635490.UNSET), Pair.of(this.f_25129558, C_10635490.SET));
    }

    protected void m_41777529(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity, long l) {
        Entity entity = pathFinderMobEntity.m_14073201().m_82945195(this.f_25129558).get();

        for (int i = 0; i < 10; i++) {
            Vec3d vec3d = TargetFinder.getTarget(
                pathFinderMobEntity,
                16,
                7,
                new Vec3d(pathFinderMobEntity.x, pathFinderMobEntity.y, pathFinderMobEntity.z).subtract(new Vec3d(entity.x, entity.y, entity.z)).normalize(),
                (float) (Math.PI / 10)
            );
            if (vec3d != null) {
                pathFinderMobEntity.m_14073201().m_67864849(C_72847347.WALK_TARGET, new C_13556111(vec3d, this.f_56570988, 0));
                return;
            }
        }
    }
}

