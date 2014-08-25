package net.minecraft.client.gui.widget;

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
public abstract class ListWidget {
    protected final Minecraft minecraft;
    protected int width;
    protected int height;
    protected int minY;
    protected int maxY;
    protected int maxX;
    protected int minX;
    protected final int entryHeight;
    private int upButtonId;
    private int downButtonId;
    protected int mouseX;
    protected int mouseY;
    protected boolean centerAlongY = true;
    protected float mouseYStart = -2.0F;
    protected float scrollSpeedMultiplier;
    protected float scrollAmount;
    protected int pos = -1;
    protected long time;
    protected boolean visible = true;
    protected boolean renderSelectionHighlight = true;
    protected boolean renderHeader;
    protected int headerHeight;
    private boolean scrolling = true;

    public ListWidget(Minecraft var1, int var2, int var3, int var4, int var5, int var6) {
        this.minecraft = var1;
        this.width = var2;
        this.height = var3;
        this.minY = var4;
        this.maxY = var5;
        this.entryHeight = var6;
        this.minX = 0;
        this.maxX = var2;
    }

    public void setBounds(int var1, int var2, int var3, int var4) {
        this.width = var1;
        this.height = var2;
        this.minY = var3;
        this.maxY = var4;
        this.minX = 0;
        this.maxX = var1;
    }

    public void setRenderSelectionHighlight(boolean var1) {
        this.renderSelectionHighlight = var1;
    }

    protected void setHeader(boolean var1, int var2) {
        this.renderHeader = var1;
        this.headerHeight = var2;
        if (!var1) {
            this.headerHeight = 0;
        }
    }

    protected abstract int size();

    protected abstract void entryClicked(int i, boolean bl, int j, int k);

    protected abstract boolean isEntrySelected(int i);

    protected int getHeight() {
        return this.size() * this.entryHeight + this.headerHeight;
    }

    protected abstract void renderBackground();

    protected void renderEntryOutOfBounds(int var1, int var2, int var3) {
    }

    protected abstract void renderEntry(int i, int j, int k, int l, int m, int n);

    protected void renderHeader(int var1, int var2, Tesselator var3) {
    }

    protected void headerClicked(int var1, int var2) {
    }

    protected void renderDecorations(int var1, int var2) {
    }

    public int getEntryAt(int var1, int var2) {
        int var3 = this.minX + this.width / 2 - this.getRowWidth() / 2;
        int var4 = this.minX + this.width / 2 + this.getRowWidth() / 2;
        int var5 = var2 - this.minY - this.headerHeight + (int)this.scrollAmount - 4;
        int var6 = var5 / this.entryHeight;
        return var1 < this.getScrollbarPosition() && var1 >= var3 && var1 <= var4 && var6 >= 0 && var5 >= 0 && var6 < this.size() ? var6 : -1;
    }

    public void setScrollButtonIds(int var1, int var2) {
        this.upButtonId = var1;
        this.downButtonId = var2;
    }

    protected void capScrolling() {
        int var1 = this.getMaxScroll();
        if (var1 < 0) {
            var1 /= 2;
        }

        if (!this.centerAlongY && var1 < 0) {
            var1 = 0;
        }

        this.scrollAmount = MathHelper.clamp(this.scrollAmount, 0.0F, var1);
    }

    public int getMaxScroll() {
        return Math.max(0, this.getHeight() - (this.maxY - this.minY - 4));
    }

    public int getScrollAmount() {
        return (int)this.scrollAmount;
    }

    public boolean isMouseInList(int var1) {
        return var1 >= this.minY && var1 <= this.maxY && this.mouseX >= this.minX && this.mouseX <= this.maxX;
    }

    public void scroll(int var1) {
        this.scrollAmount += var1;
        this.capScrolling();
        this.mouseYStart = -2.0F;
    }

    public void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == this.upButtonId) {
                this.scrollAmount = this.scrollAmount - this.entryHeight * 2 / 3;
                this.mouseYStart = -2.0F;
                this.capScrolling();
            } else if (var1.id == this.downButtonId) {
                this.scrollAmount = this.scrollAmount + this.entryHeight * 2 / 3;
                this.mouseYStart = -2.0F;
                this.capScrolling();
            }
        }
    }

    public void render(int var1, int var2, float var3) {
        if (this.visible) {
            this.mouseX = var1;
            this.mouseY = var2;
            this.renderBackground();
            int var4 = this.getScrollbarPosition();
            int var5 = var4 + 6;
            this.capScrolling();
            GlStateManager.disableLighting();
            GlStateManager.disableFog();
            Tesselator var6 = Tesselator.getInstance();
            BufferBuilder var7 = var6.getBuffer();
            this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            float var8 = 32.0F;
            var7.begin();
            var7.color(2105376);
            var7.vertex(this.minX, this.maxY, 0.0, this.minX / var8, (this.maxY + (int)this.scrollAmount) / var8);
            var7.vertex(this.maxX, this.maxY, 0.0, this.maxX / var8, (this.maxY + (int)this.scrollAmount) / var8);
            var7.vertex(this.maxX, this.minY, 0.0, this.maxX / var8, (this.minY + (int)this.scrollAmount) / var8);
            var7.vertex(this.minX, this.minY, 0.0, this.minX / var8, (this.minY + (int)this.scrollAmount) / var8);
            var6.end();
            int var9 = this.minX + this.width / 2 - this.getRowWidth() / 2 + 2;
            int var10 = this.minY + 4 - (int)this.scrollAmount;
            if (this.renderHeader) {
                this.renderHeader(var9, var10, var6);
            }

            this.renderList(var9, var10, var1, var2);
            GlStateManager.disableDepthTest();
            byte var11 = 4;
            this.renderHoleBackground(0, this.minY, 255, 255);
            this.renderHoleBackground(this.maxY, this.height, 255, 255);
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 0, 1);
            GlStateManager.disableAlphaTest();
            GlStateManager.shadeModel(7425);
            GlStateManager.disableTexture();
            var7.begin();
            var7.color(0, 0);
            var7.vertex(this.minX, this.minY + var11, 0.0, 0.0, 1.0);
            var7.vertex(this.maxX, this.minY + var11, 0.0, 1.0, 1.0);
            var7.color(0, 255);
            var7.vertex(this.maxX, this.minY, 0.0, 1.0, 0.0);
            var7.vertex(this.minX, this.minY, 0.0, 0.0, 0.0);
            var6.end();
            var7.begin();
            var7.color(0, 255);
            var7.vertex(this.minX, this.maxY, 0.0, 0.0, 1.0);
            var7.vertex(this.maxX, this.maxY, 0.0, 1.0, 1.0);
            var7.color(0, 0);
            var7.vertex(this.maxX, this.maxY - var11, 0.0, 1.0, 0.0);
            var7.vertex(this.minX, this.maxY - var11, 0.0, 0.0, 0.0);
            var6.end();
            int var12 = this.getMaxScroll();
            if (var12 > 0) {
                int var13 = (this.maxY - this.minY) * (this.maxY - this.minY) / this.getHeight();
                var13 = MathHelper.clamp(var13, 32, this.maxY - this.minY - 8);
                int var14 = (int)this.scrollAmount * (this.maxY - this.minY - var13) / var12 + this.minY;
                if (var14 < this.minY) {
                    var14 = this.minY;
                }

                var7.begin();
                var7.color(0, 255);
                var7.vertex(var4, this.maxY, 0.0, 0.0, 1.0);
                var7.vertex(var5, this.maxY, 0.0, 1.0, 1.0);
                var7.vertex(var5, this.minY, 0.0, 1.0, 0.0);
                var7.vertex(var4, this.minY, 0.0, 0.0, 0.0);
                var6.end();
                var7.begin();
                var7.color(8421504, 255);
                var7.vertex(var4, var14 + var13, 0.0, 0.0, 1.0);
                var7.vertex(var5, var14 + var13, 0.0, 1.0, 1.0);
                var7.vertex(var5, var14, 0.0, 1.0, 0.0);
                var7.vertex(var4, var14, 0.0, 0.0, 0.0);
                var6.end();
                var7.begin();
                var7.color(12632256, 255);
                var7.vertex(var4, var14 + var13 - 1, 0.0, 0.0, 1.0);
                var7.vertex(var5 - 1, var14 + var13 - 1, 0.0, 1.0, 1.0);
                var7.vertex(var5 - 1, var14, 0.0, 1.0, 0.0);
                var7.vertex(var4, var14, 0.0, 0.0, 0.0);
                var6.end();
            }

            this.renderDecorations(var1, var2);
            GlStateManager.enableTexture();
            GlStateManager.shadeModel(7424);
            GlStateManager.enableAlphaTest();
            GlStateManager.disableBlend();
        }
    }

    public void handleMouse() {
        if (this.isMouseInList(this.mouseY)) {
            if (!Mouse.isButtonDown(0) || !this.isScrolling()) {
                this.mouseYStart = -1.0F;
            } else if (this.mouseYStart == -1.0F) {
                boolean var1 = true;
                if (this.mouseY >= this.minY && this.mouseY <= this.maxY) {
                    int var2 = this.width / 2 - this.getRowWidth() / 2;
                    int var3 = this.width / 2 + this.getRowWidth() / 2;
                    int var4 = this.mouseY - this.minY - this.headerHeight + (int)this.scrollAmount - 4;
                    int var5 = var4 / this.entryHeight;
                    if (this.mouseX >= var2 && this.mouseX <= var3 && var5 >= 0 && var4 >= 0 && var5 < this.size()) {
                        boolean var6 = var5 == this.pos && Minecraft.getTime() - this.time < 250L;
                        this.entryClicked(var5, var6, this.mouseX, this.mouseY);
                        this.pos = var5;
                        this.time = Minecraft.getTime();
                    } else if (this.mouseX >= var2 && this.mouseX <= var3 && var4 < 0) {
                        this.headerClicked(this.mouseX - var2, this.mouseY - this.minY + (int)this.scrollAmount - 4);
                        var1 = false;
                    }

                    int var11 = this.getScrollbarPosition();
                    int var7 = var11 + 6;
                    if (this.mouseX >= var11 && this.mouseX <= var7) {
                        this.scrollSpeedMultiplier = -1.0F;
                        int var8 = this.getMaxScroll();
                        if (var8 < 1) {
                            var8 = 1;
                        }

                        int var9 = (int)((float)((this.maxY - this.minY) * (this.maxY - this.minY)) / this.getHeight());
                        var9 = MathHelper.clamp(var9, 32, this.maxY - this.minY - 8);
                        this.scrollSpeedMultiplier = this.scrollSpeedMultiplier / ((float)(this.maxY - this.minY - var9) / var8);
                    } else {
                        this.scrollSpeedMultiplier = 1.0F;
                    }

                    if (var1) {
                        this.mouseYStart = this.mouseY;
                    } else {
                        this.mouseYStart = -2.0F;
                    }
                } else {
                    this.mouseYStart = -2.0F;
                }
            } else if (this.mouseYStart >= 0.0F) {
                this.scrollAmount = this.scrollAmount - (this.mouseY - this.mouseYStart) * this.scrollSpeedMultiplier;
                this.mouseYStart = this.mouseY;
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

    public void setScrolling(boolean var1) {
        this.scrolling = var1;
    }

    public boolean isScrolling() {
        return this.scrolling;
    }

    public int getRowWidth() {
        return 220;
    }

    protected void renderList(int var1, int var2, int var3, int var4) {
        int var5 = this.size();
        Tesselator var6 = Tesselator.getInstance();
        BufferBuilder var7 = var6.getBuffer();

        for (int var8 = 0; var8 < var5; var8++) {
            int var9 = var2 + var8 * this.entryHeight + this.headerHeight;
            int var10 = this.entryHeight - 4;
            if (var9 > this.maxY || var9 + var10 < this.minY) {
                this.renderEntryOutOfBounds(var8, var1, var9);
            }

            if (this.renderSelectionHighlight && this.isEntrySelected(var8)) {
                int var11 = this.minX + (this.width / 2 - this.getRowWidth() / 2);
                int var12 = this.minX + this.width / 2 + this.getRowWidth() / 2;
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.disableTexture();
                var7.begin();
                var7.color(8421504);
                var7.vertex(var11, var9 + var10 + 2, 0.0, 0.0, 1.0);
                var7.vertex(var12, var9 + var10 + 2, 0.0, 1.0, 1.0);
                var7.vertex(var12, var9 - 2, 0.0, 1.0, 0.0);
                var7.vertex(var11, var9 - 2, 0.0, 0.0, 0.0);
                var7.color(0);
                var7.vertex(var11 + 1, var9 + var10 + 1, 0.0, 0.0, 1.0);
                var7.vertex(var12 - 1, var9 + var10 + 1, 0.0, 1.0, 1.0);
                var7.vertex(var12 - 1, var9 - 1, 0.0, 1.0, 0.0);
                var7.vertex(var11 + 1, var9 - 1, 0.0, 0.0, 0.0);
                var6.end();
                GlStateManager.enableTexture();
            }

            this.renderEntry(var8, var1, var9, var10, var3, var4);
        }
    }

    protected int getScrollbarPosition() {
        return this.width / 2 + 124;
    }

    protected void renderHoleBackground(int var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.getInstance();
        BufferBuilder var6 = var5.getBuffer();
        this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var7 = 32.0F;
        var6.begin();
        var6.color(4210752, var4);
        var6.vertex(this.minX, var2, 0.0, 0.0, var2 / var7);
        var6.vertex(this.minX + this.width, var2, 0.0, this.width / var7, var2 / var7);
        var6.color(4210752, var3);
        var6.vertex(this.minX + this.width, var1, 0.0, this.width / var7, var1 / var7);
        var6.vertex(this.minX, var1, 0.0, 0.0, var1 / var7);
        var5.end();
    }

    public void setX(int var1) {
        this.minX = var1;
        this.maxX = var1 + this.width;
    }

    public int getEntryHeight() {
        return this.entryHeight;
    }
}

