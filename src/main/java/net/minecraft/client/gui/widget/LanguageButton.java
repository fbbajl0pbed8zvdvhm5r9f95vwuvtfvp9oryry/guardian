package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class LanguageButton extends ButtonWidget {
    public LanguageButton(int var1, int var2, int var3) {
        super(var1, var2, var3, 20, 20, "");
    }

    @Override
    public void method_21887(MinecraftClient var1, int var2, int var3) {
        if (this.field_22512) {
            var1.getTextureManager().bindTexture(ButtonWidget.field_22507);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            boolean var4 = var2 >= this.x && var3 >= this.y && var2 < this.x + this.field_22508 && var3 < this.y + this.field_22509;
            int var5 = 106;
            if (var4) {
                var5 += this.field_22509;
            }

            this.method_21883(this.x, this.y, 0, var5, this.field_22508, this.field_22509);
        }
    }
}

