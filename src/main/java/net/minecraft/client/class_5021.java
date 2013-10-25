package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.Tessellator;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class class_5021 {
    private final MinecraftClient field_22663;
    private int field_22669;
    private int field_22670;
    protected int field_22664;
    protected int field_22665;
    private int field_22671;
    private int field_22672;
    protected final int field_22666;
    private int field_22673;
    private int field_22674;
    protected int field_22667;
    protected int field_22668;
    private float field_22675 = -2.0F;
    private float field_22676;
    private float field_22677;
    private int field_22678 = -1;
    private long field_22679;
    private boolean field_22680 = true;
    private boolean field_22681;
    private int field_22682;

    public class_5021(MinecraftClient var1, int var2, int var3, int var4, int var5, int var6) {
        this.field_22663 = var1;
        this.field_22669 = var2;
        this.field_22670 = var3;
        this.field_22664 = var4;
        this.field_22665 = var5;
        this.field_22666 = var6;
        this.field_22672 = 0;
        this.field_22671 = var2;
    }

    public void method_22067(int var1, int var2, int var3, int var4) {
        this.field_22669 = var1;
        this.field_22670 = var2;
        this.field_22664 = var3;
        this.field_22665 = var4;
        this.field_22672 = 0;
        this.field_22671 = var1;
    }

    protected abstract int method_22056();

    protected abstract void method_22063(int i, boolean bl);

    protected abstract boolean method_22057(int i);

    protected abstract boolean method_22413(int i);

    protected int method_22065() {
        return this.method_22056() * this.field_22666 + this.field_22682;
    }

    protected abstract void method_22068();

    protected abstract void method_22061(int i, int j, int k, int l, Tessellator tessellator);

    protected void method_22062(int var1, int var2, Tessellator var3) {
    }

    protected void method_22058(int var1, int var2) {
    }

    protected void method_22066(int var1, int var2) {
    }

    private void method_22072() {
        int var1 = this.method_22070();
        if (var1 < 0) {
            var1 /= 2;
        }

        if (this.field_22677 < 0.0F) {
            this.field_22677 = 0.0F;
        }

        if (this.field_22677 > var1) {
            this.field_22677 = var1;
        }
    }

    public int method_22070() {
        return this.method_22065() - (this.field_22665 - this.field_22664 - 4);
    }

    public void method_22064(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == this.field_22673) {
                this.field_22677 = this.field_22677 - this.field_22666 * 2 / 3;
                this.field_22675 = -2.0F;
                this.method_22072();
            } else if (var1.id == this.field_22674) {
                this.field_22677 = this.field_22677 + this.field_22666 * 2 / 3;
                this.field_22675 = -2.0F;
                this.method_22072();
            }
        }
    }

    public void method_22059(int var1, int var2, float var3) {
        this.field_22667 = var1;
        this.field_22668 = var2;
        this.method_22068();
        int var4 = this.method_22056();
        int var5 = this.method_22071();
        int var6 = var5 + 6;
        if (Mouse.isButtonDown(0)) {
            if (this.field_22675 == -1.0F) {
                boolean var16 = true;
                if (var2 >= this.field_22664 && var2 <= this.field_22665) {
                    int var8 = this.field_22669 / 2 - 110;
                    int var9 = this.field_22669 / 2 + 110;
                    int var10 = var2 - this.field_22664 - this.field_22682 + (int)this.field_22677 - 4;
                    int var11 = var10 / this.field_22666;
                    if (var1 >= var8 && var1 <= var9 && var11 >= 0 && var10 >= 0 && var11 < var4) {
                        boolean var12 = var11 == this.field_22678 && MinecraftClient.getTime() - this.field_22679 < 250L;
                        this.method_22063(var11, var12);
                        this.field_22678 = var11;
                        this.field_22679 = MinecraftClient.getTime();
                    } else if (var1 >= var8 && var1 <= var9 && var10 < 0) {
                        this.method_22058(var1 - var8, var2 - this.field_22664 + (int)this.field_22677 - 4);
                        var16 = false;
                    }

                    if (var1 >= var5 && var1 <= var6) {
                        this.field_22676 = -1.0F;
                        int var23 = this.method_22070();
                        if (var23 < 1) {
                            var23 = 1;
                        }

                        int var13 = (int)((float)((this.field_22665 - this.field_22664) * (this.field_22665 - this.field_22664)) / this.method_22065());
                        if (var13 < 32) {
                            var13 = 32;
                        }

                        if (var13 > this.field_22665 - this.field_22664 - 8) {
                            var13 = this.field_22665 - this.field_22664 - 8;
                        }

                        this.field_22676 = this.field_22676 / ((float)(this.field_22665 - this.field_22664 - var13) / var23);
                    } else {
                        this.field_22676 = 1.0F;
                    }

                    if (var16) {
                        this.field_22675 = var2;
                    } else {
                        this.field_22675 = -2.0F;
                    }
                } else {
                    this.field_22675 = -2.0F;
                }
            } else if (this.field_22675 >= 0.0F) {
                this.field_22677 = this.field_22677 - (var2 - this.field_22675) * this.field_22676;
                this.field_22675 = var2;
            }
        } else {
            while (!this.field_22663.options.touchscreen && Mouse.next()) {
                int var7 = Mouse.getEventDWheel();
                if (var7 != 0) {
                    if (var7 > 0) {
                        var7 = -1;
                    } else if (var7 < 0) {
                        var7 = 1;
                    }

                    this.field_22677 = this.field_22677 + var7 * this.field_22666 / 2;
                }
            }

            this.field_22675 = -1.0F;
        }

        this.method_22072();
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        Tessellator var17 = Tessellator.INSTANCE;
        this.field_22663.getTextureManager().bindTexture(DrawableHelper.field_22503);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var18 = 32.0F;
        var17.begin();
        var17.color(2105376);
        var17.vertex(this.field_22672, this.field_22665, 0.0, this.field_22672 / var18, (this.field_22665 + (int)this.field_22677) / var18);
        var17.vertex(this.field_22671, this.field_22665, 0.0, this.field_22671 / var18, (this.field_22665 + (int)this.field_22677) / var18);
        var17.vertex(this.field_22671, this.field_22664, 0.0, this.field_22671 / var18, (this.field_22664 + (int)this.field_22677) / var18);
        var17.vertex(this.field_22672, this.field_22664, 0.0, this.field_22672 / var18, (this.field_22664 + (int)this.field_22677) / var18);
        var17.end();
        int var19 = this.field_22669 / 2 - 92 - 16;
        int var20 = this.field_22664 + 4 - (int)this.field_22677;
        if (this.field_22681) {
            this.method_22062(var19, var20, var17);
        }

        for (int var21 = 0; var21 < var4; var21++) {
            int var24 = var20 + var21 * this.field_22666 + this.field_22682;
            int var26 = this.field_22666 - 4;
            if (var24 <= this.field_22665 && var24 + var26 >= this.field_22664) {
                if (this.field_22680 && this.method_22413(var21)) {
                    int var14 = this.field_22669 / 2 - 110;
                    int var15 = this.field_22669 / 2 + 110;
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

                if (this.field_22680 && this.method_22057(var21)) {
                    int var28 = this.field_22669 / 2 - 110;
                    int var30 = this.field_22669 / 2 + 110;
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

                this.method_22061(var21, var19, var24, var26, var17);
            }
        }

        GL11.glDisable(2929);
        byte var22 = 4;
        this.method_22069(0, this.field_22664, 255, 255);
        this.method_22069(this.field_22665, this.field_22670, 255, 255);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glDisable(3008);
        GL11.glShadeModel(7425);
        GL11.glDisable(3553);
        var17.begin();
        var17.color(0, 0);
        var17.vertex(this.field_22672, this.field_22664 + var22, 0.0, 0.0, 1.0);
        var17.vertex(this.field_22671, this.field_22664 + var22, 0.0, 1.0, 1.0);
        var17.color(0, 255);
        var17.vertex(this.field_22671, this.field_22664, 0.0, 1.0, 0.0);
        var17.vertex(this.field_22672, this.field_22664, 0.0, 0.0, 0.0);
        var17.end();
        var17.begin();
        var17.color(0, 255);
        var17.vertex(this.field_22672, this.field_22665, 0.0, 0.0, 1.0);
        var17.vertex(this.field_22671, this.field_22665, 0.0, 1.0, 1.0);
        var17.color(0, 0);
        var17.vertex(this.field_22671, this.field_22665 - var22, 0.0, 1.0, 0.0);
        var17.vertex(this.field_22672, this.field_22665 - var22, 0.0, 0.0, 0.0);
        var17.end();
        int var25 = this.method_22070();
        if (var25 > 0) {
            int var27 = (this.field_22665 - this.field_22664) * (this.field_22665 - this.field_22664) / this.method_22065();
            if (var27 < 32) {
                var27 = 32;
            }

            if (var27 > this.field_22665 - this.field_22664 - 8) {
                var27 = this.field_22665 - this.field_22664 - 8;
            }

            int var29 = (int)this.field_22677 * (this.field_22665 - this.field_22664 - var27) / var25 + this.field_22664;
            if (var29 < this.field_22664) {
                var29 = this.field_22664;
            }

            var17.begin();
            var17.color(0, 255);
            var17.vertex(var5, this.field_22665, 0.0, 0.0, 1.0);
            var17.vertex(var6, this.field_22665, 0.0, 1.0, 1.0);
            var17.vertex(var6, this.field_22664, 0.0, 1.0, 0.0);
            var17.vertex(var5, this.field_22664, 0.0, 0.0, 0.0);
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

        this.method_22066(var1, var2);
        GL11.glEnable(3553);
        GL11.glShadeModel(7424);
        GL11.glEnable(3008);
        GL11.glDisable(3042);
    }

    protected int method_22071() {
        return this.field_22669 / 2 + 124;
    }

    private void method_22069(int var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        this.field_22663.getTextureManager().bindTexture(DrawableHelper.field_22503);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var6 = 32.0F;
        var5.begin();
        var5.color(4210752, var4);
        var5.vertex(0.0, var2, 0.0, 0.0, var2 / var6);
        var5.vertex(this.field_22669, var2, 0.0, this.field_22669 / var6, var2 / var6);
        var5.color(4210752, var3);
        var5.vertex(this.field_22669, var1, 0.0, this.field_22669 / var6, var1 / var6);
        var5.vertex(0.0, var1, 0.0, 0.0, var1 / var6);
        var5.end();
    }
}

