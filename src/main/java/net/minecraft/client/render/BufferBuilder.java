package net.minecraft.client.render;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1863;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkCache;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BufferBuilder {
    private class_1863 field_7957;
    public World world;
    private int field_1803 = -1;
    private static Tessellator tessellator = Tessellator.INSTANCE;
    public static int field_1780;
    public int field_1781;
    public int field_1782;
    public int field_1783;
    public int field_1784;
    public int field_1785;
    public int field_1786;
    public int field_1787;
    public int field_1788;
    public int field_1789;
    public boolean field_1790;
    public boolean[] field_1791 = new boolean[2];
    public int field_1792;
    public int field_1793;
    public int field_1794;
    public boolean textured;
    public Box field_1796;
    public int field_1797;
    public boolean field_1798 = true;
    public boolean field_1799;
    public int field_1800;
    public boolean field_1801;
    private boolean building;
    public List field_1802 = new ArrayList();
    private List field_1777;
    private int field_1778;

    public BufferBuilder(World var1, List var2, int var3, int var4, int var5, int var6) {
        this.world = var1;
        this.field_7957 = null;
        this.field_1777 = var2;
        this.field_1803 = var6;
        this.field_1781 = -999;
        this.method_1309(var3, var4, var5);
        this.textured = false;
    }

    public void method_1309(int var1, int var2, int var3) {
        if (var1 != this.field_1781 || var2 != this.field_1782 || var3 != this.field_1783) {
            this.method_1312();
            this.field_1781 = var1;
            this.field_1782 = var2;
            this.field_1783 = var3;
            this.field_1792 = var1 + 8;
            this.field_1793 = var2 + 8;
            this.field_1794 = var3 + 8;
            this.field_1787 = var1 & 1023;
            this.field_1788 = var2;
            this.field_1789 = var3 & 1023;
            this.field_1784 = var1 - this.field_1787;
            this.field_1785 = var2 - this.field_1788;
            this.field_1786 = var3 - this.field_1789;
            float var4 = 6.0F;
            this.field_1796 = Box.of(var1 - var4, var2 - var4, var3 - var4, var1 + 16 + var4, var2 + 16 + var4, var3 + 16 + var4);
            GL11.glNewList(this.field_1803 + 2, 4864);
            ItemRenderer.method_1526(
                Box.method_22400()
                    .method_22403(
                        this.field_1787 - var4,
                        this.field_1788 - var4,
                        this.field_1789 - var4,
                        this.field_1787 + 16 + var4,
                        this.field_1788 + 16 + var4,
                        this.field_1789 + 16 + var4
                    )
            );
            GL11.glEndList();
            this.enableTexture();
        }
    }

    private void method_1317() {
        GL11.glTranslatef(this.field_1787, this.field_1788, this.field_1789);
    }

    public void method_6874(LivingEntity var1) {
        if (this.textured) {
            this.textured = false;
            int var2 = this.field_1781;
            int var3 = this.field_1782;
            int var4 = this.field_1783;
            int var5 = this.field_1781 + 16;
            int var6 = this.field_1782 + 16;
            int var7 = this.field_1783 + 16;

            for (int var8 = 0; var8 < 2; var8++) {
                this.field_1791[var8] = true;
            }

            Chunk.field_4724 = false;
            HashSet var26 = new HashSet();
            var26.addAll(this.field_1802);
            this.field_1802.clear();
            MinecraftClient var9 = MinecraftClient.getInstance();
            LivingEntity var10 = var9.field_6279;
            int var11 = MathHelper.floor(var10.x);
            int var12 = MathHelper.floor(var10.y);
            int var13 = MathHelper.floor(var10.z);
            byte var14 = 1;
            ChunkCache var15 = new ChunkCache(this.world, var2 - var14, var3 - var14, var4 - var14, var5 + var14, var6 + var14, var7 + var14, var14);
            if (!var15.isEmpty()) {
                field_1780++;
                BlockRenderer var16 = new BlockRenderer(var15);
                this.field_1778 = 0;
                this.field_7957 = null;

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
                                        this.method_6875(var17);
                                    }

                                    if (var17 == 0 && var24.hasBlockEntity()) {
                                        BlockEntity var25 = var15.getBlockEntity(var23, var21, var22);
                                        if (BlockEntityRenderDispatcher.INSTANCE.hasRenderer(var25)) {
                                            this.field_1802.add(var25);
                                        }
                                    }

                                    int var29 = var24.method_479();
                                    if (var29 > var17) {
                                        var18 = true;
                                    } else if (var29 == var17) {
                                        var19 |= var16.render(var24, var23, var21, var22);
                                        if (var24.getBlockType() == 0 && var23 == var11 && var21 == var12 && var22 == var13) {
                                            var16.method_6870(true);
                                            var16.method_6871(true);
                                            var16.render(var24, var23, var21, var22);
                                            var16.method_6870(false);
                                            var16.method_6871(false);
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (var19) {
                        this.field_1791[var17] = false;
                    }

                    if (var20) {
                        this.method_6873(var17, var1);
                    } else {
                        var19 = false;
                    }

                    if (!var18) {
                        break;
                    }
                }
            }

            HashSet var27 = new HashSet();
            var27.addAll(this.field_1802);
            var27.removeAll(var26);
            this.field_1777.addAll(var27);
            var26.removeAll(this.field_1802);
            this.field_1777.removeAll(var26);
            this.field_1801 = Chunk.field_4724;
            this.building = true;
        }
    }

    private void method_6875(int var1) {
        GL11.glNewList(this.field_1803 + var1, 4864);
        GL11.glPushMatrix();
        this.method_1317();
        float var2 = 1.000001F;
        GL11.glTranslatef(-8.0F, -8.0F, -8.0F);
        GL11.glScalef(var2, var2, var2);
        GL11.glTranslatef(8.0F, 8.0F, 8.0F);
        tessellator.begin();
        tessellator.offset(-this.field_1781, -this.field_1782, -this.field_1783);
    }

    private void method_6873(int var1, LivingEntity var2) {
        if (var1 == 1 && !this.field_1791[var1]) {
            this.field_7957 = tessellator.method_6903((float)var2.x, (float)var2.y, (float)var2.z);
        }

        this.field_1778 = this.field_1778 + tessellator.end();
        GL11.glPopMatrix();
        GL11.glEndList();
        tessellator.offset(0.0, 0.0, 0.0);
    }

    public void method_6876(LivingEntity var1) {
        if (this.field_7957 != null && !this.field_1791[1]) {
            this.method_6875(1);
            tessellator.method_6904(this.field_7957);
            this.method_6873(1, var1);
        }
    }

    public float method_1311(Entity var1) {
        float var2 = (float)(var1.x - this.field_1792);
        float var3 = (float)(var1.y - this.field_1793);
        float var4 = (float)(var1.z - this.field_1794);
        return var2 * var2 + var3 * var3 + var4 * var4;
    }

    public void method_1312() {
        for (int var1 = 0; var1 < 2; var1++) {
            this.field_1791[var1] = true;
        }

        this.field_1790 = false;
        this.building = false;
        this.field_7957 = null;
    }

    public void method_1313() {
        this.method_1312();
        this.world = null;
    }

    public int method_1308(int var1) {
        if (!this.field_1790) {
            return -1;
        } else {
            return !this.field_1791[var1] ? this.field_1803 + var1 : -1;
        }
    }

    public void method_1310(CameraView var1) {
        this.field_1790 = var1.isBoxInFrustum(this.field_1796);
    }

    public void method_1314() {
        GL11.glCallList(this.field_1803 + 2);
    }

    public boolean method_1315() {
        return !this.building ? false : this.field_1791[0] && this.field_1791[1];
    }

    public void enableTexture() {
        this.textured = true;
    }
}

