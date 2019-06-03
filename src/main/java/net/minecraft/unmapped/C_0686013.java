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

public final class C_0686013 extends C_9800569<C_7132957.C_0119819, C_7132957> {
    private static final Direction[] f_4148195 = Direction.values();
    private final BlockPos.Mutable f_4613444 = new BlockPos.Mutable();

    public C_0686013(C_4983465 c_4983465) {
        super(c_4983465, LightType.BLOCK, new C_7132957(c_4983465));
    }

    private int m_7295551(long l) {
        int i = BlockPos.parseX(l);
        int j = BlockPos.parseY(l);
        int k = BlockPos.parseZ(l);
        BlockView blockView = this.f_8423823.m_6525570(i >> 4, k >> 4);
        return blockView != null ? blockView.getBlockLight(this.f_4613444.set(i, j, k)) : 0;
    }

    @Override
    protected int m_4438850(long l, long m, int i) {
        if (m == Long.MAX_VALUE) {
            return 15;
        }

        if (l == Long.MAX_VALUE) {
            return i + 15 - this.m_7295551(m);
        }

        if (i >= 15) {
            return i;
        }

        int j = Integer.signum(BlockPos.parseX(m) - BlockPos.parseX(l));
        int k = Integer.signum(BlockPos.parseY(m) - BlockPos.parseY(l));
        int n = Integer.signum(BlockPos.parseZ(m) - BlockPos.parseZ(l));
        Direction direction = Direction.m_1440102(j, k, n);
        if (direction == null) {
            return 15;
        }

        AtomicInteger atomicInteger = new AtomicInteger();
        BlockState blockState = this.m_5777066(m, atomicInteger);
        if (atomicInteger.get() >= 15) {
            return 15;
        }

        BlockState blockState2 = this.m_5777066(l, null);
        VoxelShape voxelShape = this.m_1284750(blockState2, l, direction);
        VoxelShape voxelShape2 = this.m_1284750(blockState, m, direction.getOpposite());
        return VoxelShapes.m_0958666(voxelShape, voxelShape2) ? 15 : i + Math.max(1, atomicInteger.get());
    }

    @Override
    protected void m_9412711(long l, int i, boolean bl) {
        long m = SectionPos.blockToSectionPos(l);

        for (Direction direction : f_4148195) {
            long n = BlockPos.offset(l, direction);
            long o = SectionPos.blockToSectionPos(n);
            if (m == o || this.f_5839032.m_3820382(o)) {
                this.m_5889221(l, n, i, bl);
            }
        }
    }

    @Override
    protected int m_4689243(long l, long m, int i) {
        int j = i;
        if (Long.MAX_VALUE != m) {
            int k = this.m_4438850(Long.MAX_VALUE, l, 0);
            if (j > k) {
                j = k;
            }

            if (j == 0) {
                return j;
            }
        }

        long n = SectionPos.blockToSectionPos(l);
        ChunkNibbleStorage chunkNibbleStorage = this.f_5839032.m_3117414(n, true);

        for (Direction direction : f_4148195) {
            long o = BlockPos.offset(l, direction);
            if (o != m) {
                long p = SectionPos.blockToSectionPos(o);
                ChunkNibbleStorage chunkNibbleStorage2;
                if (n == p) {
                    chunkNibbleStorage2 = chunkNibbleStorage;
                } else {
                    chunkNibbleStorage2 = this.f_5839032.m_3117414(p, true);
                }

                if (chunkNibbleStorage2 != null) {
                    int q = this.m_4438850(o, l, this.m_6147041(chunkNibbleStorage2, o));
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
    public void m_2866815(BlockPos blockPos, int i) {
        this.f_5839032.m_7860037();
        this.m_2385119(Long.MAX_VALUE, blockPos.toLong(), 15 - i, true);
    }
}

