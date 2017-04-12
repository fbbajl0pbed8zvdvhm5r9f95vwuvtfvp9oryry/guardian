package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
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
    protected int mouseYStart = -2;
    protected float scrollSpeedMultiplier;
    protected float scrollAmount;
    protected int pos = -1;
    protected long time;
    protected boolean visible = true;
    protected boolean renderSelectionHighlight = true;
    protected boolean renderHeader;
    protected int headerHeight;
    private boolean scrolling = true;

    public ListWidget(Minecraft minecraft, int i, int j, int k, int l, int m) {
        this.minecraft = minecraft;
        this.width = i;
        this.height = j;
        this.minY = k;
        this.maxY = l;
        this.entryHeight = m;
        this.minX = 0;
        this.maxX = i;
    }

    public void setBounds(int i, int j, int k, int l) {
        this.width = i;
        this.height = j;
        this.minY = k;
        this.maxY = l;
        this.minX = 0;
        this.maxX = i;
    }

    public void setRenderSelectionHighlight(boolean bl) {
        this.renderSelectionHighlight = bl;
    }

    protected void setHeader(boolean bl, int i) {
        this.renderHeader = bl;
        this.headerHeight = i;
        if (!bl) {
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

    protected void renderEntryOutOfBounds(int i, int j, int k, float f) {
    }

    protected abstract void renderEntry(int i, int j, int k, int l, int m, int n, float f);

    protected void renderHeader(int i, int j, Tesselator tesselator) {
    }

    protected void headerClicked(int i, int j) {
    }

    protected void renderDecorations(int i, int j) {
    }

    public int getEntryAt(int i, int j) {
        int k = this.minX + this.width / 2 - this.getRowWidth() / 2;
        int l = this.minX + this.width / 2 + this.getRowWidth() / 2;
        int m = j - this.minY - this.headerHeight + (int)this.scrollAmount - 4;
        int n = m / this.entryHeight;
        return i < this.getScrollbarPosition() && i >= k && i <= l && n >= 0 && m >= 0 && n < this.size() ? n : -1;
    }

    public void setScrollButtonIds(int i, int j) {
        this.upButtonId = i;
        this.downButtonId = j;
    }

    protected void capScrolling() {
        this.scrollAmount = MathHelper.clamp(this.scrollAmount, 0.0F, this.getMaxScroll());
    }

    public int getMaxScroll() {
        return Math.max(0, this.getHeight() - (this.maxY - this.minY - 4));
    }

    public int getScrollAmount() {
        return (int)this.scrollAmount;
    }

    public boolean isMouseInList(int i) {
        return i >= this.minY && i <= this.maxY && this.mouseX >= this.minX && this.mouseX <= this.maxX;
    }

    public void scroll(int i) {
        this.scrollAmount += i;
        this.capScrolling();
        this.mouseYStart = -2;
    }

    public void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            if (buttonWidget.id == this.upButtonId) {
                this.scrollAmount = this.scrollAmount - this.entryHeight * 2 / 3;
                this.mouseYStart = -2;
                this.capScrolling();
            } else if (buttonWidget.id == this.downButtonId) {
                this.scrollAmount = this.scrollAmount + this.entryHeight * 2 / 3;
                this.mouseYStart = -2;
                this.capScrolling();
            }
        }
    }

    public void render(int i, int j, float f) {
        if (this.visible) {
            this.mouseX = i;
            this.mouseY = j;
            this.renderBackground();
            int k = this.getScrollbarPosition();
            int l = k + 6;
            this.capScrolling();
            GlStateManager.disableLighting();
            GlStateManager.disableFog();
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuffer();
            this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            float g = 32.0F;
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
            bufferBuilder.vertex(this.minX, this.maxY, 0.0)
                .texture(this.minX / 32.0F, (this.maxY + (int)this.scrollAmount) / 32.0F)
                .color(32, 32, 32, 255)
                .nextVertex();
            bufferBuilder.vertex(this.maxX, this.maxY, 0.0)
                .texture(this.maxX / 32.0F, (this.maxY + (int)this.scrollAmount) / 32.0F)
                .color(32, 32, 32, 255)
                .nextVertex();
            bufferBuilder.vertex(this.maxX, this.minY, 0.0)
                .texture(this.maxX / 32.0F, (this.minY + (int)this.scrollAmount) / 32.0F)
                .color(32, 32, 32, 255)
                .nextVertex();
            bufferBuilder.vertex(this.minX, this.minY, 0.0)
                .texture(this.minX / 32.0F, (this.minY + (int)this.scrollAmount) / 32.0F)
                .color(32, 32, 32, 255)
                .nextVertex();
            tesselator.end();
            int m = this.minX + this.width / 2 - this.getRowWidth() / 2 + 2;
            int n = this.minY + 4 - (int)this.scrollAmount;
            if (this.renderHeader) {
                this.renderHeader(m, n, tesselator);
            }

            this.renderList(m, n, i, j, f);
            GlStateManager.disableDepthTest();
            this.renderHoleBackground(0, this.minY, 255, 255);
            this.renderHoleBackground(this.maxY, this.height, 255, 255);
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ZERO,
                GlStateManager.DestFactor.ONE
            );
            GlStateManager.disableAlphaTest();
            GlStateManager.shadeModel(7425);
            GlStateManager.disableTexture();
            int o = 4;
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
            bufferBuilder.vertex(this.minX, this.minY + 4, 0.0).texture(0.0, 1.0).color(0, 0, 0, 0).nextVertex();
            bufferBuilder.vertex(this.maxX, this.minY + 4, 0.0).texture(1.0, 1.0).color(0, 0, 0, 0).nextVertex();
            bufferBuilder.vertex(this.maxX, this.minY, 0.0).texture(1.0, 0.0).color(0, 0, 0, 255).nextVertex();
            bufferBuilder.vertex(this.minX, this.minY, 0.0).texture(0.0, 0.0).color(0, 0, 0, 255).nextVertex();
            tesselator.end();
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
            bufferBuilder.vertex(this.minX, this.maxY, 0.0).texture(0.0, 1.0).color(0, 0, 0, 255).nextVertex();
            bufferBuilder.vertex(this.maxX, this.maxY, 0.0).texture(1.0, 1.0).color(0, 0, 0, 255).nextVertex();
            bufferBuilder.vertex(this.maxX, this.maxY - 4, 0.0).texture(1.0, 0.0).color(0, 0, 0, 0).nextVertex();
            bufferBuilder.vertex(this.minX, this.maxY - 4, 0.0).texture(0.0, 0.0).color(0, 0, 0, 0).nextVertex();
            tesselator.end();
            int p = this.getMaxScroll();
            if (p > 0) {
                int q = (this.maxY - this.minY) * (this.maxY - this.minY) / this.getHeight();
                q = MathHelper.clamp(q, 32, this.maxY - this.minY - 8);
                int r = (int)this.scrollAmount * (this.maxY - this.minY - q) / p + this.minY;
                if (r < this.minY) {
                    r = this.minY;
                }

                bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
                bufferBuilder.vertex(k, this.maxY, 0.0).texture(0.0, 1.0).color(0, 0, 0, 255).nextVertex();
                bufferBuilder.vertex(l, this.maxY, 0.0).texture(1.0, 1.0).color(0, 0, 0, 255).nextVertex();
                bufferBuilder.vertex(l, this.minY, 0.0).texture(1.0, 0.0).color(0, 0, 0, 255).nextVertex();
                bufferBuilder.vertex(k, this.minY, 0.0).texture(0.0, 0.0).color(0, 0, 0, 255).nextVertex();
                tesselator.end();
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
                bufferBuilder.vertex(k, r + q, 0.0).texture(0.0, 1.0).color(128, 128, 128, 255).nextVertex();
                bufferBuilder.vertex(l, r + q, 0.0).texture(1.0, 1.0).color(128, 128, 128, 255).nextVertex();
                bufferBuilder.vertex(l, r, 0.0).texture(1.0, 0.0).color(128, 128, 128, 255).nextVertex();
                bufferBuilder.vertex(k, r, 0.0).texture(0.0, 0.0).color(128, 128, 128, 255).nextVertex();
                tesselator.end();
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
                bufferBuilder.vertex(k, r + q - 1, 0.0).texture(0.0, 1.0).color(192, 192, 192, 255).nextVertex();
                bufferBuilder.vertex(l - 1, r + q - 1, 0.0).texture(1.0, 1.0).color(192, 192, 192, 255).nextVertex();
                bufferBuilder.vertex(l - 1, r, 0.0).texture(1.0, 0.0).color(192, 192, 192, 255).nextVertex();
                bufferBuilder.vertex(k, r, 0.0).texture(0.0, 0.0).color(192, 192, 192, 255).nextVertex();
                tesselator.end();
            }

            this.renderDecorations(i, j);
            GlStateManager.enableTexture();
            GlStateManager.shadeModel(7424);
            GlStateManager.enableAlphaTest();
            GlStateManager.disableBlend();
        }
    }

    public void handleMouse() {
        if (this.isMouseInList(this.mouseY)) {
            if (Mouse.getEventButton() == 0 && Mouse.getEventButtonState() && this.mouseY >= this.minY && this.mouseY <= this.maxY) {
                int i = (this.width - this.getRowWidth()) / 2;
                int j = (this.width + this.getRowWidth()) / 2;
                int k = this.mouseY - this.minY - this.headerHeight + (int)this.scrollAmount - 4;
                int l = k / this.entryHeight;
                if (l < this.size() && this.mouseX >= i && this.mouseX <= j && l >= 0 && k >= 0) {
                    this.entryClicked(l, false, this.mouseX, this.mouseY);
                    this.pos = l;
                } else if (this.mouseX >= i && this.mouseX <= j && k < 0) {
                    this.headerClicked(this.mouseX - i, this.mouseY - this.minY + (int)this.scrollAmount - 4);
                }
            }

            if (!Mouse.isButtonDown(0) || !this.isScrolling()) {
                this.mouseYStart = -1;
            } else if (this.mouseYStart == -1) {
                boolean bl = true;
                if (this.mouseY >= this.minY && this.mouseY <= this.maxY) {
                    int m = (this.width - this.getRowWidth()) / 2;
                    int n = (this.width + this.getRowWidth()) / 2;
                    int o = this.mouseY - this.minY - this.headerHeight + (int)this.scrollAmount - 4;
                    int p = o / this.entryHeight;
                    if (p < this.size() && this.mouseX >= m && this.mouseX <= n && p >= 0 && o >= 0) {
                        boolean bl2 = p == this.pos && Minecraft.getTime() - this.time < 250L;
                        this.entryClicked(p, bl2, this.mouseX, this.mouseY);
                        this.pos = p;
                        this.time = Minecraft.getTime();
                    } else if (this.mouseX >= m && this.mouseX <= n && o < 0) {
                        this.headerClicked(this.mouseX - m, this.mouseY - this.minY + (int)this.scrollAmount - 4);
                        bl = false;
                    }

                    int q = this.getScrollbarPosition();
                    int r = q + 6;
                    if (this.mouseX >= q && this.mouseX <= r) {
                        this.scrollSpeedMultiplier = -1.0F;
                        int s = this.getMaxScroll();
                        if (s < 1) {
                            s = 1;
                        }

                        int t = (int)((float)((this.maxY - this.minY) * (this.maxY - this.minY)) / this.getHeight());
                        t = MathHelper.clamp(t, 32, this.maxY - this.minY - 8);
                        this.scrollSpeedMultiplier = this.scrollSpeedMultiplier / ((float)(this.maxY - this.minY - t) / s);
                    } else {
                        this.scrollSpeedMultiplier = 1.0F;
                    }

                    if (bl) {
                        this.mouseYStart = this.mouseY;
                    } else {
                        this.mouseYStart = -2;
                    }
                } else {
                    this.mouseYStart = -2;
                }
            } else if (this.mouseYStart >= 0) {
                this.scrollAmount = this.scrollAmount - (this.mouseY - this.mouseYStart) * this.scrollSpeedMultiplier;
                this.mouseYStart = this.mouseY;
            }

            int u = Mouse.getEventDWheel();
            if (u != 0) {
                if (u > 0) {
                    u = -1;
                } else if (u < 0) {
                    u = 1;
                }

                this.scrollAmount = this.scrollAmount + u * this.entryHeight / 2;
            }
        }
    }

    public void setScrolling(boolean bl) {
        this.scrolling = bl;
    }

    public boolean isScrolling() {
        return this.scrolling;
    }

    public int getRowWidth() {
        return 220;
    }

    protected void renderList(int i, int j, int k, int l, float f) {
        int m = this.size();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();

        for (int n = 0; n < m; n++) {
            int o = j + n * this.entryHeight + this.headerHeight;
            int p = this.entryHeight - 4;
            if (o > this.maxY || o + p < this.minY) {
                this.renderEntryOutOfBounds(n, i, o, f);
            }

            if (this.renderSelectionHighlight && this.isEntrySelected(n)) {
                int q = this.minX + (this.width / 2 - this.getRowWidth() / 2);
                int r = this.minX + this.width / 2 + this.getRowWidth() / 2;
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.disableTexture();
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
                bufferBuilder.vertex(q, o + p + 2, 0.0).texture(0.0, 1.0).color(128, 128, 128, 255).nextVertex();
                bufferBuilder.vertex(r, o + p + 2, 0.0).texture(1.0, 1.0).color(128, 128, 128, 255).nextVertex();
                bufferBuilder.vertex(r, o - 2, 0.0).texture(1.0, 0.0).color(128, 128, 128, 255).nextVertex();
                bufferBuilder.vertex(q, o - 2, 0.0).texture(0.0, 0.0).color(128, 128, 128, 255).nextVertex();
                bufferBuilder.vertex(q + 1, o + p + 1, 0.0).texture(0.0, 1.0).color(0, 0, 0, 255).nextVertex();
                bufferBuilder.vertex(r - 1, o + p + 1, 0.0).texture(1.0, 1.0).color(0, 0, 0, 255).nextVertex();
                bufferBuilder.vertex(r - 1, o - 1, 0.0).texture(1.0, 0.0).color(0, 0, 0, 255).nextVertex();
                bufferBuilder.vertex(q + 1, o - 1, 0.0).texture(0.0, 0.0).color(0, 0, 0, 255).nextVertex();
                tesselator.end();
                GlStateManager.enableTexture();
            }

            this.renderEntry(n, i, o, p, k, l, f);
        }
    }

    protected int getScrollbarPosition() {
        return this.width / 2 + 124;
    }

    protected void renderHoleBackground(int i, int j, int k, int l) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        float f = 32.0F;
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        bufferBuilder.vertex(this.minX, j, 0.0).texture(0.0, j / 32.0F).color(64, 64, 64, l).nextVertex();
        bufferBuilder.vertex(this.minX + this.width, j, 0.0).texture(this.width / 32.0F, j / 32.0F).color(64, 64, 64, l).nextVertex();
        bufferBuilder.vertex(this.minX + this.width, i, 0.0).texture(this.width / 32.0F, i / 32.0F).color(64, 64, 64, k).nextVertex();
        bufferBuilder.vertex(this.minX, i, 0.0).texture(0.0, i / 32.0F).color(64, 64, 64, k).nextVertex();
        tesselator.end();
    }

    public void setX(int i) {
        this.minX = i;
        this.maxX = i + this.width;
    }

    public int getEntryHeight() {
        return this.entryHeight;
    }
}

