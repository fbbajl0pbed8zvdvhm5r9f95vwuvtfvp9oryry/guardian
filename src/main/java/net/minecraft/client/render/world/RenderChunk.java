package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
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
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.vertex.TesselatorState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldRegion;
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
    public boolean[] empty = new boolean[BlockLayer.values().length];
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
            this.bounds = new Box(var1 - var4, var2 - var4, var3 - var4, var1 + 16 + var4, var2 + 16 + var4, var3 + 16 + var4);
            GL11.glNewList(this.glList + BlockLayer.values().length, 4864);
            ItemRenderer.renderShapeFlat(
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

    public void compile(LivingEntity var1) {
        if (this.dirty) {
            this.dirty = false;
            BlockPos var2 = new BlockPos(this.originX, this.originY, this.originZ);
            BlockPos var3 = var2.add(16, 16, 16);

            for (int var4 = 0; var4 < BlockLayer.values().length; var4++) {
                this.empty[var4] = true;
            }

            HashSet var24 = Sets.newHashSet();
            var24.addAll(this.renderableBlockEntities);
            this.renderableBlockEntities.clear();
            Minecraft var5 = Minecraft.getInstance();
            LivingEntity var6 = var5.camera;
            int var7 = MathHelper.floor(var6.x);
            int var8 = MathHelper.floor(var6.y);
            int var9 = MathHelper.floor(var6.z);
            byte var10 = 1;
            WorldRegion var11 = new WorldRegion(this.world, var2.add(-var10, -var10, -var10), var3.add(var10, var10, var10), var10);
            if (!var11.isEmpty()) {
                updateCounter++;
                BlockRenderDispatcher.INSTANCE.pushWorld(var11);
                this.drawIndex = 0;
                this.transparencyState = null;
                BlockLayer[] var12 = BlockLayer.values();

                for (int var13 = 0; var13 < BlockLayer.values().length; var13++) {
                    BlockLayer var14 = var12[var13];
                    boolean var15 = false;
                    boolean var16 = false;
                    boolean var17 = false;

                    for (int var18 = var2.getY(); var18 < var3.getY(); var18++) {
                        for (int var19 = var2.getZ(); var19 < var3.getZ(); var19++) {
                            for (int var20 = var2.getX(); var20 < var3.getX(); var20++) {
                                BlockPos var21 = new BlockPos(var20, var18, var19);
                                Block var22 = var11.getBlock(var21);
                                if (var22.getMaterial() != Material.AIR) {
                                    if (!var17) {
                                        var17 = true;
                                        this.beginLayer(var14);
                                    }

                                    if (var13 == 0 && var22.hasBlockEntity()) {
                                        BlockEntity var23 = var11.getBlockEntity(var21);
                                        if (BlockEntityRenderDispatcher.INSTANCE.hasRenderer(var23)) {
                                            this.renderableBlockEntities.add(var23);
                                        }
                                    }

                                    BlockLayer var27 = var22.getRenderLayer();
                                    if (var27.ordinal() > var14.ordinal()) {
                                        var15 = true;
                                    } else if (var27 == var14) {
                                        var16 |= BlockRenderDispatcher.INSTANCE.render(var22, var21);
                                    }
                                }
                            }
                        }
                    }

                    if (var16) {
                        this.empty[var14.ordinal()] = false;
                    }

                    if (var17) {
                        this.endLayer(var14, var1);
                    } else {
                        var16 = false;
                    }

                    if (!var15) {
                        break;
                    }
                }

                BlockRenderDispatcher.INSTANCE.popWorld();
            }

            HashSet var25 = Sets.newHashSet();
            var25.addAll(this.renderableBlockEntities);
            var25.removeAll(var24);
            this.blockEntitiesToBeRendered.addAll(var25);
            var24.removeAll(this.renderableBlockEntities);
            this.blockEntitiesToBeRendered.removeAll(var24);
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
        TESSELATOR.begin();
        TESSELATOR.offset(-this.originX, -this.originY, -this.originZ);
    }

    private void endLayer(BlockLayer var1, LivingEntity var2) {
        if (var1 == BlockLayer.TRANSLUCENT && !this.empty[var1.ordinal()]) {
            this.transparencyState = TESSELATOR.buildState((float)var2.x, (float)var2.y, (float)var2.z);
        }

        this.drawIndex = this.drawIndex + TESSELATOR.end();
        GL11.glPopMatrix();
        GL11.glEndList();
        TESSELATOR.offset(0.0, 0.0, 0.0);
    }

    public void rebuildTranslucent(LivingEntity var1) {
        if (this.transparencyState != null && !this.empty[BlockLayer.TRANSLUCENT.ordinal()]) {
            this.beginLayer(BlockLayer.TRANSLUCENT);
            TESSELATOR.setState(this.transparencyState);
            this.endLayer(BlockLayer.TRANSLUCENT, var1);
        }
    }

    public float squaredDistanceToCenter(Entity var1) {
        float var2 = (float)(var1.x - this.centerX);
        float var3 = (float)(var1.y - this.centerY);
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
        if (!this.compiled) {
            return false;
        }

        for (int var1 = 0; var1 < BlockLayer.values().length; var1++) {
            if (!this.empty[var1]) {
                return false;
            }
        }

        return true;
    }

    public void markDirty() {
        this.dirty = true;
    }
}

