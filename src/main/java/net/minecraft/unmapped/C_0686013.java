package net.minecraft.unmapped;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public final class C_0686013 extends C_9800569<C_7132957.C_0119819, C_7132957> {
    private static final Direction[] f_4148195 = Direction.values();

    public C_0686013(C_4983465 c_4983465) {
        super(c_4983465, LightType.BLOCK, new C_7132957(c_4983465));
    }

    private int m_7295551(long l) {
        int i = BlockPos.parseX(l);
        int j = BlockPos.parseY(l);
        int k = BlockPos.parseZ(l);
        BlockView blockView = this.f_8423823.m_6525570(i >> 4, k >> 4);
        return blockView != null ? blockView.getBlockLight(i, j, k) : 0;
    }

    @Override
    protected int m_4438850(long l, long m, int i) {
        if (m == -1L) {
            return 15;
        }

        if (l == -1L) {
            return i + 15 - this.m_7295551(m);
        }

        if (i >= 15) {
            return i;
        }

        int j = this.m_8502256(m);
        return i + Math.max(1, j);
    }

    @Override
    protected void m_9412711(long l, int i, boolean bl) {
        long m = BlockPos.blockToSectionPos(l);

        for (Direction direction : f_4148195) {
            long n = BlockPos.offset(l, direction);
            long o = BlockPos.blockToSectionPos(n);
            if (m == o || this.f_5839032.m_3820382(o)) {
                this.m_5889221(l, n, i, bl);
            }
        }
    }

    @Override
    protected int m_4689243(long l, long m, int i) {
        int j = i;
        if (-1L != m) {
            int k = this.m_4438850(-1L, l, 0);
            if (j > k) {
                j = k;
            }

            if (j == 0) {
                return j;
            }
        }

        long n = BlockPos.blockToSectionPos(l);
        int o = Math.max(1, this.m_8502256(l));
        ChunkNibbleStorage chunkNibbleStorage = this.f_5839032.m_3117414(n, true);

        for (Direction direction : f_4148195) {
            long p = BlockPos.offset(l, direction);
            if (p != m) {
                long q = BlockPos.blockToSectionPos(p);
                ChunkNibbleStorage chunkNibbleStorage2;
                if (n == q) {
                    chunkNibbleStorage2 = chunkNibbleStorage;
                } else {
                    chunkNibbleStorage2 = this.f_5839032.m_3117414(q, true);
                }

                if (chunkNibbleStorage2 != null) {
                    int r = this.m_6147041(chunkNibbleStorage2, p) + o;
                    if (j > r) {
                        j = r;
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
        this.m_2385119(-1L, blockPos.toLong(), 15 - i, true);
    }
}

