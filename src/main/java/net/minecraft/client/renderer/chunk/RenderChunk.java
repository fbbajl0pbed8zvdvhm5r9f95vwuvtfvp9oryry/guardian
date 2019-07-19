package net.minecraft.client.renderer.chunk;

import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexBuffer;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockLayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;

@Environment(EnvType.CLIENT)
public class RenderChunk {
    private volatile Level level;
    private final LevelRenderer renderer;
    public static int updateCounter;
    public CompiledChunk compiled;
    private final ReentrantLock taskLock;
    private final ReentrantLock compileLock;
    private ChunkCompileTask pendingTask;
    private final Set<BlockEntity> globalBlockEntities;
    private final VertexBuffer[] buffers;
    public AABB bb;
    private int lastFrame;
    private boolean dirty;
    private final BlockPos.MutableBlockPos origin;
    private final BlockPos.MutableBlockPos[] relativeOrigins;
    private boolean playerChanged;

    public RenderChunk(Level level, LevelRenderer levelRenderer) {
        this.compiled = CompiledChunk.UNCOMPILED;
        this.taskLock = new ReentrantLock();
        this.compileLock = new ReentrantLock();
        this.globalBlockEntities = Sets.newHashSet();
        this.buffers = new VertexBuffer[BlockLayer.values().length];
        this.lastFrame = -1;
        this.dirty = true;
        this.origin = new BlockPos.MutableBlockPos(-1, -1, -1);
        this.relativeOrigins = (BlockPos.MutableBlockPos[])Util.make(new BlockPos.MutableBlockPos[6], (mutableBlockPoss) -> {
            for(int i = 0; i < mutableBlockPoss.length; ++i) {
                mutableBlockPoss[i] = new BlockPos.MutableBlockPos();
            }

        });
        this.level = level;
        this.renderer = levelRenderer;
        if (GLX.useVbo()) {
            for(int i = 0; i < BlockLayer.values().length; ++i) {
                this.buffers[i] = new VertexBuffer(DefaultVertexFormat.BLOCK);
            }
        }

    }

    private static boolean doesChunkExistAt(BlockPos blockPos, Level level) {
        return !level.getChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4).isEmpty();
    }

    public boolean hasAllNeighbors() {
        int i = true;
        if (!(this.getDistToPlayerSqr() > 576.0)) {
            return true;
        } else {
            Level level = this.getLevel();
            return doesChunkExistAt(this.relativeOrigins[Direction.WEST.ordinal()], level) && doesChunkExistAt(this.relativeOrigins[Direction.NORTH.ordinal()], level) && doesChunkExistAt(this.relativeOrigins[Direction.EAST.ordinal()], level) && doesChunkExistAt(this.relativeOrigins[Direction.SOUTH.ordinal()], level);
        }
    }

    public boolean setFrame(int i) {
        if (this.lastFrame == i) {
            return false;
        } else {
            this.lastFrame = i;
            return true;
        }
    }

    public VertexBuffer getBuffer(int i) {
        return this.buffers[i];
    }

    public void setOrigin(int i, int j, int k) {
        if (i != this.origin.getX() || j != this.origin.getY() || k != this.origin.getZ()) {
            this.reset();
            this.origin.set(i, j, k);
            this.bb = new AABB((double)i, (double)j, (double)k, (double)(i + 16), (double)(j + 16), (double)(k + 16));
            Direction[] var4 = Direction.values();
            int var5 = var4.length;

            for(int var6 = 0; var6 < var5; ++var6) {
                Direction direction = var4[var6];
                this.relativeOrigins[direction.ordinal()].set((Vec3i)this.origin).move(direction, 16);
            }

        }
    }

    public void rebuildTransparent(float f, float g, float h, ChunkCompileTask chunkCompileTask) {
        CompiledChunk compiledChunk = chunkCompileTask.getCompiledChunk();
        if (compiledChunk.getTransparencyState() != null && !compiledChunk.isEmpty(BlockLayer.TRANSLUCENT)) {
            this.beginLayer(chunkCompileTask.getBuilders().builder(BlockLayer.TRANSLUCENT), this.origin);
            chunkCompileTask.getBuilders().builder(BlockLayer.TRANSLUCENT).restoreState(compiledChunk.getTransparencyState());
            this.preEndLayer(BlockLayer.TRANSLUCENT, f, g, h, chunkCompileTask.getBuilders().builder(BlockLayer.TRANSLUCENT), compiledChunk);
        }
    }

    public void compile(float f, float g, float h, ChunkCompileTask chunkCompileTask) {
        CompiledChunk compiledChunk = new CompiledChunk();
        int i = true;
        BlockPos blockPos = this.origin.immutable();
        BlockPos blockPos2 = blockPos.offset(15, 15, 15);
        Level level = this.level;
        if (level != null) {
            chunkCompileTask.getStatusLock().lock();

            try {
                if (chunkCompileTask.getStatus() != ChunkCompileTask.Status.COMPILING) {
                    return;
                }

                chunkCompileTask.setCompiledChunk(compiledChunk);
            } finally {
                chunkCompileTask.getStatusLock().unlock();
            }

            VisGraph visGraph = new VisGraph();
            HashSet set = Sets.newHashSet();
            RenderChunkRegion renderChunkRegion = chunkCompileTask.takeRegion();
            if (renderChunkRegion != null) {
                ++updateCounter;
                boolean[] bls = new boolean[BlockLayer.values().length];
                ModelBlockRenderer.enableCaching();
                Random random = new Random();
                BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderer();
                Iterator var16 = BlockPos.betweenClosed(blockPos, blockPos2).iterator();

                while(var16.hasNext()) {
                    BlockPos blockPos3 = (BlockPos)var16.next();
                    BlockState blockState = renderChunkRegion.getBlockState(blockPos3);
                    Block block = blockState.getBlock();
                    if (blockState.isSolidRender(renderChunkRegion, blockPos3)) {
                        visGraph.setOpaque(blockPos3);
                    }

                    if (block.isEntityBlock()) {
                        BlockEntity blockEntity = renderChunkRegion.getBlockEntity(blockPos3, LevelChunk.EntityCreationType.CHECK);
                        if (blockEntity != null) {
                            BlockEntityRenderer<BlockEntity> blockEntityRenderer = BlockEntityRenderDispatcher.instance.getRenderer(blockEntity);
                            if (blockEntityRenderer != null) {
                                compiledChunk.addRenderableBlockEntity(blockEntity);
                                if (blockEntityRenderer.shouldRenderOffScreen(blockEntity)) {
                                    set.add(blockEntity);
                                }
                            }
                        }
                    }

                    FluidState fluidState = renderChunkRegion.getFluidState(blockPos3);
                    int k;
                    BufferBuilder bufferBuilder2;
                    BlockLayer blockLayer2;
                    if (!fluidState.isEmpty()) {
                        blockLayer2 = fluidState.getRenderLayer();
                        k = blockLayer2.ordinal();
                        bufferBuilder2 = chunkCompileTask.getBuilders().builder(k);
                        if (!compiledChunk.hasLayer(blockLayer2)) {
                            compiledChunk.layerIsPresent(blockLayer2);
                            this.beginLayer(bufferBuilder2, blockPos);
                        }

                        bls[k] |= blockRenderDispatcher.renderLiquid(blockPos3, renderChunkRegion, bufferBuilder2, fluidState);
                    }

                    if (blockState.getRenderShape() != RenderShape.INVISIBLE) {
                        blockLayer2 = block.getRenderLayer();
                        k = blockLayer2.ordinal();
                        bufferBuilder2 = chunkCompileTask.getBuilders().builder(k);
                        if (!compiledChunk.hasLayer(blockLayer2)) {
                            compiledChunk.layerIsPresent(blockLayer2);
                            this.beginLayer(bufferBuilder2, blockPos);
                        }

                        bls[k] |= blockRenderDispatcher.renderBatched(blockState, blockPos3, renderChunkRegion, bufferBuilder2, random);
                    }
                }

                BlockLayer[] var33 = BlockLayer.values();
                int var34 = var33.length;

                for(int var35 = 0; var35 < var34; ++var35) {
                    BlockLayer blockLayer3 = var33[var35];
                    if (bls[blockLayer3.ordinal()]) {
                        compiledChunk.setChanged(blockLayer3);
                    }

                    if (compiledChunk.hasLayer(blockLayer3)) {
                        this.preEndLayer(blockLayer3, f, g, h, chunkCompileTask.getBuilders().builder(blockLayer3), compiledChunk);
                    }
                }

                ModelBlockRenderer.clearCache();
            }

            compiledChunk.setVisibilitySet(visGraph.resolve());
            this.taskLock.lock();

            try {
                Set<BlockEntity> set2 = Sets.newHashSet((Iterable)set);
                Set<BlockEntity> set3 = Sets.newHashSet((Iterable)this.globalBlockEntities);
                set2.removeAll(this.globalBlockEntities);
                set3.removeAll(set);
                this.globalBlockEntities.clear();
                this.globalBlockEntities.addAll(set);
                this.renderer.updateGlobalBlockEntities(set3, set2);
            } finally {
                this.taskLock.unlock();
            }

        }
    }

    protected void cancelCompile() {
        this.taskLock.lock();

        try {
            if (this.pendingTask != null && this.pendingTask.getStatus() != ChunkCompileTask.Status.DONE) {
                this.pendingTask.cancel();
                this.pendingTask = null;
            }
        } finally {
            this.taskLock.unlock();
        }

    }

    public ReentrantLock getTaskLock() {
        return this.taskLock;
    }

    public ChunkCompileTask createCompileTask() {
        this.taskLock.lock();

        ChunkCompileTask var4;
        try {
            this.cancelCompile();
            BlockPos blockPos = this.origin.immutable();
            int i = true;
            RenderChunkRegion renderChunkRegion = RenderChunkRegion.createIfNotEmpty(this.level, blockPos.offset(-1, -1, -1), blockPos.offset(16, 16, 16), 1);
            this.pendingTask = new ChunkCompileTask(this, ChunkCompileTask.Type.REBUILD_CHUNK, this.getDistToPlayerSqr(), renderChunkRegion);
            var4 = this.pendingTask;
        } finally {
            this.taskLock.unlock();
        }

        return var4;
    }

    @Nullable
    public ChunkCompileTask createTransparencySortTask() {
        this.taskLock.lock();

        ChunkCompileTask var1;
        try {
            if (this.pendingTask == null || this.pendingTask.getStatus() != ChunkCompileTask.Status.PENDING) {
                if (this.pendingTask != null && this.pendingTask.getStatus() != ChunkCompileTask.Status.DONE) {
                    this.pendingTask.cancel();
                    this.pendingTask = null;
                }

                this.pendingTask = new ChunkCompileTask(this, ChunkCompileTask.Type.RESORT_TRANSPARENCY, this.getDistToPlayerSqr(), (RenderChunkRegion)null);
                this.pendingTask.setCompiledChunk(this.compiled);
                var1 = this.pendingTask;
                return var1;
            }

            var1 = null;
        } finally {
            this.taskLock.unlock();
        }

        return var1;
    }

    protected double getDistToPlayerSqr() {
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        double d = this.bb.minX + 8.0 - camera.getPosition().x;
        double e = this.bb.minY + 8.0 - camera.getPosition().y;
        double f = this.bb.minZ + 8.0 - camera.getPosition().z;
        return d * d + e * e + f * f;
    }

    private void beginLayer(BufferBuilder bufferBuilder, BlockPos blockPos) {
        bufferBuilder.begin(7, DefaultVertexFormat.BLOCK);
        bufferBuilder.offset((double)(-blockPos.getX()), (double)(-blockPos.getY()), (double)(-blockPos.getZ()));
    }

    private void preEndLayer(BlockLayer blockLayer, float f, float g, float h, BufferBuilder bufferBuilder, CompiledChunk compiledChunk) {
        if (blockLayer == BlockLayer.TRANSLUCENT && !compiledChunk.isEmpty(blockLayer)) {
            bufferBuilder.sortQuads(f, g, h);
            compiledChunk.setTransparencyState(bufferBuilder.getState());
        }

        bufferBuilder.end();
    }

    public CompiledChunk getCompiledChunk() {
        return this.compiled;
    }

    public void setCompiledChunk(CompiledChunk compiledChunk) {
        this.compileLock.lock();

        try {
            this.compiled = compiledChunk;
        } finally {
            this.compileLock.unlock();
        }

    }

    public void reset() {
        this.cancelCompile();
        this.compiled = CompiledChunk.UNCOMPILED;
        this.dirty = true;
    }

    public void releaseBuffers() {
        this.reset();
        this.level = null;

        for(int i = 0; i < BlockLayer.values().length; ++i) {
            if (this.buffers[i] != null) {
                this.buffers[i].delete();
            }
        }

    }

    public BlockPos getOrigin() {
        return this.origin;
    }

    public void setDirty(boolean bl) {
        if (this.dirty) {
            bl |= this.playerChanged;
        }

        this.dirty = true;
        this.playerChanged = bl;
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

    public Level getLevel() {
        return this.level;
    }
}

