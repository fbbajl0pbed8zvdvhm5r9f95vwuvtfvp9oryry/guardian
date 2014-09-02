package net.minecraft.client.gui.widget;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class LabelWidget extends DrawableHelper {
    protected int width = 200;
    protected int height = 20;
    public int x;
    public int y;
    private List texts;
    public int id;
    private boolean centered;
    public boolean visible = true;
    private boolean hasBorderer;
    private int color;
    private int backgroundColor;
    private int upperRightColor;
    private int lowerLeftColor;
    private TextRenderer textRenderer;
    private int borderThickness;

    public LabelWidget(TextRenderer var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        this.textRenderer = var1;
        this.id = var2;
        this.x = var3;
        this.y = var4;
        this.width = var5;
        this.height = var6;
        this.texts = Lists.newArrayList();
        this.centered = false;
        this.hasBorderer = false;
        this.color = var7;
        this.backgroundColor = -1;
        this.upperRightColor = -1;
        this.lowerLeftColor = -1;
        this.borderThickness = 0;
    }

    public void addLine(String var1) {
        this.texts.add(I18n.translate(var1));
    }

    public LabelWidget centered() {
        this.centered = true;
        return this;
    }

    public void render(MinecraftClient var1, int var2, int var3) {
        if (this.visible) {
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            this.renderBorder(var1, var2, var3);
            int var4 = this.y + this.height / 2 + this.borderThickness / 2;
            int var5 = var4 - this.texts.size() * 10 / 2;

            for (int var6 = 0; var6 < this.texts.size(); var6++) {
                if (this.centered) {
                    this.drawCenteredString(this.textRenderer, (String)this.texts.get(var6), this.x + this.width / 2, var5 + var6 * 10, this.color);
                } else {
                    this.drawWithShadow(this.textRenderer, (String)this.texts.get(var6), this.x, var5 + var6 * 10, this.color);
                }
            }
        }
    }

    protected void renderBorder(MinecraftClient var1, int var2, int var3) {
        if (this.hasBorderer) {
            int var4 = this.width + this.borderThickness * 2;
            int var5 = this.height + this.borderThickness * 2;
            int var6 = this.x - this.borderThickness;
            int var7 = this.y - this.borderThickness;
            fill(var6, var7, var6 + var4, var7 + var5, this.backgroundColor);
            this.drawHorizontalLine(var6, var6 + var4, var7, this.upperRightColor);
            this.drawHorizontalLine(var6, var6 + var4, var7 + var5, this.lowerLeftColor);
            this.drawVerticalLine(var6, var7, var7 + var5, this.upperRightColor);
            this.drawVerticalLine(var6 + var4, var7, var7 + var5, this.lowerLeftColor);
        }
    }
}

