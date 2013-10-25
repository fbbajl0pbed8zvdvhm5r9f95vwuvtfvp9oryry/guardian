package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GLX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.render.Tessellator;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class ListWidget {
    private final MinecraftClient field_22518;
    protected int field_22514;
    private int field_22519;
    protected int yStart;
    protected int yEnd;
    protected int xEnd;
    protected int xStart;
    protected final int field_22515;
    private int field_22520;
    private int field_22521;
    protected int lastMouseX;
    protected int lastMouseY;
    protected boolean field_22516 = true;
    private float field_22522 = -2.0F;
    private float field_22523;
    private float scrollAmount;
    private int field_22524 = -1;
    private long field_22525;
    private boolean field_22526 = true;
    private boolean field_22527;
    protected int field_22517;
    private boolean field_22528 = true;

    public ListWidget(MinecraftClient var1, int var2, int var3, int var4, int var5, int var6) {
        this.field_22518 = var1;
        this.field_22514 = var2;
        this.field_22519 = var3;
        this.yStart = var4;
        this.yEnd = var5;
        this.field_22515 = var6;
        this.xStart = 0;
        this.xEnd = var2;
    }

    public void method_21898(int var1, int var2, int var3, int var4) {
        this.field_22514 = var1;
        this.field_22519 = var2;
        this.yStart = var3;
        this.yEnd = var4;
        this.xStart = 0;
        this.xEnd = var1;
    }

    public void method_21903(boolean var1) {
        this.field_22526 = var1;
    }

    protected void method_21904(boolean var1, int var2) {
        this.field_22527 = var1;
        this.field_22517 = var2;
        if (!var1) {
            this.field_22517 = 0;
        }
    }

    protected abstract int method_21905();

    protected abstract void method_21901(int i, boolean bl, int j, int k);

    protected abstract boolean method_21895(int i);

    protected int method_21914() {
        return this.method_21905() * this.field_22515 + this.field_22517;
    }

    protected abstract void method_21894();

    protected abstract void method_21899(int i, int j, int k, int l, Tessellator tessellator, int m, int n);

    protected void method_21900(int var1, int var2, Tessellator var3) {
    }

    protected void method_21896(int var1, int var2) {
    }

    protected void method_21906(int var1, int var2) {
    }

    public int method_21910(int var1, int var2) {
        int var3 = this.xStart + this.field_22514 / 2 - this.method_21909() / 2;
        int var4 = this.xStart + this.field_22514 / 2 + this.method_21909() / 2;
        int var5 = var2 - this.yStart - this.field_22517 + (int)this.scrollAmount - 4;
        int var6 = var5 / this.field_22515;
        return var1 < this.method_21912() && var1 >= var3 && var1 <= var4 && var6 >= 0 && var5 >= 0 && var6 < this.method_21905() ? var6 : -1;
    }

    public void method_21913(int var1, int var2) {
        this.field_22520 = var1;
        this.field_22521 = var2;
    }

    private void method_21922() {
        int var1 = this.method_21916();
        if (var1 < 0) {
            var1 /= 2;
        }

        if (!this.field_22516 && var1 < 0) {
            var1 = 0;
        }

        if (this.scrollAmount < 0.0F) {
            this.scrollAmount = 0.0F;
        }

        if (this.scrollAmount > var1) {
            this.scrollAmount = var1;
        }
    }

    public int method_21916() {
        return this.method_21914() - (this.yEnd - this.yStart - 4);
    }

    public int method_21918() {
        return (int)this.scrollAmount;
    }

    public boolean method_21915(int var1) {
        return var1 >= this.yStart && var1 <= this.yEnd;
    }

    public void method_21917(int var1) {
        this.scrollAmount += var1;
        this.method_21922();
        this.field_22522 = -2.0F;
    }

    public void method_21902(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == this.field_22520) {
                this.scrollAmount = this.scrollAmount - this.field_22515 * 2 / 3;
                this.field_22522 = -2.0F;
                this.method_21922();
            } else if (var1.id == this.field_22521) {
                this.scrollAmount = this.scrollAmount + this.field_22515 * 2 / 3;
                this.field_22522 = -2.0F;
                this.method_21922();
            }
        }
    }

    public void method_21897(int var1, int var2, float var3) {
        this.lastMouseX = var1;
        this.lastMouseY = var2;
        this.method_21894();
        int var4 = this.method_21905();
        int var5 = this.method_21912();
        int var6 = var5 + 6;
        if (var1 > this.xStart && var1 < this.xEnd && var2 > this.yStart && var2 < this.yEnd) {
            if (!Mouse.isButtonDown(0) || !this.method_21920()) {
                for (; !this.field_22518.options.touchscreen && Mouse.next(); this.field_22518.currentScreen.method_21938()) {
                    int var15 = Mouse.getEventDWheel();
                    if (var15 != 0) {
                        if (var15 > 0) {
                            var15 = -1;
                        } else if (var15 < 0) {
                            var15 = 1;
                        }

                        this.scrollAmount = this.scrollAmount + var15 * this.field_22515 / 2;
                    }
                }

                this.field_22522 = -1.0F;
            } else if (this.field_22522 == -1.0F) {
                boolean var7 = true;
                if (var2 >= this.yStart && var2 <= this.yEnd) {
                    int var8 = this.field_22514 / 2 - this.method_21909() / 2;
                    int var9 = this.field_22514 / 2 + this.method_21909() / 2;
                    int var10 = var2 - this.yStart - this.field_22517 + (int)this.scrollAmount - 4;
                    int var11 = var10 / this.field_22515;
                    if (var1 >= var8 && var1 <= var9 && var11 >= 0 && var10 >= 0 && var11 < var4) {
                        boolean var12 = var11 == this.field_22524 && MinecraftClient.getTime() - this.field_22525 < 250L;
                        this.method_21901(var11, var12, var1, var2);
                        this.field_22524 = var11;
                        this.field_22525 = MinecraftClient.getTime();
                    } else if (var1 >= var8 && var1 <= var9 && var10 < 0) {
                        this.method_21896(var1 - var8, var2 - this.yStart + (int)this.scrollAmount - 4);
                        var7 = false;
                    }

                    if (var1 >= var5 && var1 <= var6) {
                        this.field_22523 = -1.0F;
                        int var21 = this.method_21916();
                        if (var21 < 1) {
                            var21 = 1;
                        }

                        int var13 = (int)((float)((this.yEnd - this.yStart) * (this.yEnd - this.yStart)) / this.method_21914());
                        if (var13 < 32) {
                            var13 = 32;
                        }

                        if (var13 > this.yEnd - this.yStart - 8) {
                            var13 = this.yEnd - this.yStart - 8;
                        }

                        this.field_22523 = this.field_22523 / ((float)(this.yEnd - this.yStart - var13) / var21);
                    } else {
                        this.field_22523 = 1.0F;
                    }

                    if (var7) {
                        this.field_22522 = var2;
                    } else {
                        this.field_22522 = -2.0F;
                    }
                } else {
                    this.field_22522 = -2.0F;
                }
            } else if (this.field_22522 >= 0.0F) {
                this.scrollAmount = this.scrollAmount - (var2 - this.field_22522) * this.field_22523;
                this.field_22522 = var2;
            }
        }

        this.method_21922();
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        Tessellator var16 = Tessellator.INSTANCE;
        this.field_22518.getTextureManager().bindTexture(DrawableHelper.field_22503);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var17 = 32.0F;
        var16.begin();
        var16.color(2105376);
        var16.vertex(this.xStart, this.yEnd, 0.0, this.xStart / var17, (this.yEnd + (int)this.scrollAmount) / var17);
        var16.vertex(this.xEnd, this.yEnd, 0.0, this.xEnd / var17, (this.yEnd + (int)this.scrollAmount) / var17);
        var16.vertex(this.xEnd, this.yStart, 0.0, this.xEnd / var17, (this.yStart + (int)this.scrollAmount) / var17);
        var16.vertex(this.xStart, this.yStart, 0.0, this.xStart / var17, (this.yStart + (int)this.scrollAmount) / var17);
        var16.end();
        int var18 = this.xStart + this.field_22514 / 2 - this.method_21909() / 2 + 2;
        int var19 = this.yStart + 4 - (int)this.scrollAmount;
        if (this.field_22527) {
            this.method_21900(var18, var19, var16);
        }

        this.method_21907(var18, var19, var1, var2);
        GL11.glDisable(2929);
        byte var20 = 4;
        this.method_21911(0, this.yStart, 255, 255);
        this.method_21911(this.yEnd, this.field_22519, 255, 255);
        GL11.glEnable(3042);
        GLX.glBlendFuncSeparate(770, 771, 0, 1);
        GL11.glDisable(3008);
        GL11.glShadeModel(7425);
        GL11.glDisable(3553);
        var16.begin();
        var16.color(0, 0);
        var16.vertex(this.xStart, this.yStart + var20, 0.0, 0.0, 1.0);
        var16.vertex(this.xEnd, this.yStart + var20, 0.0, 1.0, 1.0);
        var16.color(0, 255);
        var16.vertex(this.xEnd, this.yStart, 0.0, 1.0, 0.0);
        var16.vertex(this.xStart, this.yStart, 0.0, 0.0, 0.0);
        var16.end();
        var16.begin();
        var16.color(0, 255);
        var16.vertex(this.xStart, this.yEnd, 0.0, 0.0, 1.0);
        var16.vertex(this.xEnd, this.yEnd, 0.0, 1.0, 1.0);
        var16.color(0, 0);
        var16.vertex(this.xEnd, this.yEnd - var20, 0.0, 1.0, 0.0);
        var16.vertex(this.xStart, this.yEnd - var20, 0.0, 0.0, 0.0);
        var16.end();
        int var22 = this.method_21916();
        if (var22 > 0) {
            int var23 = (this.yEnd - this.yStart) * (this.yEnd - this.yStart) / this.method_21914();
            if (var23 < 32) {
                var23 = 32;
            }

            if (var23 > this.yEnd - this.yStart - 8) {
                var23 = this.yEnd - this.yStart - 8;
            }

            int var14 = (int)this.scrollAmount * (this.yEnd - this.yStart - var23) / var22 + this.yStart;
            if (var14 < this.yStart) {
                var14 = this.yStart;
            }

            var16.begin();
            var16.color(0, 255);
            var16.vertex(var5, this.yEnd, 0.0, 0.0, 1.0);
            var16.vertex(var6, this.yEnd, 0.0, 1.0, 1.0);
            var16.vertex(var6, this.yStart, 0.0, 1.0, 0.0);
            var16.vertex(var5, this.yStart, 0.0, 0.0, 0.0);
            var16.end();
            var16.begin();
            var16.color(8421504, 255);
            var16.vertex(var5, var14 + var23, 0.0, 0.0, 1.0);
            var16.vertex(var6, var14 + var23, 0.0, 1.0, 1.0);
            var16.vertex(var6, var14, 0.0, 1.0, 0.0);
            var16.vertex(var5, var14, 0.0, 0.0, 0.0);
            var16.end();
            var16.begin();
            var16.color(12632256, 255);
            var16.vertex(var5, var14 + var23 - 1, 0.0, 0.0, 1.0);
            var16.vertex(var6 - 1, var14 + var23 - 1, 0.0, 1.0, 1.0);
            var16.vertex(var6 - 1, var14, 0.0, 1.0, 0.0);
            var16.vertex(var5, var14, 0.0, 0.0, 0.0);
            var16.end();
        }

        this.method_21906(var1, var2);
        GL11.glEnable(3553);
        GL11.glShadeModel(7424);
        GL11.glEnable(3008);
        GL11.glDisable(3042);
    }

    public void method_21908(boolean var1) {
        this.field_22528 = var1;
    }

    public boolean method_21920() {
        return this.field_22528;
    }

    public int method_21909() {
        return 220;
    }

    protected void method_21907(int var1, int var2, int var3, int var4) {
        int var5 = this.method_21905();
        Tessellator var6 = Tessellator.INSTANCE;

        for (int var7 = 0; var7 < var5; var7++) {
            int var8 = var2 + var7 * this.field_22515 + this.field_22517;
            int var9 = this.field_22515 - 4;
            if (var8 <= this.yEnd && var8 + var9 >= this.yStart) {
                if (this.field_22526 && this.method_21895(var7)) {
                    int var10 = this.xStart + (this.field_22514 / 2 - this.method_21909() / 2);
                    int var11 = this.xStart + this.field_22514 / 2 + this.method_21909() / 2;
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GL11.glDisable(3553);
                    var6.begin();
                    var6.color(8421504);
                    var6.vertex(var10, var8 + var9 + 2, 0.0, 0.0, 1.0);
                    var6.vertex(var11, var8 + var9 + 2, 0.0, 1.0, 1.0);
                    var6.vertex(var11, var8 - 2, 0.0, 1.0, 0.0);
                    var6.vertex(var10, var8 - 2, 0.0, 0.0, 0.0);
                    var6.color(0);
                    var6.vertex(var10 + 1, var8 + var9 + 1, 0.0, 0.0, 1.0);
                    var6.vertex(var11 - 1, var8 + var9 + 1, 0.0, 1.0, 1.0);
                    var6.vertex(var11 - 1, var8 - 1, 0.0, 1.0, 0.0);
                    var6.vertex(var10 + 1, var8 - 1, 0.0, 0.0, 0.0);
                    var6.end();
                    GL11.glEnable(3553);
                }

                this.method_21899(var7, var1, var8, var9, var6, var3, var4);
            }
        }
    }

    protected int method_21912() {
        return this.field_22514 / 2 + 124;
    }

    private void method_21911(int var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        this.field_22518.getTextureManager().bindTexture(DrawableHelper.field_22503);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var6 = 32.0F;
        var5.begin();
        var5.color(4210752, var4);
        var5.vertex(this.xStart, var2, 0.0, 0.0, var2 / var6);
        var5.vertex(this.xStart + this.field_22514, var2, 0.0, this.field_22514 / var6, var2 / var6);
        var5.color(4210752, var3);
        var5.vertex(this.xStart + this.field_22514, var1, 0.0, this.field_22514 / var6, var1 / var6);
        var5.vertex(this.xStart, var1, 0.0, 0.0, var1 / var6);
        var5.end();
    }

    public void method_21919(int var1) {
        this.xStart = var1;
        this.xEnd = var1 + this.field_22514;
    }

    public int method_21921() {
        return this.field_22515;
    }
}

