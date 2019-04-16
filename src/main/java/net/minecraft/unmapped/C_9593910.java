package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_9593910 extends C_2956943<PathFinderMobEntity> {
    private final float f_1660365;

    public C_9593910(float f) {
        this.f_1660365 = f;
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_4659237, C_6869777.f_9124570));
    }

    protected boolean m_0488171(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity) {
        return !serverWorld.hasSkyAccess(new BlockPos(pathFinderMobEntity));
    }

    protected void m_2832564(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity, long l) {
        BlockPos blockPos = new BlockPos(pathFinderMobEntity);
        List<BlockPos> list = BlockPos.m_5855194(blockPos.add(-1, -1, -1), blockPos.add(1, 1, 1)).map(BlockPos::immutable).collect(Collectors.toList());
        Collections.shuffle(list);
        Optional<BlockPos> optional = list.stream()
            .filter(blockPosx -> !serverWorld.hasSkyAccess(blockPosx))
            .filter(blockPosx -> serverWorld.isSolidBlockingCube(blockPosx, pathFinderMobEntity))
            .filter(blockPosx -> serverWorld.m_2450148(pathFinderMobEntity))
            .findFirst();
        optional.ifPresent(blockPosx -> pathFinderMobEntity.m_2916169().m_4814735(C_9625670.f_4659237, new C_8555533(blockPosx, this.f_1660365, 0)));
    }
}

