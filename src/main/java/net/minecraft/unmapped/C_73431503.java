package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.util.math.Vec3d;

public class C_73431503 extends C_87953623<PathFinderMobEntity> {
    private final float f_46897134;
    private final int f_25645906;
    private final int f_63071902;

    public C_73431503(float f) {
        this(f, 10, 7);
    }

    public C_73431503(float f, int i, int j) {
        super(ImmutableMap.of(C_72847347.WALK_TARGET, C_10635490.VALUE_ABSENT));
        this.f_46897134 = f;
        this.f_25645906 = i;
        this.f_63071902 = j;
    }

    protected void m_97608291(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity, long l) {
        BlockPos blockPos = new BlockPos(pathFinderMobEntity);
        if (serverWorld.m_26091050(blockPos)) {
            this.m_90154083(pathFinderMobEntity);
        } else {
            SectionPos sectionPos = SectionPos.of(blockPos);
            SectionPos sectionPos2 = C_79291064.m_02393403(serverWorld, sectionPos, 2);
            if (sectionPos2 != sectionPos) {
                this.m_48093474(pathFinderMobEntity, sectionPos2);
            } else {
                this.m_90154083(pathFinderMobEntity);
            }
        }
    }

    private void m_48093474(PathFinderMobEntity pathFinderMobEntity, SectionPos sectionPos) {
        BlockPos blockPos = sectionPos.center();
        Optional<Vec3d> optional = Optional.ofNullable(
            TargetFinder.getTargetAwayFromPosition(
                pathFinderMobEntity, this.f_25645906, this.f_63071902, new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ())
            )
        );
        pathFinderMobEntity.m_14073201().m_08908582(C_72847347.WALK_TARGET, optional.map(vec3d -> new C_13556111(vec3d, this.f_46897134, 0)));
    }

    private void m_90154083(PathFinderMobEntity pathFinderMobEntity) {
        Optional<Vec3d> optional = Optional.ofNullable(TargetFinder.getTargetOnLand(pathFinderMobEntity, this.f_25645906, this.f_63071902));
        pathFinderMobEntity.m_14073201().m_08908582(C_72847347.WALK_TARGET, optional.map(vec3d -> new C_13556111(vec3d, this.f_46897134, 0)));
    }
}

