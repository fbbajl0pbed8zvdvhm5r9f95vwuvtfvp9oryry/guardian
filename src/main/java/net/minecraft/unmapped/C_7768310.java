package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public class C_7768310 extends C_2956943<PathFinderMobEntity> {
    private final C_9625670<? extends Entity> f_3118238;
    private final float f_5642610;

    public C_7768310(C_9625670<? extends Entity> c_9625670, float f) {
        this.f_3118238 = c_9625670;
        this.f_5642610 = f;
    }

    protected boolean m_0488171(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity) {
        Entity entity = pathFinderMobEntity.m_2916169().m_4635818(this.f_3118238).get();
        return pathFinderMobEntity.squaredDistanceTo(entity) < 16.0;
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_4659237, C_6869777.f_9124570), Pair.of(this.f_3118238, C_6869777.f_0436064));
    }

    protected void m_2832564(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity, long l) {
        Entity entity = pathFinderMobEntity.m_2916169().m_4635818(this.f_3118238).get();
        m_5329549(pathFinderMobEntity, entity, this.f_5642610);
    }

    public static void m_5329549(PathFinderMobEntity pathFinderMobEntity, Entity entity, float f) {
        for (int i = 0; i < 10; i++) {
            Vec3d vec3d = new Vec3d(pathFinderMobEntity.x, pathFinderMobEntity.y, pathFinderMobEntity.z);
            Vec3d vec3d2 = new Vec3d(entity.x, entity.y, entity.z);
            Vec3d vec3d3 = vec3d.subtract(vec3d2).normalize();
            Vec3d vec3d4 = TargetFinder.getTarget(pathFinderMobEntity, 16, 7, vec3d3, (float) (Math.PI / 10));
            if (vec3d4 != null) {
                pathFinderMobEntity.m_2916169().m_4814735(C_9625670.f_4659237, new C_8555533(vec3d4, f, 0));
                return;
            }
        }
    }
}

