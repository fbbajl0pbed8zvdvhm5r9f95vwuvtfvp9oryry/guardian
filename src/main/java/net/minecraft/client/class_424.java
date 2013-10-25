package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ingame.VillagerTradingScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class class_424 extends ButtonWidget {
    private final boolean field_1409;

    public class_424(int var1, int var2, int var3, boolean var4) {
        super(var1, var2, var3, 12, 19, "");
        this.field_1409 = var4;
    }

    @Override
    public void method_21887(MinecraftClient var1, int var2, int var3) {
        if (this.field_22512) {
            var1.getTextureManager().bindTexture(VillagerTradingScreen.method_5596());
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            boolean var4 = var2 >= this.x && var3 >= this.y && var2 < this.x + this.field_22508 && var3 < this.y + this.field_22509;
            int var5 = 0;
            int var6 = 176;
            if (!this.field_22511) {
                var6 += this.field_22508 * 2;
            } else if (var4) {
                var6 += this.field_22508;
            }

            if (!this.field_1409) {
                var5 += this.field_22509;
            }

            this.method_21883(this.x, this.y, var6, var5, this.field_22508, this.field_22509);
        }
    }
}

