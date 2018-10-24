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

public class C_48904445 extends C_60041178<C_48904445.C_64117059> {
    private static final Direction[] f_46472380 = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
    private final LongSet f_59309842 = new LongOpenHashSet();
    private final LongSet f_32982099 = new LongOpenHashSet();
    private final LongSet f_01209061 = new LongOpenHashSet();
    private final LongSet f_68976157 = new LongOpenHashSet();
    private volatile boolean f_58312095;

    protected C_48904445(C_23010493 c_23010493) {
        super(LightType.SKY, c_23010493, new C_48904445.C_64117059(new Long2ObjectOpenHashMap<>(), new Long2IntOpenHashMap(), Integer.MAX_VALUE));
    }

    @Override
    protected int m_76184289(long l) {
        long m = BlockPos.blockToSectionPos(l);
        int i = BlockPos.parseY(m);
        C_48904445.C_64117059 c_64117059 = this.f_52368892;
        int j = c_64117059.f_68260670.get(BlockPos.m_09104451(m));
        if (j != c_64117059.f_87594517 && i < j) {
            ChunkNibbleStorage chunkNibbleStorage = this.m_65011913(c_64117059, m);
            if (chunkNibbleStorage == null) {
                l = BlockPos.m_75178776(l);

                while (chunkNibbleStorage == null) {
                    m = BlockPos.offset(m, 0, 16, 0);
                    i += 16;
                    if (i >= j) {
                        return 15;
                    }

                    l = BlockPos.offset(l, 0, 16, 0);
                    chunkNibbleStorage = this.m_65011913(c_64117059, m);
                }
            }

            return chunkNibbleStorage.get(BlockPos.parseX(l) & 15, BlockPos.parseY(l) & 15, BlockPos.parseZ(l) & 15);
        } else {
            return 15;
        }
    }

    @Override
    protected void m_85436281(long l) {
        int i = BlockPos.parseY(l);
        if (this.f_28246201.f_87594517 > i) {
            this.f_28246201.f_87594517 = i;
            this.f_28246201.f_68260670.defaultReturnValue(this.f_28246201.f_87594517);
        }

        long m = BlockPos.m_09104451(l);
        int j = this.f_28246201.f_68260670.get(m);
        if (j < i + 16) {
            this.f_28246201.f_68260670.put(m, i + 16);
            if (!this.f_68976157.contains(m)) {
                this.f_32982099.add(l);
                this.f_01209061.remove(l);
                if (j > this.f_28246201.f_87594517) {
                    long n = BlockPos.toLong(BlockPos.parseX(l), j - 16, BlockPos.parseZ(l));
                    this.f_32982099.remove(n);
                    this.f_01209061.add(n);
                }

                this.m_29449197();
            }
        }
    }

    private void m_29449197() {
        this.f_58312095 = !this.f_32982099.isEmpty() || !this.f_01209061.isEmpty();
    }

    @Override
    protected void m_59011546(long l) {
        long m = BlockPos.m_09104451(l);
        boolean bl = this.f_68976157.contains(m);
        if (!bl) {
            this.f_01209061.add(l);
            this.f_32982099.remove(l);
        }

        int i = BlockPos.parseY(l);
        if (this.f_28246201.f_68260670.get(m) == i + 16) {
            long n;
            for (n = l; !this.m_01360377(n) && this.m_12749469(i); n = BlockPos.offset(n, 0, -16, 0)) {
                i -= 16;
            }

            if (this.m_01360377(n)) {
                this.f_28246201.f_68260670.put(m, i + 16);
                if (!bl) {
                    this.f_32982099.add(n);
                    this.f_01209061.remove(n);
                }
            } else {
                this.f_28246201.f_68260670.remove(m);
            }
        }

        if (!bl) {
            this.m_29449197();
        }
    }

    @Override
    protected void m_11807919(long l, boolean bl) {
        if (bl && this.f_68976157.add(l)) {
            int i = this.f_28246201.f_68260670.get(l);
            if (i != this.f_28246201.f_87594517) {
                long m = BlockPos.offset(l, 0, i - 16, 0);
                this.f_01209061.add(m);
                this.f_32982099.remove(m);
                this.m_29449197();
            }
        } else if (!bl && this.f_68976157.remove(l)) {
            int j = this.f_28246201.f_68260670.get(l);
            if (j != this.f_28246201.f_87594517) {
                long n = BlockPos.offset(l, 0, j - 16, 0);
                this.f_32982099.add(n);
                this.f_01209061.remove(n);
                this.m_29449197();
            }
        }
    }

    @Override
    protected boolean m_21905523() {
        return super.m_21905523() || this.f_58312095;
    }

    @Override
    protected void m_73263358(C_71862855<C_48904445.C_64117059, ?> c_71862855, boolean bl, boolean bl2) {
        super.m_73263358(c_71862855, bl, bl2);
        if (bl) {
            if (!this.f_32982099.isEmpty()) {
                for (long l : this.f_32982099) {
                    int i = this.m_46092813(l);
                    if (i != 2 && !this.f_01209061.contains(l) && this.f_59309842.add(l)) {
                        if (i == 1) {
                            this.m_35998296(c_71862855, l);
                            if (this.f_29105889.add(l)) {
                                this.f_28246201.m_75750604(l);
                            }

                            Arrays.fill(this.m_46496608(l, true).getData(), (byte)-1);
                            int j = BlockPos.parseX(l);
                            int k = BlockPos.parseY(l);
                            int m = BlockPos.parseZ(l);

                            for (Direction direction : f_46472380) {
                                long n = BlockPos.offset(l, direction.getOffsetX() * 16, direction.getOffsetY() * 16, direction.getOffsetZ() * 16);
                                if ((this.f_01209061.contains(n) || !this.f_59309842.contains(n) && !this.f_32982099.contains(n)) && this.m_01360377(n)) {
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

                                            c_71862855.m_47654842(q, r, c_71862855.m_16781641(q, r, 0), true);
                                        }
                                    }
                                }
                            }

                            for (int y = 0; y < 16; y++) {
                                for (int z = 0; z < 16; z++) {
                                    long ab = BlockPos.offset(l, y, 0, z);
                                    long bb = BlockPos.offset(l, y, -1, z);
                                    c_71862855.m_47654842(ab, bb, c_71862855.m_16781641(ab, bb, 0), true);
                                }
                            }
                        } else {
                            for (int cb = 0; cb < 16; cb++) {
                                for (int db = 0; db < 16; db++) {
                                    long eb = BlockPos.offset(l, cb, 15, db);
                                    c_71862855.m_47654842(-1L, eb, 0, true);
                                }
                            }
                        }
                    }
                }
            }

            this.f_32982099.clear();
            if (!this.f_01209061.isEmpty()) {
                for (long fb : this.f_01209061) {
                    if (this.f_59309842.remove(fb) && this.m_01360377(fb)) {
                        for (int gb = 0; gb < 16; gb++) {
                            for (int hb = 0; hb < 16; hb++) {
                                long ib = BlockPos.offset(fb, gb, 15, hb);
                                c_71862855.m_47654842(-1L, ib, 15, false);
                            }
                        }
                    }
                }
            }

            this.f_01209061.clear();
            this.f_58312095 = false;
        }
    }

    protected boolean m_12749469(int i) {
        return i >= this.f_28246201.f_87594517;
    }

    protected boolean m_37512503(long l) {
        int i = BlockPos.parseY(l);
        if ((i & 15) != 15) {
            return false;
        }

        long m = BlockPos.blockToSectionPos(l);
        long n = BlockPos.m_09104451(m);
        if (this.f_68976157.contains(n)) {
            return false;
        }

        int j = this.f_28246201.f_68260670.get(n);
        return j == i + 16;
    }

    protected boolean m_72335368(long l) {
        long m = BlockPos.m_09104451(l);
        int i = this.f_28246201.f_68260670.get(m);
        return i == this.f_28246201.f_87594517 || BlockPos.parseY(l) >= i;
    }

    protected boolean m_97771809(long l) {
        long m = BlockPos.m_09104451(l);
        return this.f_68976157.contains(m);
    }

    public static final class C_64117059 extends C_76216631<C_48904445.C_64117059> {
        private int f_87594517;
        private final Long2IntOpenHashMap f_68260670;

        public C_64117059(Long2ObjectOpenHashMap<ChunkNibbleStorage> long2ObjectOpenHashMap, Long2IntOpenHashMap long2IntOpenHashMap, int i) {
            super(long2ObjectOpenHashMap);
            this.f_68260670 = long2IntOpenHashMap;
            long2IntOpenHashMap.defaultReturnValue(i);
            this.f_87594517 = i;
        }

        public C_48904445.C_64117059 m_32165015() {
            return new C_48904445.C_64117059(this.f_12996179.clone(), this.f_68260670.clone(), this.f_87594517);
        }
    }
}

