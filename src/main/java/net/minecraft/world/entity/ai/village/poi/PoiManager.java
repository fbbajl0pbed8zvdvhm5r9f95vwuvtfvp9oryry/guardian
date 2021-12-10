package net.minecraft.world.entity.ai.village.poi;

import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.SectionTracker;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.storage.SectionStorage;

public class PoiManager extends SectionStorage<PoiSection> {
    public static final int MAX_VILLAGE_DISTANCE = 6;
    public static final int VILLAGE_SECTION_SIZE = 1;
    private final PoiManager.DistanceTracker distanceTracker;
    private final LongSet loadedChunks = new LongOpenHashSet();

    public PoiManager(Path path, DataFixer dataFixer, boolean bl, LevelHeightAccessor levelHeightAccessor) {
        super(path, PoiSection::codec, PoiSection::new, dataFixer, DataFixTypes.POI_CHUNK, bl, levelHeightAccessor);
        this.distanceTracker = new PoiManager.DistanceTracker();
    }

    public void add(BlockPos pos, PoiType poiType) {
        this.getOrCreate(SectionPos.asLong(pos)).add(pos, poiType);
    }

    public void remove(BlockPos pos) {
        this.getOrLoad(SectionPos.asLong(pos)).ifPresent(poiSection -> poiSection.remove(pos));
    }

    public long getCountInRange(Predicate<PoiType> predicate, BlockPos pos, int distance, PoiManager.Occupancy status) {
        return this.getInRange(predicate, pos, distance, status).count();
    }

    public boolean existsAtPosition(PoiType type, BlockPos pos) {
        return this.exists(pos, type::equals);
    }

    public Stream<PoiRecord> getInSquare(Predicate<PoiType> typePredicate, BlockPos pos, int distance, PoiManager.Occupancy status) {
        int i = Math.floorDiv(distance, 16) + 1;
        return ChunkPos.rangeClosed(new ChunkPos(pos), i).flatMap(chunkPos -> this.getInChunk(typePredicate, chunkPos, status)).filter(poiRecord -> {
            BlockPos blockPos2 = poiRecord.getPos();
            return Math.abs(blockPos2.getX() - pos.getX()) <= distance && Math.abs(blockPos2.getZ() - pos.getZ()) <= distance;
        });
    }

    public Stream<PoiRecord> getInRange(Predicate<PoiType> predicate, BlockPos blockPos, int i, PoiManager.Occupancy occupancy) {
        int j = i * i;
        return this.getInSquare(predicate, blockPos, i, occupancy).filter(poiRecord -> poiRecord.getPos().distSqr(blockPos) <= j);
    }

    @VisibleForDebug
    public Stream<PoiRecord> getInChunk(Predicate<PoiType> predicate, ChunkPos posChunk, PoiManager.Occupancy status) {
        return IntStream.range(this.levelHeightAccessor.getMinSection(), this.levelHeightAccessor.getMaxSection())
            .boxed()
            .map(integer -> this.getOrLoad(SectionPos.of(posChunk, integer).asLong()))
            .filter(Optional::isPresent)
            .flatMap(optional -> optional.get().getRecords(predicate, status));
    }

    public Stream<BlockPos> findAll(Predicate<PoiType> typePredicate, Predicate<BlockPos> posPredicate, BlockPos pos, int distance, PoiManager.Occupancy status) {
        return this.getInRange(typePredicate, pos, distance, status).map(PoiRecord::getPos).filter(posPredicate);
    }

    public Stream<BlockPos> findAllClosestFirst(
        Predicate<PoiType> predicate, Predicate<BlockPos> predicate2, BlockPos blockPos, int i, PoiManager.Occupancy occupancy
    ) {
        return this.findAll(predicate, predicate2, blockPos, i, occupancy).sorted(Comparator.comparingDouble(blockPos2 -> blockPos2.distSqr(blockPos)));
    }

    public Optional<BlockPos> find(Predicate<PoiType> typePredicate, Predicate<BlockPos> posPredicate, BlockPos pos, int distance, PoiManager.Occupancy status) {
        return this.findAll(typePredicate, posPredicate, pos, distance, status).findFirst();
    }

    public Optional<BlockPos> findClosest(Predicate<PoiType> predicate, BlockPos blockPos, int i, PoiManager.Occupancy occupancy) {
        return this.getInRange(predicate, blockPos, i, occupancy)
            .map(PoiRecord::getPos)
            .min(Comparator.comparingDouble(blockPos2 -> blockPos2.distSqr(blockPos)));
    }

    public Optional<BlockPos> findClosest(
        Predicate<PoiType> predicate, Predicate<BlockPos> predicate2, BlockPos blockPos, int i, PoiManager.Occupancy occupancy
    ) {
        return this.getInRange(predicate, blockPos, i, occupancy)
            .map(PoiRecord::getPos)
            .filter(predicate2)
            .min(Comparator.comparingDouble(blockPos2 -> blockPos2.distSqr(blockPos)));
    }

    public Optional<BlockPos> take(Predicate<PoiType> typePredicate, Predicate<BlockPos> posPredicate, BlockPos pos, int distance) {
        return this.getInRange(typePredicate, pos, distance, PoiManager.Occupancy.HAS_SPACE)
            .filter(poiRecord -> posPredicate.test(poiRecord.getPos()))
            .findFirst()
            .map(poiRecord -> {
                poiRecord.acquireTicket();
                return poiRecord.getPos();
            });
    }

    public Optional<BlockPos> getRandom(
        Predicate<PoiType> typePredicate, Predicate<BlockPos> posPredicate, PoiManager.Occupancy status, BlockPos pos, int distance, Random rand
    ) {
        List<PoiRecord> list = this.getInRange(typePredicate, pos, distance, status).collect(Collectors.toList());
        Collections.shuffle(list, rand);
        return list.stream().filter(poiRecord -> posPredicate.test(poiRecord.getPos())).findFirst().map(PoiRecord::getPos);
    }

    public boolean release(BlockPos pos) {
        return this.getOrLoad(SectionPos.asLong(pos))
            .map(poiSection -> poiSection.release(pos))
            .orElseThrow(() -> Util.pauseInIde(new IllegalStateException("POI never registered at " + pos)));
    }

    public boolean exists(BlockPos pos, Predicate<PoiType> predicate) {
        return this.getOrLoad(SectionPos.asLong(pos)).map(poiSection -> poiSection.exists(pos, predicate)).orElse(false);
    }

    public Optional<PoiType> getType(BlockPos pos) {
        return this.getOrLoad(SectionPos.asLong(pos)).flatMap(poiSection -> poiSection.getType(pos));
    }

    @Deprecated
    @VisibleForDebug
    public int getFreeTickets(BlockPos blockPos) {
        return this.getOrLoad(SectionPos.asLong(blockPos)).map(poiSection -> poiSection.getFreeTickets(blockPos)).orElse(0);
    }

    public int sectionsToVillage(SectionPos sectionPos) {
        this.distanceTracker.runAllUpdates();
        return this.distanceTracker.getLevel(sectionPos.asLong());
    }

    boolean isVillageCenter(long l) {
        Optional<PoiSection> optional = this.get(l);
        return optional == null
            ? false
            : optional.<Boolean>map(poiSection -> poiSection.getRecords(PoiType.ALL, PoiManager.Occupancy.IS_OCCUPIED).count() > 0L).orElse(false);
    }

    @Override
    public void tick(BooleanSupplier aheadOfTime) {
        super.tick(aheadOfTime);
        this.distanceTracker.runAllUpdates();
    }

    @Override
    protected void setDirty(long sectionPos) {
        super.setDirty(sectionPos);
        this.distanceTracker.update(sectionPos, this.distanceTracker.getLevelFromSource(sectionPos), false);
    }

    @Override
    protected void onSectionLoad(long sectionKey) {
        this.distanceTracker.update(sectionKey, this.distanceTracker.getLevelFromSource(sectionKey), false);
    }

    public void checkConsistencyWithBlocks(ChunkPos pos, LevelChunkSection section) {
        SectionPos sectionPos = SectionPos.of(pos, SectionPos.blockToSectionCoord(section.bottomBlockY()));
        Util.ifElse(this.getOrLoad(sectionPos.asLong()), poiSection -> poiSection.refresh(biConsumer -> {
            if (mayHavePoi(section)) {
                this.updateFromSection(section, sectionPos, biConsumer);
            }
        }), () -> {
            if (mayHavePoi(section)) {
                PoiSection poiSection = this.getOrCreate(sectionPos.asLong());
                this.updateFromSection(section, sectionPos, poiSection::add);
            }
        });
    }

    private static boolean mayHavePoi(LevelChunkSection section) {
        return section.maybeHas(PoiType.ALL_STATES::contains);
    }

    private void updateFromSection(LevelChunkSection section, SectionPos sectionPos, BiConsumer<BlockPos, PoiType> posToTypeConsumer) {
        sectionPos.blocksInside()
            .forEach(
                blockPos -> {
                    BlockState blockState = section.getBlockState(
                        SectionPos.sectionRelative(blockPos.getX()), SectionPos.sectionRelative(blockPos.getY()), SectionPos.sectionRelative(blockPos.getZ())
                    );
                    PoiType.forState(blockState).ifPresent(poiType -> posToTypeConsumer.accept(blockPos, poiType));
                }
            );
    }

    public void ensureLoadedAndValid(LevelReader levelReader, BlockPos pos, int coordinateOffset) {
        SectionPos.aroundChunk(
                new ChunkPos(pos), Math.floorDiv(coordinateOffset, 16), this.levelHeightAccessor.getMinSection(), this.levelHeightAccessor.getMaxSection()
            )
            .map(sectionPos -> Pair.of(sectionPos, this.getOrLoad(sectionPos.asLong())))
            .filter(pair -> !pair.getSecond().map(PoiSection::isValid).orElse(false))
            .map(pair -> pair.getFirst().chunk())
            .filter(chunkPos -> this.loadedChunks.add(chunkPos.toLong()))
            .forEach(chunkPos -> levelReader.getChunk(chunkPos.x, chunkPos.z, ChunkStatus.EMPTY));
    }

    final class DistanceTracker extends SectionTracker {
        private final Long2ByteMap levels = new Long2ByteOpenHashMap();

        protected DistanceTracker() {
            super(7, 16, 256);
            this.levels.defaultReturnValue((byte)7);
        }

        @Override
        protected int getLevelFromSource(long pos) {
            return PoiManager.this.isVillageCenter(pos) ? 0 : 7;
        }

        @Override
        protected int getLevel(long sectionPos) {
            return this.levels.get(sectionPos);
        }

        @Override
        protected void setLevel(long sectionPos, int level) {
            if (level > 6) {
                this.levels.remove(sectionPos);
            } else {
                this.levels.put(sectionPos, (byte)level);
            }
        }

        public void runAllUpdates() {
            super.runUpdates(Integer.MAX_VALUE);
        }
    }

    public enum Occupancy {
        HAS_SPACE(PoiRecord::hasSpace),
        IS_OCCUPIED(PoiRecord::isOccupied),
        ANY(poiRecord -> true);

        private final Predicate<? super PoiRecord> test;

        Occupancy(Predicate<? super PoiRecord> predicate) {
            this.test = predicate;
        }

        public Predicate<? super PoiRecord> getTest() {
            return this.test;
        }
    }
}

