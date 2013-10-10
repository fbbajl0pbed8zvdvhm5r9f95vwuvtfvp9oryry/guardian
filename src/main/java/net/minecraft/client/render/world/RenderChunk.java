package net.minecraft.client.render.world;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.vertex.TesselatorState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldRegion;
import net.minecraft.world.chunk.WorldChunk;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class RenderChunk {
    private TesselatorState transparencyState;
    public World world;
    private int glList = -1;
    private static Tesselator TESSELATOR = Tesselator.INSTANCE;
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
    private boolean compiled;
    public List renderableBlockEntities = new ArrayList();
    private List blockEntitiesToBeRendered;
    private int drawIndex;

    public RenderChunk(World var1, List var2, int var3, int var4, int var5, int var6) {
        this.world = var1;
        this.transparencyState = null;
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

    public void compile(LivingEntity var1) {
        if (this.dirty) {
            this.dirty = false;
            int var2 = this.originX;
            int var3 = this.originY;
            int var4 = this.originZ;
            int var5 = this.originX + 16;
            int var6 = this.originY + 16;
            int var7 = this.originZ + 16;

            for (int var8 = 0; var8 < 2; var8++) {
                this.empty[var8] = true;
            }

            WorldChunk.hasSkyLight = false;
            HashSet var21 = new HashSet();
            var21.addAll(this.renderableBlockEntities);
            this.renderableBlockEntities.clear();
            byte var9 = 1;
            WorldRegion var10 = new WorldRegion(this.world, var2 - var9, var3 - var9, var4 - var9, var5 + var9, var6 + var9, var7 + var9, var9);
            if (!var10.isEmpty()) {
                updateCounter++;
                BlockRenderer var11 = new BlockRenderer(var10);
                this.drawIndex = 0;
                this.transparencyState = null;

                for (int var12 = 0; var12 < 2; var12++) {
                    boolean var13 = false;
                    boolean var14 = false;
                    boolean var15 = false;

                    for (int var16 = var3; var16 < var6; var16++) {
                        for (int var17 = var4; var17 < var7; var17++) {
                            for (int var18 = var2; var18 < var5; var18++) {
                                Block var19 = var10.getBlock(var18, var16, var17);
                                if (var19.getMaterial() != Material.AIR) {
                                    if (!var15) {
                                        var15 = true;
                                        this.beginLayer(var12);
                                    }

                                    if (var12 == 0 && var19.hasBlockEntity()) {
                                        BlockEntity var20 = var10.getBlockEntity(var18, var16, var17);
                                        if (BlockEntityRenderDispatcher.INSTANCE.hasRenderer(var20)) {
                                            this.renderableBlockEntities.add(var20);
                                        }
                                    }

                                    int var24 = var19.getRenderLayer();
                                    if (var24 > var12) {
                                        var13 = true;
                                    } else if (var24 == var12) {
                                        var14 |= var11.tesselateInWorld(var19, var18, var16, var17);
                                    }
                                }
                            }
                        }
                    }

                    if (var14) {
                        this.empty[var12] = false;
                    }

                    if (var15) {
                        this.endLayer(var12, var1);
                    } else {
                        var14 = false;
                    }

                    if (!var13) {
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

    private void beginLayer(int var1) {
        GL11.glNewList(this.glList + var1, 4864);
        GL11.glPushMatrix();
        this.glTranslate();
        float var2 = 1.000001F;
        GL11.glTranslatef(-8.0F, -8.0F, -8.0F);
        GL11.glScalef(var2, var2, var2);
        GL11.glTranslatef(8.0F, 8.0F, 8.0F);
        TESSELATOR.begin();
        TESSELATOR.offset(-this.originX, -this.originY, -this.originZ);
    }

    private void endLayer(int var1, LivingEntity var2) {
        if (var1 == 1 && !this.empty[var1]) {
            this.transparencyState = TESSELATOR.buildState((float)var2.x, (float)var2.y, (float)var2.z);
        }

        this.drawIndex = this.drawIndex + TESSELATOR.end();
        GL11.glPopMatrix();
        GL11.glEndList();
        TESSELATOR.offset(0.0, 0.0, 0.0);
    }

    public void rebuildTranslucent(LivingEntity var1) {
        if (this.transparencyState != null && !this.empty[1]) {
            this.beginLayer(1);
            TESSELATOR.setState(this.transparencyState);
            this.endLayer(1, var1);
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
        GL11.glCallList(this.glList + 2);
    }

    public boolean isEmpty() {
        return !this.compiled ? false : this.empty[0] && this.empty[1];
    }

    public void markDirty() {
        this.dirty = true;
    }
}

