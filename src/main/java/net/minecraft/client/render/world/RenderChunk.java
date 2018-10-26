package net.minecraft.client.render.world;

import com.google.common.collect.Sets;
import java.nio.FloatBuffer;
import java.util.Random;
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
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.VertexBuffer;
import net.minecraft.client.renderer.system.GLX;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.unmapped.C_07934004;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

@Environment(EnvType.CLIENT)
public class RenderChunk {
    private volatile World world;
    private final WorldRenderer renderer;
    public static int updateCounter;
    public CompiledChunk compiled = CompiledChunk.UNCOMPILED;
    private final ReentrantLock taskLock = new ReentrantLock();
    private final ReentrantLock compileLock = new ReentrantLock();
    private ChunkCompileTask pendingTask;
    private final Set<BlockEntity> globalBlockEntities = Sets.newHashSet();
    private final FloatBuffer matrix = MemoryTracker.createFloatBuffer(16);
    private final VertexBuffer[] buffers = new VertexBuffer[BlockLayer.values().length];
    public Box bounds;
    private int lastFrame = -1;
    private boolean dirty = true;
    private final BlockPos.Mutable origin = new BlockPos.Mutable(-1, -1, -1);
    private final BlockPos.Mutable[] relativeOrigins = Utils.make(new BlockPos.Mutable[6], mutables -> {
        for (int ix = 0; ix < mutables.length; ix++) {
            mutables[ix] = new BlockPos.Mutable();
        }
    });
    private boolean playerChanged;

    public RenderChunk(World world, WorldRenderer worldRenderer) {
        this.world = world;
        this.renderer = worldRenderer;
        if (GLX.useVbo()) {
            for (int i = 0; i < BlockLayer.values().length; i++) {
                this.buffers[i] = new VertexBuffer(DefaultVertexFormat.BLOCK);
            }
        }
    }

    private static boolean m_98957093(BlockPos blockPos, World world) {
        return !world.getChunkAt(blockPos.getX() >> 4, blockPos.getZ() >> 4).isEmpty();
    }

    public boolean m_61485612() {
        BlockPos blockPos = new BlockPos(Minecraft.getInstance().player);
        BlockPos blockPos2 = this.getOrigin();
        int i = 16;
        int j = 8;
        int k = 24;
        if (!(blockPos2.add(8, 8, 8).squaredDistanceTo(blockPos) > 576.0)) {
            return true;
        }

        World world = this.getWorld();
        BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos2);
        return m_98957093(mutable.set(blockPos2).move(Direction.WEST, 16), world)
            && m_98957093(mutable.set(blockPos2).move(Direction.NORTH, 16), world)
            && m_98957093(mutable.set(blockPos2).move(Direction.EAST, 16), world)
            && m_98957093(mutable.set(blockPos2).move(Direction.SOUTH, 16), world);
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

    public void setOrigin(int i, int j, int k) {
        if (i != this.origin.getX() || j != this.origin.getY() || k != this.origin.getZ()) {
            this.reset();
            this.origin.set(i, j, k);
            this.bounds = new Box(i, j, k, i + 16, j + 16, k + 16);

            for (Direction direction : Direction.values()) {
                this.relativeOrigins[direction.ordinal()].set(this.origin).move(direction, 16);
            }

            this.glTransform();
        }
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
        BlockPos blockPos = this.origin.immutable();
        BlockPos blockPos2 = blockPos.add(15, 15, 15);
        World world = this.world;
        if (world != null) {
            chunkCompileTask.getLock().lock();

            try {
                if (chunkCompileTask.getStatus() != ChunkCompileTask.Status.COMPILING) {
                    return;
                }

                chunkCompileTask.setCompiledChunk(compiledChunk);
            } finally {
                chunkCompileTask.getLock().unlock();
            }

            ChunkOcclusionGraph chunkOcclusionGraph = new ChunkOcclusionGraph();
            Set<BlockEntity> set = Sets.newHashSet();
            C_07934004 c_07934004 = chunkCompileTask.m_67283478();
            if (c_07934004 != null) {
                updateCounter++;
                boolean[] bls = new boolean[BlockLayer.values().length];
                BlockModelRenderer.enableLightColorCache();
                Random random = new Random();
                BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderDispatcher();

                for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(blockPos, blockPos2)) {
                    BlockState blockState = c_07934004.getBlockState(mutable);
                    Block block = blockState.getBlock();
                    if (blockState.isSolidRender(c_07934004, mutable)) {
                        chunkOcclusionGraph.close(mutable);
                    }

                    if (block.hasBlockEntity()) {
                        BlockEntity blockEntity = c_07934004.m_02624372(mutable, WorldChunk.BlockEntityCreationType.CHECK);
                        if (blockEntity != null) {
                            BlockEntityRenderer<BlockEntity> blockEntityRenderer = BlockEntityRenderDispatcher.INSTANCE.getRenderer(blockEntity);
                            if (blockEntityRenderer != null) {
                                compiledChunk.addRenderableBlockEntity(blockEntity);
                                if (blockEntityRenderer.shouldRenderOffScreen(blockEntity)) {
                                    set.add(blockEntity);
                                }
                            }
                        }
                    }

                    FluidState fluidState = c_07934004.getFluidState(mutable);
                    if (!fluidState.isEmpty()) {
                        BlockLayer blockLayer = fluidState.getRenderLayer();
                        int j = blockLayer.ordinal();
                        BufferBuilder bufferBuilder = chunkCompileTask.getBuffers().get(j);
                        if (!compiledChunk.hasLayer(blockLayer)) {
                            compiledChunk.setLayer(blockLayer);
                            this.beginLayer(bufferBuilder, blockPos);
                        }

                        bls[j] |= blockRenderDispatcher.tesselateLiquid(mutable, c_07934004, bufferBuilder, fluidState);
                    }

                    if (blockState.getRenderType() != RenderType.INVISIBLE) {
                        BlockLayer blockLayer2 = block.getRenderLayer();
                        int k = blockLayer2.ordinal();
                        BufferBuilder bufferBuilder2 = chunkCompileTask.getBuffers().get(k);
                        if (!compiledChunk.hasLayer(blockLayer2)) {
                            compiledChunk.setLayer(blockLayer2);
                            this.beginLayer(bufferBuilder2, blockPos);
                        }

                        bls[k] |= blockRenderDispatcher.render(blockState, mutable, c_07934004, bufferBuilder2, random);
                    }
                }

                for (BlockLayer blockLayer3 : BlockLayer.values()) {
                    if (bls[blockLayer3.ordinal()]) {
                        compiledChunk.setBlock(blockLayer3);
                    }

                    if (compiledChunk.hasLayer(blockLayer3)) {
                        this.endLayer(blockLayer3, f, g, h, chunkCompileTask.getBuffers().get(blockLayer3), compiledChunk);
                    }
                }

                BlockModelRenderer.clearLightColorCache();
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
            BlockPos blockPos = this.origin.immutable();
            int i = 1;
            C_07934004 c_07934004 = C_07934004.m_51598896(this.world, blockPos.add(-1, -1, -1), blockPos.add(16, 16, 16), 1);
            this.pendingTask = new ChunkCompileTask(this, ChunkCompileTask.Type.REBUILD_CHUNK, this.squaredDistanceToPlayer(), c_07934004);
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

            this.pendingTask = new ChunkCompileTask(this, ChunkCompileTask.Type.RESORT_TRANSPARENCY, this.squaredDistanceToPlayer(), null);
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
        GlStateManager.m_55305366();
        GlStateManager.m_89802155();
        float f = 1.000001F;
        GlStateManager.m_36201038(-8.0F, -8.0F, -8.0F);
        GlStateManager.m_77345436(1.000001F, 1.000001F, 1.000001F);
        GlStateManager.m_36201038(8.0F, 8.0F, 8.0F);
        GlStateManager.m_29750671(2982, this.matrix);
        GlStateManager.m_23590488();
    }

    public void glMultMatrix() {
        GlStateManager.m_95707439(this.matrix);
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
        return this.relativeOrigins[direction.ordinal()];
    }

    public World getWorld() {
        return this.world;
    }
}

