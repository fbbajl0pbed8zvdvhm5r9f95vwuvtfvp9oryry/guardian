package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.realms.RealmsSimpleScrolledSelectionList;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_7806741 extends ListWidget {
    private final RealmsSimpleScrolledSelectionList f_3624230;

    public C_7806741(RealmsSimpleScrolledSelectionList realmsSimpleScrolledSelectionList, int i, int j, int k, int l, int m) {
        super(Minecraft.getInstance(), i, j, k, l, m);
        this.f_3624230 = realmsSimpleScrolledSelectionList;
    }

    @Override
    protected int size() {
        return this.f_3624230.getItemCount();
    }

    @Override
    protected boolean entryClicked(int i, int j, double d, double e) {
        return this.f_3624230.selectItem(i, j, d, e);
    }

    @Override
    protected boolean isEntrySelected(int i) {
        return this.f_3624230.isSelectedItem(i);
    }

    @Override
    protected void renderBackground() {
        this.f_3624230.renderBackground();
    }

    @Override
    protected void renderEntry(int i, int j, int k, int l, int m, int n, float f) {
        this.f_3624230.renderItem(i, j, k, l, m, n);
    }

    public int m_4131600() {
        return this.width;
    }

    @Override
    protected int getHeight() {
        return this.f_3624230.getMaxPosition();
    }

    @Override
    protected int getScrollbarPosition() {
        return this.f_3624230.getScrollbarPosition();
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
            int o = this.getMaxScroll();
            if (o > 0) {
                int p = (this.maxY - this.minY) * (this.maxY - this.minY) / this.getHeight();
                p = MathHelper.clamp(p, 32, this.maxY - this.minY - 8);
                int q = (int)this.scrollAmount * (this.maxY - this.minY - p) / o + this.minY;
                if (q < this.minY) {
                    q = this.minY;
                }

                bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
                bufferBuilder.vertex(k, this.maxY, 0.0).texture(0.0, 1.0).color(0, 0, 0, 255).nextVertex();
                bufferBuilder.vertex(l, this.maxY, 0.0).texture(1.0, 1.0).color(0, 0, 0, 255).nextVertex();
                bufferBuilder.vertex(l, this.minY, 0.0).texture(1.0, 0.0).color(0, 0, 0, 255).nextVertex();
                bufferBuilder.vertex(k, this.minY, 0.0).texture(0.0, 0.0).color(0, 0, 0, 255).nextVertex();
                tessellator.end();
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
                bufferBuilder.vertex(k, q + p, 0.0).texture(0.0, 1.0).color(128, 128, 128, 255).nextVertex();
                bufferBuilder.vertex(l, q + p, 0.0).texture(1.0, 1.0).color(128, 128, 128, 255).nextVertex();
                bufferBuilder.vertex(l, q, 0.0).texture(1.0, 0.0).color(128, 128, 128, 255).nextVertex();
                bufferBuilder.vertex(k, q, 0.0).texture(0.0, 0.0).color(128, 128, 128, 255).nextVertex();
                tessellator.end();
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
                bufferBuilder.vertex(k, q + p - 1, 0.0).texture(0.0, 1.0).color(192, 192, 192, 255).nextVertex();
                bufferBuilder.vertex(l - 1, q + p - 1, 0.0).texture(1.0, 1.0).color(192, 192, 192, 255).nextVertex();
                bufferBuilder.vertex(l - 1, q, 0.0).texture(1.0, 0.0).color(192, 192, 192, 255).nextVertex();
                bufferBuilder.vertex(k, q, 0.0).texture(0.0, 0.0).color(192, 192, 192, 255).nextVertex();
                tessellator.end();
            }

            this.renderDecorations(i, j);
            GlStateManager.enableTexture();
            GlStateManager.shadeModel(7424);
            GlStateManager.enableAlphaTest();
            GlStateManager.disableBlend();
        }
    }

    @Override
    public boolean mouseScrolled(double d, double e, double f) {
        return this.f_3624230.mouseScrolled(d, e, f) ? true : super.mouseScrolled(d, e, f);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return this.f_3624230.mouseClicked(d, e, i) ? true : super.mouseClicked(d, e, i);
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        return this.f_3624230.mouseReleased(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.f_3624230.mouseDragged(d, e, i, f, g);
    }
}

