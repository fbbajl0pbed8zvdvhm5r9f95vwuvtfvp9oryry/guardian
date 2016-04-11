package net.minecraft.client.render.world;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.nio.FloatBuffer;
import java.util.EnumMap;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.VertexBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
public class RenderChunk {
    private World world;
    private final WorldRenderer renderer;
    public static int updateCounter;
    private BlockPos origin;
    public CompiledChunk compiled = CompiledChunk.UNCOMPILED;
    private final ReentrantLock taskLock = new ReentrantLock();
    private final ReentrantLock compileLock = new ReentrantLock();
    private ChunkCompileTask pendingTask = null;
    private final Set<BlockEntity> globalBlockEntities = Sets.newHashSet();
    private final int index;
    private final FloatBuffer matrix = MemoryTracker.createFloatBuffer(16);
    private final VertexBuffer[] buffers = new VertexBuffer[BlockLayer.values().length];
    public Box bounds;
    private int lastFrame = -1;
    private boolean dirty = true;
    private EnumMap<Direction, BlockPos> relativeOrigins = Maps.newEnumMap(Direction.class);
    private boolean playerChanged = false;

    public RenderChunk(World world, WorldRenderer worldRenderer, BlockPos blockPos, int i) {
        this.world = world;
        this.renderer = worldRenderer;
        this.index = i;
        if (!blockPos.equals(this.getOrigin())) {
            this.setOrigin(blockPos);
        }

        if (GLX.useVbo()) {
            for (int j = 0; j < BlockLayer.values().length; j++) {
                this.buffers[j] = new VertexBuffer(DefaultVertexFormat.BLOCK);
            }
        }
    }

    public boolean setFrame(int i) {
        if (this.lastFrame == i) {
            return false;
        }

        this.lastFrame = i;
        return true;
    }

    public VertexBuffer getBuffer(int i) {
        return this.buffers[i];
    }

    public void setOrigin(BlockPos blockPos) {
        this.reset();
        this.origin = blockPos;
        this.bounds = new Box(blockPos, blockPos.add(16, 16, 16));

        for (Direction direction : Direction.values()) {
            this.relativeOrigins.put(direction, blockPos.offset(direction, 16));
        }

        this.glTransform();
    }

    public void rebuildTranslucent(float f, float g, float h, ChunkCompileTask chunkCompileTask) {
        CompiledChunk compiledChunk = chunkCompileTask.getCompiledChunk();
        if (compiledChunk.getTransparencyState() != null && !compiledChunk.hasBlock(BlockLayer.TRANSLUCENT)) {
            this.beginLayer(chunkCompileTask.getBuffers().get(BlockLayer.TRANSLUCENT), this.origin);
            chunkCompileTask.getBuffers().get(BlockLayer.TRANSLUCENT).setState(compiledChunk.getTransparencyState());
            this.endLayer(BlockLayer.TRANSLUCENT, f, g, h, chunkCompileTask.getBuffers().get(BlockLayer.TRANSLUCENT), compiledChunk);
        }
    }

    public void compile(float f, float g, float h, ChunkCompileTask chunkCompileTask) {
        CompiledChunk compiledChunk = new CompiledChunk();
        int i = 1;
        BlockPos blockPos = this.origin;
        BlockPos blockPos2 = blockPos.add(15, 15, 15);
        chunkCompileTask.getLock().lock();

        WorldView worldView;
        try {
            if (chunkCompileTask.getStatus() != ChunkCompileTask.Status.COMPILING) {
                return;
            }

            worldView = new RenderChunkRegion(this.world, blockPos.add(-1, -1, -1), blockPos2.add(1, 1, 1), 1);
            chunkCompileTask.setCompiledChunk(compiledChunk);
        } finally {
            chunkCompileTask.getLock().unlock();
        }

        ChunkOcclusionGraph chunkOcclusionGraph = new ChunkOcclusionGraph();
        Set<BlockEntity> set = Sets.newHashSet();
        if (!worldView.isEmpty()) {
            updateCounter++;
            boolean[] bls = new boolean[BlockLayer.values().length];
            BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderDispatcher();

            for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(blockPos, blockPos2)) {
                BlockState blockState = worldView.getBlockState(mutable);
                Block block = blockState.getBlock();
                if (blockState.isSolidRender()) {
                    chunkOcclusionGraph.close(mutable);
                }

                if (block.hasBlockEntity()) {
                    BlockEntity blockEntity = worldView.getBlockEntity(new BlockPos(mutable));
                    BlockEntityRenderer<BlockEntity> blockEntityRenderer = BlockEntityRenderDispatcher.INSTANCE.getRenderer(blockEntity);
                    if (blockEntity != null && blockEntityRenderer != null) {
                        compiledChunk.addRenderableBlockEntity(blockEntity);
                        if (blockEntityRenderer.shouldRenderOffScreen(blockEntity)) {
                            set.add(blockEntity);
                        }
                    }
                }

                BlockLayer blockLayer = block.getRenderLayer();
                int j = blockLayer.ordinal();
                if (block.defaultState().getRenderType() != RenderType.INVISIBLE) {
                    BufferBuilder bufferBuilder = chunkCompileTask.getBuffers().get(j);
                    if (!compiledChunk.hasLayer(blockLayer)) {
                        compiledChunk.setLayer(blockLayer);
                        this.beginLayer(bufferBuilder, blockPos);
                    }

                    bls[j] |= blockRenderDispatcher.render(blockState, mutable, worldView, bufferBuilder);
                }
            }

            for (BlockLayer blockLayer2 : BlockLayer.values()) {
                if (bls[blockLayer2.ordinal()]) {
                    compiledChunk.setBlock(blockLayer2);
                }

                if (compiledChunk.hasLayer(blockLayer2)) {
                    this.endLayer(blockLayer2, f, g, h, chunkCompileTask.getBuffers().get(blockLayer2), compiledChunk);
                }
            }
        }

        compiledChunk.setOcclusionData(chunkOcclusionGraph.resolve());
        this.taskLock.lock();

        try {
            Set<BlockEntity> set2 = Sets.newHashSet(set);
            Set<BlockEntity> set3 = Sets.newHashSet(this.globalBlockEntities);
            set2.removeAll(this.globalBlockEntities);
            set3.removeAll(set);
            this.globalBlockEntities.clear();
            this.globalBlockEntities.addAll(set);
            this.renderer.updateGlobalBlockEntities(set3, set2);
        } finally {
            this.taskLock.unlock();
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

    public ChunkCompileTask startCompile() {
        this.taskLock.lock();

        try {
            this.cancelCompile();
            this.pendingTask = new ChunkCompileTask(this, ChunkCompileTask.Type.REBUILD_CHUNK, this.squaredDistanceToPlayer());
            return this.pendingTask;
        } finally {
            this.taskLock.unlock();
        }
    }

    @Nullable
    public ChunkCompileTask startResortTransparency() {
        this.taskLock.lock();

        try {
            if (this.pendingTask != null && this.pendingTask.getStatus() == ChunkCompileTask.Status.PENDING) {
                return null;
            }

            if (this.pendingTask != null && this.pendingTask.getStatus() != ChunkCompileTask.Status.DONE) {
                this.pendingTask.cancel();
                this.pendingTask = null;
            }

            this.pendingTask = new ChunkCompileTask(this, ChunkCompileTask.Type.RESORT_TRANSPARENCY, this.squaredDistanceToPlayer());
            this.pendingTask.setCompiledChunk(this.compiled);
            return this.pendingTask;
        } finally {
            this.taskLock.unlock();
        }
    }

    protected double squaredDistanceToPlayer() {
        LocalClientPlayerEntity localClientPlayerEntity = Minecraft.getInstance().player;
        double d = this.bounds.minX + 8.0 - localClientPlayerEntity.x;
        double e = this.bounds.minY + 8.0 - localClientPlayerEntity.y;
        double f = this.bounds.minZ + 8.0 - localClientPlayerEntity.z;
        return d * d + e * e + f * f;
    }

    private void beginLayer(BufferBuilder bufferBuilder, BlockPos blockPos) {
        bufferBuilder.begin(7, DefaultVertexFormat.BLOCK);
        bufferBuilder.offset(-blockPos.getX(), -blockPos.getY(), -blockPos.getZ());
    }

    private void endLayer(BlockLayer blockLayer, float f, float g, float h, BufferBuilder bufferBuilder, CompiledChunk compiledChunk) {
        if (blockLayer == BlockLayer.TRANSLUCENT && !compiledChunk.hasBlock(blockLayer)) {
            bufferBuilder.sortQuads(f, g, h);
            compiledChunk.setTransparencyState(bufferBuilder.getState());
        }

        bufferBuilder.end();
    }

    private void glTransform() {
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        float f = 1.000001F;
        GlStateManager.translatef(-8.0F, -8.0F, -8.0F);
        GlStateManager.scalef(f, f, f);
        GlStateManager.translatef(8.0F, 8.0F, 8.0F);
        GlStateManager.getFloat(2982, this.matrix);
        GlStateManager.popMatrix();
    }

    public void glMultMatrix() {
        GlStateManager.multMatrix(this.matrix);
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
    }

    public void delete() {
        this.reset();
        this.world = null;

        for (int i = 0; i < BlockLayer.values().length; i++) {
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
        return this.relativeOrigins.get(direction);
    }

    public World getWorld() {
        return this.world;
    }
}

