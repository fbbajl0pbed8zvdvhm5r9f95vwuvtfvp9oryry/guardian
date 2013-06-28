package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.Tessellator;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class class_1490 {
    private final MinecraftClient field_5806;
    private int field_5807;
    private int field_5808;
    protected int field_5801;
    protected int field_5802;
    private int field_5809;
    private int field_5810;
    protected final int field_5803;
    private int field_5811;
    private int field_5812;
    protected int field_5804;
    protected int field_5805;
    private float field_5813 = -2.0F;
    private float field_5814;
    private float field_5815;
    private int field_5816 = -1;
    private long field_5817;
    private boolean field_5818 = true;
    private boolean field_5819;
    private int field_5820;

    public class_1490(MinecraftClient var1, int var2, int var3, int var4, int var5, int var6) {
        this.field_5806 = var1;
        this.field_5807 = var2;
        this.field_5808 = var3;
        this.field_5801 = var4;
        this.field_5802 = var5;
        this.field_5803 = var6;
        this.field_5810 = 0;
        this.field_5809 = var2;
    }

    public void method_4987(int var1, int var2, int var3, int var4) {
        this.field_5807 = var1;
        this.field_5808 = var2;
        this.field_5801 = var3;
        this.field_5802 = var4;
        this.field_5810 = 0;
        this.field_5809 = var1;
    }

    protected abstract int method_4983();

    protected abstract void method_4990(int i, boolean bl);

    protected abstract boolean method_4984(int i);

    protected abstract boolean method_4993(int i);

    protected int method_4992() {
        return this.method_4983() * this.field_5803 + this.field_5820;
    }

    protected abstract void method_4996();

    protected abstract void method_4988(int i, int j, int k, int l, Tessellator tessellator);

    protected void method_4989(int var1, int var2, Tessellator var3) {
    }

    protected void method_4985(int var1, int var2) {
    }

    protected void method_4994(int var1, int var2) {
    }

    private void method_4999() {
        int var1 = this.method_4997();
        if (var1 < 0) {
            var1 /= 2;
        }

        if (this.field_5815 < 0.0F) {
            this.field_5815 = 0.0F;
        }

        if (this.field_5815 > var1) {
            this.field_5815 = var1;
        }
    }

    public int method_4997() {
        return this.method_4992() - (this.field_5802 - this.field_5801 - 4);
    }

    public void method_4991(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == this.field_5811) {
                this.field_5815 = this.field_5815 - this.field_5803 * 2 / 3;
                this.field_5813 = -2.0F;
                this.method_4999();
            } else if (var1.id == this.field_5812) {
                this.field_5815 = this.field_5815 + this.field_5803 * 2 / 3;
                this.field_5813 = -2.0F;
                this.method_4999();
            }
        }
    }

    public void method_4986(int var1, int var2, float var3) {
        this.field_5804 = var1;
        this.field_5805 = var2;
        this.method_4996();
        int var4 = this.method_4983();
        int var5 = this.method_4998();
        int var6 = var5 + 6;
        if (Mouse.isButtonDown(0)) {
            if (this.field_5813 == -1.0F) {
                boolean var16 = true;
                if (var2 >= this.field_5801 && var2 <= this.field_5802) {
                    int var8 = this.field_5807 / 2 - 110;
                    int var9 = this.field_5807 / 2 + 110;
                    int var10 = var2 - this.field_5801 - this.field_5820 + (int)this.field_5815 - 4;
                    int var11 = var10 / this.field_5803;
                    if (var1 >= var8 && var1 <= var9 && var11 >= 0 && var10 >= 0 && var11 < var4) {
                        boolean var12 = var11 == this.field_5816 && MinecraftClient.getTime() - this.field_5817 < 250L;
                        this.method_4990(var11, var12);
                        this.field_5816 = var11;
                        this.field_5817 = MinecraftClient.getTime();
                    } else if (var1 >= var8 && var1 <= var9 && var10 < 0) {
                        this.method_4985(var1 - var8, var2 - this.field_5801 + (int)this.field_5815 - 4);
                        var16 = false;
                    }

                    if (var1 >= var5 && var1 <= var6) {
                        this.field_5814 = -1.0F;
                        int var23 = this.method_4997();
                        if (var23 < 1) {
                            var23 = 1;
                        }

                        int var13 = (int)((float)((this.field_5802 - this.field_5801) * (this.field_5802 - this.field_5801)) / this.method_4992());
                        if (var13 < 32) {
                            var13 = 32;
                        }

                        if (var13 > this.field_5802 - this.field_5801 - 8) {
                            var13 = this.field_5802 - this.field_5801 - 8;
                        }

                        this.field_5814 = this.field_5814 / ((float)(this.field_5802 - this.field_5801 - var13) / var23);
                    } else {
                        this.field_5814 = 1.0F;
                    }

                    if (var16) {
                        this.field_5813 = var2;
                    } else {
                        this.field_5813 = -2.0F;
                    }
                } else {
                    this.field_5813 = -2.0F;
                }
            } else if (this.field_5813 >= 0.0F) {
                this.field_5815 = this.field_5815 - (var2 - this.field_5813) * this.field_5814;
                this.field_5813 = var2;
            }
        } else {
            while (!this.field_5806.options.touchscreen && Mouse.next()) {
                int var7 = Mouse.getEventDWheel();
                if (var7 != 0) {
                    if (var7 > 0) {
                        var7 = -1;
                    } else if (var7 < 0) {
                        var7 = 1;
                    }

                    this.field_5815 = this.field_5815 + var7 * this.field_5803 / 2;
                }
            }

            this.field_5813 = -1.0F;
        }

        this.method_4999();
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        Tessellator var17 = Tessellator.INSTANCE;
        this.field_5806.getTextureManager().bindTexture(DrawableHelper.OPTIONS_BACKGROUND_TEXTURE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var18 = 32.0F;
        var17.begin();
        var17.color(2105376);
        var17.vertex(this.field_5810, this.field_5802, 0.0, this.field_5810 / var18, (this.field_5802 + (int)this.field_5815) / var18);
        var17.vertex(this.field_5809, this.field_5802, 0.0, this.field_5809 / var18, (this.field_5802 + (int)this.field_5815) / var18);
        var17.vertex(this.field_5809, this.field_5801, 0.0, this.field_5809 / var18, (this.field_5801 + (int)this.field_5815) / var18);
        var17.vertex(this.field_5810, this.field_5801, 0.0, this.field_5810 / var18, (this.field_5801 + (int)this.field_5815) / var18);
        var17.end();
        int var19 = this.field_5807 / 2 - 92 - 16;
        int var20 = this.field_5801 + 4 - (int)this.field_5815;
        if (this.field_5819) {
            this.method_4989(var19, var20, var17);
        }

        for (int var21 = 0; var21 < var4; var21++) {
            int var24 = var20 + var21 * this.field_5803 + this.field_5820;
            int var26 = this.field_5803 - 4;
            if (var24 <= this.field_5802 && var24 + var26 >= this.field_5801) {
                if (this.field_5818 && this.method_4993(var21)) {
                    int var14 = this.field_5807 / 2 - 110;
                    int var15 = this.field_5807 / 2 + 110;
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GL11.glDisable(3553);
                    var17.begin();
                    var17.color(0);
                    var17.vertex(var14, var24 + var26 + 2, 0.0, 0.0, 1.0);
                    var17.vertex(var15, var24 + var26 + 2, 0.0, 1.0, 1.0);
                    var17.vertex(var15, var24 - 2, 0.0, 1.0, 0.0);
                    var17.vertex(var14, var24 - 2, 0.0, 0.0, 0.0);
                    var17.end();
                    GL11.glEnable(3553);
                }

                if (this.field_5818 && this.method_4984(var21)) {
                    int var28 = this.field_5807 / 2 - 110;
                    int var30 = this.field_5807 / 2 + 110;
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GL11.glDisable(3553);
                    var17.begin();
                    var17.color(8421504);
                    var17.vertex(var28, var24 + var26 + 2, 0.0, 0.0, 1.0);
                    var17.vertex(var30, var24 + var26 + 2, 0.0, 1.0, 1.0);
                    var17.vertex(var30, var24 - 2, 0.0, 1.0, 0.0);
                    var17.vertex(var28, var24 - 2, 0.0, 0.0, 0.0);
                    var17.color(0);
                    var17.vertex(var28 + 1, var24 + var26 + 1, 0.0, 0.0, 1.0);
                    var17.vertex(var30 - 1, var24 + var26 + 1, 0.0, 1.0, 1.0);
                    var17.vertex(var30 - 1, var24 - 1, 0.0, 1.0, 0.0);
                    var17.vertex(var28 + 1, var24 - 1, 0.0, 0.0, 0.0);
                    var17.end();
                    GL11.glEnable(3553);
                }

                this.method_4988(var21, var19, var24, var26, var17);
            }
        }

        GL11.glDisable(2929);
        byte var22 = 4;
        this.method_4995(0, this.field_5801, 255, 255);
        this.method_4995(this.field_5802, this.field_5808, 255, 255);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glDisable(3008);
        GL11.glShadeModel(7425);
        GL11.glDisable(3553);
        var17.begin();
        var17.color(0, 0);
        var17.vertex(this.field_5810, this.field_5801 + var22, 0.0, 0.0, 1.0);
        var17.vertex(this.field_5809, this.field_5801 + var22, 0.0, 1.0, 1.0);
        var17.color(0, 255);
        var17.vertex(this.field_5809, this.field_5801, 0.0, 1.0, 0.0);
        var17.vertex(this.field_5810, this.field_5801, 0.0, 0.0, 0.0);
        var17.end();
        var17.begin();
        var17.color(0, 255);
        var17.vertex(this.field_5810, this.field_5802, 0.0, 0.0, 1.0);
        var17.vertex(this.field_5809, this.field_5802, 0.0, 1.0, 1.0);
        var17.color(0, 0);
        var17.vertex(this.field_5809, this.field_5802 - var22, 0.0, 1.0, 0.0);
        var17.vertex(this.field_5810, this.field_5802 - var22, 0.0, 0.0, 0.0);
        var17.end();
        int var25 = this.method_4997();
        if (var25 > 0) {
            int var27 = (this.field_5802 - this.field_5801) * (this.field_5802 - this.field_5801) / this.method_4992();
            if (var27 < 32) {
                var27 = 32;
            }

            if (var27 > this.field_5802 - this.field_5801 - 8) {
                var27 = this.field_5802 - this.field_5801 - 8;
            }

            int var29 = (int)this.field_5815 * (this.field_5802 - this.field_5801 - var27) / var25 + this.field_5801;
            if (var29 < this.field_5801) {
                var29 = this.field_5801;
            }

            var17.begin();
            var17.color(0, 255);
            var17.vertex(var5, this.field_5802, 0.0, 0.0, 1.0);
            var17.vertex(var6, this.field_5802, 0.0, 1.0, 1.0);
            var17.vertex(var6, this.field_5801, 0.0, 1.0, 0.0);
            var17.vertex(var5, this.field_5801, 0.0, 0.0, 0.0);
            var17.end();
            var17.begin();
            var17.color(8421504, 255);
            var17.vertex(var5, var29 + var27, 0.0, 0.0, 1.0);
            var17.vertex(var6, var29 + var27, 0.0, 1.0, 1.0);
            var17.vertex(var6, var29, 0.0, 1.0, 0.0);
            var17.vertex(var5, var29, 0.0, 0.0, 0.0);
            var17.end();
            var17.begin();
            var17.color(12632256, 255);
            var17.vertex(var5, var29 + var27 - 1, 0.0, 0.0, 1.0);
            var17.vertex(var6 - 1, var29 + var27 - 1, 0.0, 1.0, 1.0);
            var17.vertex(var6 - 1, var29, 0.0, 1.0, 0.0);
            var17.vertex(var5, var29, 0.0, 0.0, 0.0);
            var17.end();
        }

        this.method_4994(var1, var2);
        GL11.glEnable(3553);
        GL11.glShadeModel(7424);
        GL11.glEnable(3008);
        GL11.glDisable(3042);
    }

    protected int method_4998() {
        return this.field_5807 / 2 + 124;
    }

    private void method_4995(int var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        this.field_5806.getTextureManager().bindTexture(DrawableHelper.OPTIONS_BACKGROUND_TEXTURE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var6 = 32.0F;
        var5.begin();
        var5.color(4210752, var4);
        var5.vertex(0.0, var2, 0.0, 0.0, var2 / var6);
        var5.vertex(this.field_5807, var2, 0.0, this.field_5807 / var6, var2 / var6);
        var5.color(4210752, var3);
        var5.vertex(this.field_5807, var1, 0.0, this.field_5807 / var6, var1 / var6);
        var5.vertex(0.0, var1, 0.0, 0.0, var1 / var6);
        var5.end();
    }
}

