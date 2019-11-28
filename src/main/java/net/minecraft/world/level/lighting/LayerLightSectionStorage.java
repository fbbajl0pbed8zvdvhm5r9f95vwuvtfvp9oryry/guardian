package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.SectionTracker;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;

public abstract class LayerLightSectionStorage<M extends DataLayerStorageMap<M>> extends SectionTracker {
    protected static final DataLayer EMPTY_DATA = new DataLayer();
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
        if (this.changedSections.add(m)) {
            this.updatingSectionData.copyDataLayer(m);
        }

        DataLayer dataLayer = this.getDataLayer(m, true);
        dataLayer.set(SectionPos.sectionRelative(BlockPos.getX(l)), SectionPos.sectionRelative(BlockPos.getY(l)), SectionPos.sectionRelative(BlockPos.getZ(l)), i);

        for(int j = -1; j <= 1; ++j) {
            for(int k = -1; k <= 1; ++k) {
                for(int n = -1; n <= 1; ++n) {
                    this.sectionsAffectedByLightUpdates.add(SectionPos.blockToSection(BlockPos.offset(l, k, n, j)));
                }
            }
        }

    }

    protected int getLevel(long l) {
        if (l == Long.MAX_VALUE) {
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

                for(int k = -1; k <= 1; ++k) {
                    for(int m = -1; m <= 1; ++m) {
                        for(int n = -1; n <= 1; ++n) {
                            this.sectionsAffectedByLightUpdates.add(SectionPos.blockToSection(BlockPos.offset(l, m, n, k)));
                        }
                    }
                }
            }
        }

        if (j != 2 && i >= 2) {
            this.toRemove.add(l);
        }

        this.hasToRemove = !this.toRemove.isEmpty();
    }

    protected DataLayer createDataLayer(long l) {
        DataLayer dataLayer = (DataLayer)this.queuedSections.get(l);
        return dataLayer != null ? dataLayer : new DataLayer();
    }

    protected void clearQueuedSectionBlocks(LayerLightEngine<?, ?> layerLightEngine, long l) {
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
            }

            this.toRemove.clear();
            this.hasToRemove = false;
            ObjectIterator objectIterator = this.queuedSections.long2ObjectEntrySet().iterator();

            long eb;
            Long2ObjectMap.Entry entry2;
            while(objectIterator.hasNext()) {
                entry2 = (Long2ObjectMap.Entry)objectIterator.next();
                eb = entry2.getLongKey();
                if (this.storingLightForSection(eb)) {
                    dataLayer3 = (DataLayer)entry2.getValue();
                    if (this.updatingSectionData.getLayer(eb) != dataLayer3) {
                        this.clearQueuedSectionBlocks(layerLightEngine, eb);
                        this.updatingSectionData.setLayer(eb, dataLayer3);
                        this.changedSections.add(eb);
                    }
                }
            }

            this.updatingSectionData.clearCache();
            if (!bl2) {
                var4 = this.queuedSections.keySet().iterator();

                label99:
                while(true) {
                    do {
                        if (!var4.hasNext()) {
                            break label99;
                        }

                        o = (Long)var4.next();
                    } while(!this.storingLightForSection(o));

                    int i = SectionPos.sectionToBlockCoord(SectionPos.x(o));
                    int j = SectionPos.sectionToBlockCoord(SectionPos.y(o));
                    int k = SectionPos.sectionToBlockCoord(SectionPos.z(o));
                    Direction[] var10 = DIRECTIONS;
                    int var11 = var10.length;

                    for(int var12 = 0; var12 < var11; ++var12) {
                        Direction direction = var10[var12];
                        long p = SectionPos.offset(o, direction);
                        if (!this.queuedSections.containsKey(p) && this.storingLightForSection(p)) {
                            for(int q = 0; q < 16; ++q) {
                                for(int r = 0; r < 16; ++r) {
                                    long cb;
                                    long db;
                                    switch (direction) {
                                        case DOWN:
                                            cb = BlockPos.asLong(i + r, j, k + q);
                                            db = BlockPos.asLong(i + r, j - 1, k + q);
                                            break;
                                        case UP:
                                            cb = BlockPos.asLong(i + r, j + 16 - 1, k + q);
                                            db = BlockPos.asLong(i + r, j + 16, k + q);
                                            break;
                                        case NORTH:
                                            cb = BlockPos.asLong(i + q, j + r, k);
                                            db = BlockPos.asLong(i + q, j + r, k - 1);
                                            break;
                                        case SOUTH:
                                            cb = BlockPos.asLong(i + q, j + r, k + 16 - 1);
                                            db = BlockPos.asLong(i + q, j + r, k + 16);
                                            break;
                                        case WEST:
                                            cb = BlockPos.asLong(i, j + q, k + r);
                                            db = BlockPos.asLong(i - 1, j + q, k + r);
                                            break;
                                        default:
                                            cb = BlockPos.asLong(i + 16 - 1, j + q, k + r);
                                            db = BlockPos.asLong(i + 16, j + q, k + r);
                                    }

                                    layerLightEngine.checkEdge(cb, db, layerLightEngine.computeLevelFromNeighbor(cb, db, layerLightEngine.getLevel(cb)), false);
                                    layerLightEngine.checkEdge(db, cb, layerLightEngine.computeLevelFromNeighbor(db, cb, layerLightEngine.getLevel(db)), false);
                                }
                            }
                        }
                    }
                }
            }

            objectIterator = this.queuedSections.long2ObjectEntrySet().iterator();

            while(objectIterator.hasNext()) {
                entry2 = (Long2ObjectMap.Entry)objectIterator.next();
                eb = entry2.getLongKey();
                if (this.storingLightForSection(eb)) {
                    objectIterator.remove();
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

    protected void queueSectionData(long l, @Nullable DataLayer dataLayer) {
        if (dataLayer != null) {
            this.queuedSections.put(l, dataLayer);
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

