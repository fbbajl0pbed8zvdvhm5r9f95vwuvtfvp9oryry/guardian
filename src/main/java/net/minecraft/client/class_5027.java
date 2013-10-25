package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.render.Tessellator;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class class_5027 {
    private final MinecraftClient field_22701;
    private final int field_22708;
    private final int field_22709;
    private final int field_22702;
    private final int field_22703;
    protected final int field_22704;
    protected int field_22705;
    protected int field_22706;
    private float field_22712 = -2.0F;
    private float field_22713;
    private float field_22714;
    private int field_22715 = -1;
    private long field_22716;

    public class_5027(MinecraftClient var1, int var2, int var3, int var4, int var5, int var6) {
        this.field_22701 = var1;
        this.field_22709 = var3;
        this.field_22703 = var3 + var5;
        this.field_22704 = var6;
        this.field_22708 = var2;
        this.field_22702 = var2 + var4;
    }

    protected abstract int method_22097();

    protected abstract void method_22102(int i, boolean bl);

    protected abstract boolean method_22098(int i);

    protected int method_22103() {
        return this.method_22097() * this.field_22704;
    }

    protected abstract void method_22104();

    protected abstract void method_22101(int i, int j, int k, int l, Tessellator tessellator);

    private void method_22108() {
        int var1 = this.method_22106();
        if (var1 < 0) {
            var1 = 0;
        }

        if (this.field_22714 < 0.0F) {
            this.field_22714 = 0.0F;
        }

        if (this.field_22714 > var1) {
            this.field_22714 = var1;
        }
    }

    public int method_22106() {
        return this.method_22103() - (this.field_22703 - this.field_22709 - 4);
    }

    public void method_22099(int var1, int var2, float var3) {
        this.field_22705 = var1;
        this.field_22706 = var2;
        this.method_22104();
        int var4 = this.method_22097();
        int var5 = this.method_22107();
        int var6 = var5 + 6;
        if (Mouse.isButtonDown(0)) {
            if (this.field_22712 == -1.0F) {
                boolean var16 = true;
                if (var2 >= this.field_22709 && var2 <= this.field_22703) {
                    int var8 = this.field_22708 + 2;
                    int var9 = this.field_22702 - 2;
                    int var10 = var2 - this.field_22709 + (int)this.field_22714 - 4;
                    int var11 = var10 / this.field_22704;
                    if (var1 >= var8 && var1 <= var9 && var11 >= 0 && var10 >= 0 && var11 < var4) {
                        boolean var12 = var11 == this.field_22715 && MinecraftClient.getTime() - this.field_22716 < 250L;
                        this.method_22102(var11, var12);
                        this.field_22715 = var11;
                        this.field_22716 = MinecraftClient.getTime();
                    } else if (var1 >= var8 && var1 <= var9 && var10 < 0) {
                        var16 = false;
                    }

                    if (var1 >= var5 && var1 <= var6) {
                        this.field_22713 = -1.0F;
                        int var23 = this.method_22106();
                        if (var23 < 1) {
                            var23 = 1;
                        }

                        int var13 = (int)((float)((this.field_22703 - this.field_22709) * (this.field_22703 - this.field_22709)) / this.method_22103());
                        if (var13 < 32) {
                            var13 = 32;
                        }

                        if (var13 > this.field_22703 - this.field_22709 - 8) {
                            var13 = this.field_22703 - this.field_22709 - 8;
                        }

                        this.field_22713 = this.field_22713 / ((float)(this.field_22703 - this.field_22709 - var13) / var23);
                    } else {
                        this.field_22713 = 1.0F;
                    }

                    if (var16) {
                        this.field_22712 = var2;
                    } else {
                        this.field_22712 = -2.0F;
                    }
                } else {
                    this.field_22712 = -2.0F;
                }
            } else if (this.field_22712 >= 0.0F) {
                this.field_22714 = this.field_22714 - (var2 - this.field_22712) * this.field_22713;
                this.field_22712 = var2;
            }
        } else {
            while (!this.field_22701.options.touchscreen && Mouse.next()) {
                int var7 = Mouse.getEventDWheel();
                if (var7 != 0) {
                    if (var7 > 0) {
                        var7 = -1;
                    } else if (var7 < 0) {
                        var7 = 1;
                    }

                    this.field_22714 = this.field_22714 + var7 * this.field_22704 / 2;
                }
            }

            this.field_22712 = -1.0F;
        }

        this.method_22108();
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        Tessellator var17 = Tessellator.INSTANCE;
        this.field_22701.getTextureManager().bindTexture(DrawableHelper.field_22503);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var18 = 32.0F;
        var17.begin();
        var17.color(2105376);
        var17.vertex(this.field_22708, this.field_22703, 0.0, this.field_22708 / var18, (this.field_22703 + (int)this.field_22714) / var18);
        var17.vertex(this.field_22702, this.field_22703, 0.0, this.field_22702 / var18, (this.field_22703 + (int)this.field_22714) / var18);
        var17.vertex(this.field_22702, this.field_22709, 0.0, this.field_22702 / var18, (this.field_22709 + (int)this.field_22714) / var18);
        var17.vertex(this.field_22708, this.field_22709, 0.0, this.field_22708 / var18, (this.field_22709 + (int)this.field_22714) / var18);
        var17.end();
        int var19 = this.field_22708 + 2;
        int var20 = this.field_22709 + 4 - (int)this.field_22714;

        for (int var21 = 0; var21 < var4; var21++) {
            int var24 = var20 + var21 * this.field_22704;
            int var26 = this.field_22704 - 4;
            if (var24 + this.field_22704 <= this.field_22703 && var24 - 4 >= this.field_22709) {
                if (this.method_22098(var21)) {
                    int var14 = this.field_22708 + 2;
                    int var15 = this.field_22702 - 2;
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GL11.glDisable(3553);
                    var17.begin();
                    var17.color(8421504);
                    var17.vertex(var14, var24 + var26 + 2, 0.0, 0.0, 1.0);
                    var17.vertex(var15, var24 + var26 + 2, 0.0, 1.0, 1.0);
                    var17.vertex(var15, var24 - 2, 0.0, 1.0, 0.0);
                    var17.vertex(var14, var24 - 2, 0.0, 0.0, 0.0);
                    var17.color(0);
                    var17.vertex(var14 + 1, var24 + var26 + 1, 0.0, 0.0, 1.0);
                    var17.vertex(var15 - 1, var24 + var26 + 1, 0.0, 1.0, 1.0);
                    var17.vertex(var15 - 1, var24 - 1, 0.0, 1.0, 0.0);
                    var17.vertex(var14 + 1, var24 - 1, 0.0, 0.0, 0.0);
                    var17.end();
                    GL11.glEnable(3553);
                }

                this.method_22101(var21, var19, var24, var26, var17);
            }
        }

        GL11.glDisable(2929);
        byte var22 = 4;
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glDisable(3008);
        GL11.glShadeModel(7425);
        GL11.glDisable(3553);
        var17.begin();
        var17.color(0, 0);
        var17.vertex(this.field_22708, this.field_22709 + var22, 0.0, 0.0, 1.0);
        var17.vertex(this.field_22702, this.field_22709 + var22, 0.0, 1.0, 1.0);
        var17.color(0, 255);
        var17.vertex(this.field_22702, this.field_22709, 0.0, 1.0, 0.0);
        var17.vertex(this.field_22708, this.field_22709, 0.0, 0.0, 0.0);
        var17.end();
        var17.begin();
        var17.color(0, 255);
        var17.vertex(this.field_22708, this.field_22703, 0.0, 0.0, 1.0);
        var17.vertex(this.field_22702, this.field_22703, 0.0, 1.0, 1.0);
        var17.color(0, 0);
        var17.vertex(this.field_22702, this.field_22703 - var22, 0.0, 1.0, 0.0);
        var17.vertex(this.field_22708, this.field_22703 - var22, 0.0, 0.0, 0.0);
        var17.end();
        int var25 = this.method_22106();
        if (var25 > 0) {
            int var27 = (this.field_22703 - this.field_22709) * (this.field_22703 - this.field_22709) / this.method_22103();
            if (var27 < 32) {
                var27 = 32;
            }

            if (var27 > this.field_22703 - this.field_22709 - 8) {
                var27 = this.field_22703 - this.field_22709 - 8;
            }

            int var28 = (int)this.field_22714 * (this.field_22703 - this.field_22709 - var27) / var25 + this.field_22709;
            if (var28 < this.field_22709) {
                var28 = this.field_22709;
            }

            var17.begin();
            var17.color(0, 255);
            var17.vertex(var5, this.field_22703, 0.0, 0.0, 1.0);
            var17.vertex(var6, this.field_22703, 0.0, 1.0, 1.0);
            var17.vertex(var6, this.field_22709, 0.0, 1.0, 0.0);
            var17.vertex(var5, this.field_22709, 0.0, 0.0, 0.0);
            var17.end();
            var17.begin();
            var17.color(8421504, 255);
            var17.vertex(var5, var28 + var27, 0.0, 0.0, 1.0);
            var17.vertex(var6, var28 + var27, 0.0, 1.0, 1.0);
            var17.vertex(var6, var28, 0.0, 1.0, 0.0);
            var17.vertex(var5, var28, 0.0, 0.0, 0.0);
            var17.end();
            var17.begin();
            var17.color(12632256, 255);
            var17.vertex(var5, var28 + var27 - 1, 0.0, 0.0, 1.0);
            var17.vertex(var6 - 1, var28 + var27 - 1, 0.0, 1.0, 1.0);
            var17.vertex(var6 - 1, var28, 0.0, 1.0, 0.0);
            var17.vertex(var5, var28, 0.0, 0.0, 0.0);
            var17.end();
        }

        GL11.glEnable(3553);
        GL11.glShadeModel(7424);
        GL11.glEnable(3008);
        GL11.glDisable(3042);
    }

    protected int method_22107() {
        return this.field_22702 - 8;
    }
}

