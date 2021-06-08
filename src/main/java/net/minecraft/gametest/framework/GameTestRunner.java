package net.minecraft.gametest.framework;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.google.common.collect.Streams;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.apache.commons.lang3.mutable.MutableInt;

public class GameTestRunner {
    private static final int MAX_TESTS_PER_BATCH = 100;
    public static final int PADDING_AROUND_EACH_STRUCTURE = 2;
    public static final int SPACE_BETWEEN_COLUMNS = 5;
    public static final int SPACE_BETWEEN_ROWS = 6;
    public static final int DEFAULT_TESTS_PER_ROW = 8;

    public static void runTest(GameTestInfo testInfo, BlockPos pos, GameTestTicker testTicker) {
        testInfo.startExecution();
        testTicker.add(testInfo);
        testInfo.addListener(new ReportGameListener(testInfo, testTicker, pos));
        testInfo.spawnStructure(pos, 2);
    }

    public static Collection<GameTestInfo> runTestBatches(
        Collection<GameTestBatch> testBatches, BlockPos pos, Rotation rotation, ServerLevel serverLevel, GameTestTicker testTicker, int testsPerRow
    ) {
        GameTestBatchRunner gameTestBatchRunner = new GameTestBatchRunner(testBatches, pos, rotation, serverLevel, testTicker, testsPerRow);
        gameTestBatchRunner.start();
        return gameTestBatchRunner.getTestInfos();
    }

    public static Collection<GameTestInfo> runTests(
        Collection<TestFunction> testFunctions, BlockPos pos, Rotation rotation, ServerLevel serverLevel, GameTestTicker testTicker, int testsPerRow
    ) {
        return runTestBatches(groupTestsIntoBatches(testFunctions), pos, rotation, serverLevel, testTicker, testsPerRow);
    }

    public static Collection<GameTestBatch> groupTestsIntoBatches(Collection<TestFunction> testFunctions) {
        Map<String, List<TestFunction>> map = testFunctions.stream().collect(Collectors.groupingBy(TestFunction::getBatchName));
        return map.entrySet()
            .stream()
            .flatMap(
                function -> {
                    String string = function.getKey();
                    Consumer<ServerLevel> consumer = GameTestRegistry.getBeforeBatchFunction(string);
                    Consumer<ServerLevel> consumer2 = GameTestRegistry.getAfterBatchFunction(string);
                    MutableInt mutableInt = new MutableInt();
                    Collection<TestFunction> collection = function.getValue();
                    return Streams.stream(Iterables.partition(collection, 100))
                        .map(
                            list -> new GameTestBatch(
                                string + ":" + mutableInt.incrementAndGet(),
                                ImmutableList.copyOf((Collection<? extends TestFunction>)list),
                                consumer,
                                consumer2
                            )
                        );
                }
            )
            .collect(ImmutableList.toImmutableList());
    }

    public static void clearAllTests(ServerLevel serverLevel, BlockPos pos, GameTestTicker testTicker, int radius) {
        testTicker.clear();
        BlockPos blockPos = pos.offset(-radius, 0, -radius);
        BlockPos blockPos2 = pos.offset(radius, 0, radius);
        BlockPos.betweenClosedStream(blockPos, blockPos2)
            .filter(posInArea -> serverLevel.getBlockState(posInArea).is(Blocks.STRUCTURE_BLOCK))
            .forEach(structureBlockPos -> {
                StructureBlockEntity structureBlockEntity = (StructureBlockEntity)serverLevel.getBlockEntity(structureBlockPos);
                BlockPos blockPosx = structureBlockEntity.getBlockPos();
                BoundingBox boundingBox = StructureUtils.getStructureBoundingBox(structureBlockEntity);
                StructureUtils.clearSpaceForStructure(boundingBox, blockPosx.getY(), serverLevel);
            });
    }

    public static void clearMarkers(ServerLevel serverLevel) {
        DebugPackets.sendGameTestClearPacket(serverLevel);
    }
}

