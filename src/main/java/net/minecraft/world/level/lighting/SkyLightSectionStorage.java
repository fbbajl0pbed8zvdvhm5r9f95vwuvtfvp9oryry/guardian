package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;

public class SkyLightSectionStorage extends LayerLightSectionStorage<SkyLightSectionStorage.SkyDataLayerStorageMap> {
    private static final Direction[] HORIZONTALS = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
    private final LongSet sectionsWithSources = new LongOpenHashSet();
    private final LongSet sectionsToAddSourcesTo = new LongOpenHashSet();
    private final LongSet sectionsToRemoveSourcesFrom = new LongOpenHashSet();
    private final LongSet columnsWithSkySources = new LongOpenHashSet();
    private volatile boolean hasSourceInconsistencies;

    protected SkyLightSectionStorage(LightChunkGetter chunkSource) {
        super(
            LightLayer.SKY,
            chunkSource,
            new SkyLightSectionStorage.SkyDataLayerStorageMap(new Long2ObjectOpenHashMap<>(), new Long2IntOpenHashMap(), Integer.MAX_VALUE)
        );
    }

    @Override
    protected int getLightValue(long levelPos) {
        return this.getLightValue(levelPos, false);
    }

    protected int getLightValue(long packedPos, boolean updateAll) {
        long l = SectionPos.blockToSection(packedPos);
        int i = SectionPos.y(l);
        SkyLightSectionStorage.SkyDataLayerStorageMap skyDataLayerStorageMap = updateAll ? this.updatingSectionData : this.visibleSectionData;
        int j = skyDataLayerStorageMap.topSections.get(SectionPos.getZeroNode(l));
        if (j != skyDataLayerStorageMap.currentLowestY && i < j) {
            DataLayer dataLayer = this.getDataLayer(skyDataLayerStorageMap, l);
            if (dataLayer == null) {
                packedPos = BlockPos.getFlatIndex(packedPos);

                while (dataLayer == null) {
                    if (++i >= j) {
                        return 15;
                    }

                    packedPos = BlockPos.offset(packedPos, 0, 16, 0);
                    l = SectionPos.offset(l, Direction.UP);
                    dataLayer = this.getDataLayer(skyDataLayerStorageMap, l);
                }
            }

            return dataLayer.get(
                SectionPos.sectionRelative(BlockPos.getX(packedPos)),
                SectionPos.sectionRelative(BlockPos.getY(packedPos)),
                SectionPos.sectionRelative(BlockPos.getZ(packedPos))
            );
        } else {
            return updateAll && !this.lightOnInSection(l) ? 0 : 15;
        }
    }

    @Override
    protected void onNodeAdded(long sectionPos) {
        int i = SectionPos.y(sectionPos);
        if (this.updatingSectionData.currentLowestY > i) {
            this.updatingSectionData.currentLowestY = i;
            this.updatingSectionData.topSections.defaultReturnValue(this.updatingSectionData.currentLowestY);
        }

        long l = SectionPos.getZeroNode(sectionPos);
        int j = this.updatingSectionData.topSections.get(l);
        if (j < i + 1) {
            this.updatingSectionData.topSections.put(l, i + 1);
            if (this.columnsWithSkySources.contains(l)) {
                this.queueAddSource(sectionPos);
                if (j > this.updatingSectionData.currentLowestY) {
                    long m = SectionPos.asLong(SectionPos.x(sectionPos), j - 1, SectionPos.z(sectionPos));
                    this.queueRemoveSource(m);
                }

                this.recheckInconsistencyFlag();
            }
        }
    }

    private void queueRemoveSource(long l) {
        this.sectionsToRemoveSourcesFrom.add(l);
        this.sectionsToAddSourcesTo.remove(l);
    }

    private void queueAddSource(long l) {
        this.sectionsToAddSourcesTo.add(l);
        this.sectionsToRemoveSourcesFrom.remove(l);
    }

    private void recheckInconsistencyFlag() {
        this.hasSourceInconsistencies = !this.sectionsToAddSourcesTo.isEmpty() || !this.sectionsToRemoveSourcesFrom.isEmpty();
    }

    @Override
    protected void onNodeRemoved(long sectionPos) {
        long l = SectionPos.getZeroNode(sectionPos);
        boolean bl = this.columnsWithSkySources.contains(l);
        if (bl) {
            this.queueRemoveSource(sectionPos);
        }

        int i = SectionPos.y(sectionPos);
        if (this.updatingSectionData.topSections.get(l) == i + 1) {
            long m;
            for (m = sectionPos; !this.storingLightForSection(m) && this.hasSectionsBelow(i); m = SectionPos.offset(m, Direction.DOWN)) {
                i--;
            }

            if (this.storingLightForSection(m)) {
                this.updatingSectionData.topSections.put(l, i + 1);
                if (bl) {
                    this.queueAddSource(m);
                }
            } else {
                this.updatingSectionData.topSections.remove(l);
            }
        }

        if (bl) {
            this.recheckInconsistencyFlag();
        }
    }

    @Override
    protected void enableLightSources(long sectionPos, boolean isQueueEmpty) {
        this.runAllUpdates();
        if (isQueueEmpty && this.columnsWithSkySources.add(sectionPos)) {
            int i = this.updatingSectionData.topSections.get(sectionPos);
            if (i != this.updatingSectionData.currentLowestY) {
                long l = SectionPos.asLong(SectionPos.x(sectionPos), i - 1, SectionPos.z(sectionPos));
                this.queueAddSource(l);
                this.recheckInconsistencyFlag();
            }
        } else if (!isQueueEmpty) {
            this.columnsWithSkySources.remove(sectionPos);
        }
    }

    @Override
    protected boolean hasInconsistencies() {
        return super.hasInconsistencies() || this.hasSourceInconsistencies;
    }

    @Override
    protected DataLayer createDataLayer(long sectionPos) {
        DataLayer dataLayer = this.queuedSections.get(sectionPos);
        if (dataLayer != null) {
            return dataLayer;
        }

        long l = SectionPos.offset(sectionPos, Direction.UP);
        int i = this.updatingSectionData.topSections.get(SectionPos.getZeroNode(sectionPos));
        if (i != this.updatingSectionData.currentLowestY && SectionPos.y(l) < i) {
            DataLayer dataLayer2;
            while ((dataLayer2 = this.getDataLayer(l, true)) == null) {
                l = SectionPos.offset(l, Direction.UP);
            }

            return repeatFirstLayer(dataLayer2);
        } else {
            return new DataLayer();
        }
    }

    private static DataLayer repeatFirstLayer(DataLayer dataLayer) {
        if (dataLayer.isEmpty()) {
            return new DataLayer();
        }

        byte[] bs = dataLayer.getData();
        byte[] cs = new byte[2048];

        for (int i = 0; i < 16; i++) {
            System.arraycopy(bs, 0, cs, i * 128, 128);
        }

        return new DataLayer(cs);
    }

    @Override
    protected void markNewInconsistencies(
        LayerLightEngine<SkyLightSectionStorage.SkyDataLayerStorageMap, ?> engine, boolean updateSkyLight, boolean updateBlockLight
    ) {
        super.markNewInconsistencies(engine, updateSkyLight, updateBlockLight);
        if (updateSkyLight) {
            if (!this.sectionsToAddSourcesTo.isEmpty()) {
                for (long l : this.sectionsToAddSourcesTo) {
                    int i = this.getLevel(l);
                    if (i != 2 && !this.sectionsToRemoveSourcesFrom.contains(l) && this.sectionsWithSources.add(l)) {
                        if (i == 1) {
                            this.clearQueuedSectionBlocks(engine, l);
                            if (this.changedSections.add(l)) {
                                this.updatingSectionData.copyDataLayer(l);
                            }

                            Arrays.fill(this.getDataLayer(l, true).getData(), (byte)-1);
                            int j = SectionPos.sectionToBlockCoord(SectionPos.x(l));
                            int k = SectionPos.sectionToBlockCoord(SectionPos.y(l));
                            int m = SectionPos.sectionToBlockCoord(SectionPos.z(l));

                            for (Direction direction : HORIZONTALS) {
                                long n = SectionPos.offset(l, direction);
                                if ((
                                        this.sectionsToRemoveSourcesFrom.contains(n)
                                            || !this.sectionsWithSources.contains(n) && !this.sectionsToAddSourcesTo.contains(n)
                                    )
                                    && this.storingLightForSection(n)) {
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

                                            engine.checkEdge(q, r, engine.computeLevelFromNeighbor(q, r, 0), true);
                                        }
                                    }
                                }
                            }

                            for (int y = 0; y < 16; y++) {
                                for (int z = 0; z < 16; z++) {
                                    long ab = BlockPos.asLong(
                                        SectionPos.sectionToBlockCoord(SectionPos.x(l), y),
                                        SectionPos.sectionToBlockCoord(SectionPos.y(l)),
                                        SectionPos.sectionToBlockCoord(SectionPos.z(l), z)
                                    );
                                    long bb = BlockPos.asLong(
                                        SectionPos.sectionToBlockCoord(SectionPos.x(l), y),
                                        SectionPos.sectionToBlockCoord(SectionPos.y(l)) - 1,
                                        SectionPos.sectionToBlockCoord(SectionPos.z(l), z)
                                    );
                                    engine.checkEdge(ab, bb, engine.computeLevelFromNeighbor(ab, bb, 0), true);
                                }
                            }
                        } else {
                            for (int cb = 0; cb < 16; cb++) {
                                for (int db = 0; db < 16; db++) {
                                    long eb = BlockPos.asLong(
                                        SectionPos.sectionToBlockCoord(SectionPos.x(l), cb),
                                        SectionPos.sectionToBlockCoord(SectionPos.y(l), 15),
                                        SectionPos.sectionToBlockCoord(SectionPos.z(l), db)
                                    );
                                    engine.checkEdge(Long.MAX_VALUE, eb, 0, true);
                                }
                            }
                        }
                    }
                }
            }

            this.sectionsToAddSourcesTo.clear();
            if (!this.sectionsToRemoveSourcesFrom.isEmpty()) {
                for (long fb : this.sectionsToRemoveSourcesFrom) {
                    if (this.sectionsWithSources.remove(fb) && this.storingLightForSection(fb)) {
                        for (int gb = 0; gb < 16; gb++) {
                            for (int hb = 0; hb < 16; hb++) {
                                long ib = BlockPos.asLong(
                                    SectionPos.sectionToBlockCoord(SectionPos.x(fb), gb),
                                    SectionPos.sectionToBlockCoord(SectionPos.y(fb), 15),
                                    SectionPos.sectionToBlockCoord(SectionPos.z(fb), hb)
                                );
                                engine.checkEdge(Long.MAX_VALUE, ib, 15, false);
                            }
                        }
                    }
                }
            }

            this.sectionsToRemoveSourcesFrom.clear();
            this.hasSourceInconsistencies = false;
        }
    }

    protected boolean hasSectionsBelow(int y) {
        return y >= this.updatingSectionData.currentLowestY;
    }

    protected boolean isAboveData(long sectionPos) {
        long l = SectionPos.getZeroNode(sectionPos);
        int i = this.updatingSectionData.topSections.get(l);
        return i == this.updatingSectionData.currentLowestY || SectionPos.y(sectionPos) >= i;
    }

    protected boolean lightOnInSection(long sectionPos) {
        long l = SectionPos.getZeroNode(sectionPos);
        return this.columnsWithSkySources.contains(l);
    }

    protected static final class SkyDataLayerStorageMap extends DataLayerStorageMap<SkyLightSectionStorage.SkyDataLayerStorageMap> {
        int currentLowestY;
        final Long2IntOpenHashMap topSections;

        public SkyDataLayerStorageMap(Long2ObjectOpenHashMap<DataLayer> map, Long2IntOpenHashMap topSections, int currentLowestY) {
            super(map);
            this.topSections = topSections;
            topSections.defaultReturnValue(currentLowestY);
            this.currentLowestY = currentLowestY;
        }

        public SkyLightSectionStorage.SkyDataLayerStorageMap copy() {
            return new SkyLightSectionStorage.SkyDataLayerStorageMap(this.map.clone(), this.topSections.clone(), this.currentLowestY);
        }
    }
}

