package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GLX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ButtonWidget extends DrawableHelper {
    protected static final Identifier field_22507 = new Identifier("textures/gui/widgets.png");
    protected int field_22508 = 200;
    protected int field_22509 = 20;
    public int x;
    public int y;
    public String field_22510;
    public int id;
    public boolean field_22511 = true;
    public boolean field_22512 = true;
    protected boolean field_22513;

    public ButtonWidget(int var1, int var2, int var3, String var4) {
        this(var1, var2, var3, 200, 20, var4);
    }

    public ButtonWidget(int var1, int var2, int var3, int var4, int var5, String var6) {
        this.id = var1;
        this.x = var2;
        this.y = var3;
        this.field_22508 = var4;
        this.field_22509 = var5;
        this.field_22510 = var6;
    }

    protected int method_21889(boolean var1) {
        byte var2 = 1;
        if (!this.field_22511) {
            var2 = 0;
        } else if (var1) {
            var2 = 2;
        }

        return var2;
    }

    public void method_21887(MinecraftClient var1, int var2, int var3) {
        if (this.field_22512) {
            TextRenderer var4 = var1.textRenderer;
            var1.getTextureManager().bindTexture(field_22507);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.field_22513 = var2 >= this.x && var3 >= this.y && var2 < this.x + this.field_22508 && var3 < this.y + this.field_22509;
            int var5 = this.method_21889(this.field_22513);
            GL11.glEnable(3042);
            GLX.glBlendFuncSeparate(770, 771, 1, 0);
            GL11.glBlendFunc(770, 771);
            this.method_21883(this.x, this.y, 0, 46 + var5 * 20, this.field_22508 / 2, this.field_22509);
            this.method_21883(this.x + this.field_22508 / 2, this.y, 200 - this.field_22508 / 2, 46 + var5 * 20, this.field_22508 / 2, this.field_22509);
            this.method_21892(var1, var2, var3);
            int var6 = 14737632;
            if (!this.field_22511) {
                var6 = 10526880;
            } else if (this.field_22513) {
                var6 = 16777120;
            }

            this.method_21881(var4, this.field_22510, this.x + this.field_22508 / 2, this.y + (this.field_22509 - 8) / 2, var6);
        }
    }

    protected void method_21892(MinecraftClient var1, int var2, int var3) {
    }

    public void method_21886(int var1, int var2) {
    }

    public boolean method_21893(MinecraftClient var1, int var2, int var3) {
        return this.field_22511 && this.field_22512 && var2 >= this.x && var3 >= this.y && var2 < this.x + this.field_22508 && var3 < this.y + this.field_22509;
    }

    public boolean method_21885() {
        return this.field_22513;
    }

    public void method_21891(int var1, int var2) {
    }

    public void method_21888(SoundManager var1) {
        var1.play(PositionedSoundInstance.master(new Identifier("gui.button.press"), 1.0F));
    }

    public int method_21890() {
        return this.field_22508;
    }
}

