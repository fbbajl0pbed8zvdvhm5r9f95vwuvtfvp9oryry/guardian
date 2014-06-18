package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.vertex.BufferBuilder__State;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldRegion;
import net.minecraft.world.WorldView;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class RenderChunk {
    private BufferBuilder__State transparencyState;
    public World world;
    private int glList = -1;
    public static int updateCounter;
    private Tesselator tesselator;
    public int originX;
    public int originY;
    public int originZ;
    public int renderX;
    public int renderY;
    public int renderZ;
    public int renderOffsetX;
    public int renderOffsetY;
    public int renderOffsetZ;
    public boolean visible;
    public boolean[] empty = new boolean[BlockLayer.values().length];
    private boolean empty = false;
    public int centerX;
    public int centerY;
    public int centerZ;
    public boolean dirty;
    public Box bounds;
    private WorldView region;
    private BlockPos origin;
    private BlockPos edge;
    private boolean nextLayer;
    public int id;
    public boolean occlusionVisible = true;
    public boolean occlusionQueryPending;
    public int occlusionQuery;
    private boolean compiled;
    public List renderableBlockEntities = Lists.newArrayList();
    private List blockEntitiesToBeRendered;
    private BlockRenderDispatcher blockRenderDispatcher;

    public RenderChunk(World var1, List var2, int var3, int var4, int var5, int var6) {
        this.world = var1;
        this.transparencyState = null;
        this.blockEntitiesToBeRendered = var2;
        this.glList = var6;
        this.originX = -999;
        this.setOrigin(var3, var4, var5);
        this.blockRenderDispatcher = Minecraft.getInstance().getBlockRenderDispatcher();
        this.dirty = false;
    }

    public void setOrigin(int var1, int var2, int var3) {
        if (var1 != this.originX || var2 != this.originY || var3 != this.originZ) {
            this.reset();
            this.originX = var1;
            this.originY = var2;
            this.originZ = var3;
            this.centerX = var1 + 8;
            this.centerY = var2 + 8;
            this.centerZ = var3 + 8;
            this.renderOffsetX = var1 & 1023;
            this.renderOffsetY = var2;
            this.renderOffsetZ = var3 & 1023;
            this.renderX = var1 - this.renderOffsetX;
            this.renderY = var2 - this.renderOffsetY;
            this.renderZ = var3 - this.renderOffsetZ;
            float var4 = 6.0F;
            this.bounds = new Box(var1 - var4, var2 - var4, var3 - var4, var1 + 16 + var4, var2 + 16 + var4, var3 + 16 + var4);
            GL11.glNewList(this.glList + BlockLayer.values().length, 4864);
            EntityRenderer.renderShapeFlat(
                new Box(
                    this.renderOffsetX - var4,
                    this.renderOffsetY - var4,
                    this.renderOffsetZ - var4,
                    this.renderOffsetX + 16 + var4,
                    this.renderOffsetY + 16 + var4,
                    this.renderOffsetZ + 16 + var4
                )
            );
            GL11.glEndList();
            this.markDirty();
        }
    }

    private void glTranslate() {
        GL11.glTranslatef(this.renderOffsetX, this.renderOffsetY, this.renderOffsetZ);
    }

    public boolean hasBlocks() {
        if (!this.dirty) {
            return false;
        }

        this.origin = new BlockPos(this.originX, this.originY, this.originZ);
        this.edge = this.origin.add(16, 16, 16);
        this.region = new WorldRegion(this.world, this.origin.add(-1, -1, -1), this.edge.add(1, 1, 1), 1);
        this.empty = true;
        return !this.region.isEmpty();
    }

    public boolean hasNextLayer() {
        return this.nextLayer;
    }

    public boolean compile(BlockLayer var1, Entity var2, Tesselator var3) {
        this.tesselator = var3;
        HashSet var4 = Sets.newHashSet();
        if (var1 == BlockLayer.SOLID) {
            Arrays.fill(this.empty, true);
            var4.addAll(this.renderableBlockEntities);
            this.renderableBlockEntities.clear();
        }

        this.nextLayer = false;
        updateCounter++;
        if (var1 == BlockLayer.TRANSLUCENT) {
            this.transparencyState = null;
        }

        boolean var5 = false;
        boolean var6 = false;

        for (int var7 = this.origin.getY(); var7 < this.edge.getY(); var7++) {
            for (int var8 = this.origin.getZ(); var8 < this.edge.getZ(); var8++) {
                for (int var9 = this.origin.getX(); var9 < this.edge.getX(); var9++) {
                    BlockPos var10 = new BlockPos(var9, var7, var8);
                    Block var11 = this.region.getBlock(var10);
                    if (var11.getMaterial() != Material.AIR) {
                        if (!var6) {
                            var6 = true;
                            this.begin();
                        }

                        if (var1 == BlockLayer.SOLID && var11.hasBlockEntity()) {
                            BlockEntity var12 = this.region.getBlockEntity(var10);
                            if (BlockEntityRenderDispatcher.INSTANCE.hasRenderer(var12)) {
                                this.renderableBlockEntities.add(var12);
                            }
                        }

                        BlockLayer var14 = var11.getRenderLayer();
                        if (var14.ordinal() > var1.ordinal()) {
                            this.nextLayer = true;
                        } else if (var14 == var1) {
                            var5 |= this.blockRenderDispatcher.render(var11, var10, this.region);
                        }
                    }
                }
            }
        }

        if (var5) {
            this.empty[var1.ordinal()] = false;
            this.empty = false;
            if (var1 == BlockLayer.TRANSLUCENT) {
                this.transparencyState = var3.buildState((float)var2.x, (float)var2.y + var2.getEyeHeight(), (float)var2.z);
            }
        }

        if (var1 == BlockLayer.SOLID) {
            HashSet var13 = Sets.newHashSet();
            var13.addAll(this.renderableBlockEntities);
            var13.removeAll(var4);
            this.blockEntitiesToBeRendered.addAll(var13);
            var4.removeAll(this.renderableBlockEntities);
            this.blockEntitiesToBeRendered.removeAll(var4);
        }

        this.compiled = true;
        if (!this.nextLayer) {
            this.dirty = false;
        }

        return var6;
    }

    private void begin() {
        this.tesselator.begin();
        this.tesselator.format(DefaultVertexFormat.BLOCK);
        this.tesselator.offset(-this.originX, -this.originY, -this.originZ);
    }

    public void beginLayer(BlockLayer var1) {
        GL11.glNewList(this.glList + var1.ordinal(), 4864);
        GL11.glPushMatrix();
        this.glTranslate();
        float var2 = 1.000001F;
        GL11.glTranslatef(-8.0F, -8.0F, -8.0F);
        GL11.glScalef(var2, var2, var2);
        GL11.glTranslatef(8.0F, 8.0F, 8.0F);
        this.tesselator.end();
        GL11.glPopMatrix();
        GL11.glEndList();
        this.tesselator.offset(0.0, 0.0, 0.0);
    }

    public boolean hasTranslucent() {
        return this.transparencyState != null && !this.empty[BlockLayer.TRANSLUCENT.ordinal()];
    }

    public void rebuildTranslucent(Entity var1, Tesselator var2) {
        this.tesselator = var2;
        this.begin();
        var2.setState(this.transparencyState);
        if (!this.empty[BlockLayer.TRANSLUCENT.ordinal()]) {
            this.transparencyState = var2.buildState((float)var1.x, (float)var1.y + var1.getEyeHeight(), (float)var1.z);
        }
    }

    public float squaredDistanceToCenter(Entity var1) {
        float var2 = (float)(var1.x - this.centerX);
        float var3 = (float)(var1.y - this.centerY);
        float var4 = (float)(var1.z - this.centerZ);
        return var2 * var2 + var3 * var3 + var4 * var4;
    }

    public float squaredDistanceToCenterDoubleHeight(Entity var1) {
        float var2 = (float)(var1.x - this.centerX);
        float var3 = (float)(var1.y - this.centerY) * 2.0F;
        float var4 = (float)(var1.z - this.centerZ);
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

    public void renderOcclusionTest() {
        GL11.glCallList(this.glList + BlockLayer.values().length);
    }

    public boolean isEmpty() {
        return this.compiled && this.empty;
    }

    public void markDirty() {
        this.dirty = true;
    }
}

