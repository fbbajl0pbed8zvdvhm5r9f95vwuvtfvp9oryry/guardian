package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.realms.RealmsSimpleScrolledSelectionList;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class DelegatingRealmsSimpleScrolledSelectionListWidget extends ListWidget {
    private final RealmsSimpleScrolledSelectionList list;

    public DelegatingRealmsSimpleScrolledSelectionListWidget(RealmsSimpleScrolledSelectionList var1, int var2, int var3, int var4, int var5, int var6) {
        super(MinecraftClient.getInstance(), var2, var3, var4, var5, var6);
        this.list = var1;
    }

    @Override
    protected int getEntryCount() {
        return this.list.getItemCount();
    }

    @Override
    protected void selectEntry(int var1, boolean var2, int var3, int var4) {
        this.list.selectItem(var1, var2, var3, var4);
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return this.list.isSelectedItem(var1);
    }

    @Override
    protected void renderBackground() {
        this.list.renderBackground();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.list.renderItem(var1, var2, var3, var4, var5, var6);
    }

    public int getWidth() {
        return super.width;
    }

    public int getLastMouseY() {
        return super.lastMouseY;
    }

    public int getLastMouseX() {
        return super.lastMouseX;
    }

    @Override
    protected int getMaxPosition() {
        return this.list.getMaxPosition();
    }

    @Override
    protected int getScrollbarPosition() {
        return this.list.getScrollbarPosition();
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
    }

    @Override
    public void render(int var1, int var2, float var3) {
        if (this.visible) {
            this.lastMouseX = var1;
            this.lastMouseY = var2;
            this.renderBackground();
            int var4 = this.getScrollbarPosition();
            int var5 = var4 + 6;
            this.capYPosition();
            GlStateManager.disableLighting();
            GlStateManager.disableFog();
            Tessellator var6 = Tessellator.getInstance();
            BufferBuilder var7 = var6.getBuffer();
            int var8 = this.xStart + this.width / 2 - this.getRowWidth() / 2 + 2;
            int var9 = this.yStart + 4 - (int)this.scrollAmount;
            if (this.renderHeader) {
                this.renderHeader(var8, var9, var6);
            }

            this.renderList(var8, var9, var1, var2);
            GlStateManager.disableDepthTest();
            byte var10 = 4;
            this.renderHoleBackground(0, this.yStart, 255, 255);
            this.renderHoleBackground(this.yEnd, this.height, 255, 255);
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 0, 1);
            GlStateManager.disableAlphaTest();
            GlStateManager.shadeModel(7425);
            GlStateManager.disableTexture();
            int var11 = this.getMaxScroll();
            if (var11 > 0) {
                int var12 = (this.yEnd - this.yStart) * (this.yEnd - this.yStart) / this.getMaxPosition();
                var12 = MathHelper.clamp(var12, 32, this.yEnd - this.yStart - 8);
                int var13 = (int)this.scrollAmount * (this.yEnd - this.yStart - var12) / var11 + this.yStart;
                if (var13 < this.yStart) {
                    var13 = this.yStart;
                }

                var7.method_21806();
                var7.method_21800(0, 255);
                var7.method_9728(var4, this.yEnd, 0.0, 0.0, 1.0);
                var7.method_9728(var5, this.yEnd, 0.0, 1.0, 1.0);
                var7.method_9728(var5, this.yStart, 0.0, 1.0, 0.0);
                var7.method_9728(var4, this.yStart, 0.0, 0.0, 0.0);
                var6.method_9927();
                var7.method_21806();
                var7.method_21800(8421504, 255);
                var7.method_9728(var4, var13 + var12, 0.0, 0.0, 1.0);
                var7.method_9728(var5, var13 + var12, 0.0, 1.0, 1.0);
                var7.method_9728(var5, var13, 0.0, 1.0, 0.0);
                var7.method_9728(var4, var13, 0.0, 0.0, 0.0);
                var6.method_9927();
                var7.method_21806();
                var7.method_21800(12632256, 255);
                var7.method_9728(var4, var13 + var12 - 1, 0.0, 0.0, 1.0);
                var7.method_9728(var5 - 1, var13 + var12 - 1, 0.0, 1.0, 1.0);
                var7.method_9728(var5 - 1, var13, 0.0, 1.0, 0.0);
                var7.method_9728(var4, var13, 0.0, 0.0, 0.0);
                var6.method_9927();
            }

            this.renderDecorations(var1, var2);
            GlStateManager.enableTexture();
            GlStateManager.shadeModel(7424);
            GlStateManager.enableAlphaTest();
            GlStateManager.disableBlend();
        }
    }
}

