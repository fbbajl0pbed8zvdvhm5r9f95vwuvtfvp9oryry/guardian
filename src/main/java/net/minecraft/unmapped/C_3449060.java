package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public abstract class C_3449060<M extends C_3403949<M>> extends C_1126235 {
    protected static final ChunkNibbleStorage f_0702169 = new ChunkNibbleStorage();
    private static final Direction[] f_6595986 = Direction.values();
    private final LightType f_3603647;
    private final C_4983465 f_4291591;
    protected final LongSet f_2338555 = new LongOpenHashSet();
    protected final LongSet f_8410944 = new LongOpenHashSet();
    protected final LongSet f_1273529 = new LongOpenHashSet();
    protected volatile M f_9706553;
    protected final M f_5915417;
    protected final LongSet f_0061134 = new LongOpenHashSet();
    protected final LongSet f_1827837 = new LongOpenHashSet();
    protected final Long2ObjectMap<ChunkNibbleStorage> f_2927387 = new Long2ObjectOpenHashMap<>();
    private final LongSet f_4782633 = new LongOpenHashSet();
    protected volatile boolean f_9334304;

    protected C_3449060(LightType lightType, C_4983465 c_4983465, M c_3403949) {
        super(3, 16, 256);
        this.f_3603647 = lightType;
        this.f_4291591 = c_4983465;
        this.f_5915417 = c_3403949;
        this.f_9706553 = c_3403949.m_1385441();
        this.f_9706553.m_6936621();
    }

    protected boolean m_3820382(long l) {
        return this.m_3117414(l, true) != null;
    }

    @Nullable
    protected ChunkNibbleStorage m_3117414(long l, boolean bl) {
        return this.m_7462231(bl ? this.f_5915417 : this.f_9706553, l);
    }

    @Nullable
    protected ChunkNibbleStorage m_7462231(M c_3403949, long l) {
        return c_3403949.m_5851222(l);
    }

    protected abstract int m_6791745(long l);

    protected int m_8863214(long l) {
        long m = BlockPos.blockToSectionPos(l);
        ChunkNibbleStorage chunkNibbleStorage = this.m_3117414(m, true);
        return chunkNibbleStorage.get(BlockPos.parseX(l) & 15, BlockPos.parseY(l) & 15, BlockPos.parseZ(l) & 15);
    }

    protected void m_8347844(long l, int i) {
        long m = BlockPos.blockToSectionPos(l);
        if (this.f_0061134.add(m)) {
            this.f_5915417.m_6427069(m);
        }

        ChunkNibbleStorage chunkNibbleStorage = this.m_3117414(m, true);
        chunkNibbleStorage.set(BlockPos.parseX(l) & 15, BlockPos.parseY(l) & 15, BlockPos.parseZ(l) & 15, i);

        for (int j = -1; j <= 1; j++) {
            for (int k = -1; k <= 1; k++) {
                for (int n = -1; n <= 1; n++) {
                    this.f_1827837.add(BlockPos.blockToSectionPos(BlockPos.offset(l, k, n, j)));
                }
            }
        }
    }

    @Override
    protected boolean m_4295929(long l) {
        return l == -1L;
    }

    @Override
    protected void m_9412711(long l, int i, boolean bl) {
        for (int j = -1; j <= 1; j++) {
            for (int k = -1; k <= 1; k++) {
                for (int m = -1; m <= 1; m++) {
                    long n = BlockPos.offset(l, j * 16, k * 16, m * 16);
                    if (n != l) {
                        this.m_5889221(l, n, i, bl);
                    }
                }
            }
        }
    }

    @Override
    protected int m_4689243(long l, long m, int i) {
        int j = i;

        for (int k = -1; k <= 1; k++) {
            for (int n = -1; n <= 1; n++) {
                for (int o = -1; o <= 1; o++) {
                    long p = BlockPos.offset(l, k * 16, n * 16, o * 16);
                    if (p == l) {
                        p = -1L;
                    }

                    if (p != m) {
                        int q = this.m_4438850(p, l, this.m_3448744(p));
                        if (j > q) {
                            j = q;
                        }

                        if (j == 0) {
                            return j;
                        }
                    }
                }
            }
        }

        return j;
    }

    @Override
    protected int m_3448744(long l) {
        if (l == -1L) {
            return 2;
        } else if (this.f_2338555.contains(l)) {
            return 0;
        } else {
            return !this.f_4782633.contains(l) && this.f_5915417.m_8760665(l) ? 1 : 2;
        }
    }

    @Override
    protected int m_4438850(long l, long m, int i) {
        if (l == -1L) {
            if (this.f_8410944.contains(m)) {
                return 2;
            } else {
                return !this.f_2338555.contains(m) && !this.f_1273529.contains(m) ? 2 : 0;
            }
        } else {
            return i + 1;
        }
    }

    @Override
    protected void m_5647383(long l, int i) {
        int j = this.m_3448744(l);
        if (j != 0 && i == 0) {
            this.f_2338555.add(l);
            this.f_1273529.remove(l);
        }

        if (j == 0 && i != 0) {
            this.f_2338555.remove(l);
            this.f_8410944.remove(l);
        }

        if (j >= 2 && i != 2) {
            if (this.f_4782633.contains(l)) {
                this.f_4782633.remove(l);
            } else {
                this.f_5915417.m_6750394(l, this.m_1265063(l));
                this.f_0061134.add(l);
                this.m_2041058(l);

                for (int k = -1; k <= 1; k++) {
                    for (int m = -1; m <= 1; m++) {
                        for (int n = -1; n <= 1; n++) {
                            this.f_1827837.add(BlockPos.blockToSectionPos(BlockPos.offset(l, m * 16, n * 16, k * 16)));
                        }
                    }
                }
            }
        }

        if (j != 2 && i >= 2) {
            this.f_4782633.add(l);
        }

        this.f_9334304 = !this.f_4782633.isEmpty();
    }

    private ChunkNibbleStorage m_1265063(long l) {
        ChunkNibbleStorage chunkNibbleStorage = this.f_2927387.get(l);
        return chunkNibbleStorage != null ? chunkNibbleStorage : new ChunkNibbleStorage();
    }

    protected void m_0543054(C_9800569<?, ?> c_9800569, long l) {
        int i = BlockPos.parseX(l);
        int j = BlockPos.parseY(l);
        int k = BlockPos.parseZ(l);

        for (int m = 0; m < 16; m++) {
            for (int n = 0; n < 16; n++) {
                for (int o = 0; o < 16; o++) {
                    long p = BlockPos.toLong(i + m, j + n, k + o);
                    c_9800569.m_9837272(p);
                }
            }
        }
    }

    protected boolean m_9258922() {
        return this.f_9334304;
    }

    protected void m_3559157(C_9800569<M, ?> c_9800569, boolean bl, boolean bl2) {
        if (this.m_9258922() || !this.f_2927387.isEmpty()) {
            for (long l : this.f_4782633) {
                this.f_2927387.remove(l);
                this.m_0543054(c_9800569, l);
                this.f_5915417.m_7133398(l);
            }

            this.f_5915417.m_2618739();

            for (long m : this.f_4782633) {
                this.m_0067968(m);
            }

            this.f_4782633.clear();
            this.f_9334304 = false;

            for (Entry<ChunkNibbleStorage> entry : this.f_2927387.long2ObjectEntrySet()) {
                long n = entry.getLongKey();
                if (this.m_3820382(n)) {
                    ChunkNibbleStorage chunkNibbleStorage = entry.getValue();
                    if (this.f_5915417.m_5851222(n) != chunkNibbleStorage) {
                        this.m_0543054(c_9800569, n);
                        this.f_5915417.m_6750394(n, chunkNibbleStorage);
                        this.f_0061134.add(n);
                    }
                }
            }

            this.f_5915417.m_2618739();
            if (!bl2) {
                for (long o : this.f_2927387.keySet()) {
                    if (this.m_3820382(o)) {
                        int i = BlockPos.parseX(o);
                        int j = BlockPos.parseY(o);
                        int k = BlockPos.parseZ(o);

                        for (Direction direction : f_6595986) {
                            long p = BlockPos.offset(o, direction.getOffsetX() * 16, direction.getOffsetY() * 16, direction.getOffsetZ() * 16);
                            if (!this.f_2927387.containsKey(p) && this.m_3820382(p)) {
                                for (int q = 0; q < 16; q++) {
                                    for (int r = 0; r < 16; r++) {
                                        long s;
                                        long t;
                                        switch (direction) {
                                            case DOWN:
                                                s = BlockPos.toLong(i + r, j, k + q);
                                                t = BlockPos.toLong(i + r, j - 1, k + q);
                                                break;
                                            case UP:
                                                s = BlockPos.toLong(i + r, j + 16 - 1, k + q);
                                                t = BlockPos.toLong(i + r, j + 16, k + q);
                                                break;
                                            case NORTH:
                                                s = BlockPos.toLong(i + q, j + r, k);
                                                t = BlockPos.toLong(i + q, j + r, k - 1);
                                                break;
                                            case SOUTH:
                                                s = BlockPos.toLong(i + q, j + r, k + 16 - 1);
                                                t = BlockPos.toLong(i + q, j + r, k + 16);
                                                break;
                                            case WEST:
                                                s = BlockPos.toLong(i, j + q, k + r);
                                                t = BlockPos.toLong(i - 1, j + q, k + r);
                                                break;
                                            default:
                                                s = BlockPos.toLong(i + 16 - 1, j + q, k + r);
                                                t = BlockPos.toLong(i + 16, j + q, k + r);
                                        }

                                        c_9800569.m_2385119(s, t, c_9800569.m_4438850(s, t, c_9800569.m_3448744(s)), false);
                                        c_9800569.m_2385119(t, s, c_9800569.m_4438850(t, s, c_9800569.m_3448744(t)), false);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ObjectIterator<Entry<ChunkNibbleStorage>> objectIterator = this.f_2927387.long2ObjectEntrySet().iterator();

            while (objectIterator.hasNext()) {
                Entry<ChunkNibbleStorage> entry2 = objectIterator.next();
                long eb = entry2.getLongKey();
                if (this.m_3820382(eb)) {
                    objectIterator.remove();
                }
            }
        }
    }

    protected void m_2041058(long l) {
    }

    protected void m_0067968(long l) {
    }

    protected void m_0459065(long l, boolean bl) {
    }

    protected void m_1693006(long l, ChunkNibbleStorage chunkNibbleStorage) {
        this.f_2927387.put(l, chunkNibbleStorage);
    }

    protected void m_4302288(long l, boolean bl) {
        boolean bl2 = this.f_2338555.contains(l);
        if (!bl2 && !bl) {
            this.f_1273529.add(l);
            this.m_2385119(-1L, l, 0, true);
        }

        if (bl2 && bl) {
            this.f_8410944.add(l);
            this.m_2385119(-1L, l, 2, false);
        }
    }

    protected void m_7860037() {
        if (this.m_4949222()) {
            this.m_1026112(Integer.MAX_VALUE);
        }
    }

    protected void m_6457911() {
        if (!this.f_0061134.isEmpty()) {
            M c_3403949 = this.f_5915417.m_1385441();
            c_3403949.m_6936621();
            this.f_9706553 = c_3403949;
            this.f_0061134.clear();
        }

        if (!this.f_1827837.isEmpty()) {
            LongIterator longIterator = this.f_1827837.iterator();

            while (longIterator.hasNext()) {
                long l = longIterator.nextLong();
                int i = BlockPos.parseX(l);
                int j = BlockPos.parseY(l);
                int k = BlockPos.parseZ(l);
                this.f_4291591.m_9405110(this.f_3603647, i >> 4, j >> 4, k >> 4);
            }

            this.f_1827837.clear();
        }
    }
}

