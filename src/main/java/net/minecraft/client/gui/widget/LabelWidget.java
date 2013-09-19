package net.minecraft.client.gui.widget;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GLX;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class LabelWidget extends GuiElement {
    protected int width;
    protected int height;
    public int x;
    public int y;
    private ArrayList text;
    private boolean centered;
    public boolean visible;
    private boolean hasBorder;
    private int textColor;
    private int fillColor;
    private int lineColor1;
    private int lineColor2;
    private TextRenderer textRenderer;
    private int offset;

    public void render(Minecraft var1, int var2, int var3) {
        if (this.visible) {
            GL11.glEnable(3042);
            GLX.blendFuncSeparate(770, 771, 1, 0);
            GL11.glBlendFunc(770, 771);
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

