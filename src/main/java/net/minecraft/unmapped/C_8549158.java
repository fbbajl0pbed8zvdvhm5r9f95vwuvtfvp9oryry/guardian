package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.util.math.Vec3d;

public class C_8549158 extends C_2956943<PathFinderMobEntity> {
    private final float f_6524837;
    private final int f_2659701;
    private final int f_0997441;

    public C_8549158(float f) {
        this(f, 10, 7);
    }

    public C_8549158(float f, int i, int j) {
        super(ImmutableMap.of(C_9625670.f_4659237, C_6869777.f_9124570));
        this.f_6524837 = f;
        this.f_2659701 = i;
        this.f_0997441 = j;
    }

    protected void m_2832564(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity, long l) {
        BlockPos blockPos = new BlockPos(pathFinderMobEntity);
        if (serverWorld.m_9130187(blockPos)) {
            this.m_3401177(pathFinderMobEntity);
        } else {
            SectionPos sectionPos = SectionPos.of(blockPos);
            SectionPos sectionPos2 = C_3607982.m_4778167(serverWorld, sectionPos, 2);
            if (sectionPos2 != sectionPos) {
                this.m_0096102(pathFinderMobEntity, sectionPos2);
            } else {
                this.m_3401177(pathFinderMobEntity);
            }
        }
    }

    private void m_0096102(PathFinderMobEntity pathFinderMobEntity, SectionPos sectionPos) {
        BlockPos blockPos = sectionPos.center();
        Optional<Vec3d> optional = Optional.ofNullable(
            TargetFinder.getTargetAwayFromPosition(
                pathFinderMobEntity, this.f_2659701, this.f_0997441, new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ())
            )
        );
        pathFinderMobEntity.m_2916169().m_5713492(C_9625670.f_4659237, optional.map(vec3d -> new C_8555533(vec3d, this.f_6524837, 0)));
    }

    private void m_3401177(PathFinderMobEntity pathFinderMobEntity) {
        Optional<Vec3d> optional = Optional.ofNullable(TargetFinder.getTargetOnLand(pathFinderMobEntity, this.f_2659701, this.f_0997441));
        pathFinderMobEntity.m_2916169().m_5713492(C_9625670.f_4659237, optional.map(vec3d -> new C_8555533(vec3d, this.f_6524837, 0)));
    }
}

