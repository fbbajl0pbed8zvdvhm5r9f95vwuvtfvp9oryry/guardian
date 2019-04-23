package net.minecraft.world.chunk.light;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Arrays;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleArray;
import net.minecraft.world.chunk.ChunkProvider;
import net.minecraft.world.chunk.ColumnChunkNibbleArray;
import net.minecraft.world.chunk.WorldNibbleStorage;

public class SkyLightStorage extends LightStorage<SkyLightStorage.Data> {
    private static final Direction[] DIRECTIONS_SKYLIGHT = new Direction[]{
        Direction.field_11043, Direction.field_11035, Direction.field_11039, Direction.field_11034
    };
    private final LongSet field_15820 = new LongOpenHashSet();
    private final LongSet field_15815 = new LongOpenHashSet();
    private final LongSet field_15816 = new LongOpenHashSet();
    private final LongSet field_15817 = new LongOpenHashSet();
    private volatile boolean hasSkyLightUpdates;

    protected SkyLightStorage(ChunkProvider chunkProvider) {
        super(LightType.field_9284, chunkProvider, new SkyLightStorage.Data(new Long2ObjectOpenHashMap<>(), new Long2IntOpenHashMap(), Integer.MAX_VALUE));
    }

    @Override
    protected int getLight(long l) {
        long m = ChunkSectionPos.toChunkLong(l);
        int i = ChunkSectionPos.unpackLongY(m);
        SkyLightStorage.Data data = this.dataStorageUncached;
        int j = data.heightMap.get(ChunkSectionPos.toLightStorageIndex(m));
        if (j != data.defaultHeight && i < j) {
            ChunkNibbleArray chunkNibbleArray = this.getDataForChunk(data, m);
            if (chunkNibbleArray == null) {
                l = BlockPos.removeChunkSectionLocalY(l);

                while (chunkNibbleArray == null) {
                    m = ChunkSectionPos.offsetPacked(m, Direction.field_11036);
                    if (++i >= j) {
                        return 15;
                    }

                    l = BlockPos.add(l, 0, 16, 0);
                    chunkNibbleArray = this.getDataForChunk(data, m);
                }
            }

            return chunkNibbleArray.get(
                ChunkSectionPos.toLocalCoord(BlockPos.unpackLongX(l)),
                ChunkSectionPos.toLocalCoord(BlockPos.unpackLongY(l)),
                ChunkSectionPos.toLocalCoord(BlockPos.unpackLongZ(l))
            );
        } else {
            return 15;
        }
    }

    @Override
    protected void method_15523(long l) {
        int i = ChunkSectionPos.unpackLongY(l);
        if (this.dataStorage.defaultHeight > i) {
            this.dataStorage.defaultHeight = i;
            this.dataStorage.heightMap.defaultReturnValue(this.dataStorage.defaultHeight);
        }

        long m = ChunkSectionPos.toLightStorageIndex(l);
        int j = this.dataStorage.heightMap.get(m);
        if (j < i + 1) {
            this.dataStorage.heightMap.put(m, i + 1);
            if (this.field_15817.contains(m)) {
                this.field_15815.add(l);
                this.field_15816.remove(l);
                if (j > this.dataStorage.defaultHeight) {
                    long n = ChunkSectionPos.asLong(ChunkSectionPos.unpackLongX(l), j - 1, ChunkSectionPos.unpackLongZ(l));
                    this.field_15815.remove(n);
                    this.field_15816.add(n);
                }

                this.checkForUpdates();
            }
        }
    }

    private void checkForUpdates() {
        this.hasSkyLightUpdates = !this.field_15815.isEmpty() || !this.field_15816.isEmpty();
    }

    @Override
    protected void onChunkRemoved(long l) {
        long m = ChunkSectionPos.toLightStorageIndex(l);
        boolean bl = this.field_15817.contains(m);
        if (bl) {
            this.field_15816.add(l);
            this.field_15815.remove(l);
        }

        int i = ChunkSectionPos.unpackLongY(l);
        if (this.dataStorage.heightMap.get(m) == i + 1) {
            long n;
            for (n = l; !this.hasChunk(n) && this.isAboveMinimumHeight(i); n = ChunkSectionPos.offsetPacked(n, Direction.field_11033)) {
                i--;
            }

            if (this.hasChunk(n)) {
                this.dataStorage.heightMap.put(m, i + 1);
                if (bl) {
                    this.field_15815.add(n);
                    this.field_15816.remove(n);
                }
            } else {
                this.dataStorage.heightMap.remove(m);
            }
        }

        if (bl) {
            this.checkForUpdates();
        }
    }

    @Override
    protected void method_15535(long l, boolean bl) {
        if (bl && this.field_15817.add(l)) {
            int i = this.dataStorage.heightMap.get(l);
            if (i != this.dataStorage.defaultHeight) {
                long m = ChunkSectionPos.asLong(ChunkSectionPos.unpackLongX(l), i - 1, ChunkSectionPos.unpackLongZ(l));
                this.field_15815.add(m);
                this.field_15816.remove(m);
                this.checkForUpdates();
            }
        } else if (!bl && this.field_15817.remove(l)) {
            int j = this.dataStorage.heightMap.get(l);
            if (j != this.dataStorage.defaultHeight) {
                long n = ChunkSectionPos.asLong(ChunkSectionPos.unpackLongX(l), j - 1, ChunkSectionPos.unpackLongZ(l));
                this.field_15816.add(n);
                this.field_15815.remove(n);
                this.checkForUpdates();
            }
        }
    }

    @Override
    protected boolean hasLightUpdates() {
        return super.hasLightUpdates() || this.hasSkyLightUpdates;
    }

    @Override
    protected ChunkNibbleArray getDataForChunk(long l) {
        ChunkNibbleArray chunkNibbleArray = this.toUpdate.get(l);
        if (chunkNibbleArray != null) {
            return chunkNibbleArray;
        }

        if (!this.method_15566(l)) {
            return new ChunkNibbleArray();
        }

        long m = ChunkSectionPos.offsetPacked(l, Direction.field_11036);
        int i = this.dataStorage.heightMap.get(ChunkSectionPos.toLightStorageIndex(l));

        while (i != this.dataStorage.defaultHeight && ChunkSectionPos.unpackLongY(m) < i && !this.hasChunk(m)) {
            m = ChunkSectionPos.offsetPacked(m, Direction.field_11036);
        }

        ChunkNibbleArray chunkNibbleArray2 = this.dataStorage.getDataForChunk(m);
        if (chunkNibbleArray2 != null) {
            return new ChunkNibbleArray(new ColumnChunkNibbleArray(chunkNibbleArray2, 0).asByteArray());
        }

        if (this.field_15815.contains(ChunkSectionPos.asLong(ChunkSectionPos.unpackLongX(l), i - 1, ChunkSectionPos.unpackLongZ(l)))) {
            return new ChunkNibbleArray();
        }

        ChunkNibbleArray chunkNibbleArray3 = new ChunkNibbleArray();
        Arrays.fill(chunkNibbleArray3.asByteArray(), (byte)-1);
        return chunkNibbleArray3;
    }

    @Override
    protected void processUpdates(ChunkLightProvider<SkyLightStorage.Data, ?> chunkLightProvider, boolean bl, boolean bl2) {
        super.processUpdates(chunkLightProvider, bl, bl2);
        if (bl) {
            if (!this.field_15815.isEmpty()) {
                for (long l : this.field_15815) {
                    int i = this.getLevel(l);
                    if (i != 2 && !this.field_15816.contains(l) && this.field_15820.add(l)) {
                        if (i == 1) {
                            this.removeChunkData(chunkLightProvider, l);
                            if (this.field_15802.add(l)) {
                                this.dataStorage.cloneChunkData(l);
                            }

                            Arrays.fill(this.getDataForChunk(l, true).asByteArray(), (byte)-1);
                            int j = ChunkSectionPos.fromChunkCoord(ChunkSectionPos.unpackLongX(l));
                            int k = ChunkSectionPos.fromChunkCoord(ChunkSectionPos.unpackLongY(l));
                            int m = ChunkSectionPos.fromChunkCoord(ChunkSectionPos.unpackLongZ(l));

                            for (Direction direction : DIRECTIONS_SKYLIGHT) {
                                long n = ChunkSectionPos.offsetPacked(l, direction);
                                if ((this.field_15816.contains(n) || !this.field_15820.contains(n) && !this.field_15815.contains(n)) && this.hasChunk(n)) {
                                    for (int o = 0; o < 16; o++) {
                                        for (int p = 0; p < 16; p++) {
                                            long q;
                                            long r;
                                            switch (direction) {
                                                case field_11043:
                                                    q = BlockPos.asLong(j + o, k + p, m);
                                                    r = BlockPos.asLong(j + o, k + p, m - 1);
                                                    break;
                                                case field_11035:
                                                    q = BlockPos.asLong(j + o, k + p, m + 16 - 1);
                                                    r = BlockPos.asLong(j + o, k + p, m + 16);
                                                    break;
                                                case field_11039:
                                                    q = BlockPos.asLong(j, k + o, m + p);
                                                    r = BlockPos.asLong(j - 1, k + o, m + p);
                                                    break;
                                                default:
                                                    q = BlockPos.asLong(j + 16 - 1, k + o, m + p);
                                                    r = BlockPos.asLong(j + 16, k + o, m + p);
                                            }

                                            chunkLightProvider.update(q, r, chunkLightProvider.getPropagatedLevel(q, r, 0), true);
                                        }
                                    }
                                }
                            }

                            for (int y = 0; y < 16; y++) {
                                for (int z = 0; z < 16; z++) {
                                    long ab = BlockPos.asLong(
                                        ChunkSectionPos.fromChunkCoord(ChunkSectionPos.unpackLongX(l)) + y,
                                        ChunkSectionPos.fromChunkCoord(ChunkSectionPos.unpackLongY(l)),
                                        ChunkSectionPos.fromChunkCoord(ChunkSectionPos.unpackLongZ(l)) + z
                                    );
                                    long bb = BlockPos.asLong(
                                        ChunkSectionPos.fromChunkCoord(ChunkSectionPos.unpackLongX(l)) + y,
                                        ChunkSectionPos.fromChunkCoord(ChunkSectionPos.unpackLongY(l)) - 1,
                                        ChunkSectionPos.fromChunkCoord(ChunkSectionPos.unpackLongZ(l)) + z
                                    );
                                    chunkLightProvider.update(ab, bb, chunkLightProvider.getPropagatedLevel(ab, bb, 0), true);
                                }
                            }
                        } else {
                            for (int cb = 0; cb < 16; cb++) {
                                for (int db = 0; db < 16; db++) {
                                    long eb = BlockPos.asLong(
                                        ChunkSectionPos.fromChunkCoord(ChunkSectionPos.unpackLongX(l)) + cb,
                                        ChunkSectionPos.fromChunkCoord(ChunkSectionPos.unpackLongY(l)) + 16 - 1,
                                        ChunkSectionPos.fromChunkCoord(ChunkSectionPos.unpackLongZ(l)) + db
                                    );
                                    chunkLightProvider.update(Long.MAX_VALUE, eb, 0, true);
                                }
                            }
                        }
                    }
                }
            }

            this.field_15815.clear();
            if (!this.field_15816.isEmpty()) {
                for (long fb : this.field_15816) {
                    if (this.field_15820.remove(fb) && this.hasChunk(fb)) {
                        for (int gb = 0; gb < 16; gb++) {
                            for (int hb = 0; hb < 16; hb++) {
                                long ib = BlockPos.asLong(
                                    ChunkSectionPos.fromChunkCoord(ChunkSectionPos.unpackLongX(fb)) + gb,
                                    ChunkSectionPos.fromChunkCoord(ChunkSectionPos.unpackLongY(fb)) + 16 - 1,
                                    ChunkSectionPos.fromChunkCoord(ChunkSectionPos.unpackLongZ(fb)) + hb
                                );
                                chunkLightProvider.update(Long.MAX_VALUE, ib, 15, false);
                            }
                        }
                    }
                }
            }

            this.field_15816.clear();
            this.hasSkyLightUpdates = false;
        }
    }

    protected boolean isAboveMinimumHeight(int i) {
        return i >= this.dataStorage.defaultHeight;
    }

    protected boolean method_15565(long l) {
        int i = BlockPos.unpackLongY(l);
        if ((i & 15) != 15) {
            return false;
        }

        long m = ChunkSectionPos.toChunkLong(l);
        long n = ChunkSectionPos.toLightStorageIndex(m);
        if (!this.field_15817.contains(n)) {
            return false;
        }

        int j = this.dataStorage.heightMap.get(n);
        return ChunkSectionPos.fromChunkCoord(j) == i + 16;
    }

    protected boolean method_15568(long l) {
        long m = ChunkSectionPos.toLightStorageIndex(l);
        int i = this.dataStorage.heightMap.get(m);
        return i == this.dataStorage.defaultHeight || ChunkSectionPos.unpackLongY(l) >= i;
    }

    protected boolean method_15566(long l) {
        long m = ChunkSectionPos.toLightStorageIndex(l);
        return this.field_15817.contains(m);
    }

    public static final class Data extends WorldNibbleStorage<SkyLightStorage.Data> {
        private int defaultHeight;
        private final Long2IntOpenHashMap heightMap;

        public Data(Long2ObjectOpenHashMap<ChunkNibbleArray> long2ObjectOpenHashMap, Long2IntOpenHashMap long2IntOpenHashMap, int i) {
            super(long2ObjectOpenHashMap);
            this.heightMap = long2IntOpenHashMap;
            long2IntOpenHashMap.defaultReturnValue(i);
            this.defaultHeight = i;
        }

        public SkyLightStorage.Data method_15572() {
            return new SkyLightStorage.Data(this.arraysByChunk.clone(), this.heightMap.clone(), this.defaultHeight);
        }
    }
}

