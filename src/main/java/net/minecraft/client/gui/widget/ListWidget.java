package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.render.Tessellator;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class ListWidget {
    private final MinecraftClient client;
    private int field_1247;
    private int height;
    protected int yStart;
    protected int yEnd;
    private int xEnd;
    private int field_1250;
    protected final int entryHeight;
    private int homeButtonId;
    private int endButtonId;
    protected int lastMouseX;
    protected int lastMouseY;
    private float field_1253 = -2.0F;
    private float scrollSpeed;
    private float scrollAmount;
    private int selectedEntry = -1;
    private long time;
    private boolean field_1258 = true;
    private boolean renderHeader;
    private int headerHeight;

    public ListWidget(MinecraftClient var1, int var2, int var3, int var4, int var5, int var6) {
        this.client = var1;
        this.field_1247 = var2;
        this.height = var3;
        this.yStart = var4;
        this.yEnd = var5;
        this.entryHeight = var6;
        this.field_1250 = 0;
        this.xEnd = var2;
    }

    public void updateBounds(int var1, int var2, int var3, int var4) {
        this.field_1247 = var1;
        this.height = var2;
        this.yStart = var3;
        this.yEnd = var4;
        this.field_1250 = 0;
        this.xEnd = var1;
    }

    public void setRenderSelection(boolean var1) {
        this.field_1258 = var1;
    }

    protected void setHeader(boolean var1, int var2) {
        this.renderHeader = var1;
        this.headerHeight = var2;
        if (!var1) {
            this.headerHeight = 0;
        }
    }

    protected abstract int getEntryCount();

    protected abstract void method_1057(int i, boolean bl);

    protected abstract boolean isEntrySelected(int index);

    protected int getMaxPosition() {
        return this.getEntryCount() * this.entryHeight + this.headerHeight;
    }

    protected abstract void renderBackground();

    protected abstract void method_1055(int i, int j, int k, int l, Tessellator tessellator);

    protected void renderHeader(int var1, int var2, Tessellator var3) {
    }

    protected void clickedHeader(int var1, int var2) {
    }

    protected void renderDecorations(int var1, int var2) {
    }

    public int getEntryAt(int var1, int var2) {
        int var3 = this.field_1247 / 2 - 110;
        int var4 = this.field_1247 / 2 + 110;
        int var5 = var2 - this.yStart - this.headerHeight + (int)this.scrollAmount - 4;
        int var6 = var5 / this.entryHeight;
        return var1 >= var3 && var1 <= var4 && var6 >= 0 && var5 >= 0 && var6 < this.getEntryCount() ? var6 : -1;
    }

    public void setButtonIds(int var1, int var2) {
        this.homeButtonId = var1;
        this.endButtonId = var2;
    }

    private void capYPosition() {
        int var1 = this.getMaxScroll();
        if (var1 < 0) {
            var1 /= 2;
        }

        if (this.scrollAmount < 0.0F) {
            this.scrollAmount = 0.0F;
        }

        if (this.scrollAmount > var1) {
            this.scrollAmount = var1;
        }
    }

    public int getMaxScroll() {
        return this.getMaxPosition() - (this.yEnd - this.yStart - 4);
    }

    public void scroll(int var1) {
        this.scrollAmount += var1;
        this.capYPosition();
        this.field_1253 = -2.0F;
    }

    public void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == this.homeButtonId) {
                this.scrollAmount = this.scrollAmount - this.entryHeight * 2 / 3;
                this.field_1253 = -2.0F;
                this.capYPosition();
            } else if (var1.id == this.endButtonId) {
                this.scrollAmount = this.scrollAmount + this.entryHeight * 2 / 3;
                this.field_1253 = -2.0F;
                this.capYPosition();
            }
        }
    }

    public void render(int var1, int var2, float var3) {
        this.lastMouseX = var1;
        this.lastMouseY = var2;
        this.renderBackground();
        int var4 = this.getEntryCount();
        int var5 = this.getScrollbarPosition();
        int var6 = var5 + 6;
        if (Mouse.isButtonDown(0)) {
            if (this.field_1253 == -1.0F) {
                boolean var16 = true;
                if (var2 >= this.yStart && var2 <= this.yEnd) {
                    int var8 = this.field_1247 / 2 - 110;
                    int var9 = this.field_1247 / 2 + 110;
                    int var10 = var2 - this.yStart - this.headerHeight + (int)this.scrollAmount - 4;
                    int var11 = var10 / this.entryHeight;
                    if (var1 >= var8 && var1 <= var9 && var11 >= 0 && var10 >= 0 && var11 < var4) {
                        boolean var12 = var11 == this.selectedEntry && MinecraftClient.getTime() - this.time < 250L;
                        this.method_1057(var11, var12);
                        this.selectedEntry = var11;
                        this.time = MinecraftClient.getTime();
                    } else if (var1 >= var8 && var1 <= var9 && var10 < 0) {
                        this.clickedHeader(var1 - var8, var2 - this.yStart + (int)this.scrollAmount - 4);
                        var16 = false;
                    }

                    if (var1 >= var5 && var1 <= var6) {
                        this.scrollSpeed = -1.0F;
                        int var23 = this.getMaxScroll();
                        if (var23 < 1) {
                            var23 = 1;
                        }

                        int var13 = (int)((float)((this.yEnd - this.yStart) * (this.yEnd - this.yStart)) / this.getMaxPosition());
                        if (var13 < 32) {
                            var13 = 32;
                        }

                        if (var13 > this.yEnd - this.yStart - 8) {
                            var13 = this.yEnd - this.yStart - 8;
                        }

                        this.scrollSpeed = this.scrollSpeed / ((float)(this.yEnd - this.yStart - var13) / var23);
                    } else {
                        this.scrollSpeed = 1.0F;
                    }

                    if (var16) {
                        this.field_1253 = var2;
                    } else {
                        this.field_1253 = -2.0F;
                    }
                } else {
                    this.field_1253 = -2.0F;
                }
            } else if (this.field_1253 >= 0.0F) {
                this.scrollAmount = this.scrollAmount - (var2 - this.field_1253) * this.scrollSpeed;
                this.field_1253 = var2;
            }
        } else {
            while (!this.client.options.touchscreen && Mouse.next()) {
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

            this.field_1253 = -1.0F;
        }

        this.capYPosition();
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        Tessellator var17 = Tessellator.INSTANCE;
        this.client.getTextureManager().bindTexture(DrawableHelper.OPTIONS_BACKGROUND_TEXTURE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var18 = 32.0F;
        var17.begin();
        var17.color(2105376);
        var17.vertex(this.field_1250, this.yEnd, 0.0, this.field_1250 / var18, (this.yEnd + (int)this.scrollAmount) / var18);
        var17.vertex(this.xEnd, this.yEnd, 0.0, this.xEnd / var18, (this.yEnd + (int)this.scrollAmount) / var18);
        var17.vertex(this.xEnd, this.yStart, 0.0, this.xEnd / var18, (this.yStart + (int)this.scrollAmount) / var18);
        var17.vertex(this.field_1250, this.yStart, 0.0, this.field_1250 / var18, (this.yStart + (int)this.scrollAmount) / var18);
        var17.end();
        int var19 = this.field_1247 / 2 - 92 - 16;
        int var20 = this.yStart + 4 - (int)this.scrollAmount;
        if (this.renderHeader) {
            this.renderHeader(var19, var20, var17);
        }

        for (int var21 = 0; var21 < var4; var21++) {
            int var24 = var20 + var21 * this.entryHeight + this.headerHeight;
            int var26 = this.entryHeight - 4;
            if (var24 <= this.yEnd && var24 + var26 >= this.yStart) {
                if (this.field_1258 && this.isEntrySelected(var21)) {
                    int var14 = this.field_1247 / 2 - 110;
                    int var15 = this.field_1247 / 2 + 110;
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

                this.method_1055(var21, var19, var24, var26, var17);
            }
        }

        GL11.glDisable(2929);
        byte var22 = 4;
        this.renderHoleBackground(0, this.yStart, 255, 255);
        this.renderHoleBackground(this.yEnd, this.height, 255, 255);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glDisable(3008);
        GL11.glShadeModel(7425);
        GL11.glDisable(3553);
        var17.begin();
        var17.color(0, 0);
        var17.vertex(this.field_1250, this.yStart + var22, 0.0, 0.0, 1.0);
        var17.vertex(this.xEnd, this.yStart + var22, 0.0, 1.0, 1.0);
        var17.color(0, 255);
        var17.vertex(this.xEnd, this.yStart, 0.0, 1.0, 0.0);
        var17.vertex(this.field_1250, this.yStart, 0.0, 0.0, 0.0);
        var17.end();
        var17.begin();
        var17.color(0, 255);
        var17.vertex(this.field_1250, this.yEnd, 0.0, 0.0, 1.0);
        var17.vertex(this.xEnd, this.yEnd, 0.0, 1.0, 1.0);
        var17.color(0, 0);
        var17.vertex(this.xEnd, this.yEnd - var22, 0.0, 1.0, 0.0);
        var17.vertex(this.field_1250, this.yEnd - var22, 0.0, 0.0, 0.0);
        var17.end();
        int var25 = this.getMaxScroll();
        if (var25 > 0) {
            int var27 = (this.yEnd - this.yStart) * (this.yEnd - this.yStart) / this.getMaxPosition();
            if (var27 < 32) {
                var27 = 32;
            }

            if (var27 > this.yEnd - this.yStart - 8) {
                var27 = this.yEnd - this.yStart - 8;
            }

            int var28 = (int)this.scrollAmount * (this.yEnd - this.yStart - var27) / var25 + this.yStart;
            if (var28 < this.yStart) {
                var28 = this.yStart;
            }

            var17.begin();
            var17.color(0, 255);
            var17.vertex(var5, this.yEnd, 0.0, 0.0, 1.0);
            var17.vertex(var6, this.yEnd, 0.0, 1.0, 1.0);
            var17.vertex(var6, this.yStart, 0.0, 1.0, 0.0);
            var17.vertex(var5, this.yStart, 0.0, 0.0, 0.0);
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

        this.renderDecorations(var1, var2);
        GL11.glEnable(3553);
        GL11.glShadeModel(7424);
        GL11.glEnable(3008);
        GL11.glDisable(3042);
    }

    protected int getScrollbarPosition() {
        return this.field_1247 / 2 + 124;
    }

    private void renderHoleBackground(int var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        this.client.getTextureManager().bindTexture(DrawableHelper.OPTIONS_BACKGROUND_TEXTURE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var6 = 32.0F;
        var5.begin();
        var5.color(4210752, var4);
        var5.vertex(0.0, var2, 0.0, 0.0, var2 / var6);
        var5.vertex(this.field_1247, var2, 0.0, this.field_1247 / var6, var2 / var6);
        var5.color(4210752, var3);
        var5.vertex(this.field_1247, var1, 0.0, this.field_1247 / var6, var1 / var6);
        var5.vertex(0.0, var1, 0.0, 0.0, var1 / var6);
        var5.end();
    }
}

