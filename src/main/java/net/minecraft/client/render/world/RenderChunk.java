package net.minecraft.client.render.world;

import com.google.common.collect.Sets;
import java.nio.FloatBuffer;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.VertexBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos__Mutable;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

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
    private final Set globalBlockEntities = Sets.newHashSet();
    private final int index;
    private final FloatBuffer matrix = MemoryTracker.createFloatBuffer(16);
    private final VertexBuffer[] buffers = new VertexBuffer[BlockLayer.values().length];
    public Box bounds;
    private int lastFrame = -1;
    private boolean dirty = true;

    public RenderChunk(World var1, WorldRenderer var2, BlockPos var3, int var4) {
        this.world = var1;
        this.renderer = var2;
        this.index = var4;
        if (!var3.equals(this.getOrigin())) {
            this.setOrigin(var3);
        }

        if (GLX.useVbo()) {
            for (int var5 = 0; var5 < BlockLayer.values().length; var5++) {
                this.buffers[var5] = new VertexBuffer(DefaultVertexFormat.BLOCK);
            }
        }
    }

    public boolean setFrame(int var1) {
        if (this.lastFrame == var1) {
            return false;
        }

        this.lastFrame = var1;
        return true;
    }

    public VertexBuffer getBuffer(int var1) {
        return this.buffers[var1];
    }

    public void setOrigin(BlockPos var1) {
        this.reset();
        this.origin = var1;
        this.bounds = new Box(var1, var1.add(16, 16, 16));
        this.glTransform();
    }

    public void rebuildTranslucent(float var1, float var2, float var3, ChunkCompileTask var4) {
        CompiledChunk var5 = var4.getCompiledChunk();
        if (var5.getTransparencyState() != null && !var5.hasBlock(BlockLayer.TRANSLUCENT)) {
            this.beginLayer(var4.getBuffers().get(BlockLayer.TRANSLUCENT), this.origin);
            var4.getBuffers().get(BlockLayer.TRANSLUCENT).setState(var5.getTransparencyState());
            this.endLayer(BlockLayer.TRANSLUCENT, var1, var2, var3, var4.getBuffers().get(BlockLayer.TRANSLUCENT), var5);
        }
    }

    public void compile(float var1, float var2, float var3, ChunkCompileTask var4) {
        CompiledChunk var5 = new CompiledChunk();
        boolean var6 = true;
        BlockPos var7 = this.origin;
        BlockPos var8 = var7.add(15, 15, 15);
        var4.getLock().lock();

        RenderChunkRegion var9;
        try {
            if (var4.getStatus() != ChunkCompileTask__Status.COMPILING) {
                return;
            }

            var9 = new RenderChunkRegion(this.world, var7.add(-1, -1, -1), var8.add(1, 1, 1), 1);
            var4.setCompiledChunk(var5);
        } finally {
            var4.getLock().unlock();
        }

        ChunkOcclusionGraph var10 = new ChunkOcclusionGraph();
        HashSet var11 = Sets.newHashSet();
        if (!var9.isEmpty()) {
            updateCounter++;

            for (BlockPos__Mutable var13 : BlockPos.iterateRegionMutable(var7, var8)) {
                BlockState var14 = var9.getBlockState(var13);
                Block var15 = var14.getBlock();
                if (var15.isSolidRender()) {
                    var10.close(var13);
                }

                if (var15.hasBlockEntity()) {
                    BlockEntity var16 = var9.getBlockEntity(new BlockPos(var13));
                    BlockEntityRenderer var17 = BlockEntityRenderDispatcher.INSTANCE.getRenderer(var16);
                    if (var16 != null && var17 != null) {
                        var5.addRenderableBlockEntity(var16);
                        if (var17.shouldRenderOffScreen()) {
                            var11.add(var16);
                        }
                    }
                }

                BlockLayer var32 = var15.getRenderLayer();
                int var33 = var32.ordinal();
                if (var15.getRenderType() != -1) {
                    BufferBuilder var18 = var4.getBuffers().get(var33);
                    if (!var5.hasLayer(var32)) {
                        var5.setLayer(var32);
                        this.beginLayer(var18, var7);
                    }

                    if (Minecraft.getInstance().getBlockRenderDispatcher().render(var14, var13, var9, var18)) {
                        var5.setBlock(var32);
                    }
                }
            }

            for (BlockLayer var31 : BlockLayer.values()) {
                if (var5.hasLayer(var31)) {
                    this.endLayer(var31, var1, var2, var3, var4.getBuffers().get(var31), var5);
                }
            }
        }

        var5.setOcclusionData(var10.resolve());
        this.taskLock.lock();

        try {
            HashSet var27 = Sets.newHashSet(var11);
            HashSet var29 = Sets.newHashSet(this.globalBlockEntities);
            var27.removeAll(this.globalBlockEntities);
            var29.removeAll(var11);
            this.globalBlockEntities.clear();
            this.globalBlockEntities.addAll(var11);
            this.renderer.updateGlobalBlockEntities(var29, var27);
        } finally {
            this.taskLock.unlock();
        }
    }

    protected void cancelCompile() {
        this.taskLock.lock();

        try {
            if (this.pendingTask != null && this.pendingTask.getStatus() != ChunkCompileTask__Status.DONE) {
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
            this.pendingTask = new ChunkCompileTask(this, ChunkCompileTask__Type.REBUILD_CHUNK);
            return this.pendingTask;
        } finally {
            this.taskLock.unlock();
        }
    }

    public ChunkCompileTask startResortTransparency() {
        this.taskLock.lock();

        try {
            if (this.pendingTask != null && this.pendingTask.getStatus() == ChunkCompileTask__Status.PENDING) {
                return null;
            }

            if (this.pendingTask != null && this.pendingTask.getStatus() != ChunkCompileTask__Status.DONE) {
                this.pendingTask.cancel();
                this.pendingTask = null;
            }

            this.pendingTask = new ChunkCompileTask(this, ChunkCompileTask__Type.RESORT_TRANSPARENCY);
            this.pendingTask.setCompiledChunk(this.compiled);
            return this.pendingTask;
        } finally {
            this.taskLock.unlock();
        }
    }

    private void beginLayer(BufferBuilder var1, BlockPos var2) {
        var1.begin(7);
        var1.format(DefaultVertexFormat.BLOCK);
        var1.offset(-var2.getX(), -var2.getY(), -var2.getZ());
    }

    private void endLayer(BlockLayer var1, float var2, float var3, float var4, BufferBuilder var5, CompiledChunk var6) {
        if (var1 == BlockLayer.TRANSLUCENT && !var6.hasBlock(var1)) {
            var6.setTransparencyState(var5.buildState(var2, var3, var4));
        }

        var5.end();
    }

    private void glTransform() {
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        float var1 = 1.000001F;
        GlStateManager.translatef(-8.0F, -8.0F, -8.0F);
        GlStateManager.scalef(var1, var1, var1);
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

    public void setCompiledChunk(CompiledChunk var1) {
        this.compileLock.lock();

        try {
            this.compiled = var1;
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

        for (int var1 = 0; var1 < BlockLayer.values().length; var1++) {
            if (this.buffers[var1] != null) {
                this.buffers[var1].delete();
            }
        }
    }

    public BlockPos getOrigin() {
        return this.origin;
    }

    public boolean isPending() {
        this.taskLock.lock();

        try {
            return this.pendingTask == null || this.pendingTask.getStatus() == ChunkCompileTask__Status.PENDING;
        } finally {
            this.taskLock.unlock();
        }
    }

    public void setDirty(boolean var1) {
        this.dirty = var1;
    }

    public boolean isDirty() {
        return this.dirty;
    }
}

