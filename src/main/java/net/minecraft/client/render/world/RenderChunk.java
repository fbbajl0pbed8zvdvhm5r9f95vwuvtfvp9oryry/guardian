package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.concurrent.locks.ReentrantLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.BufferBuilder__State;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.VertexBuffer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos__Mutable;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class RenderChunk {
    private BufferBuilder__State transparencyState;
    private World world;
    private final WorldRenderer renderer;
    private int glList = -1;
    public static int updateCounter;
    private BlockPos origin;
    private BlockPos edge;
    private BlockPos size;
    private BlockPos center;
    private boolean visible = true;
    private CompiledChunk compiled = CompiledChunk.UNCOMPILED;
    private final ReentrantLock taskLock = new ReentrantLock();
    private final ReentrantLock compileLock = new ReentrantLock();
    private ChunkCompileTask pendingTask = null;
    private boolean dirty = true;
    private Box bounds;
    private final int index;
    private ChunkBoundsRenderer boundsRenderer;
    private final VertexBuffer[] buffers = new VertexBuffer[BlockLayer.values().length];
    private final FloatBuffer matrix = MemoryTracker.createFloatBuffer(16);
    private OcclusionData occlusion;

    public RenderChunk(World var1, WorldRenderer var2, BlockPos var3, int var4, int var5) {
        this.world = var1;
        this.renderer = var2;
        this.transparencyState = null;
        this.glList = var4;
        this.index = var5;
        this.setOrigin(var3);
        if (GLX.useVbo()) {
            for (int var6 = 0; var6 < BlockLayer.values().length; var6++) {
                this.buffers[var6] = new VertexBuffer(DefaultVertexFormat.BLOCK);
            }
        }

        this.occlusion = new OcclusionData();
        this.occlusion.fill(true);
    }

    public VertexBuffer getBuffer(int var1) {
        return this.buffers[var1];
    }

    public void setOrigin(BlockPos var1) {
        if (!var1.equals(this.origin)) {
            this.reset();
            this.origin = var1;
            this.center = var1.add(8, 8, 8);
            this.size = new BlockPos(var1.getX() & 1023, var1.getY(), var1.getZ() & 1023);
            this.glTransform();
            this.edge = var1.subtract(this.size);
            float var2 = 6.0F;
            this.bounds = new Box(var1.add(-var2, -var2, -var2), var1.add(16.0F + var2, 16.0F + var2, 16.0F + var2));
            if (this.boundsRenderer != null) {
                this.boundsRenderer.setPos(var1);
            }

            this.setDirty(true);
        }
    }

    public void rebuildTranslucent(float var1, float var2, float var3, ChunkCompileTask var4) {
        CompiledChunk var5 = var4.getCompiledChunk();
        if (this.transparencyState != null && !var5.hasBlock(BlockLayer.TRANSLUCENT)) {
            this.beginLayer(var4.getBuffers().get(BlockLayer.TRANSLUCENT), this.origin);
            var4.getBuffers().get(BlockLayer.TRANSLUCENT).setState(this.transparencyState);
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
        if (!var9.isEmpty()) {
            updateCounter++;
            this.transparencyState = null;

            for (BlockPos__Mutable var12 : BlockPos.iterateRegionMutable(var7, var8)) {
                BlockState var13 = var9.getBlockState(var12);
                Block var14 = var13.getBlock();
                if (var14.isSolidRender()) {
                    var10.close(var12);
                }

                if (var14.hasBlockEntity()) {
                    BlockEntity var15 = var9.getBlockEntity(new BlockPos(var12));
                    if (var15 != null && BlockEntityRenderDispatcher.INSTANCE.hasRenderer(var15)) {
                        var5.addRenderableBlockEntity(var15);
                    }
                }

                BlockLayer var24 = var14.getRenderLayer();
                int var16 = var24.ordinal();
                if (var14.getRenderType() != -1) {
                    BufferBuilder var17 = var4.getBuffers().get(var16);
                    if (!var5.hasLayer(var24)) {
                        var5.setLayer(var24);
                        this.beginLayer(var17, var7);
                    }

                    if (Minecraft.getInstance().getBlockRenderDispatcher().render(var13, var12, var9, var17)) {
                        var5.setBlock(var24);
                    }
                }
            }

            for (BlockLayer var23 : BlockLayer.values()) {
                if (var5.hasLayer(var23)) {
                    this.endLayer(var23, var1, var2, var3, var4.getBuffers().get(var23), var5);
                }
            }
        }

        this.occlusion = var10.resolve();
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
            this.transparencyState = var5.buildState(var2, var3, var4);
        }

        var5.end();
    }

    private void glTransform() {
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        GlStateManager.translatef(this.size.getX(), this.size.getY(), this.size.getZ());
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
            CompiledChunk var2 = this.compiled;
            ArrayList var3 = Lists.newArrayList();
            ArrayList var4 = Lists.newArrayList();
            var3.addAll(var1.getRenderableBlockEntities());
            var3.removeAll(var2.getRenderableBlockEntities());
            var4.addAll(var2.getRenderableBlockEntities());
            var4.removeAll(var1.getRenderableBlockEntities());
            this.renderer.updateBlockEntitiesToBeRendered(var4, var3);
            this.compiled = var1;
        } finally {
            this.compileLock.unlock();
        }
    }

    public float squaredDistanceToCenter(Entity var1) {
        float var2 = (float)(var1.x - this.center.getX());
        float var3 = (float)(var1.y - this.center.getY());
        float var4 = (float)(var1.z - this.center.getZ());
        return var2 * var2 + var3 * var3 + var4 * var4;
    }

    public float squaredDistanceToCenterDoubleHeight(Entity var1) {
        float var2 = (float)(var1.x - this.center.getX());
        float var3 = (float)(var1.y - this.center.getY()) * 2.0F;
        float var4 = (float)(var1.z - this.center.getZ());
        return var2 * var2 + var3 * var3 + var4 * var4;
    }

    public void reset() {
        this.cancelCompile();
        this.compiled = CompiledChunk.UNCOMPILED;
        this.visible = false;
        this.transparencyState = null;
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

    public int getGlList(BlockLayer var1, CompiledChunk var2) {
        return this.visible && !var2.hasBlock(var1) ? this.glList + var1.ordinal() : -1;
    }

    public void cull(Culler var1) {
        this.visible = var1.isVisible(this.bounds);
    }

    public boolean isEmpty() {
        return this.compiled != CompiledChunk.UNCOMPILED && this.compiled.isEmpty();
    }

    public BlockPos getCenter() {
        return this.center;
    }

    public int getIndex() {
        return this.index;
    }

    public BlockPos getEdge() {
        return this.edge;
    }

    public boolean isDirty() {
        return this.dirty;
    }

    public void setDirty(boolean var1) {
        this.dirty = var1;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public void setVisible(boolean var1) {
        this.visible = var1;
    }

    public void setBoundsRenderer(ChunkBoundsRenderer var1) {
        this.boundsRenderer = var1;
    }

    public ChunkBoundsRenderer getBoundsRenderer() {
        return this.boundsRenderer;
    }
}

