package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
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
    protected static final int LIGHT_AND_DATA = 0;
    protected static final int LIGHT_ONLY = 1;
    protected static final int EMPTY = 2;
    protected static final DataLayer EMPTY_DATA = new DataLayer();
    private static final Direction[] DIRECTIONS = Direction.values();
    private final LightLayer layer;
    private final LightChunkGetter chunkSource;
    /**
     * Section positions with blocks in them that can be affected by lighting. All neighbor sections can spread light into them.
     */
    protected final LongSet dataSectionSet = new LongOpenHashSet();
    protected final LongSet toMarkNoData = new LongOpenHashSet();
    protected final LongSet toMarkData = new LongOpenHashSet();
    protected volatile M visibleSectionData;
    protected final M updatingSectionData;
    protected final LongSet changedSections = new LongOpenHashSet();
    protected final LongSet sectionsAffectedByLightUpdates = new LongOpenHashSet();
    protected final Long2ObjectMap<DataLayer> queuedSections = Long2ObjectMaps.synchronize(new Long2ObjectOpenHashMap<>());
    private final LongSet untrustedSections = new LongOpenHashSet();
    /**
     * Section column positions (section positions with Y=0) that need to be kept even if some of their sections could otherwise be removed.
     */
    private final LongSet columnsToRetainQueuedDataFor = new LongOpenHashSet();
    /**
     * Set of section positions that can be removed, because their light won't affect any blocks.
     */
    private final LongSet toRemove = new LongOpenHashSet();
    protected volatile boolean hasToRemove;

    protected LayerLightSectionStorage(LightLayer layer, LightChunkGetter chunkSource, M updatingSectionData) {
        super(3, 16, 256);
        this.layer = layer;
        this.chunkSource = chunkSource;
        this.updatingSectionData = updatingSectionData;
        this.visibleSectionData = updatingSectionData.copy();
        this.visibleSectionData.disableCache();
    }

    protected boolean storingLightForSection(long sectionPos) {
        return this.getDataLayer(sectionPos, true) != null;
    }

    @Nullable
    protected DataLayer getDataLayer(long sectionPos, boolean cached) {
        return this.getDataLayer(cached ? this.updatingSectionData : this.visibleSectionData, sectionPos);
    }

    @Nullable
    protected DataLayer getDataLayer(M map, long sectionPos) {
        return map.getLayer(sectionPos);
    }

    @Nullable
    public DataLayer getDataLayerData(long sectionPos) {
        DataLayer dataLayer = this.queuedSections.get(sectionPos);
        return dataLayer != null ? dataLayer : this.getDataLayer(sectionPos, false);
    }

    protected abstract int getLightValue(long levelPos);

    protected int getStoredLevel(long levelPos) {
        long l = SectionPos.blockToSection(levelPos);
        DataLayer dataLayer = this.getDataLayer(l, true);
        return dataLayer.get(
            SectionPos.sectionRelative(BlockPos.getX(levelPos)),
            SectionPos.sectionRelative(BlockPos.getY(levelPos)),
            SectionPos.sectionRelative(BlockPos.getZ(levelPos))
        );
    }

    protected void setStoredLevel(long levelPos, int lightLevel) {
        long l = SectionPos.blockToSection(levelPos);
        if (this.changedSections.add(l)) {
            this.updatingSectionData.copyDataLayer(l);
        }

        DataLayer dataLayer = this.getDataLayer(l, true);
        dataLayer.set(
            SectionPos.sectionRelative(BlockPos.getX(levelPos)),
            SectionPos.sectionRelative(BlockPos.getY(levelPos)),
            SectionPos.sectionRelative(BlockPos.getZ(levelPos)),
            lightLevel
        );
        SectionPos.aroundAndAtBlockPos(levelPos, this.sectionsAffectedByLightUpdates::add);
    }

    @Override
    protected int getLevel(long sectionPos) {
        if (sectionPos == Long.MAX_VALUE) {
            return 2;
        } else if (this.dataSectionSet.contains(sectionPos)) {
            return 0;
        } else {
            return !this.toRemove.contains(sectionPos) && this.updatingSectionData.hasLayer(sectionPos) ? 1 : 2;
        }
    }

    @Override
    protected int getLevelFromSource(long pos) {
        if (this.toMarkNoData.contains(pos)) {
            return 2;
        } else {
            return !this.dataSectionSet.contains(pos) && !this.toMarkData.contains(pos) ? 2 : 0;
        }
    }

    @Override
    protected void setLevel(long sectionPos, int level) {
        int i = this.getLevel(sectionPos);
        if (i != 0 && level == 0) {
            this.dataSectionSet.add(sectionPos);
            this.toMarkData.remove(sectionPos);
        }

        if (i == 0 && level != 0) {
            this.dataSectionSet.remove(sectionPos);
            this.toMarkNoData.remove(sectionPos);
        }

        if (i >= 2 && level != 2) {
            if (this.toRemove.contains(sectionPos)) {
                this.toRemove.remove(sectionPos);
            } else {
                this.updatingSectionData.setLayer(sectionPos, this.createDataLayer(sectionPos));
                this.changedSections.add(sectionPos);
                this.onNodeAdded(sectionPos);
                int j = SectionPos.x(sectionPos);
                int k = SectionPos.y(sectionPos);
                int l = SectionPos.z(sectionPos);

                for (int m = -1; m <= 1; m++) {
                    for (int n = -1; n <= 1; n++) {
                        for (int o = -1; o <= 1; o++) {
                            this.sectionsAffectedByLightUpdates.add(SectionPos.asLong(j + n, k + o, l + m));
                        }
                    }
                }
            }
        }

        if (i != 2 && level >= 2) {
            this.toRemove.add(sectionPos);
        }

        this.hasToRemove = !this.toRemove.isEmpty();
    }

    protected DataLayer createDataLayer(long sectionPos) {
        DataLayer dataLayer = this.queuedSections.get(sectionPos);
        return dataLayer != null ? dataLayer : new DataLayer();
    }

    protected void clearQueuedSectionBlocks(LayerLightEngine<?, ?> engine, long sectionPos) {
        if (engine.getQueueSize() != 0) {
            if (engine.getQueueSize() < 8192) {
                engine.removeIf(pos -> SectionPos.blockToSection(pos) == sectionPos);
            } else {
                int i = SectionPos.sectionToBlockCoord(SectionPos.x(sectionPos));
                int j = SectionPos.sectionToBlockCoord(SectionPos.y(sectionPos));
                int k = SectionPos.sectionToBlockCoord(SectionPos.z(sectionPos));

                for (int l = 0; l < 16; l++) {
                    for (int m = 0; m < 16; m++) {
                        for (int n = 0; n < 16; n++) {
                            long o = BlockPos.asLong(i + l, j + m, k + n);
                            engine.removeFromQueue(o);
                        }
                    }
                }
            }
        }
    }

    protected boolean hasInconsistencies() {
        return this.hasToRemove;
    }

    protected void markNewInconsistencies(LayerLightEngine<M, ?> engine, boolean updateSkyLight, boolean updateBlockLight) {
        if (this.hasInconsistencies() || !this.queuedSections.isEmpty()) {
            for (long l : this.toRemove) {
                this.clearQueuedSectionBlocks(engine, l);
                DataLayer dataLayer = this.queuedSections.remove(l);
                DataLayer dataLayer2 = this.updatingSectionData.removeLayer(l);
                if (this.columnsToRetainQueuedDataFor.contains(SectionPos.getZeroNode(l))) {
                    if (dataLayer != null) {
                        this.queuedSections.put(l, dataLayer);
                    } else if (dataLayer2 != null) {
                        this.queuedSections.put(l, dataLayer2);
                    }
                }
            }

            this.updatingSectionData.clearCache();

            for (long m : this.toRemove) {
                this.onNodeRemoved(m);
            }

            this.toRemove.clear();
            this.hasToRemove = false;

            for (Entry<DataLayer> entry : this.queuedSections.long2ObjectEntrySet()) {
                long n = entry.getLongKey();
                if (this.storingLightForSection(n)) {
                    DataLayer dataLayer3 = entry.getValue();
                    if (this.updatingSectionData.getLayer(n) != dataLayer3) {
                        this.clearQueuedSectionBlocks(engine, n);
                        this.updatingSectionData.setLayer(n, dataLayer3);
                        this.changedSections.add(n);
                    }
                }
            }

            this.updatingSectionData.clearCache();
            if (!updateBlockLight) {
                for (long o : this.queuedSections.keySet()) {
                    this.checkEdgesForSection(engine, o);
                }
            } else {
                for (long p : this.untrustedSections) {
                    this.checkEdgesForSection(engine, p);
                }
            }

            this.untrustedSections.clear();
            ObjectIterator<Entry<DataLayer>> objectIterator = this.queuedSections.long2ObjectEntrySet().iterator();

            while (objectIterator.hasNext()) {
                Entry<DataLayer> entry2 = objectIterator.next();
                long q = entry2.getLongKey();
                if (this.storingLightForSection(q)) {
                    objectIterator.remove();
                }
            }
        }
    }

    private void checkEdgesForSection(LayerLightEngine<M, ?> lightEngine, long sectionPos) {
        if (this.storingLightForSection(sectionPos)) {
            int i = SectionPos.sectionToBlockCoord(SectionPos.x(sectionPos));
            int j = SectionPos.sectionToBlockCoord(SectionPos.y(sectionPos));
            int k = SectionPos.sectionToBlockCoord(SectionPos.z(sectionPos));

            for (Direction direction : DIRECTIONS) {
                long l = SectionPos.offset(sectionPos, direction);
                if (!this.queuedSections.containsKey(l) && this.storingLightForSection(l)) {
                    for (int m = 0; m < 16; m++) {
                        for (int n = 0; n < 16; n++) {
                            long o;
                            long p;
                            switch (direction) {
                                case DOWN:
                                    o = BlockPos.asLong(i + n, j, k + m);
                                    p = BlockPos.asLong(i + n, j - 1, k + m);
                                    break;
                                case UP:
                                    o = BlockPos.asLong(i + n, j + 16 - 1, k + m);
                                    p = BlockPos.asLong(i + n, j + 16, k + m);
                                    break;
                                case NORTH:
                                    o = BlockPos.asLong(i + m, j + n, k);
                                    p = BlockPos.asLong(i + m, j + n, k - 1);
                                    break;
                                case SOUTH:
                                    o = BlockPos.asLong(i + m, j + n, k + 16 - 1);
                                    p = BlockPos.asLong(i + m, j + n, k + 16);
                                    break;
                                case WEST:
                                    o = BlockPos.asLong(i, j + m, k + n);
                                    p = BlockPos.asLong(i - 1, j + m, k + n);
                                    break;
                                default:
                                    o = BlockPos.asLong(i + 16 - 1, j + m, k + n);
                                    p = BlockPos.asLong(i + 16, j + m, k + n);
                            }

                            lightEngine.checkEdge(o, p, lightEngine.computeLevelFromNeighbor(o, p, lightEngine.getLevel(o)), false);
                            lightEngine.checkEdge(p, o, lightEngine.computeLevelFromNeighbor(p, o, lightEngine.getLevel(p)), false);
                        }
                    }
                }
            }
        }
    }

    protected void onNodeAdded(long sectionPos) {
    }

    protected void onNodeRemoved(long sectionPos) {
    }

    protected void enableLightSources(long sectionPos, boolean isQueueEmpty) {
    }

    public void retainData(long sectionColumnPos, boolean retain) {
        if (retain) {
            this.columnsToRetainQueuedDataFor.add(sectionColumnPos);
        } else {
            this.columnsToRetainQueuedDataFor.remove(sectionColumnPos);
        }
    }

    protected void queueSectionData(long sectionPos, @Nullable DataLayer array, boolean isTrusted) {
        if (array != null) {
            this.queuedSections.put(sectionPos, array);
            if (!isTrusted) {
                this.untrustedSections.add(sectionPos);
            }
        } else {
            this.queuedSections.remove(sectionPos);
        }
    }

    protected void updateSectionStatus(long sectionPos, boolean isEmpty) {
        boolean bl = this.dataSectionSet.contains(sectionPos);
        if (!bl && !isEmpty) {
            this.toMarkData.add(sectionPos);
            this.checkEdge(Long.MAX_VALUE, sectionPos, 0, true);
        }

        if (bl && isEmpty) {
            this.toMarkNoData.add(sectionPos);
            this.checkEdge(Long.MAX_VALUE, sectionPos, 2, false);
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

            while (longIterator.hasNext()) {
                long l = longIterator.nextLong();
                this.chunkSource.onLightUpdate(this.layer, SectionPos.of(l));
            }

            this.sectionsAffectedByLightUpdates.clear();
        }
    }
}

