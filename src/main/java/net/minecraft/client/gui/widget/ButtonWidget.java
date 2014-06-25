package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.sound.system.SoundManager;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ButtonWidget extends GuiElement {
    protected static final Identifier WIDGETS_LOCATION = new Identifier("textures/gui/widgets.png");
    protected int width = 200;
    protected int height = 20;
    public int x;
    public int y;
    public String message;
    public int id;
    public boolean active = true;
    public boolean visible = true;
    protected boolean hovered;

    public ButtonWidget(int var1, int var2, int var3, String var4) {
        this(var1, var2, var3, 200, 20, var4);
    }

    public ButtonWidget(int var1, int var2, int var3, int var4, int var5, String var6) {
        this.id = var1;
        this.x = var2;
        this.y = var3;
        this.width = var4;
        this.height = var5;
        this.message = var6;
    }

    protected int getYImage(boolean var1) {
        byte var2 = 1;
        if (!this.active) {
            var2 = 0;
        } else if (var1) {
            var2 = 2;
        }

        return var2;
    }

    public void render(Minecraft var1, int var2, int var3) {
        if (this.visible) {
            TextRenderer var4 = var1.textRenderer;
            var1.getTextureManager().bind(WIDGETS_LOCATION);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.hovered = var2 >= this.x && var3 >= this.y && var2 < this.x + this.width && var3 < this.y + this.height;
            int var5 = this.getYImage(this.hovered);
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            GlStateManager.blendFunc(770, 771);
            this.drawTexture(this.x, this.y, 0, 46 + var5 * 20, this.width / 2, this.height);
            this.drawTexture(this.x + this.width / 2, this.y, 200 - this.width / 2, 46 + var5 * 20, this.width / 2, this.height);
            this.renderBackground(var1, var2, var3);
            int var6 = 14737632;
            if (!this.active) {
                var6 = 10526880;
            } else if (this.hovered) {
                var6 = 16777120;
            }

            this.drawCenteredString(var4, this.message, this.x + this.width / 2, this.y + (this.height - 8) / 2, var6);
        }
    }

    protected void renderBackground(Minecraft var1, int var2, int var3) {
    }

    public void mouseReleased(int var1, int var2) {
    }

    public boolean mouseClicked(Minecraft var1, int var2, int var3) {
        return this.active && this.visible && var2 >= this.x && var3 >= this.y && var2 < this.x + this.width && var3 < this.y + this.height;
    }

    public boolean isHovered() {
        return this.hovered;
    }

    public void renderTooltip(int var1, int var2) {
    }

    public void playClickSound(SoundManager var1) {
        var1.play(SimpleSoundInstance.of(new Identifier("gui.button.press"), 1.0F));
    }

    public int getWidth() {
        return this.width;
    }

    public void setWidth(int var1) {
        this.width = var1;
    }
}

