package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class ListWidget {
    protected final Minecraft minecraft;
    protected int width;
    private int height;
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
    private float mouseYStart = -2.0F;
    private float scrollSpeedMultiplier;
    protected float scrollAmount;
    private int pos = -1;
    private long time;
    protected boolean visible = true;
    private boolean renderSelectionHighlight = true;
    private boolean renderHeader;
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

    protected abstract void renderEntry(int i, int j, int k, int l, Tesselator tesselator, int m, int n);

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

    private void capScrolling() {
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
            int var4 = this.size();
            int var5 = this.getScrollbarPosition();
            int var6 = var5 + 6;
            if (var1 > this.minX && var1 < this.maxX && var2 > this.minY && var2 < this.maxY) {
                if (!Mouse.isButtonDown(0) || !this.isScrolling()) {
                    this.mouseYStart = -1.0F;
                } else if (this.mouseYStart == -1.0F) {
                    boolean var7 = true;
                    if (var2 >= this.minY && var2 <= this.maxY) {
                        int var8 = this.width / 2 - this.getRowWidth() / 2;
                        int var9 = this.width / 2 + this.getRowWidth() / 2;
                        int var10 = var2 - this.minY - this.headerHeight + (int)this.scrollAmount - 4;
                        int var11 = var10 / this.entryHeight;
                        if (var1 >= var8 && var1 <= var9 && var11 >= 0 && var10 >= 0 && var11 < var4) {
                            boolean var12 = var11 == this.pos && Minecraft.getTime() - this.time < 250L;
                            this.entryClicked(var11, var12, var1, var2);
                            this.pos = var11;
                            this.time = Minecraft.getTime();
                        } else if (var1 >= var8 && var1 <= var9 && var10 < 0) {
                            this.headerClicked(var1 - var8, var2 - this.minY + (int)this.scrollAmount - 4);
                            var7 = false;
                        }

                        if (var1 >= var5 && var1 <= var6) {
                            this.scrollSpeedMultiplier = -1.0F;
                            int var20 = this.getMaxScroll();
                            if (var20 < 1) {
                                var20 = 1;
                            }

                            int var13 = (int)((float)((this.maxY - this.minY) * (this.maxY - this.minY)) / this.getHeight());
                            var13 = MathHelper.clamp(var13, 32, this.maxY - this.minY - 8);
                            this.scrollSpeedMultiplier = this.scrollSpeedMultiplier / ((float)(this.maxY - this.minY - var13) / var20);
                        } else {
                            this.scrollSpeedMultiplier = 1.0F;
                        }

                        if (var7) {
                            this.mouseYStart = var2;
                        } else {
                            this.mouseYStart = -2.0F;
                        }
                    } else {
                        this.mouseYStart = -2.0F;
                    }
                } else if (this.mouseYStart >= 0.0F) {
                    this.scrollAmount = this.scrollAmount - (var2 - this.mouseYStart) * this.scrollSpeedMultiplier;
                    this.mouseYStart = var2;
                }
            }

            this.capScrolling();
            GL11.glDisable(2896);
            GL11.glDisable(2912);
            Tesselator var15 = Tesselator.INSTANCE;
            this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            float var16 = 32.0F;
            var15.begin();
            var15.color(2105376);
            var15.vertex(this.minX, this.maxY, 0.0, this.minX / var16, (this.maxY + (int)this.scrollAmount) / var16);
            var15.vertex(this.maxX, this.maxY, 0.0, this.maxX / var16, (this.maxY + (int)this.scrollAmount) / var16);
            var15.vertex(this.maxX, this.minY, 0.0, this.maxX / var16, (this.minY + (int)this.scrollAmount) / var16);
            var15.vertex(this.minX, this.minY, 0.0, this.minX / var16, (this.minY + (int)this.scrollAmount) / var16);
            var15.end();
            int var17 = this.minX + this.width / 2 - this.getRowWidth() / 2 + 2;
            int var18 = this.minY + 4 - (int)this.scrollAmount;
            if (this.renderHeader) {
                this.renderHeader(var17, var18, var15);
            }

            this.renderList(var17, var18, var1, var2);
            GL11.glDisable(2929);
            byte var19 = 4;
            this.renderHoleBackground(0, this.minY, 255, 255);
            this.renderHoleBackground(this.maxY, this.height, 255, 255);
            GL11.glEnable(3042);
            GLX.blendFuncSeparate(770, 771, 0, 1);
            GL11.glDisable(3008);
            GL11.glShadeModel(7425);
            GL11.glDisable(3553);
            var15.begin();
            var15.color(0, 0);
            var15.vertex(this.minX, this.minY + var19, 0.0, 0.0, 1.0);
            var15.vertex(this.maxX, this.minY + var19, 0.0, 1.0, 1.0);
            var15.color(0, 255);
            var15.vertex(this.maxX, this.minY, 0.0, 1.0, 0.0);
            var15.vertex(this.minX, this.minY, 0.0, 0.0, 0.0);
            var15.end();
            var15.begin();
            var15.color(0, 255);
            var15.vertex(this.minX, this.maxY, 0.0, 0.0, 1.0);
            var15.vertex(this.maxX, this.maxY, 0.0, 1.0, 1.0);
            var15.color(0, 0);
            var15.vertex(this.maxX, this.maxY - var19, 0.0, 1.0, 0.0);
            var15.vertex(this.minX, this.maxY - var19, 0.0, 0.0, 0.0);
            var15.end();
            int var21 = this.getMaxScroll();
            if (var21 > 0) {
                int var23 = (this.maxY - this.minY) * (this.maxY - this.minY) / this.getHeight();
                var23 = MathHelper.clamp(var23, 32, this.maxY - this.minY - 8);
                int var14 = (int)this.scrollAmount * (this.maxY - this.minY - var23) / var21 + this.minY;
                if (var14 < this.minY) {
                    var14 = this.minY;
                }

                var15.begin();
                var15.color(0, 255);
                var15.vertex(var5, this.maxY, 0.0, 0.0, 1.0);
                var15.vertex(var6, this.maxY, 0.0, 1.0, 1.0);
                var15.vertex(var6, this.minY, 0.0, 1.0, 0.0);
                var15.vertex(var5, this.minY, 0.0, 0.0, 0.0);
                var15.end();
                var15.begin();
                var15.color(8421504, 255);
                var15.vertex(var5, var14 + var23, 0.0, 0.0, 1.0);
                var15.vertex(var6, var14 + var23, 0.0, 1.0, 1.0);
                var15.vertex(var6, var14, 0.0, 1.0, 0.0);
                var15.vertex(var5, var14, 0.0, 0.0, 0.0);
                var15.end();
                var15.begin();
                var15.color(12632256, 255);
                var15.vertex(var5, var14 + var23 - 1, 0.0, 0.0, 1.0);
                var15.vertex(var6 - 1, var14 + var23 - 1, 0.0, 1.0, 1.0);
                var15.vertex(var6 - 1, var14, 0.0, 1.0, 0.0);
                var15.vertex(var5, var14, 0.0, 0.0, 0.0);
                var15.end();
            }

            this.renderDecorations(var1, var2);
            GL11.glEnable(3553);
            GL11.glShadeModel(7424);
            GL11.glEnable(3008);
            GL11.glDisable(3042);
        }
    }

    public void handleMouse() {
        if (this.isMouseInList(this.mouseY)) {
            int var1 = Mouse.getEventDWheel();
            if (var1 != 0) {
                if (var1 > 0) {
                    var1 = -1;
                } else if (var1 < 0) {
                    var1 = 1;
                }

                this.scrollAmount = this.scrollAmount + var1 * this.entryHeight / 2;
            }

            this.mouseYStart = -1.0F;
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
        Tesselator var6 = Tesselator.INSTANCE;

        for (int var7 = 0; var7 < var5; var7++) {
            int var8 = var2 + var7 * this.entryHeight + this.headerHeight;
            int var9 = this.entryHeight - 4;
            if (var8 > this.maxY || var8 + var9 < this.minY) {
                this.renderEntryOutOfBounds(var7, var1, var8);
            }

            if (this.renderSelectionHighlight && this.isEntrySelected(var7)) {
                int var10 = this.minX + (this.width / 2 - this.getRowWidth() / 2);
                int var11 = this.minX + this.width / 2 + this.getRowWidth() / 2;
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

            this.renderEntry(var7, var1, var8, var9, var6, var3, var4);
        }
    }

    protected int getScrollbarPosition() {
        return this.width / 2 + 124;
    }

    private void renderHoleBackground(int var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var6 = 32.0F;
        var5.begin();
        var5.color(4210752, var4);
        var5.vertex(this.minX, var2, 0.0, 0.0, var2 / var6);
        var5.vertex(this.minX + this.width, var2, 0.0, this.width / var6, var2 / var6);
        var5.color(4210752, var3);
        var5.vertex(this.minX + this.width, var1, 0.0, this.width / var6, var1 / var6);
        var5.vertex(this.minX, var1, 0.0, 0.0, var1 / var6);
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

