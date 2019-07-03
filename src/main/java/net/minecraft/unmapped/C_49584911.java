package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class C_49584911 extends C_87953623<PathFinderMobEntity> {
    private final C_99937716 f_58511599;
    private final C_72847347<C_64984079> f_77236247;
    private final boolean f_65694421;
    private long f_24523540;
    private final Long2LongMap f_76225420 = new Long2LongOpenHashMap();
    private int f_87512580;

    public C_49584911(C_99937716 c_99937716, C_72847347<C_64984079> c_72847347, boolean bl) {
        super(ImmutableMap.of(c_72847347, C_10635490.VALUE_ABSENT));
        this.f_58511599 = c_99937716;
        this.f_77236247 = c_72847347;
        this.f_65694421 = bl;
    }

    protected boolean m_17836334(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity) {
        return this.f_65694421 && pathFinderMobEntity.isBaby() ? false : serverWorld.getTime() - this.f_24523540 >= 20L;
    }

    protected void m_37993468(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity, long l) {
        this.f_87512580 = 0;
        this.f_24523540 = serverWorld.getTime() + serverWorld.getRandom().nextInt(20);
        C_94545702 c_94545702 = serverWorld.m_57890485();
        Predicate<BlockPos> predicate = blockPosx -> {
            long lx = blockPosx.toLong();
            if (this.f_76225420.containsKey(lx)) {
                return false;
            }

            if (++this.f_87512580 >= 5) {
                return false;
            }

            BlockPos blockPos2;
            if (this.f_58511599 == C_99937716.MEETING) {
                BlockPos.Mutable mutable = new BlockPos.Mutable(blockPosx);
                this.m_29103573(serverWorld, mutable);
                mutable.move(Direction.UP);
                blockPos2 = mutable;
            } else {
                blockPos2 = blockPosx;
            }

            BlockPos blockPos4 = new BlockPos(pathFinderMobEntity);
            BlockPos[] blockPoss = new BlockPos[]{
                blockPos4.north(),
                blockPos4.south(),
                blockPos4.west(),
                blockPos4.east(),
                blockPos4.up().north(),
                blockPos4.up().south(),
                blockPos4.up().west(),
                blockPos4.up().east(),
                blockPos4.down(),
                blockPos4.up(2)
            };

            for (BlockPos blockPos5 : blockPoss) {
                if (blockPos5.equals(blockPos2)) {
                    return true;
                }
            }

            Path path = pathFinderMobEntity.getNavigation().findPath(blockPos2);
            boolean bl = path != null && path.m_29569285(blockPos2);
            if (!bl) {
                this.f_76225420.put(lx, this.f_24523540 + 40L);
            }

            return bl;
        };
        Optional<BlockPos> optional = c_94545702.m_07256638(this.f_58511599.m_07288650(), predicate, new BlockPos(pathFinderMobEntity), 48);
        if (optional.isPresent()) {
            BlockPos blockPos = optional.get();
            pathFinderMobEntity.m_14073201().m_67864849(this.f_77236247, C_64984079.m_49106864(serverWorld.getDimension().getType(), blockPos));
            C_58640458.m_13188001(serverWorld, blockPos);
        } else if (this.f_87512580 < 5) {
            this.f_76225420.long2LongEntrySet().removeIf(entry -> entry.getLongValue() < this.f_24523540);
        }
    }

    private void m_29103573(ServerWorld serverWorld, BlockPos.Mutable mutable) {
        do {
            mutable.move(Direction.DOWN);
        } while (serverWorld.getBlockState(mutable).getCollisionShape(serverWorld, mutable).isEmpty() && mutable.getY() > 0);
    }
}

