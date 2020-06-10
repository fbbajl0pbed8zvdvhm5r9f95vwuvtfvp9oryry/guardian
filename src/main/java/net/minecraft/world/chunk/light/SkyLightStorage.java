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
import net.minecraft.world.chunk.ChunkToNibbleArrayMap;
import net.minecraft.world.chunk.ColumnChunkNibbleArray;

public class SkyLightStorage extends LightStorage<SkyLightStorage.Data> {
    private static final Direction[] LIGHT_REDUCTION_DIRECTIONS = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
    private final LongSet field_15820 = new LongOpenHashSet();
    private final LongSet pendingSkylightUpdates = new LongOpenHashSet();
    private final LongSet field_15816 = new LongOpenHashSet();
    private final LongSet lightEnabled = new LongOpenHashSet();
    private volatile boolean hasSkyLightUpdates;

    protected SkyLightStorage(ChunkProvider chunkProvider) {
        super(LightType.SKY, chunkProvider, new SkyLightStorage.Data(new Long2ObjectOpenHashMap<>(), new Long2IntOpenHashMap(), Integer.MAX_VALUE));
    }

    @Override
    protected int getLight(long blockPos) {
        long l = ChunkSectionPos.fromGlobalPos(blockPos);
        int i = ChunkSectionPos.getY(l);
        SkyLightStorage.Data data = this.uncachedLightArrays;
        int j = data.topArraySectionY.get(ChunkSectionPos.withZeroZ(l));
        if (j != data.defaultTopArraySectionY && i < j) {
            ChunkNibbleArray chunkNibbleArray = this.getLightArray(data, l);
            if (chunkNibbleArray == null) {
                blockPos = BlockPos.removeChunkSectionLocalY(blockPos);

                while (chunkNibbleArray == null) {
                    l = ChunkSectionPos.offset(l, Direction.UP);
                    if (++i >= j) {
                        return 15;
                    }

                    blockPos = BlockPos.add(blockPos, 0, 16, 0);
                    chunkNibbleArray = this.getLightArray(data, l);
                }
            }

            return chunkNibbleArray.get(
                ChunkSectionPos.getLocalCoord(BlockPos.unpackLongX(blockPos)),
                ChunkSectionPos.getLocalCoord(BlockPos.unpackLongY(blockPos)),
                ChunkSectionPos.getLocalCoord(BlockPos.unpackLongZ(blockPos))
            );
        } else {
            return 15;
        }
    }

    @Override
    protected void onLightArrayCreated(long blockPos) {
        int i = ChunkSectionPos.getY(blockPos);
        if (this.lightArrays.defaultTopArraySectionY > i) {
            this.lightArrays.defaultTopArraySectionY = i;
            this.lightArrays.topArraySectionY.defaultReturnValue(this.lightArrays.defaultTopArraySectionY);
        }

        long l = ChunkSectionPos.withZeroZ(blockPos);
        int j = this.lightArrays.topArraySectionY.get(l);
        if (j < i + 1) {
            this.lightArrays.topArraySectionY.put(l, i + 1);
            if (this.lightEnabled.contains(l)) {
                this.method_20810(blockPos);
                if (j > this.lightArrays.defaultTopArraySectionY) {
                    long m = ChunkSectionPos.asLong(ChunkSectionPos.getX(blockPos), j - 1, ChunkSectionPos.getZ(blockPos));
                    this.method_20809(m);
                }

                this.checkForUpdates();
            }
        }
    }

    private void method_20809(long l) {
        this.field_15816.add(l);
        this.pendingSkylightUpdates.remove(l);
    }

    private void method_20810(long l) {
        this.pendingSkylightUpdates.add(l);
        this.field_15816.remove(l);
    }

    private void checkForUpdates() {
        this.hasSkyLightUpdates = !this.pendingSkylightUpdates.isEmpty() || !this.field_15816.isEmpty();
    }

    @Override
    protected void onChunkRemoved(long l) {
        long m = ChunkSectionPos.withZeroZ(l);
        boolean bl = this.lightEnabled.contains(m);
        if (bl) {
            this.method_20809(l);
        }

        int i = ChunkSectionPos.getY(l);
        if (this.lightArrays.topArraySectionY.get(m) == i + 1) {
            long n;
            for (n = l; !this.hasLight(n) && this.isAboveMinHeight(i); n = ChunkSectionPos.offset(n, Direction.DOWN)) {
                i--;
            }

            if (this.hasLight(n)) {
                this.lightArrays.topArraySectionY.put(m, i + 1);
                if (bl) {
                    this.method_20810(n);
                }
            } else {
                this.lightArrays.topArraySectionY.remove(m);
            }
        }

        if (bl) {
            this.checkForUpdates();
        }
    }

    @Override
    protected void setLightEnabled(long l, boolean bl) {
        this.updateAll();
        if (bl && this.lightEnabled.add(l)) {
            int i = this.lightArrays.topArraySectionY.get(l);
            if (i != this.lightArrays.defaultTopArraySectionY) {
                long m = ChunkSectionPos.asLong(ChunkSectionPos.getX(l), i - 1, ChunkSectionPos.getZ(l));
                this.method_20810(m);
                this.checkForUpdates();
            }
        } else if (!bl) {
            this.lightEnabled.remove(l);
        }
    }

    @Override
    protected boolean hasLightUpdates() {
        return super.hasLightUpdates() || this.hasSkyLightUpdates;
    }

    @Override
    protected ChunkNibbleArray createLightArray(long pos) {
        ChunkNibbleArray chunkNibbleArray = this.lightArraysToAdd.get(pos);
        if (chunkNibbleArray != null) {
            return chunkNibbleArray;
        }

        long l = ChunkSectionPos.offset(pos, Direction.UP);
        int i = this.lightArrays.topArraySectionY.get(ChunkSectionPos.withZeroZ(pos));
        if (i != this.lightArrays.defaultTopArraySectionY && ChunkSectionPos.getY(l) < i) {
            ChunkNibbleArray chunkNibbleArray2;
            while ((chunkNibbleArray2 = this.getLightArray(l, true)) == null) {
                l = ChunkSectionPos.offset(l, Direction.UP);
            }

            return new ChunkNibbleArray(new ColumnChunkNibbleArray(chunkNibbleArray2, 0).asByteArray());
        } else {
            return new ChunkNibbleArray();
        }
    }

    @Override
    protected void updateLightArrays(ChunkLightProvider<SkyLightStorage.Data, ?> chunkLightProvider, boolean doSkylight, boolean skipEdgeLightPropagation) {
        super.updateLightArrays(chunkLightProvider, doSkylight, skipEdgeLightPropagation);
        if (doSkylight) {
            if (!this.pendingSkylightUpdates.isEmpty()) {
                for (long l : this.pendingSkylightUpdates) {
                    int i = this.getLevel(l);
                    if (i != 2 && !this.field_15816.contains(l) && this.field_15820.add(l)) {
                        if (i == 1) {
                            this.removeChunkData(chunkLightProvider, l);
                            if (this.field_15802.add(l)) {
                                this.lightArrays.replaceWithCopy(l);
                            }

                            Arrays.fill(this.getLightArray(l, true).asByteArray(), (byte)-1);
                            int j = ChunkSectionPos.getWorldCoord(ChunkSectionPos.getX(l));
                            int k = ChunkSectionPos.getWorldCoord(ChunkSectionPos.getY(l));
                            int m = ChunkSectionPos.getWorldCoord(ChunkSectionPos.getZ(l));

                            for (Direction direction : LIGHT_REDUCTION_DIRECTIONS) {
                                long n = ChunkSectionPos.offset(l, direction);
                                if ((this.field_15816.contains(n) || !this.field_15820.contains(n) && !this.pendingSkylightUpdates.contains(n))
                                    && this.hasLight(n)) {
                                    for (int o = 0; o < 16; o++) {
                                        for (int p = 0; p < 16; p++) {
                                            long q;
                                            long r;
                                            switch (direction) {
                                                case NORTH:
                                                    q = BlockPos.asLong(j + o, k + p, m);
                                                    r = BlockPos.asLong(j + o, k + p, m - 1);
                                                    break;
                                                case SOUTH:
                                                    q = BlockPos.asLong(j + o, k + p, m + 16 - 1);
                                                    r = BlockPos.asLong(j + o, k + p, m + 16);
                                                    break;
                                                case WEST:
                                                    q = BlockPos.asLong(j, k + o, m + p);
                                                    r = BlockPos.asLong(j - 1, k + o, m + p);
                                                    break;
                                                default:
                                                    q = BlockPos.asLong(j + 16 - 1, k + o, m + p);
                                                    r = BlockPos.asLong(j + 16, k + o, m + p);
                                            }

                                            chunkLightProvider.updateLevel(q, r, chunkLightProvider.getPropagatedLevel(q, r, 0), true);
                                        }
                                    }
                                }
                            }

                            for (int y = 0; y < 16; y++) {
                                for (int z = 0; z < 16; z++) {
                                    long ab = BlockPos.asLong(
                                        ChunkSectionPos.getWorldCoord(ChunkSectionPos.getX(l)) + y,
                                        ChunkSectionPos.getWorldCoord(ChunkSectionPos.getY(l)),
                                        ChunkSectionPos.getWorldCoord(ChunkSectionPos.getZ(l)) + z
                                    );
                                    long bb = BlockPos.asLong(
                                        ChunkSectionPos.getWorldCoord(ChunkSectionPos.getX(l)) + y,
                                        ChunkSectionPos.getWorldCoord(ChunkSectionPos.getY(l)) - 1,
                                        ChunkSectionPos.getWorldCoord(ChunkSectionPos.getZ(l)) + z
                                    );
                                    chunkLightProvider.updateLevel(ab, bb, chunkLightProvider.getPropagatedLevel(ab, bb, 0), true);
                                }
                            }
                        } else {
                            for (int cb = 0; cb < 16; cb++) {
                                for (int db = 0; db < 16; db++) {
                                    long eb = BlockPos.asLong(
                                        ChunkSectionPos.getWorldCoord(ChunkSectionPos.getX(l)) + cb,
                                        ChunkSectionPos.getWorldCoord(ChunkSectionPos.getY(l)) + 16 - 1,
                                        ChunkSectionPos.getWorldCoord(ChunkSectionPos.getZ(l)) + db
                                    );
                                    chunkLightProvider.updateLevel(Long.MAX_VALUE, eb, 0, true);
                                }
                            }
                        }
                    }
                }
            }

            this.pendingSkylightUpdates.clear();
            if (!this.field_15816.isEmpty()) {
                for (long fb : this.field_15816) {
                    if (this.field_15820.remove(fb) && this.hasLight(fb)) {
                        for (int gb = 0; gb < 16; gb++) {
                            for (int hb = 0; hb < 16; hb++) {
                                long ib = BlockPos.asLong(
                                    ChunkSectionPos.getWorldCoord(ChunkSectionPos.getX(fb)) + gb,
                                    ChunkSectionPos.getWorldCoord(ChunkSectionPos.getY(fb)) + 16 - 1,
                                    ChunkSectionPos.getWorldCoord(ChunkSectionPos.getZ(fb)) + hb
                                );
                                chunkLightProvider.updateLevel(Long.MAX_VALUE, ib, 15, false);
                            }
                        }
                    }
                }
            }

            this.field_15816.clear();
            this.hasSkyLightUpdates = false;
        }
    }

    protected boolean isAboveMinHeight(int blockY) {
        return blockY >= this.lightArrays.defaultTopArraySectionY;
    }

    protected boolean method_15565(long l) {
        int i = BlockPos.unpackLongY(l);
        if ((i & 15) != 15) {
            return false;
        }

        long m = ChunkSectionPos.fromGlobalPos(l);
        long n = ChunkSectionPos.withZeroZ(m);
        if (!this.lightEnabled.contains(n)) {
            return false;
        }

        int j = this.lightArrays.topArraySectionY.get(n);
        return ChunkSectionPos.getWorldCoord(j) == i + 16;
    }

    protected boolean isAboveTopmostLightArray(long pos) {
        long l = ChunkSectionPos.withZeroZ(pos);
        int i = this.lightArrays.topArraySectionY.get(l);
        return i == this.lightArrays.defaultTopArraySectionY || ChunkSectionPos.getY(pos) >= i;
    }

    protected boolean isLightEnabled(long sectionPos) {
        long l = ChunkSectionPos.withZeroZ(sectionPos);
        return this.lightEnabled.contains(l);
    }

    public static final class Data extends ChunkToNibbleArrayMap<SkyLightStorage.Data> {
        private int defaultTopArraySectionY;
        private final Long2IntOpenHashMap topArraySectionY;

        public Data(Long2ObjectOpenHashMap<ChunkNibbleArray> long2ObjectOpenHashMap, Long2IntOpenHashMap long2IntOpenHashMap, int i) {
            super(long2ObjectOpenHashMap);
            this.topArraySectionY = long2IntOpenHashMap;
            long2IntOpenHashMap.defaultReturnValue(i);
            this.defaultTopArraySectionY = i;
        }

        public SkyLightStorage.Data copy() {
            return new SkyLightStorage.Data(this.arrays.clone(), this.topArraySectionY.clone(), this.defaultTopArraySectionY);
        }
    }
}

