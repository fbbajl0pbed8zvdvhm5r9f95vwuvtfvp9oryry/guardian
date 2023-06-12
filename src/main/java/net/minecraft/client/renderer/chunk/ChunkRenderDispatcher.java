package net.minecraft.client.renderer.chunk;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.google.common.primitives.Doubles;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ReferenceArraySet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ChunkBufferBuilderPack;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.thread.ProcessorMailbox;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ChunkRenderDispatcher {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_WORKERS_32_BIT = 4;
    private static final VertexFormat VERTEX_FORMAT = DefaultVertexFormat.BLOCK;
    private static final int MAX_HIGH_PRIORITY_QUOTA = 2;
    private final PriorityBlockingQueue<ChunkRenderDispatcher.RenderChunk.ChunkCompileTask> toBatchHighPriority = Queues.newPriorityBlockingQueue();
    private final Queue<ChunkRenderDispatcher.RenderChunk.ChunkCompileTask> toBatchLowPriority = Queues.newLinkedBlockingDeque();
    private int highPriorityQuota = 2;
    private final Queue<ChunkBufferBuilderPack> freeBuffers;
    private final Queue<Runnable> toUpload = Queues.newConcurrentLinkedQueue();
    private volatile int toBatchCount;
    private volatile int freeBufferCount;
    final ChunkBufferBuilderPack fixedBuffers;
    private final ProcessorMailbox<Runnable> mailbox;
    private final Executor executor;
    ClientLevel level;
    final LevelRenderer renderer;
    private Vec3 camera = Vec3.ZERO;

    public ChunkRenderDispatcher(ClientLevel level, LevelRenderer renderer, Executor executor, boolean is64Bit, ChunkBufferBuilderPack fixedBuffers) {
        this.level = level;
        this.renderer = renderer;
        int i = Math.max(
            1, (int)(Runtime.getRuntime().maxMemory() * 0.3) / (RenderType.chunkBufferLayers().stream().mapToInt(RenderType::bufferSize).sum() * 4) - 1
        );
        int j = Runtime.getRuntime().availableProcessors();
        int k = is64Bit ? j : Math.min(j, 4);
        int l = Math.max(1, Math.min(k, i));
        this.fixedBuffers = fixedBuffers;
        List<ChunkBufferBuilderPack> list = Lists.newArrayListWithExpectedSize(l);

        try {
            for (int m = 0; m < l; m++) {
                list.add(new ChunkBufferBuilderPack());
            }
        } catch (OutOfMemoryError outOfMemoryError) {
            LOGGER.warn("Allocated only {}/{} buffers", list.size(), l);
            int n = Math.min(list.size() * 2 / 3, list.size() - 1);

            for (int o = 0; o < n; o++) {
                list.remove(list.size() - 1);
            }

            System.gc();
        }

        this.freeBuffers = Queues.newArrayDeque(list);
        this.freeBufferCount = this.freeBuffers.size();
        this.executor = executor;
        this.mailbox = ProcessorMailbox.create(executor, "Chunk Renderer");
        this.mailbox.tell(this::runTask);
    }

    public void setLevel(ClientLevel level) {
        this.level = level;
    }

    private void runTask() {
        if (!this.freeBuffers.isEmpty()) {
            ChunkRenderDispatcher.RenderChunk.ChunkCompileTask chunkCompileTask = this.pollTask();
            if (chunkCompileTask != null) {
                ChunkBufferBuilderPack chunkBufferBuilderPack = this.freeBuffers.poll();
                this.toBatchCount = this.toBatchHighPriority.size() + this.toBatchLowPriority.size();
                this.freeBufferCount = this.freeBuffers.size();
                CompletableFuture.supplyAsync(
                        Util.wrapThreadWithTaskName(chunkCompileTask.name(), () -> chunkCompileTask.doTask(chunkBufferBuilderPack)), this.executor
                    )
                    .thenCompose(completableFuture -> (CompletionStage<ChunkRenderDispatcher.ChunkTaskResult>)completableFuture)
                    .whenComplete((chunkTaskResult, throwable) -> {
                        if (throwable != null) {
                            Minecraft.getInstance().delayCrash(CrashReport.forThrowable(throwable, "Batching chunks"));
                        } else {
                            this.mailbox.tell(() -> {
                                if (chunkTaskResult == ChunkRenderDispatcher.ChunkTaskResult.SUCCESSFUL) {
                                    chunkBufferBuilderPack.clearAll();
                                } else {
                                    chunkBufferBuilderPack.discardAll();
                                }

                                this.freeBuffers.add(chunkBufferBuilderPack);
                                this.freeBufferCount = this.freeBuffers.size();
                                this.runTask();
                            });
                        }
                    });
            }
        }
    }

    @Nullable
    private ChunkRenderDispatcher.RenderChunk.ChunkCompileTask pollTask() {
        if (this.highPriorityQuota <= 0) {
            ChunkRenderDispatcher.RenderChunk.ChunkCompileTask chunkCompileTask = this.toBatchLowPriority.poll();
            if (chunkCompileTask != null) {
                this.highPriorityQuota = 2;
                return chunkCompileTask;
            }
        }

        ChunkRenderDispatcher.RenderChunk.ChunkCompileTask chunkCompileTask2 = this.toBatchHighPriority.poll();
        if (chunkCompileTask2 != null) {
            this.highPriorityQuota--;
            return chunkCompileTask2;
        } else {
            this.highPriorityQuota = 2;
            return this.toBatchLowPriority.poll();
        }
    }

    public String getStats() {
        return String.format(Locale.ROOT, "pC: %03d, pU: %02d, aB: %02d", this.toBatchCount, this.toUpload.size(), this.freeBufferCount);
    }

    public int getToBatchCount() {
        return this.toBatchCount;
    }

    public int getToUpload() {
        return this.toUpload.size();
    }

    public int getFreeBufferCount() {
        return this.freeBufferCount;
    }

    public void setCamera(Vec3 camera) {
        this.camera = camera;
    }

    public Vec3 getCameraPosition() {
        return this.camera;
    }

    public void uploadAllPendingUploads() {
        Runnable runnable;
        while ((runnable = this.toUpload.poll()) != null) {
            runnable.run();
        }
    }

    public void rebuildChunkSync(ChunkRenderDispatcher.RenderChunk chunk, RenderRegionCache regionCache) {
        chunk.compileSync(regionCache);
    }

    public void blockUntilClear() {
        this.clearBatchQueue();
    }

    public void schedule(ChunkRenderDispatcher.RenderChunk.ChunkCompileTask task) {
        this.mailbox.tell(() -> {
            if (task.isHighPriority) {
                this.toBatchHighPriority.offer(task);
            } else {
                this.toBatchLowPriority.offer(task);
            }

            this.toBatchCount = this.toBatchHighPriority.size() + this.toBatchLowPriority.size();
            this.runTask();
        });
    }

    public CompletableFuture<Void> uploadChunkLayer(BufferBuilder.RenderedBuffer builder, VertexBuffer buffer) {
        return CompletableFuture.runAsync(() -> {
            if (!buffer.isInvalid()) {
                buffer.bind();
                buffer.upload(builder);
                VertexBuffer.unbind();
            }
        }, this.toUpload::add);
    }

    private void clearBatchQueue() {
        while (!this.toBatchHighPriority.isEmpty()) {
            ChunkRenderDispatcher.RenderChunk.ChunkCompileTask chunkCompileTask = this.toBatchHighPriority.poll();
            if (chunkCompileTask != null) {
                chunkCompileTask.cancel();
            }
        }

        while (!this.toBatchLowPriority.isEmpty()) {
            ChunkRenderDispatcher.RenderChunk.ChunkCompileTask chunkCompileTask2 = this.toBatchLowPriority.poll();
            if (chunkCompileTask2 != null) {
                chunkCompileTask2.cancel();
            }
        }

        this.toBatchCount = 0;
    }

    public boolean isQueueEmpty() {
        return this.toBatchCount == 0 && this.toUpload.isEmpty();
    }

    public void dispose() {
        this.clearBatchQueue();
        this.mailbox.close();
        this.freeBuffers.clear();
    }

    @Environment(EnvType.CLIENT)
    enum ChunkTaskResult {
        SUCCESSFUL,
        CANCELLED;
    }

    @Environment(EnvType.CLIENT)
    public static class CompiledChunk {
        public static final ChunkRenderDispatcher.CompiledChunk UNCOMPILED = new ChunkRenderDispatcher.CompiledChunk() {
            @Override
            public boolean facesCanSeeEachother(Direction face, Direction otherFace) {
                return false;
            }
        };
        final Set<RenderType> hasBlocks = new ObjectArraySet<>(RenderType.chunkBufferLayers().size());
        final List<BlockEntity> renderableBlockEntities = Lists.newArrayList();
        VisibilitySet visibilitySet = new VisibilitySet();
        @Nullable
        BufferBuilder.SortState transparencyState;

        public boolean hasNoRenderableLayers() {
            return this.hasBlocks.isEmpty();
        }

        public boolean isEmpty(RenderType renderType) {
            return !this.hasBlocks.contains(renderType);
        }

        public List<BlockEntity> getRenderableBlockEntities() {
            return this.renderableBlockEntities;
        }

        public boolean facesCanSeeEachother(Direction face, Direction otherFace) {
            return this.visibilitySet.visibilityBetween(face, otherFace);
        }
    }

    @Environment(EnvType.CLIENT)
    public class RenderChunk {
        public static final int SIZE = 16;
        public final int index;
        public final AtomicReference<ChunkRenderDispatcher.CompiledChunk> compiled = new AtomicReference<>(ChunkRenderDispatcher.CompiledChunk.UNCOMPILED);
        final AtomicInteger initialCompilationCancelCount = new AtomicInteger(0);
        @Nullable
        private ChunkRenderDispatcher.RenderChunk.RebuildTask lastRebuildTask;
        @Nullable
        private ChunkRenderDispatcher.RenderChunk.ResortTransparencyTask lastResortTransparencyTask;
        private final Set<BlockEntity> globalBlockEntities = Sets.newHashSet();
        private final Map<RenderType, VertexBuffer> buffers = RenderType.chunkBufferLayers()
            .stream()
            .collect(Collectors.toMap(renderType -> (RenderType)renderType, renderType -> new VertexBuffer(VertexBuffer.Usage.STATIC)));
        private AABB bb;
        private boolean dirty = true;
        final BlockPos.MutableBlockPos origin = new BlockPos.MutableBlockPos(-1, -1, -1);
        private final BlockPos.MutableBlockPos[] relativeOrigins = Util.make(new BlockPos.MutableBlockPos[6], positions -> {
            for (int i = 0; i < positions.length; i++) {
                positions[i] = new BlockPos.MutableBlockPos();
            }
        });
        private boolean playerChanged;

        public RenderChunk(int index, int x, int y, int z) {
            this.index = index;
            this.setOrigin(x, y, z);
        }

        private boolean doesChunkExistAt(BlockPos pos) {
            return ChunkRenderDispatcher.this.level
                    .getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()), ChunkStatus.FULL, false)
                != null;
        }

        public boolean hasAllNeighbors() {
            int i = 24;
            return !(this.getDistToPlayerSqr() > 576.0)
                ? true
                : this.doesChunkExistAt(this.relativeOrigins[Direction.WEST.ordinal()])
                    && this.doesChunkExistAt(this.relativeOrigins[Direction.NORTH.ordinal()])
                    && this.doesChunkExistAt(this.relativeOrigins[Direction.EAST.ordinal()])
                    && this.doesChunkExistAt(this.relativeOrigins[Direction.SOUTH.ordinal()]);
        }

        public AABB getBoundingBox() {
            return this.bb;
        }

        public VertexBuffer getBuffer(RenderType renderType) {
            return this.buffers.get(renderType);
        }

        public void setOrigin(int x, int y, int z) {
            this.reset();
            this.origin.set(x, y, z);
            this.bb = new AABB(x, y, z, x + 16, y + 16, z + 16);

            for (Direction direction : Direction.values()) {
                this.relativeOrigins[direction.ordinal()].set(this.origin).move(direction, 16);
            }
        }

        protected double getDistToPlayerSqr() {
            Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
            double d = this.bb.minX + 8.0 - camera.getPosition().x;
            double e = this.bb.minY + 8.0 - camera.getPosition().y;
            double f = this.bb.minZ + 8.0 - camera.getPosition().z;
            return d * d + e * e + f * f;
        }

        void beginLayer(BufferBuilder builder) {
            builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
        }

        public ChunkRenderDispatcher.CompiledChunk getCompiledChunk() {
            return this.compiled.get();
        }

        private void reset() {
            this.cancelTasks();
            this.compiled.set(ChunkRenderDispatcher.CompiledChunk.UNCOMPILED);
            this.dirty = true;
        }

        public void releaseBuffers() {
            this.reset();
            this.buffers.values().forEach(VertexBuffer::close);
        }

        public BlockPos getOrigin() {
            return this.origin;
        }

        public void setDirty(boolean reRenderOnMainThread) {
            boolean bl = this.dirty;
            this.dirty = true;
            this.playerChanged = reRenderOnMainThread | (bl && this.playerChanged);
        }

        public void setNotDirty() {
            this.dirty = false;
            this.playerChanged = false;
        }

        public boolean isDirty() {
            return this.dirty;
        }

        public boolean isDirtyFromPlayer() {
            return this.dirty && this.playerChanged;
        }

        public BlockPos getRelativeOrigin(Direction direction) {
            return this.relativeOrigins[direction.ordinal()];
        }

        public boolean resortTransparency(RenderType type, ChunkRenderDispatcher dispatcher) {
            ChunkRenderDispatcher.CompiledChunk compiledChunk = this.getCompiledChunk();
            if (this.lastResortTransparencyTask != null) {
                this.lastResortTransparencyTask.cancel();
            }

            if (!compiledChunk.hasBlocks.contains(type)) {
                return false;
            }

            this.lastResortTransparencyTask = new ChunkRenderDispatcher.RenderChunk.ResortTransparencyTask(this.getDistToPlayerSqr(), compiledChunk);
            dispatcher.schedule(this.lastResortTransparencyTask);
            return true;
        }

        protected boolean cancelTasks() {
            boolean bl = false;
            if (this.lastRebuildTask != null) {
                this.lastRebuildTask.cancel();
                this.lastRebuildTask = null;
                bl = true;
            }

            if (this.lastResortTransparencyTask != null) {
                this.lastResortTransparencyTask.cancel();
                this.lastResortTransparencyTask = null;
            }

            return bl;
        }

        public ChunkRenderDispatcher.RenderChunk.ChunkCompileTask createCompileTask(RenderRegionCache regionCache) {
            boolean bl = this.cancelTasks();
            BlockPos blockPos = this.origin.immutable();
            int i = 1;
            RenderChunkRegion renderChunkRegion = regionCache.createRegion(
                ChunkRenderDispatcher.this.level, blockPos.offset(-1, -1, -1), blockPos.offset(16, 16, 16), 1
            );
            boolean bl2 = this.compiled.get() == ChunkRenderDispatcher.CompiledChunk.UNCOMPILED;
            if (bl2 && bl) {
                this.initialCompilationCancelCount.incrementAndGet();
            }

            this.lastRebuildTask = new ChunkRenderDispatcher.RenderChunk.RebuildTask(
                this.getDistToPlayerSqr(), renderChunkRegion, !bl2 || this.initialCompilationCancelCount.get() > 2
            );
            return this.lastRebuildTask;
        }

        public void rebuildChunkAsync(ChunkRenderDispatcher dispatcher, RenderRegionCache regionCache) {
            ChunkRenderDispatcher.RenderChunk.ChunkCompileTask chunkCompileTask = this.createCompileTask(regionCache);
            dispatcher.schedule(chunkCompileTask);
        }

        void updateGlobalBlockEntities(Collection<BlockEntity> blockEntities) {
            Set<BlockEntity> set = Sets.newHashSet(blockEntities);
            Set<BlockEntity> set2;
            synchronized (this.globalBlockEntities) {
                set2 = Sets.newHashSet(this.globalBlockEntities);
                set.removeAll(this.globalBlockEntities);
                set2.removeAll(blockEntities);
                this.globalBlockEntities.clear();
                this.globalBlockEntities.addAll(blockEntities);
            }

            ChunkRenderDispatcher.this.renderer.updateGlobalBlockEntities(set2, set);
        }

        public void compileSync(RenderRegionCache regionCache) {
            ChunkRenderDispatcher.RenderChunk.ChunkCompileTask chunkCompileTask = this.createCompileTask(regionCache);
            chunkCompileTask.doTask(ChunkRenderDispatcher.this.fixedBuffers);
        }

        @Environment(EnvType.CLIENT)
        abstract class ChunkCompileTask implements Comparable<ChunkRenderDispatcher.RenderChunk.ChunkCompileTask> {
            protected final double distAtCreation;
            protected final AtomicBoolean isCancelled = new AtomicBoolean(false);
            protected final boolean isHighPriority;

            public ChunkCompileTask(double distAtCreation, boolean isHighPriority) {
                this.distAtCreation = distAtCreation;
                this.isHighPriority = isHighPriority;
            }

            public abstract CompletableFuture<ChunkRenderDispatcher.ChunkTaskResult> doTask(ChunkBufferBuilderPack buffers);

            public abstract void cancel();

            protected abstract String name();

            public int compareTo(ChunkRenderDispatcher.RenderChunk.ChunkCompileTask other) {
                return Doubles.compare(this.distAtCreation, other.distAtCreation);
            }
        }

        @Environment(EnvType.CLIENT)
        class RebuildTask extends ChunkRenderDispatcher.RenderChunk.ChunkCompileTask {
            @Nullable
            protected RenderChunkRegion region;

            public RebuildTask(double distAtCreation, @Nullable RenderChunkRegion region, boolean isHighPriority) {
                super(distAtCreation, isHighPriority);
                this.region = region;
            }

            @Override
            protected String name() {
                return "rend_chk_rebuild";
            }

            @Override
            public CompletableFuture<ChunkRenderDispatcher.ChunkTaskResult> doTask(ChunkBufferBuilderPack buffers) {
                if (this.isCancelled.get()) {
                    return CompletableFuture.completedFuture(ChunkRenderDispatcher.ChunkTaskResult.CANCELLED);
                } else if (!RenderChunk.this.hasAllNeighbors()) {
                    this.region = null;
                    RenderChunk.this.setDirty(false);
                    this.isCancelled.set(true);
                    return CompletableFuture.completedFuture(ChunkRenderDispatcher.ChunkTaskResult.CANCELLED);
                } else if (this.isCancelled.get()) {
                    return CompletableFuture.completedFuture(ChunkRenderDispatcher.ChunkTaskResult.CANCELLED);
                } else {
                    Vec3 vec3 = ChunkRenderDispatcher.this.getCameraPosition();
                    float f = (float)vec3.x;
                    float g = (float)vec3.y;
                    float h = (float)vec3.z;
                    ChunkRenderDispatcher.RenderChunk.RebuildTask.CompileResults compileResults = this.compile(f, g, h, buffers);
                    RenderChunk.this.updateGlobalBlockEntities(compileResults.globalBlockEntities);
                    if (this.isCancelled.get()) {
                        compileResults.renderedLayers.values().forEach(BufferBuilder.RenderedBuffer::release);
                        return CompletableFuture.completedFuture(ChunkRenderDispatcher.ChunkTaskResult.CANCELLED);
                    } else {
                        ChunkRenderDispatcher.CompiledChunk compiledChunk = new ChunkRenderDispatcher.CompiledChunk();
                        compiledChunk.visibilitySet = compileResults.visibilitySet;
                        compiledChunk.renderableBlockEntities.addAll(compileResults.blockEntities);
                        compiledChunk.transparencyState = compileResults.transparencyState;
                        List<CompletableFuture<Void>> list = Lists.newArrayList();
                        compileResults.renderedLayers.forEach((renderType, renderedBuffer) -> {
                            list.add(ChunkRenderDispatcher.this.uploadChunkLayer(renderedBuffer, RenderChunk.this.getBuffer(renderType)));
                            compiledChunk.hasBlocks.add(renderType);
                        });
                        return Util.sequenceFailFast(list).handle((listx, throwable) -> {
                            if (throwable != null && !(throwable instanceof CancellationException) && !(throwable instanceof InterruptedException)) {
                                Minecraft.getInstance().delayCrash(CrashReport.forThrowable(throwable, "Rendering chunk"));
                            }

                            if (this.isCancelled.get()) {
                                return ChunkRenderDispatcher.ChunkTaskResult.CANCELLED;
                            }

                            RenderChunk.this.compiled.set(compiledChunk);
                            RenderChunk.this.initialCompilationCancelCount.set(0);
                            ChunkRenderDispatcher.this.renderer.addRecentlyCompiledChunk(RenderChunk.this);
                            return ChunkRenderDispatcher.ChunkTaskResult.SUCCESSFUL;
                        });
                    }
                }
            }

            private ChunkRenderDispatcher.RenderChunk.RebuildTask.CompileResults compile(
                float x, float y, float z, ChunkBufferBuilderPack chunkBufferBuilderPack
            ) {
                ChunkRenderDispatcher.RenderChunk.RebuildTask.CompileResults compileResults = new ChunkRenderDispatcher.RenderChunk.RebuildTask.CompileResults();
                int i = 1;
                BlockPos blockPos = RenderChunk.this.origin.immutable();
                BlockPos blockPos2 = blockPos.offset(15, 15, 15);
                VisGraph visGraph = new VisGraph();
                RenderChunkRegion renderChunkRegion = this.region;
                this.region = null;
                PoseStack poseStack = new PoseStack();
                if (renderChunkRegion != null) {
                    ModelBlockRenderer.enableCaching();
                    Set<RenderType> set = new ReferenceArraySet<>(RenderType.chunkBufferLayers().size());
                    RandomSource randomSource = RandomSource.create();
                    BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderer();

                    for (BlockPos blockPos3 : BlockPos.betweenClosed(blockPos, blockPos2)) {
                        BlockState blockState = renderChunkRegion.getBlockState(blockPos3);
                        if (blockState.isSolidRender(renderChunkRegion, blockPos3)) {
                            visGraph.setOpaque(blockPos3);
                        }

                        if (blockState.hasBlockEntity()) {
                            BlockEntity blockEntity = renderChunkRegion.getBlockEntity(blockPos3);
                            if (blockEntity != null) {
                                this.handleBlockEntity(compileResults, blockEntity);
                            }
                        }

                        BlockState blockState2 = renderChunkRegion.getBlockState(blockPos3);
                        FluidState fluidState = blockState2.getFluidState();
                        if (!fluidState.isEmpty()) {
                            RenderType renderType = ItemBlockRenderTypes.getRenderLayer(fluidState);
                            BufferBuilder bufferBuilder = chunkBufferBuilderPack.builder(renderType);
                            if (set.add(renderType)) {
                                RenderChunk.this.beginLayer(bufferBuilder);
                            }

                            blockRenderDispatcher.renderLiquid(blockPos3, renderChunkRegion, bufferBuilder, blockState2, fluidState);
                        }

                        if (blockState.getRenderShape() != RenderShape.INVISIBLE) {
                            RenderType renderType2 = ItemBlockRenderTypes.getChunkRenderType(blockState);
                            BufferBuilder bufferBuilder2 = chunkBufferBuilderPack.builder(renderType2);
                            if (set.add(renderType2)) {
                                RenderChunk.this.beginLayer(bufferBuilder2);
                            }

                            poseStack.pushPose();
                            poseStack.translate(blockPos3.getX() & 15, blockPos3.getY() & 15, blockPos3.getZ() & 15);
                            blockRenderDispatcher.renderBatched(blockState, blockPos3, renderChunkRegion, poseStack, bufferBuilder2, true, randomSource);
                            poseStack.popPose();
                        }
                    }

                    if (set.contains(RenderType.translucent())) {
                        BufferBuilder bufferBuilder3 = chunkBufferBuilderPack.builder(RenderType.translucent());
                        if (!bufferBuilder3.isCurrentBatchEmpty()) {
                            bufferBuilder3.setQuadSorting(VertexSorting.byDistance(x - blockPos.getX(), y - blockPos.getY(), z - blockPos.getZ()));
                            compileResults.transparencyState = bufferBuilder3.getSortState();
                        }
                    }

                    for (RenderType renderType3 : set) {
                        BufferBuilder.RenderedBuffer renderedBuffer = chunkBufferBuilderPack.builder(renderType3).endOrDiscardIfEmpty();
                        if (renderedBuffer != null) {
                            compileResults.renderedLayers.put(renderType3, renderedBuffer);
                        }
                    }

                    ModelBlockRenderer.clearCache();
                }

                compileResults.visibilitySet = visGraph.resolve();
                return compileResults;
            }

            private <E extends BlockEntity> void handleBlockEntity(ChunkRenderDispatcher.RenderChunk.RebuildTask.CompileResults compileResults, E blockEntity) {
                BlockEntityRenderer<E> blockEntityRenderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(blockEntity);
                if (blockEntityRenderer != null) {
                    compileResults.blockEntities.add(blockEntity);
                    if (blockEntityRenderer.shouldRenderOffScreen(blockEntity)) {
                        compileResults.globalBlockEntities.add(blockEntity);
                    }
                }
            }

            @Override
            public void cancel() {
                this.region = null;
                if (this.isCancelled.compareAndSet(false, true)) {
                    RenderChunk.this.setDirty(false);
                }
            }

            @Environment(EnvType.CLIENT)
            static final class CompileResults {
                public final List<BlockEntity> globalBlockEntities = new ArrayList<>();
                public final List<BlockEntity> blockEntities = new ArrayList<>();
                public final Map<RenderType, BufferBuilder.RenderedBuffer> renderedLayers = new Reference2ObjectArrayMap<>();
                public VisibilitySet visibilitySet = new VisibilitySet();
                @Nullable
                public BufferBuilder.SortState transparencyState;
            }
        }

        @Environment(EnvType.CLIENT)
        class ResortTransparencyTask extends ChunkRenderDispatcher.RenderChunk.ChunkCompileTask {
            private final ChunkRenderDispatcher.CompiledChunk compiledChunk;

            public ResortTransparencyTask(double distAtCreation, ChunkRenderDispatcher.CompiledChunk compiledChunk) {
                super(distAtCreation, true);
                this.compiledChunk = compiledChunk;
            }

            @Override
            protected String name() {
                return "rend_chk_sort";
            }

            @Override
            public CompletableFuture<ChunkRenderDispatcher.ChunkTaskResult> doTask(ChunkBufferBuilderPack buffers) {
                if (this.isCancelled.get()) {
                    return CompletableFuture.completedFuture(ChunkRenderDispatcher.ChunkTaskResult.CANCELLED);
                }

                if (!RenderChunk.this.hasAllNeighbors()) {
                    this.isCancelled.set(true);
                    return CompletableFuture.completedFuture(ChunkRenderDispatcher.ChunkTaskResult.CANCELLED);
                }

                if (this.isCancelled.get()) {
                    return CompletableFuture.completedFuture(ChunkRenderDispatcher.ChunkTaskResult.CANCELLED);
                }

                Vec3 vec3 = ChunkRenderDispatcher.this.getCameraPosition();
                float f = (float)vec3.x;
                float g = (float)vec3.y;
                float h = (float)vec3.z;
                BufferBuilder.SortState sortState = this.compiledChunk.transparencyState;
                if (sortState != null && !this.compiledChunk.isEmpty(RenderType.translucent())) {
                    BufferBuilder bufferBuilder = buffers.builder(RenderType.translucent());
                    RenderChunk.this.beginLayer(bufferBuilder);
                    bufferBuilder.restoreSortState(sortState);
                    bufferBuilder.setQuadSorting(
                        VertexSorting.byDistance(f - RenderChunk.this.origin.getX(), g - RenderChunk.this.origin.getY(), h - RenderChunk.this.origin.getZ())
                    );
                    this.compiledChunk.transparencyState = bufferBuilder.getSortState();
                    BufferBuilder.RenderedBuffer renderedBuffer = bufferBuilder.end();
                    if (this.isCancelled.get()) {
                        renderedBuffer.release();
                        return CompletableFuture.completedFuture(ChunkRenderDispatcher.ChunkTaskResult.CANCELLED);
                    } else {
                        CompletableFuture<ChunkRenderDispatcher.ChunkTaskResult> completableFuture = ChunkRenderDispatcher.this.uploadChunkLayer(
                                renderedBuffer, RenderChunk.this.getBuffer(RenderType.translucent())
                            )
                            .thenApply(v -> ChunkRenderDispatcher.ChunkTaskResult.CANCELLED);
                        return completableFuture.handle((chunkTaskResult, throwable) -> {
                            if (throwable != null && !(throwable instanceof CancellationException) && !(throwable instanceof InterruptedException)) {
                                Minecraft.getInstance().delayCrash(CrashReport.forThrowable(throwable, "Rendering chunk"));
                            }

                            return this.isCancelled.get() ? ChunkRenderDispatcher.ChunkTaskResult.CANCELLED : ChunkRenderDispatcher.ChunkTaskResult.SUCCESSFUL;
                        });
                    }
                } else {
                    return CompletableFuture.completedFuture(ChunkRenderDispatcher.ChunkTaskResult.CANCELLED);
                }
            }

            @Override
            public void cancel() {
                this.isCancelled.set(true);
            }
        }
    }
}

