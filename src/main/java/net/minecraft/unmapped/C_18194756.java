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

public class C_18194756 extends C_87953623<PathFinderMobEntity> {
    private final float f_88147345;

    public C_18194756(float f) {
        this.f_88147345 = f;
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.WALK_TARGET, C_10635490.VALUE_ABSENT));
    }

    protected boolean m_14946364(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity) {
        return !serverWorld.hasSkyAccess(new BlockPos(pathFinderMobEntity));
    }

    protected void m_11943283(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity, long l) {
        BlockPos blockPos = new BlockPos(pathFinderMobEntity);
        List<BlockPos> list = BlockPos.m_67375459(blockPos.add(-1, -1, -1), blockPos.add(1, 1, 1)).map(BlockPos::immutable).collect(Collectors.toList());
        Collections.shuffle(list);
        Optional<BlockPos> optional = list.stream()
            .filter(blockPosx -> !serverWorld.hasSkyAccess(blockPosx))
            .filter(blockPosx -> serverWorld.isSolidBlockingCube(blockPosx, pathFinderMobEntity))
            .filter(blockPosx -> serverWorld.m_96742420(pathFinderMobEntity))
            .findFirst();
        optional.ifPresent(blockPosx -> pathFinderMobEntity.m_14073201().m_67864849(C_72847347.WALK_TARGET, new C_13556111(blockPosx, this.f_88147345, 0)));
    }
}

