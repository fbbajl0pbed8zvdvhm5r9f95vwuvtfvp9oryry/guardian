package net.minecraft.client.gui.widget;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class LabelWidget extends GuiElement {
    protected int width = 200;
    protected int height = 20;
    public int x;
    public int y;
    private List text;
    public int id;
    private boolean centered;
    public boolean visible = true;
    private boolean hasBorder;
    private int textColor;
    private int fillColor;
    private int lineColor1;
    private int lineColor2;
    private TextRenderer textRenderer;
    private int offset;

    public LabelWidget(TextRenderer var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        this.textRenderer = var1;
        this.id = var2;
        this.x = var3;
        this.y = var4;
        this.width = var5;
        this.height = var6;
        this.text = Lists.newArrayList();
        this.centered = false;
        this.hasBorder = false;
        this.textColor = var7;
        this.fillColor = -1;
        this.lineColor1 = -1;
        this.lineColor2 = -1;
        this.offset = 0;
    }

    public void add(String var1) {
        this.text.add(I18n.translate(var1));
    }

    public LabelWidget setCentered() {
        this.centered = true;
        return this;
    }

    public void render(Minecraft var1, int var2, int var3) {
        if (this.visible) {
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            GlStateManager.blendFunc(770, 771);
            this.renderBorder(var1, var2, var3);
            int var4 = this.y + this.height / 2 + this.offset / 2;
            int var5 = var4 - this.text.size() * 10 / 2;

            for (int var6 = 0; var6 < this.text.size(); var6++) {
                if (this.centered) {
                    this.drawCenteredString(this.textRenderer, (String)this.text.get(var6), this.x + this.width / 2, var5 + var6 * 10, this.textColor);
                } else {
                    this.drawString(this.textRenderer, (String)this.text.get(var6), this.x, var5 + var6 * 10, this.textColor);
                }
            }
        }
    }

    protected void renderBorder(Minecraft var1, int var2, int var3) {
        if (this.hasBorder) {
            int var4 = this.width + this.offset * 2;
            int var5 = this.height + this.offset * 2;
            int var6 = this.x - this.offset;
            int var7 = this.y - this.offset;
            fill(var6, var7, var6 + var4, var7 + var5, this.fillColor);
            this.drawHorizontalLine(var6, var6 + var4, var7, this.lineColor1);
            this.drawHorizontalLine(var6, var6 + var4, var7 + var5, this.lineColor2);
            this.drawVerticalLine(var6, var7, var7 + var5, this.lineColor1);
            this.drawVerticalLine(var6 + var4, var7, var7 + var5, this.lineColor2);
        }
    }
}

