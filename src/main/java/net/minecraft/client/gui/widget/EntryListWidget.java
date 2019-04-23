package net.minecraft.client.gui.widget;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.AbstractList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractContainerEventHandler;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public abstract class EntryListWidget<E extends EntryListWidget.Entry<E>> extends AbstractContainerEventHandler implements Widget {
    protected static final int DRAG_OUTSIDE = -2;
    protected final Minecraft minecraft;
    protected final int itemHeight;
    private final List<E> children = new EntryListWidget.EntryList();
    protected int width;
    protected int height;
    protected int minY;
    protected int maxY;
    protected int maxX;
    protected int minX;
    protected boolean centerListVertically = true;
    protected int yDrag = -2;
    private double scrollAmount;
    protected boolean renderSelection = true;
    protected boolean renderHeader;
    protected int headerHeight;
    private boolean scrolling;
    private E selected;

    public EntryListWidget(Minecraft minecraft, int i, int j, int k, int l, int m) {
        this.minecraft = minecraft;
        this.width = i;
        this.height = j;
        this.minY = k;
        this.maxY = l;
        this.itemHeight = m;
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

    public int getRowWidth() {
        return 220;
    }

    @Nullable
    public E getSelected() {
        return this.selected;
    }

    public void setSelected(@Nullable E entry) {
        this.selected = entry;
    }

    @Nullable
    public E getFocused() {
        return (E)super.getFocused();
    }

    @Override
    public final List<E> children() {
        return this.children;
    }

    protected final void clearEntries() {
        this.children.clear();
    }

    protected void replaceEntries(Collection<E> collection) {
        this.children.clear();
        this.children.addAll(collection);
    }

    protected E getEntry(int i) {
        return this.children().get(i);
    }

    protected int addEntry(E entry) {
        this.children.add(entry);
        return this.children.size() - 1;
    }

    protected int getItemCount() {
        return this.children().size();
    }

    protected boolean isSelectedItem(int i) {
        return Objects.equals(this.getSelected(), this.children().get(i));
    }

    @Nullable
    protected final E getEntryAtPosition(double d, double e) {
        int i = this.getRowWidth() / 2;
        int j = this.minX + this.width / 2;
        int k = j - i;
        int l = j + i;
        int m = MathHelper.floor(e - this.minY) - this.headerHeight + (int)this.getScrollAmount() - 4;
        int n = m / this.itemHeight;
        return d < this.getScrollbarPosition() && d >= k && d <= l && n >= 0 && m >= 0 && n < this.getItemCount() ? this.children().get(n) : null;
    }

    public void updateSize(int i, int j, int k, int l) {
        this.width = i;
        this.height = j;
        this.minY = k;
        this.maxY = l;
        this.minX = 0;
        this.maxX = i;
    }

    public void setLeftPos(int i) {
        this.minX = i;
        this.maxX = i + this.width;
    }

    protected int getMaxPosition() {
        return this.getItemCount() * this.itemHeight + this.headerHeight;
    }

    protected void clickedHeader(int i, int j) {
    }

    protected void renderHeader(int i, int j, Tessellator tessellator) {
    }

    protected void renderBackground() {
    }

    protected void renderDecorations(int i, int j) {
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        int k = this.getScrollbarPosition();
        int l = k + 6;
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        float g = 32.0F;
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        bufferBuilder.vertex(this.minX, this.maxY, 0.0)
            .texture(this.minX / 32.0F, (this.maxY + (int)this.getScrollAmount()) / 32.0F)
            .color(32, 32, 32, 255)
            .nextVertex();
        bufferBuilder.vertex(this.maxX, this.maxY, 0.0)
            .texture(this.maxX / 32.0F, (this.maxY + (int)this.getScrollAmount()) / 32.0F)
            .color(32, 32, 32, 255)
            .nextVertex();
        bufferBuilder.vertex(this.maxX, this.minY, 0.0)
            .texture(this.maxX / 32.0F, (this.minY + (int)this.getScrollAmount()) / 32.0F)
            .color(32, 32, 32, 255)
            .nextVertex();
        bufferBuilder.vertex(this.minX, this.minY, 0.0)
            .texture(this.minX / 32.0F, (this.minY + (int)this.getScrollAmount()) / 32.0F)
            .color(32, 32, 32, 255)
            .nextVertex();
        tessellator.end();
        int m = this.getRowLeft();
        int n = this.minY + 4 - (int)this.getScrollAmount();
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
            int r = (int)this.getScrollAmount() * (this.maxY - this.minY - q) / p + this.minY;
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

    protected void centerScrollOn(E entry) {
        this.setScrollAmount(this.children().indexOf(entry) * this.itemHeight + this.itemHeight / 2 - (this.maxY - this.minY) / 2);
    }

    protected void ensureVisible(E entry) {
        int i = this.getRowTop(this.children().indexOf(entry));
        int j = i - this.minY - 4 - this.itemHeight;
        if (j < 0) {
            this.scroll(j);
        }

        int k = this.maxY - i - this.itemHeight - this.itemHeight;
        if (k < 0) {
            this.scroll(-k);
        }
    }

    private void scroll(int i) {
        this.setScrollAmount(this.getScrollAmount() + i);
        this.yDrag = -2;
    }

    public double getScrollAmount() {
        return this.scrollAmount;
    }

    public void setScrollAmount(double d) {
        this.scrollAmount = MathHelper.clamp(d, 0.0, this.getMaxScroll());
    }

    private int getMaxScroll() {
        return Math.max(0, this.getMaxPosition() - (this.maxY - this.minY - 4));
    }

    public int getScrollBottom() {
        return (int)this.getScrollAmount() - this.height - this.headerHeight;
    }

    protected void updateScrollingState(double d, double e, int i) {
        this.scrolling = i == 0 && d >= this.getScrollbarPosition() && d < this.getScrollbarPosition() + 6;
    }

    protected int getScrollbarPosition() {
        return this.width / 2 + 124;
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        this.updateScrollingState(d, e, i);
        if (!this.isMouseOver(d, e)) {
            return false;
        }

        E entry = this.getEntryAtPosition(d, e);
        if (entry != null) {
            if (entry.mouseClicked(d, e, i)) {
                this.setFocused(entry);
                this.setDragging(true);
                return true;
            }
        } else if (i == 0) {
            this.clickedHeader((int)(d - (this.minX + this.width / 2 - this.getRowWidth() / 2)), (int)(e - this.minY) + (int)this.getScrollAmount() - 4);
            return true;
        }

        return this.scrolling;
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

        if (i == 0 && this.scrolling) {
            if (e < this.minY) {
                this.setScrollAmount(0.0);
            } else if (e > this.maxY) {
                this.setScrollAmount(this.getMaxScroll());
            } else {
                double h = Math.max(1, this.getMaxScroll());
                int j = this.maxY - this.minY;
                int k = MathHelper.clamp((int)((float)(j * j) / this.getMaxPosition()), 32, j - 8);
                double l = Math.max(1.0, h / (j - k));
                this.setScrollAmount(this.getScrollAmount() + g * l);
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean mouseScrolled(double d, double e, double f) {
        this.setScrollAmount(this.getScrollAmount() - f * this.itemHeight / 2.0);
        return true;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (super.keyPressed(i, j, k)) {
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
        if (!this.children().isEmpty()) {
            int j = this.children().indexOf(this.getSelected());
            int k = MathHelper.clamp(j + i, 0, this.getItemCount() - 1);
            E entry = this.children().get(k);
            this.setSelected(entry);
            this.ensureVisible(entry);
        }
    }

    @Override
    public boolean isMouseOver(double d, double e) {
        return e >= this.minY && e <= this.maxY && d >= this.minX && d <= this.maxX;
    }

    protected void renderList(int i, int j, int k, int l, float f) {
        int m = this.getItemCount();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();

        for (int n = 0; n < m; n++) {
            int o = this.getRowTop(n);
            int p = this.getRowBottom(n);
            if (p >= this.minY && o <= this.maxY) {
                int q = j + n * this.itemHeight + this.headerHeight;
                int r = this.itemHeight - 4;
                E entry = this.getEntry(n);
                int s = this.getRowWidth();
                if (this.renderSelection && this.isSelectedItem(n)) {
                    int t = this.minX + this.width / 2 - s / 2;
                    int u = this.minX + this.width / 2 + s / 2;
                    GlStateManager.disableTexture();
                    float g = this.isFocused() ? 1.0F : 0.5F;
                    GlStateManager.color4f(g, g, g, 1.0F);
                    bufferBuilder.begin(7, DefaultVertexFormat.POSITION);
                    bufferBuilder.vertex(t, q + r + 2, 0.0).nextVertex();
                    bufferBuilder.vertex(u, q + r + 2, 0.0).nextVertex();
                    bufferBuilder.vertex(u, q - 2, 0.0).nextVertex();
                    bufferBuilder.vertex(t, q - 2, 0.0).nextVertex();
                    tessellator.end();
                    GlStateManager.color4f(0.0F, 0.0F, 0.0F, 1.0F);
                    bufferBuilder.begin(7, DefaultVertexFormat.POSITION);
                    bufferBuilder.vertex(t + 1, q + r + 1, 0.0).nextVertex();
                    bufferBuilder.vertex(u - 1, q + r + 1, 0.0).nextVertex();
                    bufferBuilder.vertex(u - 1, q - 1, 0.0).nextVertex();
                    bufferBuilder.vertex(t + 1, q - 1, 0.0).nextVertex();
                    tessellator.end();
                    GlStateManager.enableTexture();
                }

                int v = this.getRowLeft();
                entry.render(n, o, v, s, r, k, l, this.isMouseOver(k, l) && Objects.equals(this.getEntryAtPosition(k, l), entry), f);
            }
        }
    }

    protected int getRowLeft() {
        return this.minX + this.width / 2 - this.getRowWidth() / 2 + 2;
    }

    protected int getRowTop(int i) {
        return this.minY + 4 - (int)this.getScrollAmount() + i * this.itemHeight + this.headerHeight;
    }

    private int getRowBottom(int i) {
        return this.getRowTop(i) + this.itemHeight;
    }

    protected boolean isFocused() {
        return false;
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

    protected E remove(int i) {
        E entry = this.children.get(i);
        return this.removeEntry(this.children.get(i)) ? entry : null;
    }

    protected boolean removeEntry(E entry) {
        boolean bl = this.children.remove(entry);
        if (bl && entry == this.getSelected()) {
            this.setSelected(null);
        }

        return bl;
    }

    @Environment(EnvType.CLIENT)
    public abstract static class Entry<E extends EntryListWidget.Entry<E>> implements GuiEventListener {
        @Deprecated
        EntryListWidget<E> list;

        public abstract void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f);

        @Override
        public boolean isMouseOver(double d, double e) {
            return Objects.equals(this.list.getEntryAtPosition(d, e), this);
        }
    }

    @Environment(EnvType.CLIENT)
    class EntryList extends AbstractList<E> {
        private final List<E> entries = Lists.newArrayList();

        private EntryList() {
        }

        public E get(int i) {
            return this.entries.get(i);
        }

        @Override
        public int size() {
            return this.entries.size();
        }

        public E set(int i, E entry) {
            E entry2 = this.entries.set(i, entry);
            entry.list = EntryListWidget.this;
            return entry2;
        }

        public void add(int i, E entry) {
            this.entries.add(i, entry);
            entry.list = EntryListWidget.this;
        }

        public E remove(int i) {
            return this.entries.remove(i);
        }
    }
}

