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
    protected static final int f_43273049 = -2;
    protected final Minecraft minecraft;
    protected final int itemHeight;
    private final List<E> children = new EntryListWidget.EntryList();
    protected int width;
    protected int height;
    protected int minY;
    protected int maxY;
    protected int maxX;
    protected int minX;
    protected boolean f_34096147 = true;
    protected int f_65982038 = -2;
    private double f_77547449;
    protected boolean renderSelectionHighlight = true;
    protected boolean renderHeader;
    protected int headerHeight;
    private boolean f_49694382;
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
    public E m_18761187() {
        return (E)super.m_47978329();
    }

    @Override
    public final List<E> getChildren() {
        return this.children;
    }

    protected final void clear() {
        this.children.clear();
    }

    protected void m_78210090(Collection<E> collection) {
        this.children.clear();
        this.children.addAll(collection);
    }

    protected E getEntry(int i) {
        return this.getChildren().get(i);
    }

    protected int add(E entry) {
        this.children.add(entry);
        return this.children.size() - 1;
    }

    protected int size() {
        return this.getChildren().size();
    }

    protected boolean isSelected(int i) {
        return Objects.equals(this.getSelected(), this.getChildren().get(i));
    }

    @Nullable
    protected final E getEntryAt(double d, double e) {
        int i = this.getRowWidth() / 2;
        int j = this.minX + this.width / 2;
        int k = j - i;
        int l = j + i;
        int m = MathHelper.floor(e - this.minY) - this.headerHeight + (int)this.m_90350902() - 4;
        int n = m / this.itemHeight;
        return d < this.m_16236042() && d >= k && d <= l && n >= 0 && m >= 0 && n < this.size() ? this.getChildren().get(n) : null;
    }

    public void setBounds(int i, int j, int k, int l) {
        this.width = i;
        this.height = j;
        this.minY = k;
        this.maxY = l;
        this.minX = 0;
        this.maxX = i;
    }

    public void setX(int i) {
        this.minX = i;
        this.maxX = i + this.width;
    }

    protected int getHeight() {
        return this.size() * this.itemHeight + this.headerHeight;
    }

    protected void m_83563480(int i, int j) {
    }

    protected void m_75410398(int i, int j, Tessellator tessellator) {
    }

    protected void m_73025081() {
    }

    protected void m_66012864(int i, int j) {
    }

    @Override
    public void render(int i, int j, float f) {
        this.m_73025081();
        int k = this.m_16236042();
        int l = k + 6;
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        float g = 32.0F;
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        bufferBuilder.vertex(this.minX, this.maxY, 0.0)
            .texture(this.minX / 32.0F, (this.maxY + (int)this.m_90350902()) / 32.0F)
            .color(32, 32, 32, 255)
            .nextVertex();
        bufferBuilder.vertex(this.maxX, this.maxY, 0.0)
            .texture(this.maxX / 32.0F, (this.maxY + (int)this.m_90350902()) / 32.0F)
            .color(32, 32, 32, 255)
            .nextVertex();
        bufferBuilder.vertex(this.maxX, this.minY, 0.0)
            .texture(this.maxX / 32.0F, (this.minY + (int)this.m_90350902()) / 32.0F)
            .color(32, 32, 32, 255)
            .nextVertex();
        bufferBuilder.vertex(this.minX, this.minY, 0.0)
            .texture(this.minX / 32.0F, (this.minY + (int)this.m_90350902()) / 32.0F)
            .color(32, 32, 32, 255)
            .nextVertex();
        tessellator.end();
        int m = this.m_26712707();
        int n = this.minY + 4 - (int)this.m_90350902();
        if (this.renderHeader) {
            this.m_75410398(m, n, tessellator);
        }

        this.m_53703769(m, n, i, j, f);
        GlStateManager.disableDepth();
        this.m_63256282(0, this.minY, 255, 255);
        this.m_63256282(this.maxY, this.height, 255, 255);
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
        int p = this.m_08121802();
        if (p > 0) {
            int q = (int)((float)((this.maxY - this.minY) * (this.maxY - this.minY)) / this.getHeight());
            q = MathHelper.clamp(q, 32, this.maxY - this.minY - 8);
            int r = (int)this.m_90350902() * (this.maxY - this.minY - q) / p + this.minY;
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

        this.m_66012864(i, j);
        GlStateManager.enableBoundTexture();
        GlStateManager.shadeModel(7424);
        GlStateManager.enableAlphaFunc();
        GlStateManager.disableBlend();
    }

    protected void m_47225689(E entry) {
        this.m_43055016(this.getChildren().indexOf(entry) * this.itemHeight + this.itemHeight / 2 - (this.maxY - this.minY) / 2);
    }

    protected void m_20508200(E entry) {
        int i = this.m_07834828(this.getChildren().indexOf(entry));
        int j = i - this.minY - 4 - this.itemHeight;
        if (j < 0) {
            this.m_35637805(j);
        }

        int k = this.maxY - i - this.itemHeight - this.itemHeight;
        if (k < 0) {
            this.m_35637805(-k);
        }
    }

    private void m_35637805(int i) {
        this.m_43055016(this.m_90350902() + i);
        this.f_65982038 = -2;
    }

    public double m_90350902() {
        return this.f_77547449;
    }

    public void m_43055016(double d) {
        this.f_77547449 = MathHelper.clamp(d, 0.0, this.m_08121802());
    }

    private int m_08121802() {
        return Math.max(0, this.getHeight() - (this.maxY - this.minY - 4));
    }

    public int m_15086372() {
        return (int)this.m_90350902() - this.height - this.headerHeight;
    }

    protected void m_62970063(double d, double e, int i) {
        this.f_49694382 = i == 0 && d >= this.m_16236042() && d < this.m_16236042() + 6;
    }

    protected int m_16236042() {
        return this.width / 2 + 124;
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        this.m_62970063(d, e, i);
        if (!this.m_74503738(d, e)) {
            return false;
        }

        E entry = this.getEntryAt(d, e);
        if (entry != null) {
            if (entry.mouseClicked(d, e, i)) {
                this.setFocused(entry);
                this.setDragging(true);
                return true;
            }
        } else if (i == 0) {
            this.m_83563480((int)(d - (this.minX + this.width / 2 - this.getRowWidth() / 2)), (int)(e - this.minY) + (int)this.m_90350902() - 4);
            return true;
        }

        return this.f_49694382;
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        if (this.m_18761187() != null) {
            this.m_18761187().mouseReleased(d, e, i);
        }

        return false;
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        if (super.mouseDragged(d, e, i, f, g)) {
            return true;
        }

        if (i == 0 && this.f_49694382) {
            if (e < this.minY) {
                this.m_43055016(0.0);
            } else if (e > this.maxY) {
                this.m_43055016(this.m_08121802());
            } else {
                double h = Math.max(1, this.m_08121802());
                int j = this.maxY - this.minY;
                int k = MathHelper.clamp((int)((float)(j * j) / this.getHeight()), 32, j - 8);
                double l = Math.max(1.0, h / (j - k));
                this.m_43055016(this.m_90350902() + g * l);
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean mouseScrolled(double d, double e, double f) {
        this.m_43055016(this.m_90350902() - f * this.itemHeight / 2.0);
        return true;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (super.keyPressed(i, j, k)) {
            return true;
        } else if (i == 264) {
            this.m_64376010(1);
            return true;
        } else if (i == 265) {
            this.m_64376010(-1);
            return true;
        } else {
            return false;
        }
    }

    protected void m_64376010(int i) {
        if (!this.getChildren().isEmpty()) {
            int j = this.getChildren().indexOf(this.getSelected());
            int k = MathHelper.clamp(j + i, 0, this.size() - 1);
            E entry = this.getChildren().get(k);
            this.setSelected(entry);
            this.m_20508200(entry);
        }
    }

    @Override
    public boolean m_74503738(double d, double e) {
        return e >= this.minY && e <= this.maxY && d >= this.minX && d <= this.maxX;
    }

    protected void m_53703769(int i, int j, int k, int l, float f) {
        int m = this.size();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();

        for (int n = 0; n < m; n++) {
            int o = this.m_07834828(n);
            int p = this.m_42533237(n);
            if (p >= this.minY && o <= this.maxY) {
                int q = j + n * this.itemHeight + this.headerHeight;
                int r = this.itemHeight - 4;
                E entry = this.getEntry(n);
                int s = this.getRowWidth();
                if (this.renderSelectionHighlight && this.isSelected(n)) {
                    int t = this.minX + this.width / 2 - s / 2;
                    int u = this.minX + this.width / 2 + s / 2;
                    GlStateManager.disableBoundTexture();
                    float g = this.m_11149223() ? 1.0F : 0.5F;
                    GlStateManager.color(g, g, g, 1.0F);
                    bufferBuilder.begin(7, DefaultVertexFormat.POSITION);
                    bufferBuilder.vertex(t, q + r + 2, 0.0).nextVertex();
                    bufferBuilder.vertex(u, q + r + 2, 0.0).nextVertex();
                    bufferBuilder.vertex(u, q - 2, 0.0).nextVertex();
                    bufferBuilder.vertex(t, q - 2, 0.0).nextVertex();
                    tessellator.end();
                    GlStateManager.color(0.0F, 0.0F, 0.0F, 1.0F);
                    bufferBuilder.begin(7, DefaultVertexFormat.POSITION);
                    bufferBuilder.vertex(t + 1, q + r + 1, 0.0).nextVertex();
                    bufferBuilder.vertex(u - 1, q + r + 1, 0.0).nextVertex();
                    bufferBuilder.vertex(u - 1, q - 1, 0.0).nextVertex();
                    bufferBuilder.vertex(t + 1, q - 1, 0.0).nextVertex();
                    tessellator.end();
                    GlStateManager.enableBoundTexture();
                }

                int v = this.m_26712707();
                entry.m_79286027(n, o, v, s, r, k, l, this.m_74503738(k, l) && Objects.equals(this.getEntryAt(k, l), entry), f);
            }
        }
    }

    protected int m_26712707() {
        return this.minX + this.width / 2 - this.getRowWidth() / 2 + 2;
    }

    protected int m_07834828(int i) {
        return this.minY + 4 - (int)this.m_90350902() + i * this.itemHeight + this.headerHeight;
    }

    private int m_42533237(int i) {
        return this.m_07834828(i) + this.itemHeight;
    }

    protected boolean m_11149223() {
        return false;
    }

    protected void m_63256282(int i, int j, int k, int l) {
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

    protected E m_95536423(int i) {
        E entry = this.children.get(i);
        return this.m_49998955(this.children.get(i)) ? entry : null;
    }

    protected boolean m_49998955(E entry) {
        boolean bl = this.children.remove(entry);
        if (bl && entry == this.getSelected()) {
            this.setSelected(null);
        }

        return bl;
    }

    @Environment(EnvType.CLIENT)
    public abstract static class Entry<E extends EntryListWidget.Entry<E>> implements GuiEventListener {
        @Deprecated
        EntryListWidget<E> f_03802276;

        public abstract void m_79286027(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f);

        @Override
        public boolean m_74503738(double d, double e) {
            return Objects.equals(this.f_03802276.getEntryAt(d, e), this);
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
            entry.f_03802276 = EntryListWidget.this;
            return entry2;
        }

        public void add(int i, E entry) {
            this.entries.add(i, entry);
            entry.f_03802276 = EntryListWidget.this;
        }

        public E remove(int i) {
            return this.entries.remove(i);
        }
    }
}

