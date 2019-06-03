package net.minecraft.unmapped;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.SectionPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public final class C_01720457 extends C_71862855<C_64609550.C_49127402, C_64609550> {
    private static final Direction[] f_26859322 = Direction.values();
    private final BlockPos.Mutable f_33417923 = new BlockPos.Mutable();

    public C_01720457(C_23010493 c_23010493) {
        super(c_23010493, LightType.BLOCK, new C_64609550(c_23010493));
    }

    private int m_53333502(long l) {
        int i = BlockPos.parseX(l);
        int j = BlockPos.parseY(l);
        int k = BlockPos.parseZ(l);
        BlockView blockView = this.f_44876715.m_16648713(i >> 4, k >> 4);
        return blockView != null ? blockView.getBlockLight(this.f_33417923.set(i, j, k)) : 0;
    }

    @Override
    protected int m_16781641(long l, long m, int i) {
        if (m == Long.MAX_VALUE) {
            return 15;
        }

        if (l == Long.MAX_VALUE) {
            return i + 15 - this.m_53333502(m);
        }

        if (i >= 15) {
            return i;
        }

        int j = Integer.signum(BlockPos.parseX(m) - BlockPos.parseX(l));
        int k = Integer.signum(BlockPos.parseY(m) - BlockPos.parseY(l));
        int n = Integer.signum(BlockPos.parseZ(m) - BlockPos.parseZ(l));
        Direction direction = Direction.m_03449521(j, k, n);
        if (direction == null) {
            return 15;
        }

        AtomicInteger atomicInteger = new AtomicInteger();
        BlockState blockState = this.m_91262735(m, atomicInteger);
        if (atomicInteger.get() >= 15) {
            return 15;
        }

        BlockState blockState2 = this.m_91262735(l, null);
        VoxelShape voxelShape = this.m_62763706(blockState2, l, direction);
        VoxelShape voxelShape2 = this.m_62763706(blockState, m, direction.getOpposite());
        return VoxelShapes.m_24017381(voxelShape, voxelShape2) ? 15 : i + Math.max(1, atomicInteger.get());
    }

    @Override
    protected void m_43800339(long l, int i, boolean bl) {
        long m = SectionPos.blockToSectionPos(l);

        for (Direction direction : f_26859322) {
            long n = BlockPos.offset(l, direction);
            long o = SectionPos.blockToSectionPos(n);
            if (m == o || this.f_09061425.m_01360377(o)) {
                this.m_50680673(l, n, i, bl);
            }
        }
    }

    @Override
    protected int m_96527090(long l, long m, int i) {
        int j = i;
        if (Long.MAX_VALUE != m) {
            int k = this.m_16781641(Long.MAX_VALUE, l, 0);
            if (j > k) {
                j = k;
            }

            if (j == 0) {
                return j;
            }
        }

        long n = SectionPos.blockToSectionPos(l);
        ChunkNibbleStorage chunkNibbleStorage = this.f_09061425.m_46496608(n, true);

        for (Direction direction : f_26859322) {
            long o = BlockPos.offset(l, direction);
            if (o != m) {
                long p = SectionPos.blockToSectionPos(o);
                ChunkNibbleStorage chunkNibbleStorage2;
                if (n == p) {
                    chunkNibbleStorage2 = chunkNibbleStorage;
                } else {
                    chunkNibbleStorage2 = this.f_09061425.m_46496608(p, true);
                }

                if (chunkNibbleStorage2 != null) {
                    int q = this.m_16781641(o, l, this.m_69599760(chunkNibbleStorage2, o));
                    if (j > q) {
                        j = q;
                    }

                    if (j == 0) {
                        return j;
                    }
                }
            }
        }

        return j;
    }

    @Override
    public void m_46881776(BlockPos blockPos, int i) {
        this.f_09061425.m_12183393();
        this.m_47654842(Long.MAX_VALUE, blockPos.toLong(), 15 - i, true);
    }
}

