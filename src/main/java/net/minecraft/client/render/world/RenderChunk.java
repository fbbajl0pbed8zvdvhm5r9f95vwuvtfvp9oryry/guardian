package net.minecraft.client.render.world;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.nio.FloatBuffer;
import java.util.EnumMap;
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
import net.minecraft.client.render.block.BlockRenderDispatcher;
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
import net.minecraft.util.math.Direction;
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
    private EnumMap relativeOrigins = Maps.newEnumMap(Direction.class);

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

        for (Direction var5 : Direction.values()) {
            this.relativeOrigins.put(var5, var1.offset(var5, 16));
        }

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
            boolean[] var12 = new boolean[BlockLayer.values().length];
            BlockRenderDispatcher var13 = Minecraft.getInstance().getBlockRenderDispatcher();

            for (BlockPos__Mutable var15 : BlockPos.iterateRegionMutable(var7, var8)) {
                BlockState var16 = var9.getBlockState(var15);
                Block var17 = var16.getBlock();
                if (var17.isSolidRender()) {
                    var10.close(var15);
                }

                if (var17.hasBlockEntity()) {
                    BlockEntity var18 = var9.getBlockEntity(new BlockPos(var15));
                    BlockEntityRenderer var19 = BlockEntityRenderDispatcher.INSTANCE.getRenderer(var18);
                    if (var18 != null && var19 != null) {
                        var5.addRenderableBlockEntity(var18);
                        if (var19.shouldRenderOffScreen()) {
                            var11.add(var18);
                        }
                    }
                }

                BlockLayer var34 = var17.getRenderLayer();
                int var35 = var34.ordinal();
                if (var17.getRenderType() != -1) {
                    BufferBuilder var20 = var4.getBuffers().get(var35);
                    if (!var5.hasLayer(var34)) {
                        var5.setLayer(var34);
                        this.beginLayer(var20, var7);
                    }

                    var12[var35] |= var13.render(var16, var15, var9, var20);
                }
            }

            for (BlockLayer var33 : BlockLayer.values()) {
                if (var12[var33.ordinal()]) {
                    var5.setBlock(var33);
                }

                if (var5.hasLayer(var33)) {
                    this.endLayer(var33, var1, var2, var3, var4.getBuffers().get(var33), var5);
                }
            }
        }

        var5.setOcclusionData(var10.resolve());
        this.taskLock.lock();

        try {
            HashSet var28 = Sets.newHashSet(var11);
            HashSet var29 = Sets.newHashSet(this.globalBlockEntities);
            var28.removeAll(this.globalBlockEntities);
            var29.removeAll(var11);
            this.globalBlockEntities.clear();
            this.globalBlockEntities.addAll(var11);
            this.renderer.updateGlobalBlockEntities(var29, var28);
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
            var5.sortQuads(var2, var3, var4);
            var6.setTransparencyState(var5.getState());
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

    public void setDirty(boolean var1) {
        this.dirty = var1;
    }

    public boolean isDirty() {
        return this.dirty;
    }

    public BlockPos getRelativeOrigin(Direction var1) {
        return (BlockPos)this.relativeOrigins.get(var1);
    }
}

