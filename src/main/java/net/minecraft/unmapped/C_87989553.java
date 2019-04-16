package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;

public class C_87989553 extends C_87953623<LivingEntity> {
    private final float f_61488401;
    private long f_92753438;

    public C_87989553(float f) {
        this.f_61488401 = f;
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.WALK_TARGET, C_10635490.VALUE_ABSENT), Pair.of(C_72847347.HOME, C_10635490.VALUE_ABSENT));
    }

    @Override
    protected boolean m_97526978(ServerWorld serverWorld, LivingEntity livingEntity) {
        if (serverWorld.getTime() - this.f_92753438 < 40L) {
            return false;
        }

        PathFinderMobEntity pathFinderMobEntity = (PathFinderMobEntity)livingEntity;
        C_94545702 c_94545702 = serverWorld.m_57890485();
        Optional<BlockPos> optional = c_94545702.m_89886322(
            C_99937716.HOME.m_07288650(), blockPos -> true, new BlockPos(livingEntity), 48, C_94545702.C_69834923.ANY
        );
        return optional.isPresent()
            && !(optional.get().squaredDistanceTo(new Vec3i(pathFinderMobEntity.x, pathFinderMobEntity.y, pathFinderMobEntity.z)) <= 4.0);
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        this.f_92753438 = serverWorld.getTime();
        PathFinderMobEntity pathFinderMobEntity = (PathFinderMobEntity)livingEntity;
        C_94545702 c_94545702 = serverWorld.m_57890485();
        Predicate<BlockPos> predicate = blockPos -> {
            BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos);
            if (serverWorld.getBlockState(blockPos.down()).isAir()) {
                mutable.move(Direction.DOWN);
            }

            while (serverWorld.getBlockState(mutable).isAir() && mutable.getY() >= 0) {
                mutable.move(Direction.DOWN);
            }

            Path path = pathFinderMobEntity.getNavigation().findPath(mutable.immutable());
            return path != null && path.m_68184273();
        };
        c_94545702.m_89886322(C_99937716.HOME.m_07288650(), predicate, new BlockPos(livingEntity), 48, C_94545702.C_69834923.ANY).ifPresent(blockPos -> {
            livingEntity.m_14073201().m_67864849(C_72847347.WALK_TARGET, new C_13556111(blockPos, this.f_61488401, 1));
            C_58640458.m_13188001(serverWorld, blockPos);
        });
    }
}

