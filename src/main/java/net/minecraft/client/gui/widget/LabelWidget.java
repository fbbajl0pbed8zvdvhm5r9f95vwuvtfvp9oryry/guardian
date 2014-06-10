package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GLX;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class LabelWidget extends DrawableHelper {
    protected int width;
    protected int height;
    public int x;
    public int y;
    private ArrayList field_7720;
    private boolean centered;
    public boolean visible;
    private boolean hasBorderer;
    private int color;
    private int backgroundColor;
    private int upperRightColor;
    private int lowerLeftColor;
    private TextRenderer textRenderer;
    private int borderThickness;

    public void render(MinecraftClient var1, int var2, int var3) {
        if (this.visible) {
            GL11.glEnable(3042);
            GLX.glBlendFuncSeparate(770, 771, 1, 0);
            GL11.glBlendFunc(770, 771);
            this.renderBorder(var1, var2, var3);
            int var4 = this.y + this.height / 2 + this.borderThickness / 2;
            int var5 = var4 - this.field_7720.size() * 10 / 2;

            for (int var6 = 0; var6 < this.field_7720.size(); var6++) {
                if (this.centered) {
                    this.drawCenteredString(this.textRenderer, (String)this.field_7720.get(var6), this.x + this.width / 2, var5 + var6 * 10, this.color);
                } else {
                    this.drawWithShadow(this.textRenderer, (String)this.field_7720.get(var6), this.x, var5 + var6 * 10, this.color);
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

