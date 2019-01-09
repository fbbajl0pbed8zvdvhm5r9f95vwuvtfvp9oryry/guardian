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

public abstract class C_60041178<M extends C_76216631<M>> extends C_33517948 {
    protected static final ChunkNibbleStorage f_42314034 = new ChunkNibbleStorage();
    private static final Direction[] f_71471792 = Direction.values();
    private final LightType f_20142994;
    private final C_23010493 f_79884423;
    protected final LongSet f_89740145 = new LongOpenHashSet();
    protected final LongSet f_61347802 = new LongOpenHashSet();
    protected final LongSet f_83883966 = new LongOpenHashSet();
    protected volatile M f_52368892;
    protected final M f_28246201;
    protected final LongSet f_29105889 = new LongOpenHashSet();
    protected final LongSet f_48905370 = new LongOpenHashSet();
    protected final Long2ObjectMap<ChunkNibbleStorage> f_69358116 = new Long2ObjectOpenHashMap<>();
    private final LongSet f_66525857 = new LongOpenHashSet();
    protected volatile boolean f_97194195;

    protected C_60041178(LightType lightType, C_23010493 c_23010493, M c_76216631) {
        super(3, 16, 256);
        this.f_20142994 = lightType;
        this.f_79884423 = c_23010493;
        this.f_28246201 = c_76216631;
        this.f_52368892 = c_76216631.m_91687485();
        this.f_52368892.m_69523126();
    }

    protected boolean m_01360377(long l) {
        return this.m_46496608(l, true) != null;
    }

    @Nullable
    protected ChunkNibbleStorage m_46496608(long l, boolean bl) {
        return this.m_65011913(bl ? this.f_28246201 : this.f_52368892, l);
    }

    @Nullable
    protected ChunkNibbleStorage m_65011913(M c_76216631, long l) {
        return c_76216631.m_68975363(l);
    }

    protected abstract int m_76184289(long l);

    protected int m_20335006(long l) {
        long m = BlockPos.blockToSectionPos(l);
        ChunkNibbleStorage chunkNibbleStorage = this.m_46496608(m, true);
        return chunkNibbleStorage.get(BlockPos.parseX(l) & 15, BlockPos.parseY(l) & 15, BlockPos.parseZ(l) & 15);
    }

    protected void m_25490378(long l, int i) {
        long m = BlockPos.blockToSectionPos(l);
        if (this.f_29105889.add(m)) {
            this.f_28246201.m_75750604(m);
        }

        ChunkNibbleStorage chunkNibbleStorage = this.m_46496608(m, true);
        chunkNibbleStorage.set(BlockPos.parseX(l) & 15, BlockPos.parseY(l) & 15, BlockPos.parseZ(l) & 15, i);

        for (int j = -1; j <= 1; j++) {
            for (int k = -1; k <= 1; k++) {
                for (int n = -1; n <= 1; n++) {
                    this.f_48905370.add(BlockPos.blockToSectionPos(BlockPos.offset(l, k, n, j)));
                }
            }
        }
    }

    @Override
    protected boolean m_19391488(long l) {
        return l == -1L;
    }

    @Override
    protected void m_43800339(long l, int i, boolean bl) {
        for (int j = -1; j <= 1; j++) {
            for (int k = -1; k <= 1; k++) {
                for (int m = -1; m <= 1; m++) {
                    long n = BlockPos.offset(l, j * 16, k * 16, m * 16);
                    if (n != l) {
                        this.m_50680673(l, n, i, bl);
                    }
                }
            }
        }
    }

    @Override
    protected int m_96527090(long l, long m, int i) {
        int j = i;

        for (int k = -1; k <= 1; k++) {
            for (int n = -1; n <= 1; n++) {
                for (int o = -1; o <= 1; o++) {
                    long p = BlockPos.offset(l, k * 16, n * 16, o * 16);
                    if (p == l) {
                        p = -1L;
                    }

                    if (p != m) {
                        int q = this.m_16781641(p, l, this.m_46092813(p));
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
    protected int m_46092813(long l) {
        if (l == -1L) {
            return 2;
        } else if (this.f_89740145.contains(l)) {
            return 0;
        } else {
            return !this.f_66525857.contains(l) && this.f_28246201.m_68557027(l) ? 1 : 2;
        }
    }

    @Override
    protected int m_16781641(long l, long m, int i) {
        if (l == -1L) {
            if (this.f_61347802.contains(m)) {
                return 2;
            } else {
                return !this.f_89740145.contains(m) && !this.f_83883966.contains(m) ? 2 : 0;
            }
        } else {
            return i + 1;
        }
    }

    @Override
    protected void m_96468888(long l, int i) {
        int j = this.m_46092813(l);
        if (j != 0 && i == 0) {
            this.f_89740145.add(l);
            this.f_83883966.remove(l);
        }

        if (j == 0 && i != 0) {
            this.f_89740145.remove(l);
            this.f_61347802.remove(l);
        }

        if (j >= 2 && i != 2) {
            if (this.f_66525857.contains(l)) {
                this.f_66525857.remove(l);
            } else {
                this.f_28246201.m_75817580(l, this.m_14684386(l));
                this.f_29105889.add(l);
                this.m_85436281(l);

                for (int k = -1; k <= 1; k++) {
                    for (int m = -1; m <= 1; m++) {
                        for (int n = -1; n <= 1; n++) {
                            this.f_48905370.add(BlockPos.blockToSectionPos(BlockPos.offset(l, m * 16, n * 16, k * 16)));
                        }
                    }
                }
            }
        }

        if (j != 2 && i >= 2) {
            this.f_66525857.add(l);
        }

        this.f_97194195 = !this.f_66525857.isEmpty();
    }

    private ChunkNibbleStorage m_14684386(long l) {
        ChunkNibbleStorage chunkNibbleStorage = this.f_69358116.get(l);
        return chunkNibbleStorage != null ? chunkNibbleStorage : new ChunkNibbleStorage();
    }

    protected void m_35998296(C_71862855<?, ?> c_71862855, long l) {
        int i = BlockPos.parseX(l);
        int j = BlockPos.parseY(l);
        int k = BlockPos.parseZ(l);

        for (int m = 0; m < 16; m++) {
            for (int n = 0; n < 16; n++) {
                for (int o = 0; o < 16; o++) {
                    long p = BlockPos.toLong(i + m, j + n, k + o);
                    c_71862855.m_00965034(p);
                }
            }
        }
    }

    protected boolean m_21905523() {
        return this.f_97194195;
    }

    protected void m_73263358(C_71862855<M, ?> c_71862855, boolean bl, boolean bl2) {
        if (this.m_21905523() || !this.f_69358116.isEmpty()) {
            for (long l : this.f_66525857) {
                this.f_69358116.remove(l);
                this.m_35998296(c_71862855, l);
                this.f_28246201.m_11145470(l);
            }

            this.f_28246201.m_65215831();

            for (long m : this.f_66525857) {
                this.m_59011546(m);
            }

            this.f_66525857.clear();
            this.f_97194195 = false;

            for (Entry<ChunkNibbleStorage> entry : this.f_69358116.long2ObjectEntrySet()) {
                long n = entry.getLongKey();
                if (this.m_01360377(n)) {
                    ChunkNibbleStorage chunkNibbleStorage = entry.getValue();
                    if (this.f_28246201.m_68975363(n) != chunkNibbleStorage) {
                        this.m_35998296(c_71862855, n);
                        this.f_28246201.m_75817580(n, chunkNibbleStorage);
                        this.f_29105889.add(n);
                    }
                }
            }

            this.f_28246201.m_65215831();
            if (!bl2) {
                for (long o : this.f_69358116.keySet()) {
                    if (this.m_01360377(o)) {
                        int i = BlockPos.parseX(o);
                        int j = BlockPos.parseY(o);
                        int k = BlockPos.parseZ(o);

                        for (Direction direction : f_71471792) {
                            long p = BlockPos.offset(o, direction.getOffsetX() * 16, direction.getOffsetY() * 16, direction.getOffsetZ() * 16);
                            if (!this.f_69358116.containsKey(p) && this.m_01360377(p)) {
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

                                        c_71862855.m_47654842(s, t, c_71862855.m_16781641(s, t, c_71862855.m_46092813(s)), false);
                                        c_71862855.m_47654842(t, s, c_71862855.m_16781641(t, s, c_71862855.m_46092813(t)), false);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ObjectIterator<Entry<ChunkNibbleStorage>> objectIterator = this.f_69358116.long2ObjectEntrySet().iterator();

            while (objectIterator.hasNext()) {
                Entry<ChunkNibbleStorage> entry2 = objectIterator.next();
                long eb = entry2.getLongKey();
                if (this.m_01360377(eb)) {
                    objectIterator.remove();
                }
            }
        }
    }

    protected void m_85436281(long l) {
    }

    protected void m_59011546(long l) {
    }

    protected void m_11807919(long l, boolean bl) {
    }

    protected void m_71452856(long l, ChunkNibbleStorage chunkNibbleStorage) {
        this.f_69358116.put(l, chunkNibbleStorage);
    }

    protected void m_95147927(long l, boolean bl) {
        boolean bl2 = this.f_89740145.contains(l);
        if (!bl2 && !bl) {
            this.f_83883966.add(l);
            this.m_47654842(-1L, l, 0, true);
        }

        if (bl2 && bl) {
            this.f_61347802.add(l);
            this.m_47654842(-1L, l, 2, false);
        }
    }

    protected void m_12183393() {
        if (this.m_00935784()) {
            this.m_81276075(Integer.MAX_VALUE);
        }
    }

    protected void m_77810308() {
        if (!this.f_29105889.isEmpty()) {
            M c_76216631 = this.f_28246201.m_91687485();
            c_76216631.m_69523126();
            this.f_52368892 = c_76216631;
            this.f_29105889.clear();
        }

        if (!this.f_48905370.isEmpty()) {
            LongIterator longIterator = this.f_48905370.iterator();

            while (longIterator.hasNext()) {
                long l = longIterator.nextLong();
                int i = BlockPos.parseX(l);
                int j = BlockPos.parseY(l);
                int k = BlockPos.parseZ(l);
                this.f_79884423.m_52243058(this.f_20142994, i >> 4, j >> 4, k >> 4);
            }

            this.f_48905370.clear();
        }
    }
}

