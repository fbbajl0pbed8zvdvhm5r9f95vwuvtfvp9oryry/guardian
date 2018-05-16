package net.minecraft.world.gen.chunk;

import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue;
import it.unimi.dsi.fastutil.ints.IntPriorityQueue;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.ModifiableWorld;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class ChunkLighting implements Lighting {
    private static final Logger LOGGER = LogManager.getLogger();
    private final IntPriorityQueue queue = new IntArrayFIFOQueue(786);
    private static final Direction[] DIRECTIONS = Direction.values();
    private Object2IntMap<BlockState> f_87565343 = new Object2IntOpenHashMap<>();

    public int getLight(WorldView worldView, BlockPos blockPos) {
        return worldView.getLight(this.getType(), blockPos);
    }

    public void setLight(ModifiableWorld modifiableWorld, BlockPos blockPos, int i) {
        modifiableWorld.setLight(this.getType(), blockPos, i);
    }

    protected int getBlockOpacity(BlockView blockView, BlockPos blockPos) {
        return this.f_87565343.computeIfAbsent(blockView.getBlockState(blockPos), blockState -> blockState.getOpacity(blockView, blockPos));
    }

    protected int getBlockLight(BlockView blockView, BlockPos blockPos) {
        return blockView.getBlockState(blockPos).getLight();
    }

    private int m_06185783(@Nullable Direction direction, int i, int j, int k, int l) {
        int m = 7;
        if (direction != null) {
            m = direction.ordinal();
        }

        return m << 24 | i << 18 | j << 10 | k << 4 | l << 0;
    }

    private int m_57843614(int i) {
        return i >> 18 & 63;
    }

    private int m_94704590(int i) {
        return i >> 10 & 0xFF;
    }

    private int m_72618325(int i) {
        return i >> 4 & 63;
    }

    private int m_77681212(int i) {
        return i >> 0 & 15;
    }

    @Nullable
    private Direction m_36836128(int i) {
        int j = i >> 24 & 7;
        return j == 7 ? null : Direction.values()[i >> 24 & 7];
    }

    protected void m_61059285(WorldAccess worldAccess, ChunkPos chunkPos) {
        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

        try {
            while (!this.queue.isEmpty()) {
                int i = this.queue.dequeueInt();
                int j = this.m_77681212(i);
                int k = this.m_57843614(i) - 16;
                int l = this.m_94704590(i);
                int m = this.m_72618325(i) - 16;
                Direction direction = this.m_36836128(i);

                for (Direction direction2 : DIRECTIONS) {
                    if (direction2 != direction) {
                        int n = k + direction2.getOffsetX();
                        int o = l + direction2.getOffsetY();
                        int p = m + direction2.getOffsetZ();
                        if (o <= 255 && o >= 0) {
                            pooledMutable.set(n + chunkPos.getMinBlockPosX(), o, p + chunkPos.getMinBlockPosZ());
                            int q = this.getBlockOpacity(worldAccess, pooledMutable);
                            int r = j - Math.max(q, 1);
                            if (r > 0 && r > this.getLight(worldAccess, pooledMutable)) {
                                this.setLight(worldAccess, pooledMutable, r);
                                this.m_90177824(chunkPos, pooledMutable, r);
                            }
                        }
                    }
                }
            }
        } finally {
            pooledMutable.release();
        }
    }

    protected void m_07132541(ChunkPos chunkPos, int i, int j, int k, int l) {
        int m = i - chunkPos.getMinBlockPosX() + 16;
        int n = k - chunkPos.getMinBlockPosZ() + 16;
        this.queue.enqueue(this.m_06185783(null, m, j, n, l));
    }

    protected void m_90177824(ChunkPos chunkPos, BlockPos blockPos, int i) {
        this.m_07132541(chunkPos, blockPos.getX(), blockPos.getY(), blockPos.getZ(), i);
    }
}

