package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.render.TextRenderer;

@Environment(EnvType.CLIENT)
public class LabelWidget extends GuiElement implements Widget, GuiEventListener {
    protected int width;
    protected int height;
    public final int x;
    public int y;
    private final List<String> text;
    private boolean centered;
    public boolean visible;
    private boolean hasBorder;
    private final int textColor;
    private int fillColor;
    private int lineColor1;
    private int lineColor2;
    private final TextRenderer textRenderer;
    private int offset;

    @Override
    public void render(int i, int j, float f) {
        if (this.visible) {
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
            );
            this.renderBorder(i, j, f);
            int k = this.y + this.height / 2 + this.offset / 2;
            int l = k - this.text.size() * 10 / 2;

            for (int m = 0; m < this.text.size(); m++) {
                if (this.centered) {
                    this.drawCenteredString(this.textRenderer, this.text.get(m), this.x + this.width / 2, l + m * 10, this.textColor);
                } else {
                    this.drawString(this.textRenderer, this.text.get(m), this.x, l + m * 10, this.textColor);
                }
            }
        }
    }

    protected void renderBorder(int i, int j, float f) {
        if (this.hasBorder) {
            int k = this.width + this.offset * 2;
            int l = this.height + this.offset * 2;
            int m = this.x - this.offset;
            int n = this.y - this.offset;
            fill(m, n, m + k, n + l, this.fillColor);
            this.drawHorizontalLine(m, m + k, n, this.lineColor1);
            this.drawHorizontalLine(m, m + k, n + l, this.lineColor2);
            this.drawVerticalLine(m, n, n + l, this.lineColor1);
            this.drawVerticalLine(m + k, n, n + l, this.lineColor2);
        }
    }

    @Override
    public boolean m_7947581(double d, double e) {
        return this.visible && d >= this.x && d < this.x + this.width && e >= this.y && e < this.y + this.height;
    }
}

