package net.minecraft.client.render.world;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldRegion;
import net.minecraft.world.chunk.WorldChunk;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class RenderChunk {
    public World world;
    private int glList = -1;
    private static Tesselator TESSELATOR = Tesselator.INSTANCE;
    public static int updateCounter = 0;
    public int originX;
    public int originY;
    public int originZ;
    public int renderX;
    public int renderY;
    public int renderZ;
    public int renderOffsetX;
    public int renderOffsetY;
    public int renderOffsetZ;
    public boolean visible = false;
    public boolean[] empty = new boolean[2];
    public int centerX;
    public int centerY;
    public int centerZ;
    public boolean dirty;
    public Box bounds;
    public int id;
    public boolean occlusionVisible = true;
    public boolean occlusionQueryPending;
    public int occlusionQuery;
    public boolean hasSkyLight;
    private boolean compiled = false;
    public List<BlockEntity> renderableBlockEntities = new ArrayList<>();
    private List<BlockEntity> blockEntitiesToBeRendered;
    private int drawIndex;

    public RenderChunk(World var1, List<BlockEntity> var2, int var3, int var4, int var5, int var6) {
        this.world = var1;
        this.blockEntitiesToBeRendered = var2;
        this.glList = var6;
        this.originX = -999;
        this.setOrigin(var3, var4, var5);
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
            this.bounds = Box.of(var1 - var4, var2 - var4, var3 - var4, var1 + 16 + var4, var2 + 16 + var4, var3 + 16 + var4);
            GL11.glNewList(this.glList + 2, 4864);
            ItemRenderer.renderShapeFlat(
                Box.getPool()
                    .create(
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

    public void compile() {
        if (this.dirty) {
            this.dirty = false;
            int var1 = this.originX;
            int var2 = this.originY;
            int var3 = this.originZ;
            int var4 = this.originX + 16;
            int var5 = this.originY + 16;
            int var6 = this.originZ + 16;

            for (int var7 = 0; var7 < 2; var7++) {
                this.empty[var7] = true;
            }

            WorldChunk.hasSkyLight = false;
            HashSet var21 = new HashSet();
            var21.addAll(this.renderableBlockEntities);
            this.renderableBlockEntities.clear();
            byte var8 = 1;
            WorldRegion var9 = new WorldRegion(this.world, var1 - var8, var2 - var8, var3 - var8, var4 + var8, var5 + var8, var6 + var8);
            if (!var9.isEmpty()) {
                updateCounter++;
                BlockRenderer var10 = new BlockRenderer(var9);
                this.drawIndex = 0;

                for (int var11 = 0; var11 < 2; var11++) {
                    boolean var12 = false;
                    boolean var13 = false;
                    boolean var14 = false;

                    for (int var15 = var2; var15 < var5; var15++) {
                        for (int var16 = var3; var16 < var6; var16++) {
                            for (int var17 = var1; var17 < var4; var17++) {
                                int var18 = var9.getBlock(var17, var15, var16);
                                if (var18 > 0) {
                                    if (!var14) {
                                        var14 = true;
                                        GL11.glNewList(this.glList + var11, 4864);
                                        GL11.glPushMatrix();
                                        this.glTranslate();
                                        float var19 = 1.000001F;
                                        GL11.glTranslatef(-8.0F, -8.0F, -8.0F);
                                        GL11.glScalef(var19, var19, var19);
                                        GL11.glTranslatef(8.0F, 8.0F, 8.0F);
                                        TESSELATOR.begin();
                                        TESSELATOR.offset(-this.originX, -this.originY, -this.originZ);
                                    }

                                    Block var23 = Block.BY_ID[var18];
                                    if (var23 != null) {
                                        if (var11 == 0 && var23.hasBlockEntity()) {
                                            BlockEntity var20 = var9.getBlockEntity(var17, var15, var16);
                                            if (BlockEntityRenderDispatcher.INSTANCE.hasRenderer(var20)) {
                                                this.renderableBlockEntities.add(var20);
                                            }
                                        }

                                        int var24 = var23.getRenderLayer();
                                        if (var24 != var11) {
                                            var12 = true;
                                        } else if (var24 == var11) {
                                            var13 |= var10.tesselateInWorld(var23, var17, var15, var16);
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (var14) {
                        this.drawIndex = this.drawIndex + TESSELATOR.end();
                        GL11.glPopMatrix();
                        GL11.glEndList();
                        TESSELATOR.offset(0.0, 0.0, 0.0);
                    } else {
                        var13 = false;
                    }

                    if (var13) {
                        this.empty[var11] = false;
                    }

                    if (!var12) {
                        break;
                    }
                }
            }

            HashSet var22 = new HashSet();
            var22.addAll(this.renderableBlockEntities);
            var22.removeAll(var21);
            this.blockEntitiesToBeRendered.addAll(var22);
            var21.removeAll(this.renderableBlockEntities);
            this.blockEntitiesToBeRendered.removeAll(var21);
            this.hasSkyLight = WorldChunk.hasSkyLight;
            this.compiled = true;
        }
    }

    public float squaredDistanceToCenter(Entity var1) {
        float var2 = (float)(var1.x - this.centerX);
        float var3 = (float)(var1.y - this.centerY);
        float var4 = (float)(var1.z - this.centerZ);
        return var2 * var2 + var3 * var3 + var4 * var4;
    }

    public void reset() {
        for (int var1 = 0; var1 < 2; var1++) {
            this.empty[var1] = true;
        }

        this.visible = false;
        this.compiled = false;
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
        GL11.glCallList(this.glList + 2);
    }

    public boolean isEmpty() {
        return !this.compiled ? false : this.empty[0] && this.empty[1];
    }

    public void markDirty() {
        this.dirty = true;
    }
}

