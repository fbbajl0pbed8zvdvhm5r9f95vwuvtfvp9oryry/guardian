package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.HashSet;
import java.util.List;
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
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.vertex.BufferBuilder__State;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldRegion;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class RenderChunk {
    private BufferBuilder__State transparencyState;
    public World world;
    private int glList = -1;
    private static Tesselator TESSELLATOR = Tesselator.getInstance();
    public static int updateCounter;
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

    public void compile(Entity var1) {
        if (this.dirty) {
            this.dirty = false;
            BlockPos var2 = new BlockPos(this.originX, this.originY, this.originZ);
            BlockPos var3 = var2.add(16, 16, 16);

            for (int var4 = 0; var4 < BlockLayer.values().length; var4++) {
                this.empty[var4] = true;
            }

            this.empty = true;
            HashSet var20 = Sets.newHashSet();
            var20.addAll(this.renderableBlockEntities);
            this.renderableBlockEntities.clear();
            byte var5 = 1;
            WorldRegion var6 = new WorldRegion(this.world, var2.add(-var5, -var5, -var5), var3.add(var5, var5, var5), var5);
            if (!var6.isEmpty()) {
                updateCounter++;
                this.transparencyState = null;
                BlockLayer[] var7 = BlockLayer.values();

                for (int var8 = 0; var8 < BlockLayer.values().length; var8++) {
                    BlockLayer var9 = var7[var8];
                    boolean var10 = false;
                    boolean var11 = false;
                    boolean var12 = false;

                    for (int var13 = var2.getY(); var13 < var3.getY(); var13++) {
                        for (int var14 = var2.getZ(); var14 < var3.getZ(); var14++) {
                            for (int var15 = var2.getX(); var15 < var3.getX(); var15++) {
                                BlockPos var16 = new BlockPos(var15, var13, var14);
                                BlockState var17 = var6.getBlockState(var16);
                                Block var18 = var17.getBlock();
                                if (var8 == 0 && var18.hasBlockEntity()) {
                                    BlockEntity var19 = var6.getBlockEntity(var16);
                                    if (BlockEntityRenderDispatcher.INSTANCE.hasRenderer(var19)) {
                                        this.renderableBlockEntities.add(var19);
                                    }
                                }

                                if (var18.getRenderType() != -1) {
                                    if (!var12) {
                                        var12 = true;
                                        this.beginLayer(var9);
                                    }

                                    BlockLayer var23 = var18.getRenderLayer();
                                    if (var23.ordinal() > var9.ordinal()) {
                                        var10 = true;
                                    } else if (var23 == var9) {
                                        var11 |= this.blockRenderDispatcher.render(var17, var16, var6);
                                    }
                                }
                            }
                        }
                    }

                    if (var11) {
                        this.empty[var9.ordinal()] = false;
                        this.empty = false;
                    }

                    if (var12) {
                        this.endLayer(var9, var1);
                    } else {
                        var11 = false;
                    }

                    if (!var10) {
                    }
                }
            }

            HashSet var21 = Sets.newHashSet();
            var21.addAll(this.renderableBlockEntities);
            var21.removeAll(var20);
            this.blockEntitiesToBeRendered.addAll(var21);
            var20.removeAll(this.renderableBlockEntities);
            this.blockEntitiesToBeRendered.removeAll(var20);
            this.compiled = true;
        }
    }

    private void beginLayer(BlockLayer var1) {
        GL11.glNewList(this.glList + var1.ordinal(), 4864);
        GL11.glPushMatrix();
        this.glTranslate();
        float var2 = 1.000001F;
        GL11.glTranslatef(-8.0F, -8.0F, -8.0F);
        GL11.glScalef(var2, var2, var2);
        GL11.glTranslatef(8.0F, 8.0F, 8.0F);
        TESSELLATOR.begin(7);
        TESSELLATOR.format(DefaultVertexFormat.BLOCK);
        TESSELLATOR.offset(-this.originX, -this.originY, -this.originZ);
    }

    private void endLayer(BlockLayer var1, Entity var2) {
        if (var1 == BlockLayer.TRANSLUCENT && !this.empty[var1.ordinal()]) {
            this.transparencyState = TESSELLATOR.buildState((float)var2.x, (float)var2.y + var2.getEyeHeight(), (float)var2.z);
        }

        TESSELLATOR.end();
        GL11.glPopMatrix();
        GL11.glEndList();
        TESSELLATOR.offset(0.0, 0.0, 0.0);
    }

    public void rebuildTranslucent(Entity var1) {
        if (this.transparencyState != null && !this.empty[BlockLayer.TRANSLUCENT.ordinal()]) {
            this.beginLayer(BlockLayer.TRANSLUCENT);
            TESSELLATOR.setState(this.transparencyState);
            this.endLayer(BlockLayer.TRANSLUCENT, var1);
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

