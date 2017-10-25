package net.minecraft.client.gui.widget;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class LabelWidget extends GuiElement implements GuiEventListener {
    protected int width = 200;
    protected int height = 20;
    public int x;
    public int y;
    private final List<String> text;
    public int id;
    private boolean centered;
    public boolean visible = true;
    private boolean hasBorder;
    private final int textColor;
    private int fillColor;
    private int lineColor1;
    private int lineColor2;
    private final TextRenderer textRenderer;
    private int offset;

    public LabelWidget(TextRenderer textRenderer, int i, int j, int k, int l, int m, int n) {
        this.textRenderer = textRenderer;
        this.id = i;
        this.x = j;
        this.y = k;
        this.width = l;
        this.height = m;
        this.text = Lists.newArrayList();
        this.centered = false;
        this.hasBorder = false;
        this.textColor = n;
        this.fillColor = -1;
        this.lineColor1 = -1;
        this.lineColor2 = -1;
        this.offset = 0;
    }

    public void add(String string) {
        this.text.add(I18n.translate(string));
    }

    public LabelWidget setCentered() {
        this.centered = true;
        return this;
    }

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
}

