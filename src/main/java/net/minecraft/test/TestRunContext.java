package net.minecraft.test;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.LongArraySet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.block.entity.TestInstanceBlockEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.DebugInfoSender;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Util;
import net.minecraft.util.math.ChunkPos;
import org.slf4j.Logger;

public class TestRunContext {
    public static final int DEFAULT_TESTS_PER_ROW = 8;
    private static final Logger LOGGER = LogUtils.getLogger();
    final ServerWorld world;
    private final TestManager manager;
    private final List<GameTestState> states;
    private ImmutableList<GameTestBatch> batches;
    final List<BatchListener> batchListeners = Lists.newArrayList();
    private final List<GameTestState> toBeRetried = Lists.newArrayList();
    private final TestRunContext.Batcher batcher;
    private boolean stopped = true;
    @Nullable
    private RegistryEntry<TestEnvironmentDefinition> environment;
    private final TestRunContext.TestStructureSpawner reuseSpawner;
    private final TestRunContext.TestStructureSpawner initialSpawner;
    final boolean stopAfterFailure;
    private final boolean field_61881;

    protected TestRunContext(
        TestRunContext.Batcher batcher,
        Collection<GameTestBatch> batches,
        ServerWorld world,
        TestManager manager,
        TestRunContext.TestStructureSpawner reuseSpawner,
        TestRunContext.TestStructureSpawner initialSpawner,
        boolean stopAfterFailure,
        boolean bl
    ) {
        this.world = world;
        this.manager = manager;
        this.batcher = batcher;
        this.reuseSpawner = reuseSpawner;
        this.initialSpawner = initialSpawner;
        this.batches = ImmutableList.copyOf(batches);
        this.stopAfterFailure = stopAfterFailure;
        this.field_61881 = bl;
        this.states = this.batches.stream().flatMap(batch -> batch.states().stream()).collect(Util.toArrayList());
        manager.setRunContext(this);
        this.states.forEach(state -> state.addListener(new StructureTestListener()));
    }

    public List<GameTestState> getStates() {
        return this.states;
    }

    public void start() {
        this.stopped = false;
        this.runBatch(0);
    }

    public void clear() {
        this.stopped = true;
        if (this.environment != null) {
            this.clearEnvironment();
        }
    }

    public void retry(GameTestState state) {
        GameTestState gameTestState = state.copy();
        state.streamListeners().forEach(listener -> listener.onRetry(state, gameTestState, this));
        this.states.add(gameTestState);
        this.toBeRetried.add(gameTestState);
        if (this.stopped) {
            this.onFinish();
        }
    }

    void runBatch(final int batchIndex) {
        if (batchIndex >= this.batches.size()) {
            this.clearEnvironment();
            this.onFinish();
        } else {
            if (batchIndex > 0 && this.field_61881) {
                GameTestBatch gameTestBatch = this.batches.get(batchIndex - 1);
                gameTestBatch.states().forEach(gameTestState -> {
                    TestInstanceBlockEntity testInstanceBlockEntity = gameTestState.getTestInstanceBlockEntity();
                    TestInstanceUtil.clearArea(testInstanceBlockEntity.getBlockBox(), this.world);
                    this.world.breakBlock(testInstanceBlockEntity.getPos(), false);
                });
            }

            final GameTestBatch gameTestBatch2 = this.batches.get(batchIndex);
            this.reuseSpawner.onBatch(this.world);
            this.initialSpawner.onBatch(this.world);
            Collection<GameTestState> collection = this.prepareStructures(gameTestBatch2.states());
            LOGGER.info(
                "Running test environment '{}' batch {} ({} tests)...", gameTestBatch2.environment().getIdAsString(), gameTestBatch2.index(), collection.size()
            );
            this.clearEnvironment();
            this.environment = gameTestBatch2.environment();
            this.environment.value().setup(this.world);
            this.batchListeners.forEach(listener -> listener.onStarted(gameTestBatch2));
            final TestSet testSet = new TestSet();
            collection.forEach(testSet::add);
            testSet.addListener(
                new TestListener() {
                    private void onFinished(GameTestState gameTestState) {
                        gameTestState.getTestInstanceBlockEntity().clearBarriers();
                        if (testSet.isDone()) {
                            TestRunContext.this.batchListeners.forEach(listener -> listener.onFinished(gameTestBatch2));
                            LongSet longSet = new LongArraySet(TestRunContext.this.world.getForcedChunks());
                            longSet.forEach(
                                chunkPos -> TestRunContext.this.world.setChunkForced(ChunkPos.getPackedX(chunkPos), ChunkPos.getPackedZ(chunkPos), false)
                            );
                            TestRunContext.this.runBatch(batchIndex + 1);
                        }
                    }

                    @Override
                    public void onStarted(GameTestState test) {
                    }

                    @Override
                    public void onPassed(GameTestState test, TestRunContext context) {
                        this.onFinished(test);
                    }

                    @Override
                    public void onFailed(GameTestState test, TestRunContext context) {
                        if (TestRunContext.this.stopAfterFailure) {
                            TestRunContext.this.clearEnvironment();
                            LongSet longSet = new LongArraySet(TestRunContext.this.world.getForcedChunks());
                            longSet.forEach(
                                chunkPos -> TestRunContext.this.world.setChunkForced(ChunkPos.getPackedX(chunkPos), ChunkPos.getPackedZ(chunkPos), false)
                            );
                            TestManager.INSTANCE.clear();
                            test.getTestInstanceBlockEntity().clearBarriers();
                        } else {
                            this.onFinished(test);
                        }
                    }

                    @Override
                    public void onRetry(GameTestState lastState, GameTestState nextState, TestRunContext context) {
                    }
                }
            );
            collection.forEach(this.manager::start);
        }
    }

    void clearEnvironment() {
        if (this.environment != null) {
            this.environment.value().teardown(this.world);
            this.environment = null;
        }
    }

    private void onFinish() {
        if (!this.toBeRetried.isEmpty()) {
            LOGGER.info("Starting re-run of tests: {}", this.toBeRetried.stream().map(state -> state.getId().toString()).collect(Collectors.joining(", ")));
            this.batches = ImmutableList.copyOf(this.batcher.batch(this.toBeRetried));
            this.toBeRetried.clear();
            this.stopped = false;
            this.runBatch(0);
        } else {
            this.batches = ImmutableList.of();
            this.stopped = true;
        }
    }

    public void addBatchListener(BatchListener batchListener) {
        this.batchListeners.add(batchListener);
    }

    private Collection<GameTestState> prepareStructures(Collection<GameTestState> oldStates) {
        return oldStates.stream().map(this::prepareStructure).flatMap(Optional::stream).toList();
    }

    private Optional<GameTestState> prepareStructure(GameTestState oldState) {
        return oldState.getPos() == null ? this.initialSpawner.spawnStructure(oldState) : this.reuseSpawner.spawnStructure(oldState);
    }

    public static void clearDebugMarkers(ServerWorld world) {
        DebugInfoSender.clearGameTestMarkers(world);
    }

    public interface Batcher {
        Collection<GameTestBatch> batch(Collection<GameTestState> states);
    }

    public static class Builder {
        private final ServerWorld world;
        private final TestManager manager = TestManager.INSTANCE;
        private TestRunContext.Batcher batcher = Batches.defaultBatcher();
        private TestRunContext.TestStructureSpawner reuseSpawner = TestRunContext.TestStructureSpawner.REUSE;
        private TestRunContext.TestStructureSpawner initialSpawner = TestRunContext.TestStructureSpawner.NOOP;
        private final Collection<GameTestBatch> batches;
        private boolean stopAfterFailure = false;
        private boolean field_61882 = false;

        private Builder(Collection<GameTestBatch> collection, ServerWorld world) {
            this.batches = collection;
            this.world = world;
        }

        public static TestRunContext.Builder of(Collection<GameTestBatch> batches, ServerWorld world) {
            return new TestRunContext.Builder(batches, world);
        }

        public static TestRunContext.Builder ofStates(Collection<GameTestState> states, ServerWorld world) {
            return of(Batches.defaultBatcher().batch(states), world);
        }

        public TestRunContext.Builder stopAfterFailure() {
            this.stopAfterFailure = true;
            return this;
        }

        public TestRunContext.Builder method_73076() {
            this.field_61882 = true;
            return this;
        }

        public TestRunContext.Builder initialSpawner(TestRunContext.TestStructureSpawner initialSpawner) {
            this.initialSpawner = initialSpawner;
            return this;
        }

        public TestRunContext.Builder reuseSpawner(TestStructurePlacer reuseSpawner) {
            this.reuseSpawner = reuseSpawner;
            return this;
        }

        public TestRunContext.Builder batcher(TestRunContext.Batcher batcher) {
            this.batcher = batcher;
            return this;
        }

        public TestRunContext build() {
            return new TestRunContext(
                this.batcher, this.batches, this.world, this.manager, this.reuseSpawner, this.initialSpawner, this.stopAfterFailure, this.field_61882
            );
        }
    }

    public interface TestStructureSpawner {
        TestRunContext.TestStructureSpawner REUSE = oldState -> Optional.ofNullable(oldState.init()).map(gameTestState -> gameTestState.startCountdown(1));
        TestRunContext.TestStructureSpawner NOOP = oldState -> Optional.empty();

        Optional<GameTestState> spawnStructure(GameTestState oldState);

        default void onBatch(ServerWorld world) {
        }
    }
}

