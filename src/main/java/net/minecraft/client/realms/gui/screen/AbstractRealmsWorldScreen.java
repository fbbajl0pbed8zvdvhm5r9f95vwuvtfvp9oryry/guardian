package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
public abstract class AbstractRealmsWorldScreen {
    private final Minecraft minecraft;
    private final int width;
    private final int height;
    private final int f_14399258;
    private final int minY;
    protected final int maxY;
    protected int mouseX;
    protected int mouseY;
    private float f_48992179 = -2.0F;
    private float f_90879212;
    private float f_13742668;
    private int f_48024492 = -1;
    private long lastClickTime;

    public AbstractRealmsWorldScreen(Minecraft var1, int var2, int var3, int var4, int var5, int var6) {
        this.minecraft = var1;
        this.height = var3;
        this.minY = var3 + var5;
        this.maxY = var6;
        this.width = var2;
        this.f_14399258 = var2 + var4;
    }

    protected abstract int getInvitesListSize();

    protected abstract void m_47697949(int i, boolean bl);

    protected abstract boolean m_86217501(int i);

    protected int m_04710025() {
        return this.getInvitesListSize() * this.maxY;
    }

    protected abstract void m_77718708();

    protected abstract void m_59690536(int i, int j, int k, int l, Tesselator tesselator);

    private void m_61188130() {
        int var1 = this.m_82728896();
        if (var1 < 0) {
            var1 = 0;
        }

        this.f_13742668 = MathHelper.clamp(this.f_13742668, 0.0F, var1);
    }

    public int m_82728896() {
        return this.m_04710025() - (this.minY - this.height - 4);
    }

    public void render(int var1, int var2, float var3) {
        this.mouseX = var1;
        this.mouseY = var2;
        this.m_77718708();
        int var4 = this.getInvitesListSize();
        int var5 = this.m_41453783();
        int var6 = var5 + 6;
        if (Mouse.isButtonDown(0)) {
            if (this.f_48992179 == -1.0F) {
                boolean var17 = true;
                if (var2 >= this.height && var2 <= this.minY) {
                    int var8 = this.width + 2;
                    int var9 = this.f_14399258 - 2;
                    int var10 = var2 - this.height + (int)this.f_13742668 - 4;
                    int var11 = var10 / this.maxY;
                    if (var1 >= var8 && var1 <= var9 && var11 >= 0 && var10 >= 0 && var11 < var4) {
                        boolean var12 = var11 == this.f_48024492 && Minecraft.getTime() - this.lastClickTime < 250L;
                        this.m_47697949(var11, var12);
                        this.f_48024492 = var11;
                        this.lastClickTime = Minecraft.getTime();
                    } else if (var1 >= var8 && var1 <= var9 && var10 < 0) {
                        var17 = false;
                    }

                    if (var1 >= var5 && var1 <= var6) {
                        this.f_90879212 = -1.0F;
                        int var23 = this.m_82728896();
                        if (var23 < 1) {
                            var23 = 1;
                        }

                        int var13 = (int)((float)((this.minY - this.height) * (this.minY - this.height)) / this.m_04710025());
                        var13 = MathHelper.clamp(var13, 32, this.minY - this.height - 8);
                        this.f_90879212 = this.f_90879212 / ((float)(this.minY - this.height - var13) / var23);
                    } else {
                        this.f_90879212 = 1.0F;
                    }

                    if (var17) {
                        this.f_48992179 = var2;
                    } else {
                        this.f_48992179 = -2.0F;
                    }
                } else {
                    this.f_48992179 = -2.0F;
                }
            } else if (this.f_48992179 >= 0.0F) {
                this.f_13742668 = this.f_13742668 - (var2 - this.f_48992179) * this.f_90879212;
                this.f_48992179 = var2;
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

                    this.f_13742668 = this.f_13742668 + var7 * this.maxY / 2;
                }
            }

            this.f_48992179 = -1.0F;
        }

        this.m_61188130();
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        Tesselator var18 = Tesselator.getInstance();
        BufferBuilder var19 = var18.getBuffer();
        this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var20 = 32.0F;
        var19.begin();
        var19.color(2105376);
        var19.vertex(this.width, this.minY, 0.0, this.width / var20, (this.minY + (int)this.f_13742668) / var20);
        var19.vertex(this.f_14399258, this.minY, 0.0, this.f_14399258 / var20, (this.minY + (int)this.f_13742668) / var20);
        var19.vertex(this.f_14399258, this.height, 0.0, this.f_14399258 / var20, (this.height + (int)this.f_13742668) / var20);
        var19.vertex(this.width, this.height, 0.0, this.width / var20, (this.height + (int)this.f_13742668) / var20);
        var18.end();
        int var21 = this.width + 2;
        int var22 = this.height + 4 - (int)this.f_13742668;

        for (int var24 = 0; var24 < var4; var24++) {
            int var27 = var22 + var24 * this.maxY;
            int var14 = this.maxY - 4;
            if (var27 + this.maxY <= this.minY && var27 - 4 >= this.height) {
                if (this.m_86217501(var24)) {
                    int var15 = this.width + 2;
                    int var16 = this.f_14399258 - 2;
                    GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GlStateManager.disableTexture();
                    var19.begin();
                    var19.color(8421504);
                    var19.vertex(var15, var27 + var14 + 2, 0.0, 0.0, 1.0);
                    var19.vertex(var16, var27 + var14 + 2, 0.0, 1.0, 1.0);
                    var19.vertex(var16, var27 - 2, 0.0, 1.0, 0.0);
                    var19.vertex(var15, var27 - 2, 0.0, 0.0, 0.0);
                    var19.color(0);
                    var19.vertex(var15 + 1, var27 + var14 + 1, 0.0, 0.0, 1.0);
                    var19.vertex(var16 - 1, var27 + var14 + 1, 0.0, 1.0, 1.0);
                    var19.vertex(var16 - 1, var27 - 1, 0.0, 1.0, 0.0);
                    var19.vertex(var15 + 1, var27 - 1, 0.0, 0.0, 0.0);
                    var18.end();
                    GlStateManager.enableTexture();
                }

                this.m_59690536(var24, var21, var27, var14, var18);
            }
        }

        GlStateManager.disableDepthTest();
        byte var25 = 4;
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.disableAlphaTest();
        GlStateManager.shadeModel(7425);
        GlStateManager.disableTexture();
        var19.begin();
        var19.color(0, 0);
        var19.vertex(this.width, this.height + var25, 0.0, 0.0, 1.0);
        var19.vertex(this.f_14399258, this.height + var25, 0.0, 1.0, 1.0);
        var19.color(0, 255);
        var19.vertex(this.f_14399258, this.height, 0.0, 1.0, 0.0);
        var19.vertex(this.width, this.height, 0.0, 0.0, 0.0);
        var18.end();
        var19.begin();
        var19.color(0, 255);
        var19.vertex(this.width, this.minY, 0.0, 0.0, 1.0);
        var19.vertex(this.f_14399258, this.minY, 0.0, 1.0, 1.0);
        var19.color(0, 0);
        var19.vertex(this.f_14399258, this.minY - var25, 0.0, 1.0, 0.0);
        var19.vertex(this.width, this.minY - var25, 0.0, 0.0, 0.0);
        var18.end();
        int var28 = this.m_82728896();
        if (var28 > 0) {
            int var29 = (this.minY - this.height) * (this.minY - this.height) / this.m_04710025();
            var29 = MathHelper.clamp(var29, 32, this.minY - this.height - 8);
            int var31 = (int)this.f_13742668 * (this.minY - this.height - var29) / var28 + this.height;
            if (var31 < this.height) {
                var31 = this.height;
            }

            var19.begin();
            var19.color(0, 255);
            var19.vertex(var5, this.minY, 0.0, 0.0, 1.0);
            var19.vertex(var6, this.minY, 0.0, 1.0, 1.0);
            var19.vertex(var6, this.height, 0.0, 1.0, 0.0);
            var19.vertex(var5, this.height, 0.0, 0.0, 0.0);
            var18.end();
            var19.begin();
            var19.color(8421504, 255);
            var19.vertex(var5, var31 + var29, 0.0, 0.0, 1.0);
            var19.vertex(var6, var31 + var29, 0.0, 1.0, 1.0);
            var19.vertex(var6, var31, 0.0, 1.0, 0.0);
            var19.vertex(var5, var31, 0.0, 0.0, 0.0);
            var18.end();
            var19.begin();
            var19.color(12632256, 255);
            var19.vertex(var5, var31 + var29 - 1, 0.0, 0.0, 1.0);
            var19.vertex(var6 - 1, var31 + var29 - 1, 0.0, 1.0, 1.0);
            var19.vertex(var6 - 1, var31, 0.0, 1.0, 0.0);
            var19.vertex(var5, var31, 0.0, 0.0, 0.0);
            var18.end();
        }

        GlStateManager.enableTexture();
        GlStateManager.shadeModel(7424);
        GlStateManager.enableAlphaTest();
        GlStateManager.disableBlend();
    }

    protected int m_41453783() {
        return this.f_14399258 - 8;
    }
}

