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
    protected static final int NO_DRAG = -1;
    protected static final int DRAG_OUTSIDE = -2;
    protected final Minecraft minecraft;
    protected int width;
    protected int height;
    protected int minY;
    protected int maxY;
    protected int maxX;
    protected int minX;
    protected final int itemHeight;
    protected boolean centerListVertically = true;
    protected int yDrag = -2;
    protected double scrollAmount;
    protected boolean visible = true;
    protected boolean renderSelection = true;
    protected boolean renderHeader;
    protected int headerHeight;
    private boolean scrolling;

    public ListWidget(Minecraft minecraft, int i, int j, int k, int l, int m) {
        this.minecraft = minecraft;
        this.width = i;
        this.height = j;
        this.minY = k;
        this.maxY = l;
        this.itemHeight = m;
        this.minX = 0;
        this.maxX = i;
    }

    public void updateSize(int i, int j, int k, int l) {
        this.width = i;
        this.height = j;
        this.minY = k;
        this.maxY = l;
        this.minX = 0;
        this.maxX = i;
    }

    public void setRenderSelection(boolean bl) {
        this.renderSelection = bl;
    }

    protected void setRenderHeader(boolean bl, int i) {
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

    protected abstract int getItemCount();

    @Override
    public List<? extends GuiEventListener> children() {
        return Collections.emptyList();
    }

    protected boolean selectItem(int i, int j, double d, double e) {
        return true;
    }

    protected abstract boolean isSelectedItem(int i);

    protected int getMaxPosition() {
        return this.getItemCount() * this.itemHeight + this.headerHeight;
    }

    protected abstract void renderBackground();

    protected void updateItemPosition(int i, int j, int k, float f) {
    }

    protected abstract void renderItem(int i, int j, int k, int l, int m, int n, float f);

    protected void renderHeader(int i, int j, Tessellator tessellator) {
    }

    protected void clickedHeader(int i, int j) {
    }

    protected void renderDecorations(int i, int j) {
    }

    public int getItemAtPosition(double d, double e) {
        int i = this.minX + this.width / 2 - this.getRowWidth() / 2;
        int j = this.minX + this.width / 2 + this.getRowWidth() / 2;
        int k = MathHelper.floor(e - this.minY) - this.headerHeight + (int)this.scrollAmount - 4;
        int l = k / this.itemHeight;
        return d < this.getScrollbarPosition() && d >= i && d <= j && l >= 0 && k >= 0 && l < this.getItemCount() ? l : -1;
    }

    protected void capYPosition() {
        this.scrollAmount = MathHelper.clamp(this.scrollAmount, 0.0, this.getMaxScroll());
    }

    public int getMaxScroll() {
        return Math.max(0, this.getMaxPosition() - (this.maxY - this.minY - 4));
    }

    public void centerScrollOn(int i) {
        this.scrollAmount = i * this.itemHeight + this.itemHeight / 2 - (this.maxY - this.minY) / 2;
        this.capYPosition();
    }

    public int getScroll() {
        return (int)this.scrollAmount;
    }

    public boolean isMouseInList(double d, double e) {
        return e >= this.minY && e <= this.maxY && d >= this.minX && d <= this.maxX;
    }

    public int getScrollBottom() {
        return (int)this.scrollAmount - this.height - this.headerHeight;
    }

    public void scroll(int i) {
        this.scrollAmount += i;
        this.capYPosition();
        this.yDrag = -2;
    }

    @Override
    public void render(int i, int j, float f) {
        if (this.visible) {
            this.renderBackground();
            int k = this.getScrollbarPosition();
            int l = k + 6;
            this.capYPosition();
            GlStateManager.disableLighting();
            GlStateManager.disableFog();
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBuffer();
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
            tessellator.end();
            int m = this.minX + this.width / 2 - this.getRowWidth() / 2 + 2;
            int n = this.minY + 4 - (int)this.scrollAmount;
            if (this.renderHeader) {
                this.renderHeader(m, n, tessellator);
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
            tessellator.end();
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
            bufferBuilder.vertex(this.minX, this.maxY, 0.0).texture(0.0, 1.0).color(0, 0, 0, 255).nextVertex();
            bufferBuilder.vertex(this.maxX, this.maxY, 0.0).texture(1.0, 1.0).color(0, 0, 0, 255).nextVertex();
            bufferBuilder.vertex(this.maxX, this.maxY - 4, 0.0).texture(1.0, 0.0).color(0, 0, 0, 0).nextVertex();
            bufferBuilder.vertex(this.minX, this.maxY - 4, 0.0).texture(0.0, 0.0).color(0, 0, 0, 0).nextVertex();
            tessellator.end();
            int p = this.getMaxScroll();
            if (p > 0) {
                int q = (int)((float)((this.maxY - this.minY) * (this.maxY - this.minY)) / this.getMaxPosition());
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
            GlStateManager.enableTexture();
            GlStateManager.shadeModel(7424);
            GlStateManager.enableAlphaTest();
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
            int j = this.getItemAtPosition(d, e);
            if (j == -1 && i == 0) {
                this.clickedHeader((int)(d - (this.minX + this.width / 2 - this.getRowWidth() / 2)), (int)(e - this.minY) + (int)this.scrollAmount - 4);
                return true;
            }

            if (j != -1 && this.selectItem(j, i, d, e)) {
                if (this.children().size() > j) {
                    this.setFocused(this.children().get(j));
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
        if (this.getFocused() != null) {
            this.getFocused().mouseReleased(d, e, i);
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

                int j = (int)((float)((this.maxY - this.minY) * (this.maxY - this.minY)) / this.getMaxPosition());
                j = MathHelper.clamp(j, 32, this.maxY - this.minY - 8);
                double k = h / (this.maxY - this.minY - j);
                if (k < 1.0) {
                    k = 1.0;
                }

                this.scrollAmount += g * k;
                this.capYPosition();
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

        this.scrollAmount = this.scrollAmount - f * this.itemHeight / 2.0;
        return true;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (!this.isVisible()) {
            return false;
        } else if (super.keyPressed(i, j, k)) {
            return true;
        } else if (i == 264) {
            this.moveSelection(1);
            return true;
        } else if (i == 265) {
            this.moveSelection(-1);
            return true;
        } else {
            return false;
        }
    }

    protected void moveSelection(int i) {
    }

    @Override
    public boolean charTyped(char c, int i) {
        return !this.isVisible() ? false : super.charTyped(c, i);
    }

    @Override
    public boolean isMouseOver(double d, double e) {
        return this.isMouseInList(d, e);
    }

    public int getRowWidth() {
        return 220;
    }

    protected void renderList(int i, int j, int k, int l, float f) {
        int m = this.getItemCount();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();

        for (int n = 0; n < m; n++) {
            int o = j + n * this.itemHeight + this.headerHeight;
            int p = this.itemHeight - 4;
            if (o > this.maxY || o + p < this.minY) {
                this.updateItemPosition(n, i, o, f);
            }

            if (this.renderSelection && this.isSelectedItem(n)) {
                int q = this.minX + this.width / 2 - this.getRowWidth() / 2;
                int r = this.minX + this.width / 2 + this.getRowWidth() / 2;
                GlStateManager.disableTexture();
                float g = this.isFocused() ? 1.0F : 0.5F;
                GlStateManager.color4f(g, g, g, 1.0F);
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION);
                bufferBuilder.vertex(q, o + p + 2, 0.0).nextVertex();
                bufferBuilder.vertex(r, o + p + 2, 0.0).nextVertex();
                bufferBuilder.vertex(r, o - 2, 0.0).nextVertex();
                bufferBuilder.vertex(q, o - 2, 0.0).nextVertex();
                tessellator.end();
                GlStateManager.color4f(0.0F, 0.0F, 0.0F, 1.0F);
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION);
                bufferBuilder.vertex(q + 1, o + p + 1, 0.0).nextVertex();
                bufferBuilder.vertex(r - 1, o + p + 1, 0.0).nextVertex();
                bufferBuilder.vertex(r - 1, o - 1, 0.0).nextVertex();
                bufferBuilder.vertex(q + 1, o - 1, 0.0).nextVertex();
                tessellator.end();
                GlStateManager.enableTexture();
            }

            this.renderItem(n, i, o, p, k, l, f);
        }
    }

    protected boolean isFocused() {
        return false;
    }

    protected int getScrollbarPosition() {
        return this.width / 2 + 124;
    }

    protected void renderHoleBackground(int i, int j, int k, int l) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        float f = 32.0F;
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        bufferBuilder.vertex(this.minX, j, 0.0).texture(0.0, j / 32.0F).color(64, 64, 64, l).nextVertex();
        bufferBuilder.vertex(this.minX + this.width, j, 0.0).texture(this.width / 32.0F, j / 32.0F).color(64, 64, 64, l).nextVertex();
        bufferBuilder.vertex(this.minX + this.width, i, 0.0).texture(this.width / 32.0F, i / 32.0F).color(64, 64, 64, k).nextVertex();
        bufferBuilder.vertex(this.minX, i, 0.0).texture(0.0, i / 32.0F).color(64, 64, 64, k).nextVertex();
        tessellator.end();
    }

    public void setLeftPos(int i) {
        this.minX = i;
        this.maxX = i + this.width;
    }

    public int getItemHeight() {
        return this.itemHeight;
    }
}

