package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;

public class C_87989553 extends C_87953623<LivingEntity> {
    private final float f_28360735;
    private final Long2LongMap f_97342922 = new Long2LongOpenHashMap();
    private int f_85715724;
    private long f_92753438;

    public C_87989553(float f) {
        super(ImmutableMap.of(C_72847347.WALK_TARGET, C_10635490.VALUE_ABSENT, C_72847347.HOME, C_10635490.VALUE_ABSENT));
        this.f_28360735 = f;
    }

    @Override
    protected boolean m_97526978(ServerWorld serverWorld, LivingEntity livingEntity) {
        if (serverWorld.getTime() - this.f_92753438 < 20L) {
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
        this.f_85715724 = 0;
        this.f_92753438 = serverWorld.getTime() + serverWorld.getRandom().nextInt(20);
        PathFinderMobEntity pathFinderMobEntity = (PathFinderMobEntity)livingEntity;
        C_94545702 c_94545702 = serverWorld.m_57890485();
        Predicate<BlockPos> predicate = blockPosx -> {
            long lx = blockPosx.toLong();
            if (this.f_97342922.containsKey(lx)) {
                return false;
            }

            if (++this.f_85715724 >= 5) {
                return false;
            }

            this.f_97342922.put(lx, this.f_92753438 + 40L);
            return true;
        };
        Stream<BlockPos> stream = c_94545702.m_72759777(C_99937716.HOME.m_07288650(), predicate, new BlockPos(livingEntity), 48, C_94545702.C_69834923.ANY);
        Path path = pathFinderMobEntity.getNavigation().m_23001857(stream, C_99937716.HOME.m_57448681());
        if (path != null && path.m_69206874()) {
            BlockPos blockPos = path.getDebugTarget();
            Optional<C_99937716> optional = c_94545702.m_45447779(blockPos);
            if (optional.isPresent()) {
                livingEntity.m_14073201().m_67864849(C_72847347.WALK_TARGET, new C_13556111(blockPos, this.f_28360735, 1));
                C_58640458.m_13188001(serverWorld, blockPos);
            }
        } else if (this.f_85715724 < 5) {
            this.f_97342922.long2LongEntrySet().removeIf(entry -> entry.getLongValue() < this.f_92753438);
        }
    }
}

