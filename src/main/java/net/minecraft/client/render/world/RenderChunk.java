package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.nio.FloatBuffer;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.BlockRenderDispatcher;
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
    private int glList = -1;
    public static int updateCounter;
    private BlockPos origin;
    private BlockPos edge;
    private BlockPos size;
    private BlockPos center;
    private boolean visible = true;
    private boolean[] empty = new boolean[BlockLayer.values().length];
    private boolean[] layers = new boolean[BlockLayer.values().length];
    private boolean empty = false;
    private boolean dirty = true;
    private Box bounds;
    private ReentrantLock lock = new ReentrantLock();
    private boolean occlusionVisible = false;
    private int index;
    private boolean compiled;
    private List renderableBlockEntities = Lists.newArrayList();
    private List blockEntitiesToBeRendered;
    private BlockRenderDispatcher blockRenderDispatcher;
    private ChunkBoundsRenderer boundsRenderer;
    private VertexBuffer[] buffers = new VertexBuffer[BlockLayer.values().length];
    private FloatBuffer matrix = MemoryTracker.createFloatBuffer(16);
    private OcclusionData occlusion;

    public RenderChunk(World var1, List var2, BlockPos var3, int var4, int var5) {
        this.world = var1;
        this.transparencyState = null;
        this.blockEntitiesToBeRendered = var2;
        this.glList = var4;
        this.index = var5;
        this.setOrigin(var3);
        this.blockRenderDispatcher = Minecraft.getInstance().getBlockRenderDispatcher();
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

    public void compile(float var1, float var2, float var3, ChunkBufferBuilders var4) {
        if (this.dirty) {
            this.dirty = false;
            boolean var5 = true;
            BlockPos var6 = this.origin.add(15, 15, 15);
            RenderChunkRegion var7 = new RenderChunkRegion(this.world, this.origin.add(-1, -1, -1), var6.add(1, 1, 1), 1);
            HashSet var8 = Sets.newHashSet();
            var8.addAll(this.renderableBlockEntities);
            this.renderableBlockEntities.clear();

            for (int var9 = 0; var9 < BlockLayer.values().length; var9++) {
                this.empty[var9] = true;
            }

            this.empty = true;
            ChunkOcclusionGraph var18 = new ChunkOcclusionGraph();
            if (!var7.isEmpty()) {
                updateCounter++;
                this.transparencyState = null;
                boolean[] var10 = new boolean[BlockLayer.values().length];

                for (int var11 = 0; var11 < BlockLayer.values().length; var11++) {
                    this.layers[var11] = false;
                    var10[var11] = false;
                }

                for (BlockPos__Mutable var12 : BlockPos.iterateRegionMutable(this.origin, var6)) {
                    BlockState var13 = var7.getBlockState(var12);
                    Block var14 = var13.getBlock();
                    if (var14.isSolidRender()) {
                        var18.close(var12);
                    }

                    if (var14.hasBlockEntity()) {
                        BlockEntity var15 = var7.getBlockEntity(new BlockPos(var12));
                        if (BlockEntityRenderDispatcher.INSTANCE.hasRenderer(var15)) {
                            this.renderableBlockEntities.add(var15);
                        }
                    }

                    BlockLayer var23 = var14.getRenderLayer();
                    int var16 = var23.ordinal();
                    if (var14.getRenderType() != -1) {
                        BufferBuilder var17 = var4.get(var16);
                        if (!this.layers[var16]) {
                            this.layers[var16] = true;
                            this.beginLayer(var17);
                        }

                        var10[var16] |= this.blockRenderDispatcher.render(var13, var12, var7, var17);
                    }
                }

                for (int var21 = 0; var21 < BlockLayer.values().length; var21++) {
                    if (var10[var21]) {
                        this.empty[var21] = false;
                        this.empty = false;
                    }

                    if (this.layers[var21]) {
                        BlockLayer var22 = BlockLayer.values()[var21];
                        this.endLayer(var22, var1, var2, var3, var4.get(var21));
                    }
                }
            }

            this.occlusion = var18.resolve();
            HashSet var19 = Sets.newHashSet();
            var19.addAll(this.renderableBlockEntities);
            var19.removeAll(var8);
            this.blockEntitiesToBeRendered.addAll(var19);
            var8.removeAll(this.renderableBlockEntities);
            this.blockEntitiesToBeRendered.removeAll(var8);
            this.compiled = true;
        }
    }

    private void beginLayer(BufferBuilder var1) {
        var1.begin(7);
        var1.format(DefaultVertexFormat.BLOCK);
        var1.offset(-this.origin.getX(), -this.origin.getY(), -this.origin.getZ());
    }

    private void endLayer(BlockLayer var1, float var2, float var3, float var4, BufferBuilder var5) {
        if (var1 == BlockLayer.TRANSLUCENT && !this.empty[var1.ordinal()]) {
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

    public void rebuildTranslucent(float var1, float var2, float var3, BufferBuilder var4) {
        if (this.transparencyState != null && !this.empty[BlockLayer.TRANSLUCENT.ordinal()]) {
            this.beginLayer(var4);
            var4.setState(this.transparencyState);
            this.endLayer(BlockLayer.TRANSLUCENT, var1, var2, var3, var4);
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
        for (int var1 = 0; var1 < BlockLayer.values().length; var1++) {
            this.empty[var1] = true;
        }

        this.visible = false;
        this.compiled = false;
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

    public int getGlList(int var1) {
        if (!this.visible) {
            return -1;
        } else {
            return !this.empty[var1] ? this.glList + var1 : -1;
        }
    }

    public void cull(Culler var1) {
        this.visible = var1.isVisible(this.bounds);
    }

    public boolean isEmpty() {
        return this.compiled && this.empty;
    }

    public boolean hasBlocks(BlockLayer var1) {
        return this.empty[var1.ordinal()];
    }

    public boolean hasLayer(BlockLayer var1) {
        return this.layers[var1.ordinal()];
    }

    public BlockPos getOrigin() {
        return this.origin;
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

