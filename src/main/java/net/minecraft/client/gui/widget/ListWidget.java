package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractContainerEventHandler;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public abstract class ListWidget extends AbstractContainerEventHandler implements Widget {
    protected static final int f_37437043 = -1;
    protected static final int f_01924923 = -2;
    protected final Minecraft minecraft;
    protected int width;
    protected int height;
    protected int minY;
    protected int maxY;
    protected int maxX;
    protected int minX;
    protected final int entryHeight;
    protected boolean centerAlongY = true;
    protected int mouseYStart = -2;
    protected double scrollAmount;
    protected boolean visible = true;
    protected boolean renderSelectionHighlight = true;
    protected boolean renderHeader;
    protected int headerHeight;
    private boolean scrolling;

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

    public void setRenderSelectionHighlights(boolean bl) {
        this.renderSelectionHighlight = bl;
    }

    protected void setHeader(boolean bl, int i) {
        this.renderHeader = bl;
        this.headerHeight = i;
        if (!bl) {
            this.headerHeight = 0;
        }
    }

    public void setVisible(boolean bl) {
        this.visible = bl;
    }

    public boolean isVisible() {
        return this.visible;
    }

    protected abstract int size();

    @Override
    public List<? extends GuiEventListener> getChildren() {
        return Collections.emptyList();
    }

    protected boolean entryClicked(int i, int j, double d, double e) {
        return true;
    }

    protected abstract boolean isEntrySelected(int i);

    protected int getHeight() {
        return this.size() * this.entryHeight + this.headerHeight;
    }

    protected abstract void renderBackground();

    protected void renderEntryOutOfBounds(int i, int j, int k, float f) {
    }

    protected abstract void renderEntry(int i, int j, int k, int l, int m, int n, float f);

    protected void renderHeader(int i, int j, Tessellator tessellator) {
    }

    protected void headerClicked(int i, int j) {
    }

    protected void renderDecorations(int i, int j) {
    }

    public int getEntryAt(double d, double e) {
        int i = this.minX + this.width / 2 - this.getRowWidth() / 2;
        int j = this.minX + this.width / 2 + this.getRowWidth() / 2;
        int k = MathHelper.floor(e - this.minY) - this.headerHeight + (int)this.scrollAmount - 4;
        int l = k / this.entryHeight;
        return d < this.getScrollbarPosition() && d >= i && d <= j && l >= 0 && k >= 0 && l < this.size() ? l : -1;
    }

    protected void capScrolling() {
        this.scrollAmount = MathHelper.clamp(this.scrollAmount, 0.0, this.getMaxScroll());
    }

    public int getMaxScroll() {
        return Math.max(0, this.getHeight() - (this.maxY - this.minY - 4));
    }

    public void scrollToEntry(int i) {
        this.scrollAmount = i * this.entryHeight + this.entryHeight / 2 - (this.maxY - this.minY) / 2;
        this.capScrolling();
    }

    public int getScrollAmount() {
        return (int)this.scrollAmount;
    }

    public boolean isMouseInList(double d, double e) {
        return e >= this.minY && e <= this.maxY && d >= this.minX && d <= this.maxX;
    }

    public int m_93075252() {
        return (int)this.scrollAmount - this.height - this.headerHeight;
    }

    public void scroll(int i) {
        this.scrollAmount += i;
        this.capScrolling();
        this.mouseYStart = -2;
    }

    @Override
    public void render(int i, int j, float f) {
        if (this.visible) {
            this.renderBackground();
            int k = this.getScrollbarPosition();
            int l = k + 6;
            this.capScrolling();
            GlStateManager.disableLighting();
            GlStateManager.disableFog();
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBuffer();
            this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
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
            tessellator.end();
            int m = this.minX + this.width / 2 - this.getRowWidth() / 2 + 2;
            int n = this.minY + 4 - (int)this.scrollAmount;
            if (this.renderHeader) {
                this.renderHeader(m, n, tessellator);
            }

            this.renderList(m, n, i, j, f);
            GlStateManager.disableDepth();
            this.renderHoleBackground(0, this.minY, 255, 255);
            this.renderHoleBackground(this.maxY, this.height, 255, 255);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ZERO,
                GlStateManager.DestFactor.ONE
            );
            GlStateManager.disableAlphaFunc();
            GlStateManager.shadeModel(7425);
            GlStateManager.disableBoundTexture();
            int o = 4;
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
            bufferBuilder.vertex(this.minX, this.minY + 4, 0.0).texture(0.0, 1.0).color(0, 0, 0, 0).nextVertex();
            bufferBuilder.vertex(this.maxX, this.minY + 4, 0.0).texture(1.0, 1.0).color(0, 0, 0, 0).nextVertex();
            bufferBuilder.vertex(this.maxX, this.minY, 0.0).texture(1.0, 0.0).color(0, 0, 0, 255).nextVertex();
            bufferBuilder.vertex(this.minX, this.minY, 0.0).texture(0.0, 0.0).color(0, 0, 0, 255).nextVertex();
            tessellator.end();
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
            bufferBuilder.vertex(this.minX, this.maxY, 0.0).texture(0.0, 1.0).color(0, 0, 0, 255).nextVertex();
            bufferBuilder.vertex(this.maxX, this.maxY, 0.0).texture(1.0, 1.0).color(0, 0, 0, 255).nextVertex();
            bufferBuilder.vertex(this.maxX, this.maxY - 4, 0.0).texture(1.0, 0.0).color(0, 0, 0, 0).nextVertex();
            bufferBuilder.vertex(this.minX, this.maxY - 4, 0.0).texture(0.0, 0.0).color(0, 0, 0, 0).nextVertex();
            tessellator.end();
            int p = this.getMaxScroll();
            if (p > 0) {
                int q = (int)((float)((this.maxY - this.minY) * (this.maxY - this.minY)) / this.getHeight());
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
                tessellator.end();
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
                bufferBuilder.vertex(k, r + q, 0.0).texture(0.0, 1.0).color(128, 128, 128, 255).nextVertex();
                bufferBuilder.vertex(l, r + q, 0.0).texture(1.0, 1.0).color(128, 128, 128, 255).nextVertex();
                bufferBuilder.vertex(l, r, 0.0).texture(1.0, 0.0).color(128, 128, 128, 255).nextVertex();
                bufferBuilder.vertex(k, r, 0.0).texture(0.0, 0.0).color(128, 128, 128, 255).nextVertex();
                tessellator.end();
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
                bufferBuilder.vertex(k, r + q - 1, 0.0).texture(0.0, 1.0).color(192, 192, 192, 255).nextVertex();
                bufferBuilder.vertex(l - 1, r + q - 1, 0.0).texture(1.0, 1.0).color(192, 192, 192, 255).nextVertex();
                bufferBuilder.vertex(l - 1, r, 0.0).texture(1.0, 0.0).color(192, 192, 192, 255).nextVertex();
                bufferBuilder.vertex(k, r, 0.0).texture(0.0, 0.0).color(192, 192, 192, 255).nextVertex();
                tessellator.end();
            }

            this.renderDecorations(i, j);
            GlStateManager.enableBoundTexture();
            GlStateManager.shadeModel(7424);
            GlStateManager.enableAlphaFunc();
            GlStateManager.disableBlend();
        }
    }

    protected void updateScrollingState(double d, double e, int i) {
        this.scrolling = i == 0 && d >= this.getScrollbarPosition() && d < this.getScrollbarPosition() + 6;
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        this.updateScrollingState(d, e, i);
        if (this.isVisible() && this.isMouseInList(d, e)) {
            int j = this.getEntryAt(d, e);
            if (j == -1 && i == 0) {
                this.headerClicked((int)(d - (this.minX + this.width / 2 - this.getRowWidth() / 2)), (int)(e - this.minY) + (int)this.scrollAmount - 4);
                return true;
            }

            if (j != -1 && this.entryClicked(j, i, d, e)) {
                if (this.getChildren().size() > j) {
                    this.setFocused(this.getChildren().get(j));
                }

                this.setDragging(true);
                return true;
            } else {
                return this.scrolling;
            }
        } else {
            return false;
        }
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        if (this.m_47978329() != null) {
            this.m_47978329().mouseReleased(d, e, i);
        }

        return false;
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        if (super.mouseDragged(d, e, i, f, g)) {
            return true;
        }

        if (this.isVisible() && i == 0 && this.scrolling) {
            if (e < this.minY) {
                this.scrollAmount = 0.0;
            } else if (e > this.maxY) {
                this.scrollAmount = this.getMaxScroll();
            } else {
                double h = this.getMaxScroll();
                if (h < 1.0) {
                    h = 1.0;
                }

                int j = (int)((float)((this.maxY - this.minY) * (this.maxY - this.minY)) / this.getHeight());
                j = MathHelper.clamp(j, 32, this.maxY - this.minY - 8);
                double k = h / (this.maxY - this.minY - j);
                if (k < 1.0) {
                    k = 1.0;
                }

                this.scrollAmount += g * k;
                this.capScrolling();
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean mouseScrolled(double d, double e, double f) {
        if (!this.isVisible()) {
            return false;
        }

        this.scrollAmount = this.scrollAmount - f * this.entryHeight / 2.0;
        return true;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (!this.isVisible()) {
            return false;
        } else if (super.keyPressed(i, j, k)) {
            return true;
        } else if (i == 264) {
            this.m_59847856(1);
            return true;
        } else if (i == 265) {
            this.m_59847856(-1);
            return true;
        } else {
            return false;
        }
    }

    protected void m_59847856(int i) {
    }

    @Override
    public boolean charTyped(char c, int i) {
        return !this.isVisible() ? false : super.charTyped(c, i);
    }

    @Override
    public boolean m_74503738(double d, double e) {
        return this.isMouseInList(d, e);
    }

    public int getRowWidth() {
        return 220;
    }

    protected void renderList(int i, int j, int k, int l, float f) {
        int m = this.size();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();

        for (int n = 0; n < m; n++) {
            int o = j + n * this.entryHeight + this.headerHeight;
            int p = this.entryHeight - 4;
            if (o > this.maxY || o + p < this.minY) {
                this.renderEntryOutOfBounds(n, i, o, f);
            }

            if (this.renderSelectionHighlight && this.isEntrySelected(n)) {
                int q = this.minX + this.width / 2 - this.getRowWidth() / 2;
                int r = this.minX + this.width / 2 + this.getRowWidth() / 2;
                GlStateManager.disableBoundTexture();
                float g = this.m_19054968() ? 1.0F : 0.5F;
                GlStateManager.color(g, g, g, 1.0F);
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION);
                bufferBuilder.vertex(q, o + p + 2, 0.0).nextVertex();
                bufferBuilder.vertex(r, o + p + 2, 0.0).nextVertex();
                bufferBuilder.vertex(r, o - 2, 0.0).nextVertex();
                bufferBuilder.vertex(q, o - 2, 0.0).nextVertex();
                tessellator.end();
                GlStateManager.color(0.0F, 0.0F, 0.0F, 1.0F);
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION);
                bufferBuilder.vertex(q + 1, o + p + 1, 0.0).nextVertex();
                bufferBuilder.vertex(r - 1, o + p + 1, 0.0).nextVertex();
                bufferBuilder.vertex(r - 1, o - 1, 0.0).nextVertex();
                bufferBuilder.vertex(q + 1, o - 1, 0.0).nextVertex();
                tessellator.end();
                GlStateManager.enableBoundTexture();
            }

            this.renderEntry(n, i, o, p, k, l, f);
        }
    }

    protected boolean m_19054968() {
        return false;
    }

    protected int getScrollbarPosition() {
        return this.width / 2 + 124;
    }

    protected void renderHoleBackground(int i, int j, int k, int l) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        float f = 32.0F;
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        bufferBuilder.vertex(this.minX, j, 0.0).texture(0.0, j / 32.0F).color(64, 64, 64, l).nextVertex();
        bufferBuilder.vertex(this.minX + this.width, j, 0.0).texture(this.width / 32.0F, j / 32.0F).color(64, 64, 64, l).nextVertex();
        bufferBuilder.vertex(this.minX + this.width, i, 0.0).texture(this.width / 32.0F, i / 32.0F).color(64, 64, 64, k).nextVertex();
        bufferBuilder.vertex(this.minX, i, 0.0).texture(0.0, i / 32.0F).color(64, 64, 64, k).nextVertex();
        tessellator.end();
    }

    public void setX(int i) {
        this.minX = i;
        this.maxX = i + this.width;
    }

    public int getEntryHeight() {
        return this.entryHeight;
    }
}

