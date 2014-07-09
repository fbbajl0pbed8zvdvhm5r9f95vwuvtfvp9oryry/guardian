package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
public abstract class RealmsListWidget {
    private final Minecraft minecraft;
    private int width;
    private int height;
    protected int yStart;
    protected int yEnd;
    private int xEnd;
    private int xStart;
    protected final int entryHeight;
    private int homeButtonId;
    private int endButtonId;
    protected int mouseX;
    protected int mouseY;
    private float upButtonId = -2.0F;
    private float downButtonId;
    private float scrollAmount;
    private int selectedWidget = -1;
    private long clickTimestamp;
    private boolean renderSelection = true;
    private boolean renderHeader;
    private int headerHeight;

    public RealmsListWidget(Minecraft var1, int var2, int var3, int var4, int var5, int var6) {
        this.minecraft = var1;
        this.width = var2;
        this.height = var3;
        this.yStart = var4;
        this.yEnd = var5;
        this.entryHeight = var6;
        this.xStart = 0;
        this.xEnd = var2;
    }

    public void updateBounds(int var1, int var2, int var3, int var4) {
        this.width = var1;
        this.height = var2;
        this.yStart = var3;
        this.yEnd = var4;
        this.xStart = 0;
        this.xEnd = var1;
    }

    protected abstract int getInviteListSize();

    protected abstract void m_63499157(int i, boolean bl);

    protected abstract boolean m_09550648(int i);

    protected abstract boolean m_09495885(int i);

    protected int getListSize() {
        return this.getInviteListSize() * this.entryHeight + this.headerHeight;
    }

    protected abstract void renderBackground();

    protected abstract void m_50169803(int i, int j, int k, int l, Tesselator tesselator);

    protected void renderHeader(int var1, int var2, Tesselator var3) {
    }

    protected void method_11005(int var1, int var2) {
    }

    protected void method_11014(int var1, int var2) {
    }

    private void setScrollAmount() {
        int var1 = this.getMaxScroll();
        if (var1 < 0) {
            var1 /= 2;
        }

        this.scrollAmount = MathHelper.clamp(this.scrollAmount, 0.0F, var1);
    }

    public int getMaxScroll() {
        return this.getListSize() - (this.yEnd - this.yStart - 4);
    }

    public void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == this.homeButtonId) {
                this.scrollAmount = this.scrollAmount - this.entryHeight * 2 / 3;
                this.upButtonId = -2.0F;
                this.setScrollAmount();
            } else if (var1.id == this.endButtonId) {
                this.scrollAmount = this.scrollAmount + this.entryHeight * 2 / 3;
                this.upButtonId = -2.0F;
                this.setScrollAmount();
            }
        }
    }

    public void render(int var1, int var2, float var3) {
        this.mouseX = var1;
        this.mouseY = var2;
        this.renderBackground();
        int var4 = this.getInviteListSize();
        int var5 = this.getScrollbarPosition();
        int var6 = var5 + 6;
        if (Mouse.isButtonDown(0)) {
            if (this.upButtonId == -1.0F) {
                boolean var17 = true;
                if (var2 >= this.yStart && var2 <= this.yEnd) {
                    int var8 = this.width / 2 - 110;
                    int var9 = this.width / 2 + 110;
                    int var10 = var2 - this.yStart - this.headerHeight + (int)this.scrollAmount - 4;
                    int var11 = var10 / this.entryHeight;
                    if (var1 >= var8 && var1 <= var9 && var11 >= 0 && var10 >= 0 && var11 < var4) {
                        boolean var12 = var11 == this.selectedWidget && Minecraft.getTime() - this.clickTimestamp < 250L;
                        this.m_63499157(var11, var12);
                        this.selectedWidget = var11;
                        this.clickTimestamp = Minecraft.getTime();
                    } else if (var1 >= var8 && var1 <= var9 && var10 < 0) {
                        this.method_11005(var1 - var8, var2 - this.yStart + (int)this.scrollAmount - 4);
                        var17 = false;
                    }

                    if (var1 >= var5 && var1 <= var6) {
                        this.downButtonId = -1.0F;
                        int var23 = this.getMaxScroll();
                        if (var23 < 1) {
                            var23 = 1;
                        }

                        int var13 = (int)((float)((this.yEnd - this.yStart) * (this.yEnd - this.yStart)) / this.getListSize());
                        var13 = MathHelper.clamp(var13, 32, this.yEnd - this.yStart - 8);
                        this.downButtonId = this.downButtonId / ((float)(this.yEnd - this.yStart - var13) / var23);
                    } else {
                        this.downButtonId = 1.0F;
                    }

                    if (var17) {
                        this.upButtonId = var2;
                    } else {
                        this.upButtonId = -2.0F;
                    }
                } else {
                    this.upButtonId = -2.0F;
                }
            } else if (this.upButtonId >= 0.0F) {
                this.scrollAmount = this.scrollAmount - (var2 - this.upButtonId) * this.downButtonId;
                this.upButtonId = var2;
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

                    this.scrollAmount = this.scrollAmount + var7 * this.entryHeight / 2;
                }
            }

            this.upButtonId = -1.0F;
        }

        this.setScrollAmount();
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        Tesselator var18 = Tesselator.getInstance();
        BufferBuilder var19 = var18.getBuffer();
        this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var20 = 32.0F;
        var19.begin();
        var19.color(2105376);
        var19.vertex(this.xStart, this.yEnd, 0.0, this.xStart / var20, (this.yEnd + (int)this.scrollAmount) / var20);
        var19.vertex(this.xEnd, this.yEnd, 0.0, this.xEnd / var20, (this.yEnd + (int)this.scrollAmount) / var20);
        var19.vertex(this.xEnd, this.yStart, 0.0, this.xEnd / var20, (this.yStart + (int)this.scrollAmount) / var20);
        var19.vertex(this.xStart, this.yStart, 0.0, this.xStart / var20, (this.yStart + (int)this.scrollAmount) / var20);
        var18.end();
        int var21 = this.width / 2 - 92 - 16;
        int var22 = this.yStart + 4 - (int)this.scrollAmount;
        if (this.renderHeader) {
            this.renderHeader(var21, var22, var18);
        }

        for (int var24 = 0; var24 < var4; var24++) {
            int var27 = var22 + var24 * this.entryHeight + this.headerHeight;
            int var14 = this.entryHeight - 4;
            if (var27 <= this.yEnd && var27 + var14 >= this.yStart) {
                if (this.renderSelection && this.m_09495885(var24)) {
                    int var15 = this.width / 2 - 110;
                    int var16 = this.width / 2 + 110;
                    GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GlStateManager.disableTexture();
                    var19.begin();
                    var19.color(0);
                    var19.vertex(var15, var27 + var14 + 2, 0.0, 0.0, 1.0);
                    var19.vertex(var16, var27 + var14 + 2, 0.0, 1.0, 1.0);
                    var19.vertex(var16, var27 - 2, 0.0, 1.0, 0.0);
                    var19.vertex(var15, var27 - 2, 0.0, 0.0, 0.0);
                    var18.end();
                    GlStateManager.enableTexture();
                }

                if (this.renderSelection && this.m_09550648(var24)) {
                    int var31 = this.width / 2 - 110;
                    int var33 = this.width / 2 + 110;
                    GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GlStateManager.disableTexture();
                    var19.begin();
                    var19.color(8421504);
                    var19.vertex(var31, var27 + var14 + 2, 0.0, 0.0, 1.0);
                    var19.vertex(var33, var27 + var14 + 2, 0.0, 1.0, 1.0);
                    var19.vertex(var33, var27 - 2, 0.0, 1.0, 0.0);
                    var19.vertex(var31, var27 - 2, 0.0, 0.0, 0.0);
                    var19.color(0);
                    var19.vertex(var31 + 1, var27 + var14 + 1, 0.0, 0.0, 1.0);
                    var19.vertex(var33 - 1, var27 + var14 + 1, 0.0, 1.0, 1.0);
                    var19.vertex(var33 - 1, var27 - 1, 0.0, 1.0, 0.0);
                    var19.vertex(var31 + 1, var27 - 1, 0.0, 0.0, 0.0);
                    var18.end();
                    GlStateManager.enableTexture();
                }

                this.m_50169803(var24, var21, var27, var14, var18);
            }
        }

        GlStateManager.disableDepthTest();
        byte var25 = 4;
        this.method_11015(0, this.yStart, 255, 255);
        this.method_11015(this.yEnd, this.height, 255, 255);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.disableAlphaTest();
        GlStateManager.shadeModel(7425);
        GlStateManager.disableTexture();
        var19.begin();
        var19.color(0, 0);
        var19.vertex(this.xStart, this.yStart + var25, 0.0, 0.0, 1.0);
        var19.vertex(this.xEnd, this.yStart + var25, 0.0, 1.0, 1.0);
        var19.color(0, 255);
        var19.vertex(this.xEnd, this.yStart, 0.0, 1.0, 0.0);
        var19.vertex(this.xStart, this.yStart, 0.0, 0.0, 0.0);
        var18.end();
        var19.begin();
        var19.color(0, 255);
        var19.vertex(this.xStart, this.yEnd, 0.0, 0.0, 1.0);
        var19.vertex(this.xEnd, this.yEnd, 0.0, 1.0, 1.0);
        var19.color(0, 0);
        var19.vertex(this.xEnd, this.yEnd - var25, 0.0, 1.0, 0.0);
        var19.vertex(this.xStart, this.yEnd - var25, 0.0, 0.0, 0.0);
        var18.end();
        int var28 = this.getMaxScroll();
        if (var28 > 0) {
            int var29 = (this.yEnd - this.yStart) * (this.yEnd - this.yStart) / this.getListSize();
            var29 = MathHelper.clamp(var29, 32, this.yEnd - this.yStart - 8);
            int var32 = (int)this.scrollAmount * (this.yEnd - this.yStart - var29) / var28 + this.yStart;
            if (var32 < this.yStart) {
                var32 = this.yStart;
            }

            var19.begin();
            var19.color(0, 255);
            var19.vertex(var5, this.yEnd, 0.0, 0.0, 1.0);
            var19.vertex(var6, this.yEnd, 0.0, 1.0, 1.0);
            var19.vertex(var6, this.yStart, 0.0, 1.0, 0.0);
            var19.vertex(var5, this.yStart, 0.0, 0.0, 0.0);
            var18.end();
            var19.begin();
            var19.color(8421504, 255);
            var19.vertex(var5, var32 + var29, 0.0, 0.0, 1.0);
            var19.vertex(var6, var32 + var29, 0.0, 1.0, 1.0);
            var19.vertex(var6, var32, 0.0, 1.0, 0.0);
            var19.vertex(var5, var32, 0.0, 0.0, 0.0);
            var18.end();
            var19.begin();
            var19.color(12632256, 255);
            var19.vertex(var5, var32 + var29 - 1, 0.0, 0.0, 1.0);
            var19.vertex(var6 - 1, var32 + var29 - 1, 0.0, 1.0, 1.0);
            var19.vertex(var6 - 1, var32, 0.0, 1.0, 0.0);
            var19.vertex(var5, var32, 0.0, 0.0, 0.0);
            var18.end();
        }

        this.method_11014(var1, var2);
        GlStateManager.enableTexture();
        GlStateManager.shadeModel(7424);
        GlStateManager.enableAlphaTest();
        GlStateManager.disableBlend();
    }

    protected int getScrollbarPosition() {
        return this.width / 2 + 124;
    }

    private void method_11015(int var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.getInstance();
        BufferBuilder var6 = var5.getBuffer();
        this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var7 = 32.0F;
        var6.begin();
        var6.color(4210752, var4);
        var6.vertex(0.0, var2, 0.0, 0.0, var2 / var7);
        var6.vertex(this.width, var2, 0.0, this.width / var7, var2 / var7);
        var6.color(4210752, var3);
        var6.vertex(this.width, var1, 0.0, this.width / var7, var1 / var7);
        var6.vertex(0.0, var1, 0.0, 0.0, var1 / var7);
        var5.end();
    }
}

