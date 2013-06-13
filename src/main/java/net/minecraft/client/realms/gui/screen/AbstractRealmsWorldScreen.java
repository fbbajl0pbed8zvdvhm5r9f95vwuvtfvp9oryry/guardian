package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.vertex.Tesselator;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class AbstractRealmsWorldScreen {
    private final Minecraft minecraft;
    private final int width;
    private final int height;
    private final int f_8898768;
    private final int minY;
    protected final int maxY;
    protected int mouseX;
    protected int mouseY;
    private float f_4750756 = -2.0F;
    private float f_6924642;
    private float f_6836051;
    private int f_3584968 = -1;
    private long lastClickTime = 0L;

    public AbstractRealmsWorldScreen(Minecraft var1, int var2, int var3, int var4, int var5, int var6) {
        this.minecraft = var1;
        this.height = var3;
        this.minY = var3 + var5;
        this.maxY = var6;
        this.width = var2;
        this.f_8898768 = var2 + var4;
    }

    protected abstract int getInvitesListSize();

    protected abstract void m_5481345(int i, boolean bl);

    protected abstract boolean m_6236382(int i);

    protected int m_3268554() {
        return this.getInvitesListSize() * this.maxY;
    }

    protected abstract void m_3721332();

    protected abstract void m_9650849(int i, int j, int k, int l, Tesselator tesselator);

    private void m_6209942() {
        int var1 = this.m_2956325();
        if (var1 < 0) {
            var1 = 0;
        }

        if (this.f_6836051 < 0.0F) {
            this.f_6836051 = 0.0F;
        }

        if (this.f_6836051 > var1) {
            this.f_6836051 = var1;
        }
    }

    public int m_2956325() {
        return this.m_3268554() - (this.minY - this.height - 4);
    }

    public void render(int var1, int var2, float var3) {
        this.mouseX = var1;
        this.mouseY = var2;
        this.m_3721332();
        int var4 = this.getInvitesListSize();
        int var5 = this.m_0951886();
        int var6 = var5 + 6;
        if (Mouse.isButtonDown(0)) {
            if (this.f_4750756 == -1.0F) {
                boolean var16 = true;
                if (var2 >= this.height && var2 <= this.minY) {
                    int var8 = this.width + 2;
                    int var9 = this.f_8898768 - 2;
                    int var10 = var2 - this.height + (int)this.f_6836051 - 4;
                    int var11 = var10 / this.maxY;
                    if (var1 >= var8 && var1 <= var9 && var11 >= 0 && var10 >= 0 && var11 < var4) {
                        boolean var12 = var11 == this.f_3584968 && Minecraft.getTime() - this.lastClickTime < 250L;
                        this.m_5481345(var11, var12);
                        this.f_3584968 = var11;
                        this.lastClickTime = Minecraft.getTime();
                    } else if (var1 >= var8 && var1 <= var9 && var10 < 0) {
                        var16 = false;
                    }

                    if (var1 >= var5 && var1 <= var6) {
                        this.f_6924642 = -1.0F;
                        int var23 = this.m_2956325();
                        if (var23 < 1) {
                            var23 = 1;
                        }

                        int var13 = (int)((float)((this.minY - this.height) * (this.minY - this.height)) / this.m_3268554());
                        if (var13 < 32) {
                            var13 = 32;
                        }

                        if (var13 > this.minY - this.height - 8) {
                            var13 = this.minY - this.height - 8;
                        }

                        this.f_6924642 = this.f_6924642 / ((float)(this.minY - this.height - var13) / var23);
                    } else {
                        this.f_6924642 = 1.0F;
                    }

                    if (var16) {
                        this.f_4750756 = var2;
                    } else {
                        this.f_4750756 = -2.0F;
                    }
                } else {
                    this.f_4750756 = -2.0F;
                }
            } else if (this.f_4750756 >= 0.0F) {
                this.f_6836051 = this.f_6836051 - (var2 - this.f_4750756) * this.f_6924642;
                this.f_4750756 = var2;
            }
        } else {
            while (!this.minecraft.options.touchscreen && Mouse.next()) {
                int var7 = Mouse.getEventDWheel();
                if (var7 != 0) {
                    if (var7 > 0) {
                        var7 = -1;
                    } else if (var7 < 0) {
                        var7 = 1;
                    }

                    this.f_6836051 = this.f_6836051 + var7 * this.maxY / 2;
                }
            }

            this.f_4750756 = -1.0F;
        }

        this.m_6209942();
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        Tesselator var17 = Tesselator.INSTANCE;
        this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var18 = 32.0F;
        var17.begin();
        var17.color(2105376);
        var17.vertex(this.width, this.minY, 0.0, this.width / var18, (this.minY + (int)this.f_6836051) / var18);
        var17.vertex(this.f_8898768, this.minY, 0.0, this.f_8898768 / var18, (this.minY + (int)this.f_6836051) / var18);
        var17.vertex(this.f_8898768, this.height, 0.0, this.f_8898768 / var18, (this.height + (int)this.f_6836051) / var18);
        var17.vertex(this.width, this.height, 0.0, this.width / var18, (this.height + (int)this.f_6836051) / var18);
        var17.end();
        int var19 = this.width + 2;
        int var20 = this.height + 4 - (int)this.f_6836051;

        for (int var21 = 0; var21 < var4; var21++) {
            int var24 = var20 + var21 * this.maxY;
            int var26 = this.maxY - 4;
            if (var24 + this.maxY <= this.minY && var24 - 4 >= this.height) {
                if (this.m_6236382(var21)) {
                    int var14 = this.width + 2;
                    int var15 = this.f_8898768 - 2;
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

                this.m_9650849(var21, var19, var24, var26, var17);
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
        var17.vertex(this.width, this.height + var22, 0.0, 0.0, 1.0);
        var17.vertex(this.f_8898768, this.height + var22, 0.0, 1.0, 1.0);
        var17.color(0, 255);
        var17.vertex(this.f_8898768, this.height, 0.0, 1.0, 0.0);
        var17.vertex(this.width, this.height, 0.0, 0.0, 0.0);
        var17.end();
        var17.begin();
        var17.color(0, 255);
        var17.vertex(this.width, this.minY, 0.0, 0.0, 1.0);
        var17.vertex(this.f_8898768, this.minY, 0.0, 1.0, 1.0);
        var17.color(0, 0);
        var17.vertex(this.f_8898768, this.minY - var22, 0.0, 1.0, 0.0);
        var17.vertex(this.width, this.minY - var22, 0.0, 0.0, 0.0);
        var17.end();
        int var25 = this.m_2956325();
        if (var25 > 0) {
            int var27 = (this.minY - this.height) * (this.minY - this.height) / this.m_3268554();
            if (var27 < 32) {
                var27 = 32;
            }

            if (var27 > this.minY - this.height - 8) {
                var27 = this.minY - this.height - 8;
            }

            int var28 = (int)this.f_6836051 * (this.minY - this.height - var27) / var25 + this.height;
            if (var28 < this.height) {
                var28 = this.height;
            }

            var17.begin();
            var17.color(0, 255);
            var17.vertex(var5, this.minY, 0.0, 0.0, 1.0);
            var17.vertex(var6, this.minY, 0.0, 1.0, 1.0);
            var17.vertex(var6, this.height, 0.0, 1.0, 0.0);
            var17.vertex(var5, this.height, 0.0, 0.0, 0.0);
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

    protected int m_0951886() {
        return this.f_8898768 - 8;
    }
}

