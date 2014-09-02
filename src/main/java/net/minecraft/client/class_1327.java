package net.minecraft.client;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ingame.BeaconScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.util.Identifier;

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
    public void render(MinecraftClient var1, int var2, int var3) {
        if (this.visible) {
            var1.getTextureManager().bindTexture(BeaconScreen.method_5593());
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.hovered = var2 >= this.x && var3 >= this.y && var2 < this.x + this.width && var3 < this.y + this.height;
            short var4 = 219;
            int var5 = 0;
            if (!this.active) {
                var5 += this.width * 2;
            } else if (this.field_5117) {
                var5 += this.width * 1;
            } else if (this.hovered) {
                var5 += this.width * 3;
            }

            this.drawTexture(this.x, this.y, var5, var4, this.width, this.height);
            if (!BeaconScreen.method_5593().equals(this.field_6304)) {
                var1.getTextureManager().bindTexture(this.field_6304);
            }

            this.drawTexture(this.x + 2, this.y + 2, this.field_5115, this.field_5116, 18, 18);
        }
    }

    public boolean method_4265() {
        return this.field_5117;
    }

    public void method_4266(boolean var1) {
        this.field_5117 = var1;
    }
}

