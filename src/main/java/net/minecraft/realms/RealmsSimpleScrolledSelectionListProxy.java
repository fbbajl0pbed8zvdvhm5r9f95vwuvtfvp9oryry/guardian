package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class RealmsSimpleScrolledSelectionListProxy extends ListWidget {
    private final RealmsSimpleScrolledSelectionList delegate;

    public RealmsSimpleScrolledSelectionListProxy(RealmsSimpleScrolledSelectionList var1, int var2, int var3, int var4, int var5, int var6) {
        super(Minecraft.getInstance(), var2, var3, var4, var5, var6);
        this.delegate = var1;
    }

    @Override
    protected int size() {
        return this.delegate.getItemCount();
    }

    @Override
    protected void entryClicked(int var1, boolean var2, int var3, int var4) {
        this.delegate.selectItem(var1, var2, var3, var4);
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return this.delegate.isSelectedItem(var1);
    }

    @Override
    protected void renderBackground() {
        this.delegate.renderBackground();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.delegate.renderItem(var1, var2, var3, var4, var5, var6);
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
            int var8 = this.minX + this.width / 2 - this.getRowWidth() / 2 + 2;
            int var9 = this.minY + 4 - (int)this.scrollAmount;
            if (this.renderHeader) {
                this.renderHeader(var8, var9, var6);
            }

            this.renderList(var8, var9, var1, var2);
            GlStateManager.disableDepthTest();
            byte var10 = 4;
            this.renderHoleBackground(0, this.minY, 255, 255);
            this.renderHoleBackground(this.maxY, this.height, 255, 255);
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 0, 1);
            GlStateManager.disableAlphaTest();
            GlStateManager.shadeModel(7425);
            GlStateManager.disableTexture();
            int var11 = this.getMaxScroll();
            if (var11 > 0) {
                int var12 = (this.maxY - this.minY) * (this.maxY - this.minY) / this.getHeight();
                var12 = MathHelper.clamp(var12, 32, this.maxY - this.minY - 8);
                int var13 = (int)this.scrollAmount * (this.maxY - this.minY - var12) / var11 + this.minY;
                if (var13 < this.minY) {
                    var13 = this.minY;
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
                var7.vertex(var4, var13 + var12, 0.0, 0.0, 1.0);
                var7.vertex(var5, var13 + var12, 0.0, 1.0, 1.0);
                var7.vertex(var5, var13, 0.0, 1.0, 0.0);
                var7.vertex(var4, var13, 0.0, 0.0, 0.0);
                var6.end();
                var7.begin();
                var7.color(12632256, 255);
                var7.vertex(var4, var13 + var12 - 1, 0.0, 0.0, 1.0);
                var7.vertex(var5 - 1, var13 + var12 - 1, 0.0, 1.0, 1.0);
                var7.vertex(var5 - 1, var13, 0.0, 1.0, 0.0);
                var7.vertex(var4, var13, 0.0, 0.0, 0.0);
                var6.end();
            }

            this.renderDecorations(var1, var2);
            GlStateManager.enableTexture();
            GlStateManager.shadeModel(7424);
            GlStateManager.enableAlphaTest();
            GlStateManager.disableBlend();
        }
    }
}

