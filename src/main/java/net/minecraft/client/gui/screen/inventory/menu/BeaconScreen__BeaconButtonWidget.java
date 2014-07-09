package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
class BeaconScreen__BeaconButtonWidget extends ButtonWidget {
    private final Identifier textureLocation;
    private final int u;
    private final int v;
    private boolean disabled;

    protected BeaconScreen__BeaconButtonWidget(int var1, int var2, int var3, Identifier var4, int var5, int var6) {
        super(var1, var2, var3, 22, 22, "");
        this.textureLocation = var4;
        this.u = var5;
        this.v = var6;
    }

    @Override
    public void render(Minecraft var1, int var2, int var3) {
        if (this.visible) {
            var1.getTextureManager().bind(BeaconScreen.getTexture());
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.hovered = var2 >= this.x && var3 >= this.y && var2 < this.x + this.width && var3 < this.y + this.height;
            short var4 = 219;
            int var5 = 0;
            if (!this.active) {
                var5 += this.width * 2;
            } else if (this.disabled) {
                var5 += this.width * 1;
            } else if (this.hovered) {
                var5 += this.width * 3;
            }

            this.drawTexture(this.x, this.y, var5, var4, this.width, this.height);
            if (!BeaconScreen.getTexture().equals(this.textureLocation)) {
                var1.getTextureManager().bind(this.textureLocation);
            }

            this.drawTexture(this.x + 2, this.y + 2, this.u, this.v, 18, 18);
        }
    }

    public boolean isDisabled() {
        return this.disabled;
    }

    public void setDisabled(boolean var1) {
        this.disabled = var1;
    }
}

