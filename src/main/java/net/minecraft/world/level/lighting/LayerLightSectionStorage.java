package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.SectionTracker;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;

public abstract class LayerLightSectionStorage<M extends DataLayerStorageMap<M>> extends SectionTracker {
    public static final int LIGHT_AND_DATA = 0;
    public static final int LIGHT_ONLY = 1;
    public static final int EMPTY = 2;
    private static final Direction[] DIRECTIONS = Direction.values();
    private final LightLayer layer;
    private final LightChunkGetter chunkSource;
    protected final LongSet dataSectionSet = new LongOpenHashSet();
    protected final LongSet toMarkNoData = new LongOpenHashSet();
    protected final LongSet toMarkData = new LongOpenHashSet();
    protected volatile M visibleSectionData;
    protected final M updatingSectionData;
    protected final LongSet changedSections = new LongOpenHashSet();
    protected final LongSet sectionsAffectedByLightUpdates = new LongOpenHashSet();
    protected final Long2ObjectMap<DataLayer> queuedSections = Long2ObjectMaps.synchronize(new Long2ObjectOpenHashMap());
    private final LongSet untrustedSections = new LongOpenHashSet();
    private final LongSet columnsToRetainQueuedDataFor = new LongOpenHashSet();
    private final LongSet toRemove = new LongOpenHashSet();
    protected volatile boolean hasToRemove;

    protected LayerLightSectionStorage(LightLayer lightLayer, LightChunkGetter lightChunkGetter, M dataLayerStorageMap) {
        super(3, 16, 256);
        this.layer = lightLayer;
        this.chunkSource = lightChunkGetter;
        this.updatingSectionData = dataLayerStorageMap;
        this.visibleSectionData = dataLayerStorageMap.copy();
        this.visibleSectionData.disableCache();
    }

    protected boolean storingLightForSection(long l) {
        return this.getDataLayer(l, true) != null;
    }

    @Nullable
    protected DataLayer getDataLayer(long l, boolean bl) {
        return this.getDataLayer(bl ? this.updatingSectionData : this.visibleSectionData, l);
    }

    @Nullable
    protected DataLayer getDataLayer(M dataLayerStorageMap, long l) {
        return dataLayerStorageMap.getLayer(l);
    }

    @Nullable
    public DataLayer getDataLayerData(long l) {
        DataLayer dataLayer = (DataLayer)this.queuedSections.get(l);
        return dataLayer != null ? dataLayer : this.getDataLayer(l, false);
    }

    protected abstract int getLightValue(long var1);

    protected int getStoredLevel(long l) {
        long m = SectionPos.blockToSection(l);
        DataLayer dataLayer = this.getDataLayer(m, true);
        return dataLayer.get(SectionPos.sectionRelative(BlockPos.getX(l)), SectionPos.sectionRelative(BlockPos.getY(l)), SectionPos.sectionRelative(BlockPos.getZ(l)));
    }

    protected void setStoredLevel(long l, int i) {
        long m = SectionPos.blockToSection(l);
        DataLayer dataLayer2;
        if (this.changedSections.add(m)) {
            dataLayer2 = this.updatingSectionData.copyDataLayer(m);
        } else {
            dataLayer2 = this.getDataLayer(m, true);
        }

        dataLayer2.set(SectionPos.sectionRelative(BlockPos.getX(l)), SectionPos.sectionRelative(BlockPos.getY(l)), SectionPos.sectionRelative(BlockPos.getZ(l)), i);
        LongSet var10001 = this.sectionsAffectedByLightUpdates;
        Objects.requireNonNull(var10001);
        SectionPos.aroundAndAtBlockPos(l, var10001::add);
    }

    protected int getLevel(long l) {
        if (this.isSource(l)) {
            return 2;
        } else if (this.dataSectionSet.contains(l)) {
            return 0;
        } else {
            return !this.toRemove.contains(l) && this.updatingSectionData.hasLayer(l) ? 1 : 2;
        }
    }

    protected int getLevelFromSource(long l) {
        if (this.toMarkNoData.contains(l)) {
            return 2;
        } else {
            return !this.dataSectionSet.contains(l) && !this.toMarkData.contains(l) ? 2 : 0;
        }
    }

    protected void setLevel(long l, int i) {
        int j = this.getLevel(l);
        if (j != 0 && i == 0) {
            this.dataSectionSet.add(l);
            this.toMarkData.remove(l);
        }

        if (j == 0 && i != 0) {
            this.dataSectionSet.remove(l);
            this.toMarkNoData.remove(l);
        }

        if (j >= 2 && i != 2) {
            if (this.toRemove.contains(l)) {
                this.toRemove.remove(l);
            } else {
                this.updatingSectionData.setLayer(l, this.createDataLayer(l));
                this.changedSections.add(l);
                this.onNodeAdded(l);
                this.markSectionAndNeighborsAsAffected(l);
            }
        }

        if (j != 2 && i >= 2) {
            this.toRemove.add(l);
        }

        this.hasToRemove = !this.toRemove.isEmpty();
    }

    protected void markSectionAndNeighborsAsAffected(long l) {
        int i = SectionPos.x(l);
        int j = SectionPos.y(l);
        int k = SectionPos.z(l);

        for(int m = -1; m <= 1; ++m) {
            for(int n = -1; n <= 1; ++n) {
                for(int o = -1; o <= 1; ++o) {
                    this.sectionsAffectedByLightUpdates.add(SectionPos.asLong(i + n, j + o, k + m));
                }
            }
        }

    }

    protected DataLayer createDataLayer(long l) {
        DataLayer dataLayer = (DataLayer)this.queuedSections.get(l);
        return dataLayer != null ? dataLayer : new DataLayer();
    }

    protected void clearQueuedSectionBlocks(LayerLightEngine<?, ?> layerLightEngine, long l) {
        if (layerLightEngine.getQueueSize() != 0) {
            if (layerLightEngine.getQueueSize() < 8192) {
                layerLightEngine.removeIf((mx) -> {
                    return SectionPos.blockToSection(mx) == l;
                });
            } else {
                int i = SectionPos.sectionToBlockCoord(SectionPos.x(l));
                int j = SectionPos.sectionToBlockCoord(SectionPos.y(l));
                int k = SectionPos.sectionToBlockCoord(SectionPos.z(l));

                for(int m = 0; m < 16; ++m) {
                    for(int n = 0; n < 16; ++n) {
                        for(int o = 0; o < 16; ++o) {
                            long p = BlockPos.asLong(i + m, j + n, k + o);
                            layerLightEngine.removeFromQueue(p);
                        }
                    }
                }

            }
        }
    }

    protected boolean hasInconsistencies() {
        return this.hasToRemove;
    }

    protected void markNewInconsistencies(LayerLightEngine<M, ?> layerLightEngine, boolean bl, boolean bl2) {
        if (this.hasInconsistencies() || !this.queuedSections.isEmpty()) {
            LongIterator var4 = this.toRemove.iterator();

            long o;
            DataLayer dataLayer3;
            while(var4.hasNext()) {
                o = (Long)var4.next();
                this.clearQueuedSectionBlocks(layerLightEngine, o);
                DataLayer dataLayer = (DataLayer)this.queuedSections.remove(o);
                dataLayer3 = this.updatingSectionData.removeLayer(o);
                if (this.columnsToRetainQueuedDataFor.contains(SectionPos.getZeroNode(o))) {
                    if (dataLayer != null) {
                        this.queuedSections.put(o, dataLayer);
                    } else if (dataLayer3 != null) {
                        this.queuedSections.put(o, dataLayer3);
                    }
                }
            }

            this.updatingSectionData.clearCache();
            var4 = this.toRemove.iterator();

            while(var4.hasNext()) {
                o = (Long)var4.next();
                this.onNodeRemoved(o);
                this.changedSections.add(o);
            }

            this.toRemove.clear();
            this.hasToRemove = false;
            ObjectIterator objectIterator = this.queuedSections.long2ObjectEntrySet().iterator();

            long q;
            Long2ObjectMap.Entry entry2;
            while(objectIterator.hasNext()) {
                entry2 = (Long2ObjectMap.Entry)objectIterator.next();
                q = entry2.getLongKey();
                if (this.storingLightForSection(q)) {
                    dataLayer3 = (DataLayer)entry2.getValue();
                    if (this.updatingSectionData.getLayer(q) != dataLayer3) {
                        this.clearQueuedSectionBlocks(layerLightEngine, q);
                        this.updatingSectionData.setLayer(q, dataLayer3);
                        this.changedSections.add(q);
                    }
                }
            }

            this.updatingSectionData.clearCache();
            if (!bl2) {
                var4 = this.queuedSections.keySet().iterator();

                while(var4.hasNext()) {
                    o = (Long)var4.next();
                    this.checkEdgesForSection(layerLightEngine, o);
                }
            } else {
                var4 = this.untrustedSections.iterator();

                while(var4.hasNext()) {
                    o = (Long)var4.next();
                    this.checkEdgesForSection(layerLightEngine, o);
                }
            }

            this.untrustedSections.clear();
            objectIterator = this.queuedSections.long2ObjectEntrySet().iterator();

            while(objectIterator.hasNext()) {
                entry2 = (Long2ObjectMap.Entry)objectIterator.next();
                q = entry2.getLongKey();
                if (this.storingLightForSection(q)) {
                    objectIterator.remove();
                }
            }

        }
    }

    private void checkEdgesForSection(LayerLightEngine<M, ?> layerLightEngine, long l) {
        if (this.storingLightForSection(l)) {
            int i = SectionPos.sectionToBlockCoord(SectionPos.x(l));
            int j = SectionPos.sectionToBlockCoord(SectionPos.y(l));
            int k = SectionPos.sectionToBlockCoord(SectionPos.z(l));
            Direction[] var7 = DIRECTIONS;
            int var8 = var7.length;

            for(int var9 = 0; var9 < var8; ++var9) {
                Direction direction = var7[var9];
                long m = SectionPos.offset(l, direction);
                if (!this.queuedSections.containsKey(m) && this.storingLightForSection(m)) {
                    for(int n = 0; n < 16; ++n) {
                        for(int o = 0; o < 16; ++o) {
                            long z;
                            long ab;
                            switch (direction) {
                                case DOWN:
                                    z = BlockPos.asLong(i + o, j, k + n);
                                    ab = BlockPos.asLong(i + o, j - 1, k + n);
                                    break;
                                case UP:
                                    z = BlockPos.asLong(i + o, j + 16 - 1, k + n);
                                    ab = BlockPos.asLong(i + o, j + 16, k + n);
                                    break;
                                case NORTH:
                                    z = BlockPos.asLong(i + n, j + o, k);
                                    ab = BlockPos.asLong(i + n, j + o, k - 1);
                                    break;
                                case SOUTH:
                                    z = BlockPos.asLong(i + n, j + o, k + 16 - 1);
                                    ab = BlockPos.asLong(i + n, j + o, k + 16);
                                    break;
                                case WEST:
                                    z = BlockPos.asLong(i, j + n, k + o);
                                    ab = BlockPos.asLong(i - 1, j + n, k + o);
                                    break;
                                default:
                                    z = BlockPos.asLong(i + 16 - 1, j + n, k + o);
                                    ab = BlockPos.asLong(i + 16, j + n, k + o);
                            }

                            layerLightEngine.checkEdge(z, ab, layerLightEngine.computeLevelFromNeighbor(z, ab, layerLightEngine.getLevel(z)), false);
                            layerLightEngine.checkEdge(ab, z, layerLightEngine.computeLevelFromNeighbor(ab, z, layerLightEngine.getLevel(ab)), false);
                        }
                    }
                }
            }

        }
    }

    protected void onNodeAdded(long l) {
    }

    protected void onNodeRemoved(long l) {
    }

    protected void enableLightSources(long l, boolean bl) {
    }

    public void retainData(long l, boolean bl) {
        if (bl) {
            this.columnsToRetainQueuedDataFor.add(l);
        } else {
            this.columnsToRetainQueuedDataFor.remove(l);
        }

    }

    protected void queueSectionData(long l, @Nullable DataLayer dataLayer, boolean bl) {
        if (dataLayer != null) {
            this.queuedSections.put(l, dataLayer);
            if (!bl) {
                this.untrustedSections.add(l);
            }
        } else {
            this.queuedSections.remove(l);
        }

    }

    protected void updateSectionStatus(long l, boolean bl) {
        boolean bl2 = this.dataSectionSet.contains(l);
        if (!bl2 && !bl) {
            this.toMarkData.add(l);
            this.checkEdge(Long.MAX_VALUE, l, 0, true);
        }

        if (bl2 && bl) {
            this.toMarkNoData.add(l);
            this.checkEdge(Long.MAX_VALUE, l, 2, false);
        }

    }

    protected void runAllUpdates() {
        if (this.hasWork()) {
            this.runUpdates(Integer.MAX_VALUE);
        }

    }

    protected void swapSectionMap() {
        if (!this.changedSections.isEmpty()) {
            M dataLayerStorageMap = this.updatingSectionData.copy();
            dataLayerStorageMap.disableCache();
            this.visibleSectionData = dataLayerStorageMap;
            this.changedSections.clear();
        }

        if (!this.sectionsAffectedByLightUpdates.isEmpty()) {
            LongIterator longIterator = this.sectionsAffectedByLightUpdates.iterator();

            while(longIterator.hasNext()) {
                long l = longIterator.nextLong();
                this.chunkSource.onLightUpdate(this.layer, SectionPos.of(l));
            }

            this.sectionsAffectedByLightUpdates.clear();
        }

    }
}

