package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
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
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.BufferBuilder__State;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos__Mutable;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldRegion;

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

    public RenderChunk(World var1, List var2, BlockPos var3, int var4, int var5) {
        this.world = var1;
        this.transparencyState = null;
        this.blockEntitiesToBeRendered = var2;
        this.glList = var4;
        this.index = var5;
        this.setOrigin(var3);
        this.blockRenderDispatcher = Minecraft.getInstance().getBlockRenderDispatcher();
    }

    public void setOrigin(BlockPos var1) {
        if (!var1.equals(this.origin)) {
            this.reset();
            this.origin = var1;
            this.center = var1.add(8, 8, 8);
            this.size = new BlockPos(var1.getX() & 1023, var1.getY(), var1.getZ() & 1023);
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
            WorldRegion var7 = new WorldRegion(this.world, this.origin.add(-1, -1, -1), var6.add(1, 1, 1), 1);
            HashSet var8 = Sets.newHashSet();
            var8.addAll(this.renderableBlockEntities);
            this.renderableBlockEntities.clear();

            for (int var9 = 0; var9 < BlockLayer.values().length; var9++) {
                this.empty[var9] = true;
            }

            this.empty = true;
            if (!var7.isEmpty()) {
                updateCounter++;
                this.transparencyState = null;
                boolean[] var17 = new boolean[BlockLayer.values().length];

                for (int var10 = 0; var10 < BlockLayer.values().length; var10++) {
                    this.layers[var10] = false;
                    var17[var10] = false;
                }

                for (BlockPos__Mutable var11 : BlockPos.iterateRegionMutable(this.origin, var6)) {
                    BlockState var12 = var7.getBlockState(var11);
                    Block var13 = var12.getBlock();
                    if (var13.hasBlockEntity()) {
                        BlockEntity var14 = var7.getBlockEntity(new BlockPos(var11));
                        if (BlockEntityRenderDispatcher.INSTANCE.hasRenderer(var14)) {
                            this.renderableBlockEntities.add(var14);
                        }
                    }

                    BlockLayer var22 = var13.getRenderLayer();
                    int var15 = var22.ordinal();
                    if (var13.getRenderType() != -1) {
                        BufferBuilder var16 = var4.get(var15);
                        if (!this.layers[var15]) {
                            this.layers[var15] = true;
                            this.beginLayer(var16);
                        }

                        var17[var15] |= this.blockRenderDispatcher.render(var12, var11, var7, var16);
                    }
                }

                for (int var20 = 0; var20 < BlockLayer.values().length; var20++) {
                    if (var17[var20]) {
                        this.empty[var20] = false;
                        this.empty = false;
                    }

                    if (this.layers[var20]) {
                        BlockLayer var21 = BlockLayer.values()[var20];
                        this.endLayer(var21, var1, var2, var3, var4.get(var20));
                    }
                }
            }

            HashSet var18 = Sets.newHashSet();
            var18.addAll(this.renderableBlockEntities);
            var18.removeAll(var8);
            this.blockEntitiesToBeRendered.addAll(var18);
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

    public int getGlList() {
        return this.glList;
    }

    public int getIndex() {
        return this.index;
    }

    public BlockPos getEdge() {
        return this.edge;
    }

    public BlockPos getSize() {
        return this.size;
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

