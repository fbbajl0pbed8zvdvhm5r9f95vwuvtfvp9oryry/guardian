package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.SectionPos;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public final class C_2127940 extends C_9800569<C_8521533.C_4131327, C_8521533> {
    private static final Direction[] f_9423295 = Direction.values();
    private static final Direction[] f_8812093 = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};

    public C_2127940(C_4983465 c_4983465) {
        super(c_4983465, LightType.SKY, new C_8521533(c_4983465));
    }

    @Override
    protected int m_4438850(long l, long m, int i) {
        if (m == Long.MAX_VALUE) {
            return 15;
        }

        if (l == Long.MAX_VALUE) {
            if (!this.f_5839032.m_2118499(m)) {
                return 15;
            }

            i = 0;
        }

        if (i >= 15) {
            return i;
        }

        int j = this.m_6016370(l, m);
        boolean bl = l == Long.MAX_VALUE
            || BlockPos.parseX(l) == BlockPos.parseX(m) && BlockPos.parseZ(l) == BlockPos.parseZ(m) && BlockPos.parseY(l) > BlockPos.parseY(m);
        return bl && i == 0 && j == 0 ? 0 : i + Math.max(1, j);
    }

    @Override
    protected void m_9412711(long l, int i, boolean bl) {
        long m = SectionPos.blockToSectionPos(l);
        int j = BlockPos.parseY(l);
        int k = SectionPos.blockToLocalCoord(j);
        int n = SectionPos.blockToSectionCoord(j);
        int o;
        if (k != 0) {
            o = 0;
        } else {
            int p = 0;

            while (!this.f_5839032.m_3820382(SectionPos.offset(m, 0, -p - 1, 0)) && this.f_5839032.m_8582307(n - p - 1)) {
                p++;
            }

            o = p;
        }

        long r = BlockPos.offset(l, 0, -1 - o * 16, 0);
        long s = SectionPos.blockToSectionPos(r);
        if (m == s || this.f_5839032.m_3820382(s)) {
            this.m_5889221(l, r, i, bl);
        }

        long t = BlockPos.offset(l, Direction.UP);
        long u = SectionPos.blockToSectionPos(t);
        if (m == u || this.f_5839032.m_3820382(u)) {
            this.m_5889221(l, t, i, bl);
        }

        for (Direction direction : f_8812093) {
            int v = 0;

            do {
                long w = BlockPos.offset(l, direction.getOffsetX(), -v, direction.getOffsetZ());
                long x = SectionPos.blockToSectionPos(w);
                if (m == x) {
                    this.m_5889221(l, w, i, bl);
                    break;
                }

                if (this.f_5839032.m_3820382(x)) {
                    this.m_5889221(l, w, i, bl);
                }
            } while (++v < o * 16);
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

        for (Direction direction : f_9423295) {
            long o = BlockPos.offset(l, direction);
            long p = SectionPos.blockToSectionPos(o);
            ChunkNibbleStorage chunkNibbleStorage2;
            if (n == p) {
                chunkNibbleStorage2 = chunkNibbleStorage;
            } else {
                chunkNibbleStorage2 = this.f_5839032.m_3117414(p, true);
            }

            if (chunkNibbleStorage2 != null) {
                if (o != m) {
                    int q = this.m_4438850(o, l, this.m_6147041(chunkNibbleStorage2, o));
                    if (j > q) {
                        j = q;
                    }

                    if (j == 0) {
                        return j;
                    }
                }
            } else if (direction != Direction.DOWN) {
                for (o = BlockPos.m_4079177(o); !this.f_5839032.m_3820382(p) && !this.f_5839032.m_5284104(p); o = BlockPos.offset(o, 0, 16, 0)) {
                    p = SectionPos.offset(p, Direction.UP);
                }

                ChunkNibbleStorage chunkNibbleStorage4 = this.f_5839032.m_3117414(p, true);
                if (o != m) {
                    int r;
                    if (chunkNibbleStorage4 != null) {
                        r = this.m_4438850(o, l, this.m_6147041(chunkNibbleStorage4, o));
                    } else {
                        r = this.f_5839032.m_8493149(p) ? 15 : 0;
                    }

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
    protected void m_6587250(long l) {
        this.f_5839032.m_7860037();
        long m = SectionPos.blockToSectionPos(l);
        if (this.f_5839032.m_3820382(m)) {
            super.m_6587250(l);
        } else {
            for (l = BlockPos.m_4079177(l); !this.f_5839032.m_3820382(m) && !this.f_5839032.m_5284104(m); l = BlockPos.offset(l, 0, 16, 0)) {
                m = SectionPos.offset(m, Direction.UP);
            }

            if (this.f_5839032.m_3820382(m)) {
                super.m_6587250(l);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String m_2119320(long l) {
        return super.m_2119320(l) + (this.f_5839032.m_5284104(l) ? "*" : "");
    }
}

