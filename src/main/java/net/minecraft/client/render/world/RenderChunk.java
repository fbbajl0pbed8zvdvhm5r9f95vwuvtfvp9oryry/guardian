package net.minecraft.client.render.world;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.vertex.TesselatorState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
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
            HashSet var26 = new HashSet();
            var26.addAll(this.renderableBlockEntities);
            this.renderableBlockEntities.clear();
            Minecraft var9 = Minecraft.getInstance();
            LivingEntity var10 = var9.camera;
            int var11 = MathHelper.floor(var10.x);
            int var12 = MathHelper.floor(var10.y);
            int var13 = MathHelper.floor(var10.z);
            byte var14 = 1;
            WorldRegion var15 = new WorldRegion(this.world, var2 - var14, var3 - var14, var4 - var14, var5 + var14, var6 + var14, var7 + var14, var14);
            if (!var15.isEmpty()) {
                updateCounter++;
                BlockRenderer var16 = new BlockRenderer(var15);
                this.drawIndex = 0;
                this.transparencyState = null;

                for (int var17 = 0; var17 < 2; var17++) {
                    boolean var18 = false;
                    boolean var19 = false;
                    boolean var20 = false;

                    for (int var21 = var3; var21 < var6; var21++) {
                        for (int var22 = var4; var22 < var7; var22++) {
                            for (int var23 = var2; var23 < var5; var23++) {
                                Block var24 = var15.getBlock(var23, var21, var22);
                                if (var24.getMaterial() != Material.AIR) {
                                    if (!var20) {
                                        var20 = true;
                                        this.beginLayer(var17);
                                    }

                                    if (var17 == 0 && var24.hasBlockEntity()) {
                                        BlockEntity var25 = var15.getBlockEntity(var23, var21, var22);
                                        if (BlockEntityRenderDispatcher.INSTANCE.hasRenderer(var25)) {
                                            this.renderableBlockEntities.add(var25);
                                        }
                                    }

                                    int var29 = var24.getRenderLayer();
                                    if (var29 > var17) {
                                        var18 = true;
                                    } else if (var29 == var17) {
                                        var19 |= var16.tesselateInWorld(var24, var23, var21, var22);
                                        if (var24.getRenderType() == 0 && var23 == var11 && var21 == var12 && var22 == var13) {
                                            var16.setFlipDepth(true);
                                            var16.setRenderFaceAlways(true);
                                            var16.tesselateInWorld(var24, var23, var21, var22);
                                            var16.setFlipDepth(false);
                                            var16.setRenderFaceAlways(false);
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (var19) {
                        this.empty[var17] = false;
                    }

                    if (var20) {
                        this.endLayer(var17, var1);
                    } else {
                        var19 = false;
                    }

                    if (!var18) {
                        break;
                    }
                }
            }

            HashSet var27 = new HashSet();
            var27.addAll(this.renderableBlockEntities);
            var27.removeAll(var26);
            this.blockEntitiesToBeRendered.addAll(var27);
            var26.removeAll(this.renderableBlockEntities);
            this.blockEntitiesToBeRendered.removeAll(var26);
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

