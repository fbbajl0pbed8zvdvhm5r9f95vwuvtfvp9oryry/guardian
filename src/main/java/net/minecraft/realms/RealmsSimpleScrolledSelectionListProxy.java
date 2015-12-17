package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class RealmsSimpleScrolledSelectionListProxy extends ListWidget {
    private final RealmsSimpleScrolledSelectionList delegate;

    public RealmsSimpleScrolledSelectionListProxy(RealmsSimpleScrolledSelectionList realmsSimpleScrolledSelectionList, int i, int j, int k, int l, int m) {
        super(Minecraft.getInstance(), i, j, k, l, m);
        this.delegate = realmsSimpleScrolledSelectionList;
    }

    @Override
    protected int size() {
        return this.delegate.getItemCount();
    }

    @Override
    protected void entryClicked(int i, boolean bl, int j, int k) {
        this.delegate.selectItem(i, bl, j, k);
    }

    @Override
    protected boolean isEntrySelected(int i) {
        return this.delegate.isSelectedItem(i);
    }

    @Override
    protected void renderBackground() {
        this.delegate.renderBackground();
    }

    @Override
    protected void renderEntry(int i, int j, int k, int l, int m, int n) {
        this.delegate.renderItem(i, j, k, l, m, n);
    }

    public int getWidth() {
        return super.width;
    }

    public int getMouseY() {
        return super.mouseY;
    }

    public int getMouseX() {
        return super.mouseX;
    }

    @Override
    protected int getHeight() {
        return this.delegate.getMaxPosition();
    }

    @Override
    protected int getScrollbarPosition() {
        return this.delegate.getScrollbarPosition();
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
    }

    @Override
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
            int m = this.minX + this.width / 2 - this.getRowWidth() / 2 + 2;
            int n = this.minY + 4 - (int)this.scrollAmount;
            if (this.renderHeader) {
                this.renderHeader(m, n, tesselator);
            }

            this.renderList(m, n, i, j);
            GlStateManager.disableDepthTest();
            int o = 4;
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
}

