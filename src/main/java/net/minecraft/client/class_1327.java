package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ingame.BeaconScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class class_1327 extends ButtonWidget {
    private final Identifier field_6304;
    private final int field_5115;
    private final int field_5116;
    private boolean field_5117;

    protected class_1327(int var1, int var2, int var3, Identifier var4, int var5, int var6) {
        super(var1, var2, var3, 22, 22, "");
        this.field_6304 = var4;
        this.field_5115 = var5;
        this.field_5116 = var6;
    }

    @Override
    public void method_21887(MinecraftClient var1, int var2, int var3) {
        if (this.field_22512) {
            var1.getTextureManager().bindTexture(BeaconScreen.method_5593());
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.field_22513 = var2 >= this.x && var3 >= this.y && var2 < this.x + this.field_22508 && var3 < this.y + this.field_22509;
            short var4 = 219;
            int var5 = 0;
            if (!this.field_22511) {
                var5 += this.field_22508 * 2;
            } else if (this.field_5117) {
                var5 += this.field_22508 * 1;
            } else if (this.field_22513) {
                var5 += this.field_22508 * 3;
            }

            this.method_21883(this.x, this.y, var5, var4, this.field_22508, this.field_22509);
            if (!BeaconScreen.method_5593().equals(this.field_6304)) {
                var1.getTextureManager().bindTexture(this.field_6304);
            }

            this.method_21883(this.x + 2, this.y + 2, this.field_5115, this.field_5116, 18, 18);
        }
    }

    public boolean method_4265() {
        return this.field_5117;
    }

    public void method_4266(boolean var1) {
        this.field_5117 = var1;
    }
}

