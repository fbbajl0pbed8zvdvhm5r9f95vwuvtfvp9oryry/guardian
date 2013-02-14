package net.minecraft.client.gui.widget;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.vertex.Tesselator;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class ListWidget {
    private final Minecraft minecraft;
    private int width;
    private int height;
    protected int minY;
    protected int maxY;
    private int maxX;
    private int minX;
    protected final int entryHeight;
    private int upButtonId;
    private int downButtonId;
    protected int mouseX;
    protected int mouseY;
    private float mouseYStart = -2.0F;
    private float scrollSpeedMultiplier;
    private float scrollAmount;
    private int pos = -1;
    private long time = 0L;
    private boolean renderSelectionHighlight = true;
    private boolean renderHeader;
    private int headerHeight;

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

    protected abstract void entryClicked(int i, boolean bl);

    protected abstract boolean isEntrySelected(int i);

    protected int getHeight() {
        return this.size() * this.entryHeight + this.headerHeight;
    }

    protected abstract void renderBackground();

    protected abstract void renderEntry(int i, int j, int k, int l, Tesselator tesselator);

    protected void renderHeader(int var1, int var2, Tesselator var3) {
    }

    protected void headerClicked(int var1, int var2) {
    }

    protected void renderDecorations(int var1, int var2) {
    }

    public int getEntryAt(int var1, int var2) {
        int var3 = this.width / 2 - 110;
        int var4 = this.width / 2 + 110;
        int var5 = var2 - this.minY - this.headerHeight + (int)this.scrollAmount - 4;
        int var6 = var5 / this.entryHeight;
        return var1 >= var3 && var1 <= var4 && var6 >= 0 && var5 >= 0 && var6 < this.size() ? var6 : -1;
    }

    public void setScrollButtonIds(List<ButtonWidget> var1, int var2, int var3) {
        this.upButtonId = var2;
        this.downButtonId = var3;
    }

    private void capScrolling() {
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
        return this.getHeight() - (this.maxY - this.minY - 4);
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
        this.mouseX = var1;
        this.mouseY = var2;
        this.renderBackground();
        int var4 = this.size();
        int var5 = this.getScrollbarPosition();
        int var6 = var5 + 6;
        if (Mouse.isButtonDown(0)) {
            if (this.mouseYStart == -1.0F) {
                boolean var16 = true;
                if (var2 >= this.minY && var2 <= this.maxY) {
                    int var8 = this.width / 2 - 110;
                    int var9 = this.width / 2 + 110;
                    int var10 = var2 - this.minY - this.headerHeight + (int)this.scrollAmount - 4;
                    int var11 = var10 / this.entryHeight;
                    if (var1 >= var8 && var1 <= var9 && var11 >= 0 && var10 >= 0 && var11 < var4) {
                        boolean var12 = var11 == this.pos && Minecraft.getTime() - this.time < 250L;
                        this.entryClicked(var11, var12);
                        this.pos = var11;
                        this.time = Minecraft.getTime();
                    } else if (var1 >= var8 && var1 <= var9 && var10 < 0) {
                        this.headerClicked(var1 - var8, var2 - this.minY + (int)this.scrollAmount - 4);
                        var16 = false;
                    }

                    if (var1 >= var5 && var1 <= var6) {
                        this.scrollSpeedMultiplier = -1.0F;
                        int var23 = this.getMaxScroll();
                        if (var23 < 1) {
                            var23 = 1;
                        }

                        int var13 = (int)((float)((this.maxY - this.minY) * (this.maxY - this.minY)) / this.getHeight());
                        if (var13 < 32) {
                            var13 = 32;
                        }

                        if (var13 > this.maxY - this.minY - 8) {
                            var13 = this.maxY - this.minY - 8;
                        }

                        this.scrollSpeedMultiplier = this.scrollSpeedMultiplier / ((float)(this.maxY - this.minY - var13) / var23);
                    } else {
                        this.scrollSpeedMultiplier = 1.0F;
                    }

                    if (var16) {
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

            this.mouseYStart = -1.0F;
        }

        this.capScrolling();
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        Tesselator var17 = Tesselator.INSTANCE;
        GL11.glBindTexture(3553, this.minecraft.textureManager.load("/gui/background.png"));
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var18 = 32.0F;
        var17.begin();
        var17.color(2105376);
        var17.vertex(this.minX, this.maxY, 0.0, this.minX / var18, (this.maxY + (int)this.scrollAmount) / var18);
        var17.vertex(this.maxX, this.maxY, 0.0, this.maxX / var18, (this.maxY + (int)this.scrollAmount) / var18);
        var17.vertex(this.maxX, this.minY, 0.0, this.maxX / var18, (this.minY + (int)this.scrollAmount) / var18);
        var17.vertex(this.minX, this.minY, 0.0, this.minX / var18, (this.minY + (int)this.scrollAmount) / var18);
        var17.end();
        int var19 = this.width / 2 - 92 - 16;
        int var20 = this.minY + 4 - (int)this.scrollAmount;
        if (this.renderHeader) {
            this.renderHeader(var19, var20, var17);
        }

        for (int var21 = 0; var21 < var4; var21++) {
            int var24 = var20 + var21 * this.entryHeight + this.headerHeight;
            int var26 = this.entryHeight - 4;
            if (var24 <= this.maxY && var24 + var26 >= this.minY) {
                if (this.renderSelectionHighlight && this.isEntrySelected(var21)) {
                    int var14 = this.width / 2 - 110;
                    int var15 = this.width / 2 + 110;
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

                this.renderEntry(var21, var19, var24, var26, var17);
            }
        }

        GL11.glDisable(2929);
        byte var22 = 4;
        this.renderHoleBackground(0, this.minY, 255, 255);
        this.renderHoleBackground(this.maxY, this.height, 255, 255);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glDisable(3008);
        GL11.glShadeModel(7425);
        GL11.glDisable(3553);
        var17.begin();
        var17.color(0, 0);
        var17.vertex(this.minX, this.minY + var22, 0.0, 0.0, 1.0);
        var17.vertex(this.maxX, this.minY + var22, 0.0, 1.0, 1.0);
        var17.color(0, 255);
        var17.vertex(this.maxX, this.minY, 0.0, 1.0, 0.0);
        var17.vertex(this.minX, this.minY, 0.0, 0.0, 0.0);
        var17.end();
        var17.begin();
        var17.color(0, 255);
        var17.vertex(this.minX, this.maxY, 0.0, 0.0, 1.0);
        var17.vertex(this.maxX, this.maxY, 0.0, 1.0, 1.0);
        var17.color(0, 0);
        var17.vertex(this.maxX, this.maxY - var22, 0.0, 1.0, 0.0);
        var17.vertex(this.minX, this.maxY - var22, 0.0, 0.0, 0.0);
        var17.end();
        int var25 = this.getMaxScroll();
        if (var25 > 0) {
            int var27 = (this.maxY - this.minY) * (this.maxY - this.minY) / this.getHeight();
            if (var27 < 32) {
                var27 = 32;
            }

            if (var27 > this.maxY - this.minY - 8) {
                var27 = this.maxY - this.minY - 8;
            }

            int var28 = (int)this.scrollAmount * (this.maxY - this.minY - var27) / var25 + this.minY;
            if (var28 < this.minY) {
                var28 = this.minY;
            }

            var17.begin();
            var17.color(0, 255);
            var17.vertex(var5, this.maxY, 0.0, 0.0, 1.0);
            var17.vertex(var6, this.maxY, 0.0, 1.0, 1.0);
            var17.vertex(var6, this.minY, 0.0, 1.0, 0.0);
            var17.vertex(var5, this.minY, 0.0, 0.0, 0.0);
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
        return this.width / 2 + 124;
    }

    private void renderHoleBackground(int var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        GL11.glBindTexture(3553, this.minecraft.textureManager.load("/gui/background.png"));
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var6 = 32.0F;
        var5.begin();
        var5.color(4210752, var4);
        var5.vertex(0.0, var2, 0.0, 0.0, var2 / var6);
        var5.vertex(this.width, var2, 0.0, this.width / var6, var2 / var6);
        var5.color(4210752, var3);
        var5.vertex(this.width, var1, 0.0, this.width / var6, var1 / var6);
        var5.vertex(0.0, var1, 0.0, 0.0, var1 / var6);
        var5.end();
    }
}

