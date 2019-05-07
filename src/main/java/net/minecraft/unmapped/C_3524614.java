package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public class C_3524614 extends C_2956943<PathFinderMobEntity> {
    private final C_9625670<C_9000156> f_5982356;
    private long f_0211537;
    private final int f_5045128;

    public C_3524614(C_9625670<C_9000156> c_9625670, int i) {
        super(ImmutableMap.of(C_9625670.f_4659237, C_6869777.f_5419773, c_9625670, C_6869777.f_0436064));
        this.f_5982356 = c_9625670;
        this.f_5045128 = i;
    }

    protected boolean m_0488171(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity) {
        Optional<C_9000156> optional = pathFinderMobEntity.m_2916169().m_4635818(this.f_5982356);
        return optional.isPresent()
            && Objects.equals(serverWorld.getDimension().getType(), optional.get().m_2762688())
            && optional.get().m_3536034().m_6350174(pathFinderMobEntity.m_1784731(), this.f_5045128);
    }

    protected void m_2832564(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity, long l) {
        if (l > this.f_0211537) {
            Optional<Vec3d> optional = Optional.ofNullable(TargetFinder.getTargetOnLand(pathFinderMobEntity, 8, 6));
            pathFinderMobEntity.m_2916169().m_5713492(C_9625670.f_4659237, optional.map(vec3d -> new C_8555533(vec3d, 0.4F, 1)));
            this.f_0211537 = l + 180L;
        }
    }
}

