package net.minecraft.gametest.framework;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;

public class GameTestBatchRunner {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final BlockPos firstTestNorthWestCorner;
    final ServerLevel level;
    private final GameTestTicker testTicker;
    private final int testsPerRow;
    private final List<GameTestInfo> allTestInfos;
    private final List<Pair<GameTestBatch, Collection<GameTestInfo>>> batches;
    private int count;
    private AABB rowBounds;
    private final BlockPos.MutableBlockPos nextTestNorthWestCorner;

    public GameTestBatchRunner(Collection<GameTestBatch> collection, BlockPos blockPos, Rotation rotation, ServerLevel serverLevel, GameTestTicker gameTestTicker, int i) {
        this.nextTestNorthWestCorner = blockPos.mutable();
        this.rowBounds = new AABB(this.nextTestNorthWestCorner);
        this.firstTestNorthWestCorner = blockPos;
        this.level = serverLevel;
        this.testTicker = gameTestTicker;
        this.testsPerRow = i;
        this.batches = (List)collection.stream().map((gameTestBatch) -> {
            Collection<GameTestInfo> collection = (Collection)gameTestBatch.getTestFunctions().stream().map((testFunction) -> {
                return new GameTestInfo(testFunction, rotation, serverLevel);
            }).collect(ImmutableList.toImmutableList());
            return Pair.of(gameTestBatch, collection);
        }).collect(ImmutableList.toImmutableList());
        this.allTestInfos = (List)this.batches.stream().flatMap((pair) -> {
            return ((Collection)pair.getSecond()).stream();
        }).collect(ImmutableList.toImmutableList());
    }

    public List<GameTestInfo> getTestInfos() {
        return this.allTestInfos;
    }

    public void start() {
        this.runBatch(0);
    }

    void runBatch(final int i) {
        if (i < this.batches.size()) {
            Pair<GameTestBatch, Collection<GameTestInfo>> pair = (Pair)this.batches.get(i);
            final GameTestBatch gameTestBatch = (GameTestBatch)pair.getFirst();
            Collection<GameTestInfo> collection = (Collection)pair.getSecond();
            Map<GameTestInfo, BlockPos> map = this.createStructuresForBatch(collection);
            String string = gameTestBatch.getName();
            LOGGER.info((String)"Running test batch '{}' ({} tests)...", (Object)string, (Object)collection.size());
            gameTestBatch.runBeforeBatchFunction(this.level);
            final MultipleTestTracker multipleTestTracker = new MultipleTestTracker();
            Objects.requireNonNull(multipleTestTracker);
            collection.forEach(multipleTestTracker::addTestToTrack);
            multipleTestTracker.addListener(new GameTestListener() {
                private void testCompleted() {
                    if (multipleTestTracker.isDone()) {
                        gameTestBatch.runAfterBatchFunction(GameTestBatchRunner.this.level);
                        GameTestBatchRunner.this.runBatch(i + 1);
                    }

                }

                public void testStructureLoaded(GameTestInfo gameTestInfo) {
                }

                public void testPassed(GameTestInfo gameTestInfo) {
                    this.testCompleted();
                }

                public void testFailed(GameTestInfo gameTestInfo) {
                    this.testCompleted();
                }
            });
            collection.forEach((gameTestInfo) -> {
                BlockPos blockPos = (BlockPos)map.get(gameTestInfo);
                GameTestRunner.runTest(gameTestInfo, blockPos, this.testTicker);
            });
        }
    }

    private Map<GameTestInfo, BlockPos> createStructuresForBatch(Collection<GameTestInfo> collection) {
        Map<GameTestInfo, BlockPos> map = Maps.newHashMap();
        Iterator var3 = collection.iterator();

        while(var3.hasNext()) {
            GameTestInfo gameTestInfo = (GameTestInfo)var3.next();
            BlockPos blockPos = new BlockPos(this.nextTestNorthWestCorner);
            StructureBlockEntity structureBlockEntity = StructureUtils.spawnStructure(gameTestInfo.getStructureName(), blockPos, gameTestInfo.getRotation(), 2, this.level, true);
            AABB aABB = StructureUtils.getStructureBounds(structureBlockEntity);
            gameTestInfo.setStructureBlockPos(structureBlockEntity.getBlockPos());
            map.put(gameTestInfo, new BlockPos(this.nextTestNorthWestCorner));
            this.rowBounds = this.rowBounds.minmax(aABB);
            this.nextTestNorthWestCorner.move((int)aABB.getXsize() + 5, 0, 0);
            if (this.count++ % this.testsPerRow == this.testsPerRow - 1) {
                this.nextTestNorthWestCorner.move(0, 0, (int)this.rowBounds.getZsize() + 6);
                this.nextTestNorthWestCorner.setX(this.firstTestNorthWestCorner.getX());
                this.rowBounds = new AABB(this.nextTestNorthWestCorner);
            }
        }

        return map;
    }
}

