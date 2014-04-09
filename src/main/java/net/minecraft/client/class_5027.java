package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.Tessellator;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class class_5027 {
    private final MinecraftClient field_22701;
    private final int field_22708;
    private final int field_22709;
    protected int field_22702;
    protected int field_22703;
    protected final int field_22704;
    private int field_22710;
    private int field_22711;
    protected int field_22705;
    protected int field_22706;
    private float field_22712 = -2.0F;
    private float field_22713;
    private float field_22714;
    private int field_22715 = -1;
    private long field_22716;
    protected ButtonWidget field_22707;

    public class_5027(MinecraftClient var1, int var2, int var3, int var4, int var5, int var6) {
        this.field_22701 = var1;
        this.field_22709 = var3;
        this.field_22703 = var3 + var5;
        this.field_22704 = var6;
        this.field_22708 = var2;
        this.field_22702 = var2 + var4;
    }

    public class_5027(MinecraftClient var1, int var2, int var3, int var4, int var5, int var6, String var7) {
        this(var1, var2, var3, var4, var5, var6);
        this.field_22710 = var2 + 5;
        this.field_22711 = var3 + var5 - 10;
        this.field_22703 -= 15;
        this.field_22707 = new ButtonWidget(1000, this.field_22710, this.field_22711, var4 - 10, 20, var7);
    }

    protected abstract int method_22097();

    protected abstract void method_22102(int i, boolean bl);

    protected abstract boolean method_22098(int i);

    protected int method_22103() {
        return this.method_22097() * this.field_22704;
    }

    protected abstract void method_22104();

    protected abstract void method_22101(int i, int j, int k, int l, Tessellator tessellator);

    protected void method_22105() {
    }

    public void method_22100(int var1, int var2, int var3, int var4) {
    }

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
        boolean var4 = false;
        int var5 = this.method_22097();
        int var6 = this.method_22107();
        int var7 = var6 + 6;
        if (Mouse.isButtonDown(0)) {
            if (this.field_22712 == -1.0F) {
                boolean var17 = true;
                if (var2 >= this.field_22709 && var2 <= this.field_22703) {
                    int var19 = this.field_22708 + 2;
                    int var10 = this.field_22702 - 2;
                    int var11 = var2 - this.field_22709 + (int)this.field_22714 - 4;
                    int var12 = var11 / this.field_22704;
                    if (var1 >= var19 && var1 <= var10 && var12 >= 0 && var11 >= 0 && var12 < var5) {
                        boolean var13 = var12 == this.field_22715 && MinecraftClient.getTime() - this.field_22716 < 250L;
                        this.method_22102(var12, var13);
                        var4 = true;
                        this.field_22715 = var12;
                        this.field_22716 = MinecraftClient.getTime();
                    } else if (var1 >= var19 && var1 <= var10 && var11 < 0) {
                        var17 = false;
                    }

                    if (var1 >= var6 && var1 <= var7) {
                        this.field_22713 = -1.0F;
                        int var25 = this.method_22106();
                        if (var25 < 1) {
                            var25 = 1;
                        }

                        int var14 = (int)((float)((this.field_22703 - this.field_22709) * (this.field_22703 - this.field_22709)) / this.method_22103());
                        if (var14 < 32) {
                            var14 = 32;
                        }

                        if (var14 > this.field_22703 - this.field_22709 - 8) {
                            var14 = this.field_22703 - this.field_22709 - 8;
                        }

                        this.field_22713 = this.field_22713 / ((float)(this.field_22703 - this.field_22709 - var14) / var25);
                    } else {
                        this.field_22713 = 1.0F;
                    }

                    if (var17) {
                        this.field_22712 = var2;
                    } else {
                        this.field_22712 = -2.0F;
                    }
                } else if (var2 < this.field_22703 || var2 > this.field_22703 + 25) {
                    this.field_22712 = -2.0F;
                } else if (this.field_22707 != null) {
                    int var9 = this.field_22710 + this.field_22707.method_21890();
                    if (var1 >= this.field_22710 && var1 < var9) {
                        this.method_22105();
                    }
                }
            } else if (this.field_22712 >= 0.0F) {
                this.field_22714 = this.field_22714 - (var2 - this.field_22712) * this.field_22713;
                this.field_22712 = var2;
            }
        } else {
            while (!this.field_22701.options.touchscreen && Mouse.next()) {
                int var8 = Mouse.getEventDWheel();
                if (var8 != 0) {
                    if (var8 > 0) {
                        var8 = -1;
                    } else if (var8 < 0) {
                        var8 = 1;
                    }

                    this.field_22714 = this.field_22714 + var8 * this.field_22704 / 2;
                }
            }

            this.field_22712 = -1.0F;
        }

        this.method_22108();
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        Tessellator var18 = Tessellator.INSTANCE;
        this.field_22701.getTextureManager().bindTexture(DrawableHelper.field_22503);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var20 = 32.0F;
        var18.begin();
        var18.color(2105376);
        if (this.field_22707 != null) {
            var18.vertex(this.field_22708, this.field_22703 + 25, 0.0, this.field_22708 / var20, (this.field_22703 + 25 + (int)this.field_22714) / var20);
            var18.vertex(this.field_22702, this.field_22703 + 25, 0.0, this.field_22702 / var20, (this.field_22703 + 25 + (int)this.field_22714) / var20);
            var18.vertex(this.field_22702, this.field_22709, 0.0, this.field_22702 / var20, (this.field_22709 + (int)this.field_22714) / var20);
            var18.vertex(this.field_22708, this.field_22709, 0.0, this.field_22708 / var20, (this.field_22709 + (int)this.field_22714) / var20);
        } else {
            var18.vertex(this.field_22708, this.field_22703, 0.0, this.field_22708 / var20, (this.field_22703 + (int)this.field_22714) / var20);
            var18.vertex(this.field_22702, this.field_22703, 0.0, this.field_22702 / var20, (this.field_22703 + (int)this.field_22714) / var20);
            var18.vertex(this.field_22702, this.field_22709, 0.0, this.field_22702 / var20, (this.field_22709 + (int)this.field_22714) / var20);
            var18.vertex(this.field_22708, this.field_22709, 0.0, this.field_22708 / var20, (this.field_22709 + (int)this.field_22714) / var20);
        }

        var18.end();
        int var21 = this.field_22708 + 2;
        int var22 = this.field_22709 + 4 - (int)this.field_22714;
        if (this.field_22707 != null) {
            this.field_22707.method_21887(this.field_22701, var1, var2);
        }

        for (int var23 = 0; var23 < var5; var23++) {
            int var26 = var22 + var23 * this.field_22704;
            int var28 = this.field_22704 - 4;
            if (var26 + this.field_22704 <= this.field_22703 && var26 - 4 >= this.field_22709) {
                if (this.method_22098(var23)) {
                    int var15 = this.field_22708 + 2;
                    int var16 = this.field_22702 - 2;
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GL11.glDisable(3553);
                    var18.begin();
                    var18.color(8421504);
                    var18.vertex(var15, var26 + var28 + 2, 0.0, 0.0, 1.0);
                    var18.vertex(var16, var26 + var28 + 2, 0.0, 1.0, 1.0);
                    var18.vertex(var16, var26 - 2, 0.0, 1.0, 0.0);
                    var18.vertex(var15, var26 - 2, 0.0, 0.0, 0.0);
                    var18.color(0);
                    var18.vertex(var15 + 1, var26 + var28 + 1, 0.0, 0.0, 1.0);
                    var18.vertex(var16 - 1, var26 + var28 + 1, 0.0, 1.0, 1.0);
                    var18.vertex(var16 - 1, var26 - 1, 0.0, 1.0, 0.0);
                    var18.vertex(var15 + 1, var26 - 1, 0.0, 0.0, 0.0);
                    var18.end();
                    GL11.glEnable(3553);
                }

                this.method_22101(var23, var21, var26, var28, var18);
                if (var4) {
                    this.method_22100(var21, var26, var1, var2);
                }
            }
        }

        GL11.glDisable(2929);
        byte var24 = 4;
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glDisable(3008);
        GL11.glShadeModel(7425);
        GL11.glDisable(3553);
        var18.begin();
        var18.color(0, 0);
        var18.vertex(this.field_22708, this.field_22709 + var24, 0.0, 0.0, 1.0);
        var18.vertex(this.field_22702, this.field_22709 + var24, 0.0, 1.0, 1.0);
        var18.color(0, 255);
        var18.vertex(this.field_22702, this.field_22709, 0.0, 1.0, 0.0);
        var18.vertex(this.field_22708, this.field_22709, 0.0, 0.0, 0.0);
        var18.end();
        var18.begin();
        var18.color(0, 255);
        var18.vertex(this.field_22708, this.field_22703, 0.0, 0.0, 1.0);
        var18.vertex(this.field_22702, this.field_22703, 0.0, 1.0, 1.0);
        var18.color(0, 0);
        var18.vertex(this.field_22702, this.field_22703 - var24, 0.0, 1.0, 0.0);
        var18.vertex(this.field_22708, this.field_22703 - var24, 0.0, 0.0, 0.0);
        var18.end();
        int var27 = this.method_22106();
        if (var27 > 0) {
            int var29 = (this.field_22703 - this.field_22709) * (this.field_22703 - this.field_22709) / this.method_22103();
            if (var29 < 32) {
                var29 = 32;
            }

            if (var29 > this.field_22703 - this.field_22709 - 8) {
                var29 = this.field_22703 - this.field_22709 - 8;
            }

            int var30 = (int)this.field_22714 * (this.field_22703 - this.field_22709 - var29) / var27 + this.field_22709;
            if (var30 < this.field_22709) {
                var30 = this.field_22709;
            }

            var18.begin();
            var18.color(0, 255);
            var18.vertex(var6, this.field_22703, 0.0, 0.0, 1.0);
            var18.vertex(var7, this.field_22703, 0.0, 1.0, 1.0);
            var18.vertex(var7, this.field_22709, 0.0, 1.0, 0.0);
            var18.vertex(var6, this.field_22709, 0.0, 0.0, 0.0);
            var18.end();
            var18.begin();
            var18.color(8421504, 255);
            var18.vertex(var6, var30 + var29, 0.0, 0.0, 1.0);
            var18.vertex(var7, var30 + var29, 0.0, 1.0, 1.0);
            var18.vertex(var7, var30, 0.0, 1.0, 0.0);
            var18.vertex(var6, var30, 0.0, 0.0, 0.0);
            var18.end();
            var18.begin();
            var18.color(12632256, 255);
            var18.vertex(var6, var30 + var29 - 1, 0.0, 0.0, 1.0);
            var18.vertex(var7 - 1, var30 + var29 - 1, 0.0, 1.0, 1.0);
            var18.vertex(var7 - 1, var30, 0.0, 1.0, 0.0);
            var18.vertex(var6, var30, 0.0, 0.0, 0.0);
            var18.end();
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

