package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.render.Tessellator;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class class_1495 {
    private final MinecraftClient field_5831;
    private final int field_5835;
    private final int field_5836;
    private final int field_5837;
    private final int field_5838;
    protected final int field_5832;
    protected int field_5833;
    protected int field_5834;
    private float field_5839 = -2.0F;
    private float field_5840;
    private float field_5841;
    private int field_5842 = -1;
    private long field_5843;

    public class_1495(MinecraftClient var1, int var2, int var3, int var4, int var5, int var6) {
        this.field_5831 = var1;
        this.field_5836 = var3;
        this.field_5838 = var3 + var5;
        this.field_5832 = var6;
        this.field_5835 = var2;
        this.field_5837 = var2 + var4;
    }

    protected abstract int method_5012();

    protected abstract void method_5016(int i, boolean bl);

    protected abstract boolean method_5013(int i);

    protected int method_5017() {
        return this.method_5012() * this.field_5832;
    }

    protected abstract void method_5018();

    protected abstract void method_5015(int i, int j, int k, int l, Tessellator tessellator);

    private void method_5021() {
        int var1 = this.method_5019();
        if (var1 < 0) {
            var1 = 0;
        }

        if (this.field_5841 < 0.0F) {
            this.field_5841 = 0.0F;
        }

        if (this.field_5841 > var1) {
            this.field_5841 = var1;
        }
    }

    public int method_5019() {
        return this.method_5017() - (this.field_5838 - this.field_5836 - 4);
    }

    public void method_5014(int var1, int var2, float var3) {
        this.field_5833 = var1;
        this.field_5834 = var2;
        this.method_5018();
        int var4 = this.method_5012();
        int var5 = this.method_5020();
        int var6 = var5 + 6;
        if (Mouse.isButtonDown(0)) {
            if (this.field_5839 == -1.0F) {
                boolean var16 = true;
                if (var2 >= this.field_5836 && var2 <= this.field_5838) {
                    int var8 = this.field_5835 + 2;
                    int var9 = this.field_5837 - 2;
                    int var10 = var2 - this.field_5836 + (int)this.field_5841 - 4;
                    int var11 = var10 / this.field_5832;
                    if (var1 >= var8 && var1 <= var9 && var11 >= 0 && var10 >= 0 && var11 < var4) {
                        boolean var12 = var11 == this.field_5842 && MinecraftClient.getTime() - this.field_5843 < 250L;
                        this.method_5016(var11, var12);
                        this.field_5842 = var11;
                        this.field_5843 = MinecraftClient.getTime();
                    } else if (var1 >= var8 && var1 <= var9 && var10 < 0) {
                        var16 = false;
                    }

                    if (var1 >= var5 && var1 <= var6) {
                        this.field_5840 = -1.0F;
                        int var23 = this.method_5019();
                        if (var23 < 1) {
                            var23 = 1;
                        }

                        int var13 = (int)((float)((this.field_5838 - this.field_5836) * (this.field_5838 - this.field_5836)) / this.method_5017());
                        if (var13 < 32) {
                            var13 = 32;
                        }

                        if (var13 > this.field_5838 - this.field_5836 - 8) {
                            var13 = this.field_5838 - this.field_5836 - 8;
                        }

                        this.field_5840 = this.field_5840 / ((float)(this.field_5838 - this.field_5836 - var13) / var23);
                    } else {
                        this.field_5840 = 1.0F;
                    }

                    if (var16) {
                        this.field_5839 = var2;
                    } else {
                        this.field_5839 = -2.0F;
                    }
                } else {
                    this.field_5839 = -2.0F;
                }
            } else if (this.field_5839 >= 0.0F) {
                this.field_5841 = this.field_5841 - (var2 - this.field_5839) * this.field_5840;
                this.field_5839 = var2;
            }
        } else {
            while (!this.field_5831.options.touchscreen && Mouse.next()) {
                int var7 = Mouse.getEventDWheel();
                if (var7 != 0) {
                    if (var7 > 0) {
                        var7 = -1;
                    } else if (var7 < 0) {
                        var7 = 1;
                    }

                    this.field_5841 = this.field_5841 + var7 * this.field_5832 / 2;
                }
            }

            this.field_5839 = -1.0F;
        }

        this.method_5021();
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        Tessellator var17 = Tessellator.INSTANCE;
        this.field_5831.getTextureManager().bindTexture(DrawableHelper.OPTIONS_BACKGROUND_TEXTURE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var18 = 32.0F;
        var17.begin();
        var17.color(2105376);
        var17.vertex(this.field_5835, this.field_5838, 0.0, this.field_5835 / var18, (this.field_5838 + (int)this.field_5841) / var18);
        var17.vertex(this.field_5837, this.field_5838, 0.0, this.field_5837 / var18, (this.field_5838 + (int)this.field_5841) / var18);
        var17.vertex(this.field_5837, this.field_5836, 0.0, this.field_5837 / var18, (this.field_5836 + (int)this.field_5841) / var18);
        var17.vertex(this.field_5835, this.field_5836, 0.0, this.field_5835 / var18, (this.field_5836 + (int)this.field_5841) / var18);
        var17.end();
        int var19 = this.field_5835 + 2;
        int var20 = this.field_5836 + 4 - (int)this.field_5841;

        for (int var21 = 0; var21 < var4; var21++) {
            int var24 = var20 + var21 * this.field_5832;
            int var26 = this.field_5832 - 4;
            if (var24 + this.field_5832 <= this.field_5838 && var24 - 4 >= this.field_5836) {
                if (this.method_5013(var21)) {
                    int var14 = this.field_5835 + 2;
                    int var15 = this.field_5837 - 2;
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

                this.method_5015(var21, var19, var24, var26, var17);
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
        var17.vertex(this.field_5835, this.field_5836 + var22, 0.0, 0.0, 1.0);
        var17.vertex(this.field_5837, this.field_5836 + var22, 0.0, 1.0, 1.0);
        var17.color(0, 255);
        var17.vertex(this.field_5837, this.field_5836, 0.0, 1.0, 0.0);
        var17.vertex(this.field_5835, this.field_5836, 0.0, 0.0, 0.0);
        var17.end();
        var17.begin();
        var17.color(0, 255);
        var17.vertex(this.field_5835, this.field_5838, 0.0, 0.0, 1.0);
        var17.vertex(this.field_5837, this.field_5838, 0.0, 1.0, 1.0);
        var17.color(0, 0);
        var17.vertex(this.field_5837, this.field_5838 - var22, 0.0, 1.0, 0.0);
        var17.vertex(this.field_5835, this.field_5838 - var22, 0.0, 0.0, 0.0);
        var17.end();
        int var25 = this.method_5019();
        if (var25 > 0) {
            int var27 = (this.field_5838 - this.field_5836) * (this.field_5838 - this.field_5836) / this.method_5017();
            if (var27 < 32) {
                var27 = 32;
            }

            if (var27 > this.field_5838 - this.field_5836 - 8) {
                var27 = this.field_5838 - this.field_5836 - 8;
            }

            int var28 = (int)this.field_5841 * (this.field_5838 - this.field_5836 - var27) / var25 + this.field_5836;
            if (var28 < this.field_5836) {
                var28 = this.field_5836;
            }

            var17.begin();
            var17.color(0, 255);
            var17.vertex(var5, this.field_5838, 0.0, 0.0, 1.0);
            var17.vertex(var6, this.field_5838, 0.0, 1.0, 1.0);
            var17.vertex(var6, this.field_5836, 0.0, 1.0, 0.0);
            var17.vertex(var5, this.field_5836, 0.0, 0.0, 0.0);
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

    protected int method_5020() {
        return this.field_5837 - 8;
    }
}

