package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Arrays;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public class C_8521533 extends C_3449060<C_8521533.C_4131327> {
    private static final Direction[] f_6416282 = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
    private final LongSet f_2742211 = new LongOpenHashSet();
    private final LongSet f_4718051 = new LongOpenHashSet();
    private final LongSet f_6066136 = new LongOpenHashSet();
    private final LongSet f_9323713 = new LongOpenHashSet();
    private volatile boolean f_4123189;

    protected C_8521533(C_4983465 c_4983465) {
        super(LightType.SKY, c_4983465, new C_8521533.C_4131327(new Long2ObjectOpenHashMap<>(), new Long2IntOpenHashMap(), Integer.MAX_VALUE));
    }

    @Override
    protected int m_6791745(long l) {
        long m = BlockPos.blockToSectionPos(l);
        int i = BlockPos.parseY(m);
        C_8521533.C_4131327 c_4131327 = this.f_9706553;
        int j = c_4131327.f_2772953.get(BlockPos.m_7559758(m));
        if (j != c_4131327.f_0437734 && i < j) {
            ChunkNibbleStorage chunkNibbleStorage = this.m_7462231(c_4131327, m);
            if (chunkNibbleStorage == null) {
                l = BlockPos.m_4079177(l);

                while (chunkNibbleStorage == null) {
                    m = BlockPos.offset(m, 0, 16, 0);
                    i += 16;
                    if (i >= j) {
                        return 15;
                    }

                    l = BlockPos.offset(l, 0, 16, 0);
                    chunkNibbleStorage = this.m_7462231(c_4131327, m);
                }
            }

            return chunkNibbleStorage.get(BlockPos.parseX(l) & 15, BlockPos.parseY(l) & 15, BlockPos.parseZ(l) & 15);
        } else {
            return 15;
        }
    }

    @Override
    protected void m_2041058(long l) {
        int i = BlockPos.parseY(l);
        if (this.f_5915417.f_0437734 > i) {
            this.f_5915417.f_0437734 = i;
            this.f_5915417.f_2772953.defaultReturnValue(this.f_5915417.f_0437734);
        }

        long m = BlockPos.m_7559758(l);
        int j = this.f_5915417.f_2772953.get(m);
        if (j < i + 16) {
            this.f_5915417.f_2772953.put(m, i + 16);
            if (!this.f_9323713.contains(m)) {
                this.f_4718051.add(l);
                this.f_6066136.remove(l);
                if (j > this.f_5915417.f_0437734) {
                    long n = BlockPos.toLong(BlockPos.parseX(l), j - 16, BlockPos.parseZ(l));
                    this.f_4718051.remove(n);
                    this.f_6066136.add(n);
                }

                this.m_3277576();
            }
        }
    }

    private void m_3277576() {
        this.f_4123189 = !this.f_4718051.isEmpty() || !this.f_6066136.isEmpty();
    }

    @Override
    protected void m_0067968(long l) {
        long m = BlockPos.m_7559758(l);
        boolean bl = this.f_9323713.contains(m);
        if (!bl) {
            this.f_6066136.add(l);
            this.f_4718051.remove(l);
        }

        int i = BlockPos.parseY(l);
        if (this.f_5915417.f_2772953.get(m) == i + 16) {
            long n;
            for (n = l; !this.m_3820382(n) && this.m_8582307(i); n = BlockPos.offset(n, 0, -16, 0)) {
                i -= 16;
            }

            if (this.m_3820382(n)) {
                this.f_5915417.f_2772953.put(m, i + 16);
                if (!bl) {
                    this.f_4718051.add(n);
                    this.f_6066136.remove(n);
                }
            } else {
                this.f_5915417.f_2772953.remove(m);
            }
        }

        if (!bl) {
            this.m_3277576();
        }
    }

    @Override
    protected void m_0459065(long l, boolean bl) {
        if (bl && this.f_9323713.add(l)) {
            int i = this.f_5915417.f_2772953.get(l);
            if (i != this.f_5915417.f_0437734) {
                long m = BlockPos.offset(l, 0, i - 16, 0);
                this.f_6066136.add(m);
                this.f_4718051.remove(m);
                this.m_3277576();
            }
        } else if (!bl && this.f_9323713.remove(l)) {
            int j = this.f_5915417.f_2772953.get(l);
            if (j != this.f_5915417.f_0437734) {
                long n = BlockPos.offset(l, 0, j - 16, 0);
                this.f_4718051.add(n);
                this.f_6066136.remove(n);
                this.m_3277576();
            }
        }
    }

    @Override
    protected boolean m_9258922() {
        return super.m_9258922() || this.f_4123189;
    }

    @Override
    protected void m_3559157(C_9800569<C_8521533.C_4131327, ?> c_9800569, boolean bl, boolean bl2) {
        super.m_3559157(c_9800569, bl, bl2);
        if (bl) {
            if (!this.f_4718051.isEmpty()) {
                for (long l : this.f_4718051) {
                    int i = this.m_3448744(l);
                    if (i != 2 && !this.f_6066136.contains(l) && this.f_2742211.add(l)) {
                        if (i == 1) {
                            this.m_0543054(c_9800569, l);
                            if (this.f_0061134.add(l)) {
                                this.f_5915417.m_6427069(l);
                            }

                            Arrays.fill(this.m_3117414(l, true).getData(), (byte)-1);
                            int j = BlockPos.parseX(l);
                            int k = BlockPos.parseY(l);
                            int m = BlockPos.parseZ(l);

                            for (Direction direction : f_6416282) {
                                long n = BlockPos.offset(l, direction.getOffsetX() * 16, direction.getOffsetY() * 16, direction.getOffsetZ() * 16);
                                if ((this.f_6066136.contains(n) || !this.f_2742211.contains(n) && !this.f_4718051.contains(n)) && this.m_3820382(n)) {
                                    for (int o = 0; o < 16; o++) {
                                        for (int p = 0; p < 16; p++) {
                                            long q;
                                            long r;
                                            switch (direction) {
                                                case NORTH:
                                                    q = BlockPos.toLong(j + o, k + p, m);
                                                    r = BlockPos.toLong(j + o, k + p, m - 1);
                                                    break;
                                                case SOUTH:
                                                    q = BlockPos.toLong(j + o, k + p, m + 16 - 1);
                                                    r = BlockPos.toLong(j + o, k + p, m + 16);
                                                    break;
                                                case WEST:
                                                    q = BlockPos.toLong(j, k + o, m + p);
                                                    r = BlockPos.toLong(j - 1, k + o, m + p);
                                                    break;
                                                default:
                                                    q = BlockPos.toLong(j + 16 - 1, k + o, m + p);
                                                    r = BlockPos.toLong(j + 16, k + o, m + p);
                                            }

                                            c_9800569.m_2385119(q, r, c_9800569.m_4438850(q, r, 0), true);
                                        }
                                    }
                                }
                            }

                            for (int y = 0; y < 16; y++) {
                                for (int z = 0; z < 16; z++) {
                                    long ab = BlockPos.offset(l, y, 0, z);
                                    long bb = BlockPos.offset(l, y, -1, z);
                                    c_9800569.m_2385119(ab, bb, c_9800569.m_4438850(ab, bb, 0), true);
                                }
                            }
                        } else {
                            for (int cb = 0; cb < 16; cb++) {
                                for (int db = 0; db < 16; db++) {
                                    long eb = BlockPos.offset(l, cb, 15, db);
                                    c_9800569.m_2385119(-1L, eb, 0, true);
                                }
                            }
                        }
                    }
                }
            }

            this.f_4718051.clear();
            if (!this.f_6066136.isEmpty()) {
                for (long fb : this.f_6066136) {
                    if (this.f_2742211.remove(fb) && this.m_3820382(fb)) {
                        for (int gb = 0; gb < 16; gb++) {
                            for (int hb = 0; hb < 16; hb++) {
                                long ib = BlockPos.offset(fb, gb, 15, hb);
                                c_9800569.m_2385119(-1L, ib, 15, false);
                            }
                        }
                    }
                }
            }

            this.f_6066136.clear();
            this.f_4123189 = false;
        }
    }

    protected boolean m_8582307(int i) {
        return i >= this.f_5915417.f_0437734;
    }

    protected boolean m_2118499(long l) {
        int i = BlockPos.parseY(l);
        if ((i & 15) != 15) {
            return false;
        }

        long m = BlockPos.blockToSectionPos(l);
        long n = BlockPos.m_7559758(m);
        if (this.f_9323713.contains(n)) {
            return false;
        }

        int j = this.f_5915417.f_2772953.get(n);
        return j == i + 16;
    }

    protected boolean m_5284104(long l) {
        long m = BlockPos.m_7559758(l);
        int i = this.f_5915417.f_2772953.get(m);
        return i == this.f_5915417.f_0437734 || BlockPos.parseY(l) >= i;
    }

    protected boolean m_8493149(long l) {
        long m = BlockPos.m_7559758(l);
        return this.f_9323713.contains(m);
    }

    public static final class C_4131327 extends C_3403949<C_8521533.C_4131327> {
        private int f_0437734;
        private final Long2IntOpenHashMap f_2772953;

        public C_4131327(Long2ObjectOpenHashMap<ChunkNibbleStorage> long2ObjectOpenHashMap, Long2IntOpenHashMap long2IntOpenHashMap, int i) {
            super(long2ObjectOpenHashMap);
            this.f_2772953 = long2IntOpenHashMap;
            long2IntOpenHashMap.defaultReturnValue(i);
            this.f_0437734 = i;
        }

        public C_8521533.C_4131327 m_1385441() {
            return new C_8521533.C_4131327(this.f_8623067.clone(), this.f_2772953.clone(), this.f_0437734);
        }
    }
}

