package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.util.math.Vec3d;

public class C_8549158 extends C_2956943<PathFinderMobEntity> {
    private final float f_6524837;

    public C_8549158(float f) {
        this.f_6524837 = f;
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_4659237, C_6869777.f_9124570));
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
            TargetFinder.getTargetAwayFromPosition(pathFinderMobEntity, 10, 7, new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ()))
        );
        pathFinderMobEntity.m_2916169().m_5713492(C_9625670.f_4659237, optional.map(vec3d -> new C_8555533(vec3d, this.f_6524837, 0)));
    }

    private void m_3401177(PathFinderMobEntity pathFinderMobEntity) {
        Optional<Vec3d> optional = Optional.ofNullable(TargetFinder.getTargetOnLand(pathFinderMobEntity, 10, 7));
        pathFinderMobEntity.m_2916169().m_5713492(C_9625670.f_4659237, optional.map(vec3d -> new C_8555533(vec3d, this.f_6524837, 0)));
    }
}

