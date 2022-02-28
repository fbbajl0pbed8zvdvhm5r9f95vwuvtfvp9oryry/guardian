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

    public PoiManager(Path folder, DataFixer fixerUpper, boolean sync, LevelHeightAccessor levelHeightAccessor) {
        super(folder, PoiSection::codec, PoiSection::new, fixerUpper, DataFixTypes.POI_CHUNK, sync, levelHeightAccessor);
        this.distanceTracker = new PoiManager.DistanceTracker();
    }

    public void add(BlockPos pos, PoiType poiType) {
        this.getOrCreate(SectionPos.asLong(pos)).add(pos, poiType);
    }

    public void remove(BlockPos pos) {
        this.getOrLoad(SectionPos.asLong(pos)).ifPresent(section -> section.remove(pos));
    }

    public long getCountInRange(Predicate<PoiType> typePredicate, BlockPos pos, int distance, PoiManager.Occupancy status) {
        return this.getInRange(typePredicate, pos, distance, status).count();
    }

    public boolean existsAtPosition(PoiType type, BlockPos pos) {
        return this.exists(pos, type::equals);
    }

    public Stream<PoiRecord> getInSquare(Predicate<PoiType> typePredicate, BlockPos pos, int distance, PoiManager.Occupancy status) {
        int i = Math.floorDiv(distance, 16) + 1;
        return ChunkPos.rangeClosed(new ChunkPos(pos), i).flatMap(posx -> this.getInChunk(typePredicate, posx, status)).filter(global -> {
            BlockPos blockPos2 = global.getPos();
            return Math.abs(blockPos2.getX() - pos.getX()) <= distance && Math.abs(blockPos2.getZ() - pos.getZ()) <= distance;
        });
    }

    public Stream<PoiRecord> getInRange(Predicate<PoiType> typePredicate, BlockPos pos, int distance, PoiManager.Occupancy status) {
        int i = distance * distance;
        return this.getInSquare(typePredicate, pos, distance, status).filter(poiRecord -> poiRecord.getPos().distSqr(pos) <= i);
    }

    @VisibleForDebug
    public Stream<PoiRecord> getInChunk(Predicate<PoiType> typePredicate, ChunkPos posChunk, PoiManager.Occupancy status) {
        return IntStream.range(this.levelHeightAccessor.getMinSection(), this.levelHeightAccessor.getMaxSection())
            .boxed()
            .map(y -> this.getOrLoad(SectionPos.of(posChunk, y).asLong()))
            .filter(Optional::isPresent)
            .flatMap(section -> section.get().getRecords(typePredicate, status));
    }

    public Stream<BlockPos> findAll(Predicate<PoiType> typePredicate, Predicate<BlockPos> posPredicate, BlockPos pos, int distance, PoiManager.Occupancy status) {
        return this.getInRange(typePredicate, pos, distance, status).map(PoiRecord::getPos).filter(posPredicate);
    }

    public Stream<BlockPos> findAllClosestFirst(
        Predicate<PoiType> typePredicate, Predicate<BlockPos> posPredicate, BlockPos entityPos, int distance, PoiManager.Occupancy occupancy
    ) {
        return this.findAll(typePredicate, posPredicate, entityPos, distance, occupancy)
            .sorted(Comparator.comparingDouble(foundPos -> foundPos.distSqr(entityPos)));
    }

    public Optional<BlockPos> find(Predicate<PoiType> typePredicate, Predicate<BlockPos> posPredicate, BlockPos pos, int distance, PoiManager.Occupancy status) {
        return this.findAll(typePredicate, posPredicate, pos, distance, status).findFirst();
    }

    public Optional<BlockPos> findClosest(Predicate<PoiType> typePredicate, BlockPos pos, int distance, PoiManager.Occupancy status) {
        return this.getInRange(typePredicate, pos, distance, status).map(PoiRecord::getPos).min(Comparator.comparingDouble(foundPos -> foundPos.distSqr(pos)));
    }

    public Optional<BlockPos> findClosest(
        Predicate<PoiType> typePredicate, Predicate<BlockPos> posPredicate, BlockPos pos, int distance, PoiManager.Occupancy status
    ) {
        return this.getInRange(typePredicate, pos, distance, status)
            .map(PoiRecord::getPos)
            .filter(posPredicate)
            .min(Comparator.comparingDouble(foundPos -> foundPos.distSqr(pos)));
    }

    public Optional<BlockPos> take(Predicate<PoiType> typePredicate, Predicate<BlockPos> posPredicate, BlockPos pos, int distance) {
        return this.getInRange(typePredicate, pos, distance, PoiManager.Occupancy.HAS_SPACE)
            .filter(foundPos -> posPredicate.test(foundPos.getPos()))
            .findFirst()
            .map(validPos -> {
                validPos.acquireTicket();
                return validPos.getPos();
            });
    }

    public Optional<BlockPos> getRandom(
        Predicate<PoiType> typePredicate, Predicate<BlockPos> posPredicate, PoiManager.Occupancy status, BlockPos pos, int distance, Random rand
    ) {
        List<PoiRecord> list = this.getInRange(typePredicate, pos, distance, status).collect(Collectors.toList());
        Collections.shuffle(list, rand);
        return list.stream().filter(foundPos -> posPredicate.test(foundPos.getPos())).findFirst().map(PoiRecord::getPos);
    }

    public boolean release(BlockPos pos) {
        return this.getOrLoad(SectionPos.asLong(pos))
            .map(optional -> optional.release(pos))
            .orElseThrow(() -> Util.pauseInIde(new IllegalStateException("POI never registered at " + pos)));
    }

    public boolean exists(BlockPos pos, Predicate<PoiType> typePredicate) {
        return this.getOrLoad(SectionPos.asLong(pos)).map(optional -> optional.exists(pos, typePredicate)).orElse(false);
    }

    public Optional<PoiType> getType(BlockPos pos) {
        return this.getOrLoad(SectionPos.asLong(pos)).flatMap(optional -> optional.getType(pos));
    }

    @Deprecated
    @VisibleForDebug
    public int getFreeTickets(BlockPos pos) {
        return this.getOrLoad(SectionPos.asLong(pos)).map(optional -> optional.getFreeTickets(pos)).orElse(0);
    }

    public int sectionsToVillage(SectionPos sectionPos) {
        this.distanceTracker.runAllUpdates();
        return this.distanceTracker.getLevel(sectionPos.asLong());
    }

    boolean isVillageCenter(long chunkPos) {
        Optional<PoiSection> optional = this.get(chunkPos);
        return optional == null
            ? false
            : optional.<Boolean>map(optionalx -> optionalx.getRecords(PoiType.ALL, PoiManager.Occupancy.IS_OCCUPIED).count() > 0L).orElse(false);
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
        Util.ifElse(this.getOrLoad(sectionPos.asLong()), optional -> optional.refresh(consumer -> {
            if (mayHavePoi(section)) {
                this.updateFromSection(section, sectionPos, consumer);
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
                sectionx -> {
                    BlockState blockState = section.getBlockState(
                        SectionPos.sectionRelative(sectionx.getX()), SectionPos.sectionRelative(sectionx.getY()), SectionPos.sectionRelative(sectionx.getZ())
                    );
                    PoiType.forState(blockState).ifPresent(poiType -> posToTypeConsumer.accept(sectionx, poiType));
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
        ANY(test -> true);

        private final Predicate<? super PoiRecord> test;

        Occupancy(Predicate<? super PoiRecord> test) {
            this.test = test;
        }

        public Predicate<? super PoiRecord> getTest() {
            return this.test;
        }
    }
}

