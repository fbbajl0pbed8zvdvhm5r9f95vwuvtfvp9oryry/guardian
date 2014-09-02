package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
public abstract class ListWidget {
    protected final MinecraftClient client;
    protected int width;
    protected int height;
    protected int yStart;
    protected int yEnd;
    protected int xEnd;
    protected int xStart;
    protected final int entryHeight;
    private int homeButtonId;
    private int endButtonId;
    protected int lastMouseX;
    protected int lastMouseY;
    protected boolean centerListVertically = true;
    protected float field_10407 = -2.0F;
    protected float scrollSpeed;
    protected float scrollAmount;
    protected int selectedEntry = -1;
    protected long time;
    protected boolean visible = true;
    protected boolean renderSelection = true;
    protected boolean renderHeader;
    protected int headerHeight;
    private boolean dragging = true;

    public ListWidget(MinecraftClient var1, int var2, int var3, int var4, int var5, int var6) {
        this.client = var1;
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

    public void setRenderSelection(boolean var1) {
        this.renderSelection = var1;
    }

    protected void setHeader(boolean var1, int var2) {
        this.renderHeader = var1;
        this.headerHeight = var2;
        if (!var1) {
            this.headerHeight = 0;
        }
    }

    protected abstract int getEntryCount();

    protected abstract void selectEntry(int index, boolean doubleClick, int lastMouseX, int lastMouseY);

    protected abstract boolean isEntrySelected(int index);

    protected int getMaxPosition() {
        return this.getEntryCount() * this.entryHeight + this.headerHeight;
    }

    protected abstract void renderBackground();

    protected void updateItemPosition(int var1, int var2, int var3) {
    }

    protected abstract void renderEntry(int index, int x, int y, int rowHeight, int mouseX, int mouseY);

    protected void renderHeader(int var1, int var2, Tessellator var3) {
    }

    protected void clickedHeader(int var1, int var2) {
    }

    protected void renderDecorations(int var1, int var2) {
    }

    public int getEntryAt(int var1, int var2) {
        int var3 = this.xStart + this.width / 2 - this.getRowWidth() / 2;
        int var4 = this.xStart + this.width / 2 + this.getRowWidth() / 2;
        int var5 = var2 - this.yStart - this.headerHeight + (int)this.scrollAmount - 4;
        int var6 = var5 / this.entryHeight;
        return var1 < this.getScrollbarPosition() && var1 >= var3 && var1 <= var4 && var6 >= 0 && var5 >= 0 && var6 < this.getEntryCount() ? var6 : -1;
    }

    public void setButtonIds(int var1, int var2) {
        this.homeButtonId = var1;
        this.endButtonId = var2;
    }

    protected void capYPosition() {
        int var1 = this.getMaxScroll();
        if (var1 < 0) {
            var1 /= 2;
        }

        if (!this.centerListVertically && var1 < 0) {
            var1 = 0;
        }

        this.scrollAmount = MathHelper.clamp(this.scrollAmount, 0.0F, var1);
    }

    public int getMaxScroll() {
        return Math.max(0, this.getMaxPosition() - (this.yEnd - this.yStart - 4));
    }

    public int getScrollAmount() {
        return (int)this.scrollAmount;
    }

    public boolean isMouseInList(int var1) {
        return var1 >= this.yStart && var1 <= this.yEnd && this.lastMouseX >= this.xStart && this.lastMouseX <= this.xEnd;
    }

    public void scroll(int var1) {
        this.scrollAmount += var1;
        this.capYPosition();
        this.field_10407 = -2.0F;
    }

    public void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == this.homeButtonId) {
                this.scrollAmount = this.scrollAmount - this.entryHeight * 2 / 3;
                this.field_10407 = -2.0F;
                this.capYPosition();
            } else if (var1.id == this.endButtonId) {
                this.scrollAmount = this.scrollAmount + this.entryHeight * 2 / 3;
                this.field_10407 = -2.0F;
                this.capYPosition();
            }
        }
    }

    public void render(int var1, int var2, float var3) {
        if (this.visible) {
            this.lastMouseX = var1;
            this.lastMouseY = var2;
            this.renderBackground();
            int var4 = this.getScrollbarPosition();
            int var5 = var4 + 6;
            this.capYPosition();
            GlStateManager.disableLighting();
            GlStateManager.disableFog();
            Tessellator var6 = Tessellator.getInstance();
            BufferBuilder var7 = var6.getBuffer();
            this.client.getTextureManager().bindTexture(DrawableHelper.OPTIONS_BACKGROUND_TEXTURE);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            float var8 = 32.0F;
            var7.method_21806();
            var7.method_21807(2105376);
            var7.method_9728(this.xStart, this.yEnd, 0.0, this.xStart / var8, (this.yEnd + (int)this.scrollAmount) / var8);
            var7.method_9728(this.xEnd, this.yEnd, 0.0, this.xEnd / var8, (this.yEnd + (int)this.scrollAmount) / var8);
            var7.method_9728(this.xEnd, this.yStart, 0.0, this.xEnd / var8, (this.yStart + (int)this.scrollAmount) / var8);
            var7.method_9728(this.xStart, this.yStart, 0.0, this.xStart / var8, (this.yStart + (int)this.scrollAmount) / var8);
            var6.method_9927();
            int var9 = this.xStart + this.width / 2 - this.getRowWidth() / 2 + 2;
            int var10 = this.yStart + 4 - (int)this.scrollAmount;
            if (this.renderHeader) {
                this.renderHeader(var9, var10, var6);
            }

            this.renderList(var9, var10, var1, var2);
            GlStateManager.disableDepthTest();
            byte var11 = 4;
            this.renderHoleBackground(0, this.yStart, 255, 255);
            this.renderHoleBackground(this.yEnd, this.height, 255, 255);
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 0, 1);
            GlStateManager.disableAlphaTest();
            GlStateManager.shadeModel(7425);
            GlStateManager.disableTexture();
            var7.method_21806();
            var7.method_21800(0, 0);
            var7.method_9728(this.xStart, this.yStart + var11, 0.0, 0.0, 1.0);
            var7.method_9728(this.xEnd, this.yStart + var11, 0.0, 1.0, 1.0);
            var7.method_21800(0, 255);
            var7.method_9728(this.xEnd, this.yStart, 0.0, 1.0, 0.0);
            var7.method_9728(this.xStart, this.yStart, 0.0, 0.0, 0.0);
            var6.method_9927();
            var7.method_21806();
            var7.method_21800(0, 255);
            var7.method_9728(this.xStart, this.yEnd, 0.0, 0.0, 1.0);
            var7.method_9728(this.xEnd, this.yEnd, 0.0, 1.0, 1.0);
            var7.method_21800(0, 0);
            var7.method_9728(this.xEnd, this.yEnd - var11, 0.0, 1.0, 0.0);
            var7.method_9728(this.xStart, this.yEnd - var11, 0.0, 0.0, 0.0);
            var6.method_9927();
            int var12 = this.getMaxScroll();
            if (var12 > 0) {
                int var13 = (this.yEnd - this.yStart) * (this.yEnd - this.yStart) / this.getMaxPosition();
                var13 = MathHelper.clamp(var13, 32, this.yEnd - this.yStart - 8);
                int var14 = (int)this.scrollAmount * (this.yEnd - this.yStart - var13) / var12 + this.yStart;
                if (var14 < this.yStart) {
                    var14 = this.yStart;
                }

                var7.method_21806();
                var7.method_21800(0, 255);
                var7.method_9728(var4, this.yEnd, 0.0, 0.0, 1.0);
                var7.method_9728(var5, this.yEnd, 0.0, 1.0, 1.0);
                var7.method_9728(var5, this.yStart, 0.0, 1.0, 0.0);
                var7.method_9728(var4, this.yStart, 0.0, 0.0, 0.0);
                var6.method_9927();
                var7.method_21806();
                var7.method_21800(8421504, 255);
                var7.method_9728(var4, var14 + var13, 0.0, 0.0, 1.0);
                var7.method_9728(var5, var14 + var13, 0.0, 1.0, 1.0);
                var7.method_9728(var5, var14, 0.0, 1.0, 0.0);
                var7.method_9728(var4, var14, 0.0, 0.0, 0.0);
                var6.method_9927();
                var7.method_21806();
                var7.method_21800(12632256, 255);
                var7.method_9728(var4, var14 + var13 - 1, 0.0, 0.0, 1.0);
                var7.method_9728(var5 - 1, var14 + var13 - 1, 0.0, 1.0, 1.0);
                var7.method_9728(var5 - 1, var14, 0.0, 1.0, 0.0);
                var7.method_9728(var4, var14, 0.0, 0.0, 0.0);
                var6.method_9927();
            }

            this.renderDecorations(var1, var2);
            GlStateManager.enableTexture();
            GlStateManager.shadeModel(7424);
            GlStateManager.enableAlphaTest();
            GlStateManager.disableBlend();
        }
    }

    public void handleMouse() {
        if (this.isMouseInList(this.lastMouseY)) {
            if (!Mouse.isButtonDown(0) || !this.isDragging()) {
                this.field_10407 = -1.0F;
            } else if (this.field_10407 == -1.0F) {
                boolean var1 = true;
                if (this.lastMouseY >= this.yStart && this.lastMouseY <= this.yEnd) {
                    int var2 = this.width / 2 - this.getRowWidth() / 2;
                    int var3 = this.width / 2 + this.getRowWidth() / 2;
                    int var4 = this.lastMouseY - this.yStart - this.headerHeight + (int)this.scrollAmount - 4;
                    int var5 = var4 / this.entryHeight;
                    if (this.lastMouseX >= var2 && this.lastMouseX <= var3 && var5 >= 0 && var4 >= 0 && var5 < this.getEntryCount()) {
                        boolean var6 = var5 == this.selectedEntry && MinecraftClient.getTime() - this.time < 250L;
                        this.selectEntry(var5, var6, this.lastMouseX, this.lastMouseY);
                        this.selectedEntry = var5;
                        this.time = MinecraftClient.getTime();
                    } else if (this.lastMouseX >= var2 && this.lastMouseX <= var3 && var4 < 0) {
                        this.clickedHeader(this.lastMouseX - var2, this.lastMouseY - this.yStart + (int)this.scrollAmount - 4);
                        var1 = false;
                    }

                    int var11 = this.getScrollbarPosition();
                    int var7 = var11 + 6;
                    if (this.lastMouseX >= var11 && this.lastMouseX <= var7) {
                        this.scrollSpeed = -1.0F;
                        int var8 = this.getMaxScroll();
                        if (var8 < 1) {
                            var8 = 1;
                        }

                        int var9 = (int)((float)((this.yEnd - this.yStart) * (this.yEnd - this.yStart)) / this.getMaxPosition());
                        var9 = MathHelper.clamp(var9, 32, this.yEnd - this.yStart - 8);
                        this.scrollSpeed = this.scrollSpeed / ((float)(this.yEnd - this.yStart - var9) / var8);
                    } else {
                        this.scrollSpeed = 1.0F;
                    }

                    if (var1) {
                        this.field_10407 = this.lastMouseY;
                    } else {
                        this.field_10407 = -2.0F;
                    }
                } else {
                    this.field_10407 = -2.0F;
                }
            } else if (this.field_10407 >= 0.0F) {
                this.scrollAmount = this.scrollAmount - (this.lastMouseY - this.field_10407) * this.scrollSpeed;
                this.field_10407 = this.lastMouseY;
            }

            int var10 = Mouse.getEventDWheel();
            if (var10 != 0) {
                if (var10 > 0) {
                    var10 = -1;
                } else if (var10 < 0) {
                    var10 = 1;
                }

                this.scrollAmount = this.scrollAmount + var10 * this.entryHeight / 2;
            }
        }
    }

    public void setDragging(boolean var1) {
        this.dragging = var1;
    }

    public boolean isDragging() {
        return this.dragging;
    }

    public int getRowWidth() {
        return 220;
    }

    protected void renderList(int var1, int var2, int var3, int var4) {
        int var5 = this.getEntryCount();
        Tessellator var6 = Tessellator.getInstance();
        BufferBuilder var7 = var6.getBuffer();

        for (int var8 = 0; var8 < var5; var8++) {
            int var9 = var2 + var8 * this.entryHeight + this.headerHeight;
            int var10 = this.entryHeight - 4;
            if (var9 > this.yEnd || var9 + var10 < this.yStart) {
                this.updateItemPosition(var8, var1, var9);
            }

            if (this.renderSelection && this.isEntrySelected(var8)) {
                int var11 = this.xStart + (this.width / 2 - this.getRowWidth() / 2);
                int var12 = this.xStart + this.width / 2 + this.getRowWidth() / 2;
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.disableTexture();
                var7.method_21806();
                var7.method_21807(8421504);
                var7.method_9728(var11, var9 + var10 + 2, 0.0, 0.0, 1.0);
                var7.method_9728(var12, var9 + var10 + 2, 0.0, 1.0, 1.0);
                var7.method_9728(var12, var9 - 2, 0.0, 1.0, 0.0);
                var7.method_9728(var11, var9 - 2, 0.0, 0.0, 0.0);
                var7.method_21807(0);
                var7.method_9728(var11 + 1, var9 + var10 + 1, 0.0, 0.0, 1.0);
                var7.method_9728(var12 - 1, var9 + var10 + 1, 0.0, 1.0, 1.0);
                var7.method_9728(var12 - 1, var9 - 1, 0.0, 1.0, 0.0);
                var7.method_9728(var11 + 1, var9 - 1, 0.0, 0.0, 0.0);
                var6.method_9927();
                GlStateManager.enableTexture();
            }

            this.renderEntry(var8, var1, var9, var10, var3, var4);
        }
    }

    protected int getScrollbarPosition() {
        return this.width / 2 + 124;
    }

    protected void renderHoleBackground(int var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.getInstance();
        BufferBuilder var6 = var5.getBuffer();
        this.client.getTextureManager().bindTexture(DrawableHelper.OPTIONS_BACKGROUND_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        float var7 = 32.0F;
        var6.method_21806();
        var6.method_21800(4210752, var4);
        var6.method_9728(this.xStart, var2, 0.0, 0.0, var2 / var7);
        var6.method_9728(this.xStart + this.width, var2, 0.0, this.width / var7, var2 / var7);
        var6.method_21800(4210752, var3);
        var6.method_9728(this.xStart + this.width, var1, 0.0, this.width / var7, var1 / var7);
        var6.method_9728(this.xStart, var1, 0.0, 0.0, var1 / var7);
        var5.method_9927();
    }

    public void setXPos(int var1) {
        this.xStart = var1;
        this.xEnd = var1 + this.width;
    }

    public int getItemHeight() {
        return this.entryHeight;
    }
}

