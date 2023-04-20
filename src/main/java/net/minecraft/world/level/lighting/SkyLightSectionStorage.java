package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;

public class SkyLightSectionStorage extends LayerLightSectionStorage<SkyDataLayerStorageMap> {
    private static final Direction[] HORIZONTALS;
    private final LongSet sectionsWithSources = new LongOpenHashSet();
    private final LongSet sectionsToAddSourcesTo = new LongOpenHashSet();
    private final LongSet sectionsToRemoveSourcesFrom = new LongOpenHashSet();
    private final LongSet columnsWithSkySources = new LongOpenHashSet();
    private volatile boolean hasSourceInconsistencies;

    protected SkyLightSectionStorage(LightChunkGetter lightChunkGetter) {
        super(LightLayer.SKY, lightChunkGetter, new SkyDataLayerStorageMap(new Long2ObjectOpenHashMap(), new Long2IntOpenHashMap(), Integer.MAX_VALUE));
    }

    protected int getLightValue(long l) {
        return this.getLightValue(l, false);
    }

    protected int getLightValue(long l, boolean bl) {
        long m = SectionPos.blockToSection(l);
        int i = SectionPos.y(m);
        SkyDataLayerStorageMap skyDataLayerStorageMap = bl ? (SkyDataLayerStorageMap)this.updatingSectionData : (SkyDataLayerStorageMap)this.visibleSectionData;
        int j = skyDataLayerStorageMap.topSections.get(SectionPos.getZeroNode(m));
        if (j != skyDataLayerStorageMap.currentLowestY && i < j) {
            DataLayer dataLayer = this.getDataLayer(skyDataLayerStorageMap, m);
            if (dataLayer == null) {
                for(l = BlockPos.getFlatIndex(l); dataLayer == null; dataLayer = this.getDataLayer(skyDataLayerStorageMap, m)) {
                    ++i;
                    if (i >= j) {
                        return 15;
                    }

                    m = SectionPos.offset(m, Direction.UP);
                }
            }

            return dataLayer.get(SectionPos.sectionRelative(BlockPos.getX(l)), SectionPos.sectionRelative(BlockPos.getY(l)), SectionPos.sectionRelative(BlockPos.getZ(l)));
        } else {
            return bl && !this.lightOnInSection(m) ? 0 : 15;
        }
    }

    protected void onNodeAdded(long l) {
        int i = SectionPos.y(l);
        if (((SkyDataLayerStorageMap)this.updatingSectionData).currentLowestY > i) {
            ((SkyDataLayerStorageMap)this.updatingSectionData).currentLowestY = i;
            ((SkyDataLayerStorageMap)this.updatingSectionData).topSections.defaultReturnValue(((SkyDataLayerStorageMap)this.updatingSectionData).currentLowestY);
        }

        long m = SectionPos.getZeroNode(l);
        int j = ((SkyDataLayerStorageMap)this.updatingSectionData).topSections.get(m);
        if (j < i + 1) {
            ((SkyDataLayerStorageMap)this.updatingSectionData).topSections.put(m, i + 1);
            if (this.columnsWithSkySources.contains(m)) {
                this.queueAddSource(l);
                if (j > ((SkyDataLayerStorageMap)this.updatingSectionData).currentLowestY) {
                    long n = SectionPos.asLong(SectionPos.x(l), j - 1, SectionPos.z(l));
                    this.queueRemoveSource(n);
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

    protected void onNodeRemoved(long l) {
        long m = SectionPos.getZeroNode(l);
        boolean bl = this.columnsWithSkySources.contains(m);
        if (bl) {
            this.queueRemoveSource(l);
        }

        int i = SectionPos.y(l);
        if (((SkyDataLayerStorageMap)this.updatingSectionData).topSections.get(m) == i + 1) {
            long n;
            for(n = l; !this.storingLightForSection(n) && this.hasLightDataAtOrBelow(i); n = SectionPos.offset(n, Direction.DOWN)) {
                --i;
            }

            if (this.storingLightForSection(n)) {
                ((SkyDataLayerStorageMap)this.updatingSectionData).topSections.put(m, i + 1);
                if (bl) {
                    this.queueAddSource(n);
                }
            } else {
                ((SkyDataLayerStorageMap)this.updatingSectionData).topSections.remove(m);
            }
        }

        if (bl) {
            this.recheckInconsistencyFlag();
        }

    }

    protected void enableLightSources(long l, boolean bl) {
        this.runAllUpdates();
        if (bl && this.columnsWithSkySources.add(l)) {
            int i = ((SkyDataLayerStorageMap)this.updatingSectionData).topSections.get(l);
            if (i != ((SkyDataLayerStorageMap)this.updatingSectionData).currentLowestY) {
                long m = SectionPos.asLong(SectionPos.x(l), i - 1, SectionPos.z(l));
                this.queueAddSource(m);
                this.recheckInconsistencyFlag();
            }
        } else if (!bl) {
            this.columnsWithSkySources.remove(l);
        }

    }

    protected boolean hasInconsistencies() {
        return super.hasInconsistencies() || this.hasSourceInconsistencies;
    }

    protected DataLayer createDataLayer(long l) {
        DataLayer dataLayer = (DataLayer)this.queuedSections.get(l);
        if (dataLayer != null) {
            return dataLayer;
        } else {
            int i = ((SkyDataLayerStorageMap)this.updatingSectionData).topSections.get(SectionPos.getZeroNode(l));
            if (i != ((SkyDataLayerStorageMap)this.updatingSectionData).currentLowestY && SectionPos.y(l) < i) {
                DataLayer dataLayer2;
                for(long m = SectionPos.offset(l, Direction.UP); (dataLayer2 = this.getDataLayer(m, true)) == null; m = SectionPos.offset(m, Direction.UP)) {
                }

                return repeatFirstLayer(dataLayer2);
            } else {
                return this.lightOnInSection(l) ? new DataLayer(15) : new DataLayer();
            }
        }
    }

    private static DataLayer repeatFirstLayer(DataLayer dataLayer) {
        if (dataLayer.isDefinitelyHomogenous()) {
            return dataLayer.copy();
        } else {
            byte[] bs = dataLayer.getData();
            byte[] cs = new byte[2048];

            for(int i = 0; i < 16; ++i) {
                System.arraycopy(bs, 0, cs, i * 128, 128);
            }

            return new DataLayer(cs);
        }
    }

    protected void markNewInconsistencies(LayerLightEngine<SkyDataLayerStorageMap, ?> layerLightEngine, boolean bl, boolean bl2) {
        super.markNewInconsistencies(layerLightEngine, bl, bl2);
        if (bl) {
            LongIterator var4;
            long l;
            int gb;
            int j;
            if (!this.sectionsToAddSourcesTo.isEmpty()) {
                var4 = this.sectionsToAddSourcesTo.iterator();

                label160:
                while(true) {
                    while(true) {
                        do {
                            do {
                                do {
                                    if (!var4.hasNext()) {
                                        break label160;
                                    }

                                    l = (Long)var4.next();
                                    gb = this.getLevel(l);
                                } while(gb == 2);
                            } while(this.sectionsToRemoveSourcesFrom.contains(l));
                        } while(!this.sectionsWithSources.add(l));

                        int k;
                        if (gb == 1) {
                            this.clearQueuedSectionBlocks(layerLightEngine, l);
                            if (!this.getDataLayer(l, true).isDefinitelyFilledWith(15)) {
                                ((SkyDataLayerStorageMap)this.updatingSectionData).setLayer(l, new DataLayer(15));
                                ((SkyDataLayerStorageMap)this.updatingSectionData).clearCache();
                                this.changedSections.add(l);
                                this.markSectionAndNeighborsAsAffected(l);
                            }

                            j = SectionPos.sectionToBlockCoord(SectionPos.x(l));
                            k = SectionPos.sectionToBlockCoord(SectionPos.y(l));
                            int m = SectionPos.sectionToBlockCoord(SectionPos.z(l));
                            Direction[] var11 = HORIZONTALS;
                            int z = var11.length;

                            long bb;
                            for(int var13 = 0; var13 < z; ++var13) {
                                Direction direction = var11[var13];
                                bb = SectionPos.offset(l, direction);
                                if ((this.sectionsToRemoveSourcesFrom.contains(bb) || !this.sectionsWithSources.contains(bb) && !this.sectionsToAddSourcesTo.contains(bb)) && this.storingLightForSection(bb)) {
                                    for(int o = 0; o < 16; ++o) {
                                        for(int p = 0; p < 16; ++p) {
                                            long w;
                                            long x;
                                            switch (direction) {
                                                case NORTH:
                                                    w = BlockPos.asLong(j + o, k + p, m);
                                                    x = BlockPos.asLong(j + o, k + p, m - 1);
                                                    break;
                                                case SOUTH:
                                                    w = BlockPos.asLong(j + o, k + p, m + 16 - 1);
                                                    x = BlockPos.asLong(j + o, k + p, m + 16);
                                                    break;
                                                case WEST:
                                                    w = BlockPos.asLong(j, k + o, m + p);
                                                    x = BlockPos.asLong(j - 1, k + o, m + p);
                                                    break;
                                                default:
                                                    w = BlockPos.asLong(j + 16 - 1, k + o, m + p);
                                                    x = BlockPos.asLong(j + 16, k + o, m + p);
                                            }

                                            layerLightEngine.checkEdge(w, x, layerLightEngine.computeLevelFromNeighbor(w, x, 0), true);
                                        }
                                    }
                                }
                            }

                            for(int y = 0; y < 16; ++y) {
                                for(z = 0; z < 16; ++z) {
                                    long ab = BlockPos.asLong(SectionPos.sectionToBlockCoord(SectionPos.x(l), y), SectionPos.sectionToBlockCoord(SectionPos.y(l)), SectionPos.sectionToBlockCoord(SectionPos.z(l), z));
                                    bb = BlockPos.asLong(SectionPos.sectionToBlockCoord(SectionPos.x(l), y), SectionPos.sectionToBlockCoord(SectionPos.y(l)) - 1, SectionPos.sectionToBlockCoord(SectionPos.z(l), z));
                                    layerLightEngine.checkEdge(ab, bb, layerLightEngine.computeLevelFromNeighbor(ab, bb, 0), true);
                                }
                            }
                        } else {
                            for(j = 0; j < 16; ++j) {
                                for(k = 0; k < 16; ++k) {
                                    long eb = BlockPos.asLong(SectionPos.sectionToBlockCoord(SectionPos.x(l), j), SectionPos.sectionToBlockCoord(SectionPos.y(l), 15), SectionPos.sectionToBlockCoord(SectionPos.z(l), k));
                                    layerLightEngine.checkEdge(Long.MAX_VALUE, eb, 0, true);
                                }
                            }
                        }
                    }
                }
            }

            this.sectionsToAddSourcesTo.clear();
            if (!this.sectionsToRemoveSourcesFrom.isEmpty()) {
                var4 = this.sectionsToRemoveSourcesFrom.iterator();

                label90:
                while(true) {
                    do {
                        do {
                            if (!var4.hasNext()) {
                                break label90;
                            }

                            l = (Long)var4.next();
                        } while(!this.sectionsWithSources.remove(l));
                    } while(!this.storingLightForSection(l));

                    for(gb = 0; gb < 16; ++gb) {
                        for(j = 0; j < 16; ++j) {
                            long ib = BlockPos.asLong(SectionPos.sectionToBlockCoord(SectionPos.x(l), gb), SectionPos.sectionToBlockCoord(SectionPos.y(l), 15), SectionPos.sectionToBlockCoord(SectionPos.z(l), j));
                            layerLightEngine.checkEdge(Long.MAX_VALUE, ib, 15, false);
                        }
                    }
                }
            }

            this.sectionsToRemoveSourcesFrom.clear();
            this.hasSourceInconsistencies = false;
        }
    }

    protected boolean hasLightDataAtOrBelow(int i) {
        return i >= ((SkyDataLayerStorageMap)this.updatingSectionData).currentLowestY;
    }

    protected boolean isAboveData(long l) {
        long m = SectionPos.getZeroNode(l);
        int i = ((SkyDataLayerStorageMap)this.updatingSectionData).topSections.get(m);
        return i == ((SkyDataLayerStorageMap)this.updatingSectionData).currentLowestY || SectionPos.y(l) >= i;
    }

    protected boolean lightOnInSection(long l) {
        long m = SectionPos.getZeroNode(l);
        return this.columnsWithSkySources.contains(m);
    }

    static {
        HORIZONTALS = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
    }

    protected static final class SkyDataLayerStorageMap extends DataLayerStorageMap<SkyDataLayerStorageMap> {
        int currentLowestY;
        final Long2IntOpenHashMap topSections;

        public SkyDataLayerStorageMap(Long2ObjectOpenHashMap<DataLayer> long2ObjectOpenHashMap, Long2IntOpenHashMap long2IntOpenHashMap, int i) {
            super(long2ObjectOpenHashMap);
            this.topSections = long2IntOpenHashMap;
            long2IntOpenHashMap.defaultReturnValue(i);
            this.currentLowestY = i;
        }

        public SkyDataLayerStorageMap copy() {
            return new SkyDataLayerStorageMap(this.map.clone(), this.topSections.clone(), this.currentLowestY);
        }
    }
}

