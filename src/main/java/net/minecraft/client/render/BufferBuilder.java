package net.minecraft.client.render;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkCache;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BufferBuilder {
    public World world;
    private int field_1803 = -1;
    private static Tessellator tessellator = Tessellator.INSTANCE;
    public static int field_1780 = 0;
    public int field_1781;
    public int field_1782;
    public int field_1783;
    public int field_1784;
    public int field_1785;
    public int field_1786;
    public int field_1787;
    public int field_1788;
    public int field_1789;
    public boolean field_1790 = false;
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
    private boolean building = false;
    public List field_1802 = new ArrayList();
    private List field_1777;
    private int field_1778;

    public BufferBuilder(World var1, List var2, int var3, int var4, int var5, int var6) {
        this.world = var1;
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
                Box.getLocalPool()
                    .getOrCreate(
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

    public void method_1307() {
        if (this.textured) {
            this.textured = false;
            int var1 = this.field_1781;
            int var2 = this.field_1782;
            int var3 = this.field_1783;
            int var4 = this.field_1781 + 16;
            int var5 = this.field_1782 + 16;
            int var6 = this.field_1783 + 16;

            for (int var7 = 0; var7 < 2; var7++) {
                this.field_1791[var7] = true;
            }

            Chunk.field_4724 = false;
            HashSet var21 = new HashSet();
            var21.addAll(this.field_1802);
            this.field_1802.clear();
            byte var8 = 1;
            ChunkCache var9 = new ChunkCache(this.world, var1 - var8, var2 - var8, var3 - var8, var4 + var8, var5 + var8, var6 + var8, var8);
            if (!var9.isEmpty()) {
                field_1780++;
                BlockRenderer var10 = new BlockRenderer(var9);
                this.field_1778 = 0;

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
                                        GL11.glNewList(this.field_1803 + var11, 4864);
                                        GL11.glPushMatrix();
                                        this.method_1317();
                                        float var19 = 1.000001F;
                                        GL11.glTranslatef(-8.0F, -8.0F, -8.0F);
                                        GL11.glScalef(var19, var19, var19);
                                        GL11.glTranslatef(8.0F, 8.0F, 8.0F);
                                        tessellator.begin();
                                        tessellator.offset(-this.field_1781, -this.field_1782, -this.field_1783);
                                    }

                                    Block var23 = Block.BLOCKS[var18];
                                    if (var23 != null) {
                                        if (var11 == 0 && var23.hasBlockEntity()) {
                                            BlockEntity var20 = var9.getBlockEntity(var17, var15, var16);
                                            if (BlockEntityRenderDispatcher.INSTANCE.hasRenderer(var20)) {
                                                this.field_1802.add(var20);
                                            }
                                        }

                                        int var24 = var23.method_479();
                                        if (var24 != var11) {
                                            var12 = true;
                                        } else if (var24 == var11) {
                                            var13 |= var10.render(var23, var17, var15, var16);
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (var14) {
                        this.field_1778 = this.field_1778 + tessellator.end();
                        GL11.glPopMatrix();
                        GL11.glEndList();
                        tessellator.offset(0.0, 0.0, 0.0);
                    } else {
                        var13 = false;
                    }

                    if (var13) {
                        this.field_1791[var11] = false;
                    }

                    if (!var12) {
                        break;
                    }
                }
            }

            HashSet var22 = new HashSet();
            var22.addAll(this.field_1802);
            var22.removeAll(var21);
            this.field_1777.addAll(var22);
            var21.removeAll(this.field_1802);
            this.field_1777.removeAll(var21);
            this.field_1801 = Chunk.field_4724;
            this.building = true;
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

