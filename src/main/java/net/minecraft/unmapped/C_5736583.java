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

public class C_5736583 extends C_2956943<PathFinderMobEntity> {
    private final C_4402181 f_6188286;
    private final C_9625670<C_9000156> f_2135475;
    private final boolean f_0590011;
    private long f_4060855;
    private final Long2LongMap f_5555140 = new Long2LongOpenHashMap();
    private int f_4042334;

    public C_5736583(C_4402181 c_4402181, C_9625670<C_9000156> c_9625670, boolean bl) {
        super(ImmutableMap.of(c_9625670, C_6869777.f_9124570));
        this.f_6188286 = c_4402181;
        this.f_2135475 = c_9625670;
        this.f_0590011 = bl;
    }

    protected boolean m_0488171(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity) {
        return this.f_0590011 && pathFinderMobEntity.isBaby() ? false : serverWorld.getTime() - this.f_4060855 >= 20L;
    }

    protected void m_2832564(ServerWorld serverWorld, PathFinderMobEntity pathFinderMobEntity, long l) {
        this.f_4042334 = 0;
        this.f_4060855 = serverWorld.getTime() + serverWorld.getRandom().nextInt(20);
        C_6863048 c_6863048 = serverWorld.m_4612032();
        Predicate<BlockPos> predicate = blockPosx -> {
            long lx = blockPosx.toLong();
            if (this.f_5555140.containsKey(lx)) {
                return false;
            }

            if (++this.f_4042334 >= 5) {
                return false;
            }

            BlockPos blockPos2;
            if (this.f_6188286 == C_4402181.f_3899472) {
                BlockPos.Mutable mutable = new BlockPos.Mutable(blockPosx);
                this.m_4357051(serverWorld, mutable);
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
            boolean bl = path != null && path.m_7154564(blockPos2);
            if (!bl) {
                this.f_5555140.put(lx, this.f_4060855 + 40L);
            }

            return bl;
        };
        Optional<BlockPos> optional = c_6863048.m_7820412(this.f_6188286.m_8988515(), predicate, new BlockPos(pathFinderMobEntity), 48);
        if (optional.isPresent()) {
            BlockPos blockPos = optional.get();
            pathFinderMobEntity.m_2916169().m_4814735(this.f_2135475, C_9000156.m_3340575(serverWorld.getDimension().getType(), blockPos));
            C_2992739.m_7828356(serverWorld, blockPos);
        } else if (this.f_4042334 < 5) {
            this.f_5555140.long2LongEntrySet().removeIf(entry -> entry.getLongValue() < this.f_4060855);
        }
    }

    private void m_4357051(ServerWorld serverWorld, BlockPos.Mutable mutable) {
        do {
            mutable.move(Direction.DOWN);
        } while (serverWorld.getBlockState(mutable).getCollisionShape(serverWorld, mutable).isEmpty() && mutable.getY() > 0);
    }
}

