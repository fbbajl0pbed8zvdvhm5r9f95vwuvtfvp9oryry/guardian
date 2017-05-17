package net.minecraft.client.gui.widget;

import javax.annotation.Nonnull;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ToggleButton extends ButtonWidget {
    protected Identifier textureLocation;
    protected boolean on;
    protected int x;
    protected int y;
    protected int width;
    protected int height;

    public ToggleButton(int i, int j, int k, int l, int m, boolean bl) {
        super(i, j, k, l, m, "");
        this.on = bl;
    }

    public void setTexture(int i, int j, int k, int l, Identifier identifier) {
        this.x = i;
        this.y = j;
        this.width = k;
        this.height = l;
        this.textureLocation = identifier;
    }

    public void setToggled(boolean bl) {
        this.on = bl;
    }

    public boolean isToggled() {
        return this.on;
    }

    public void setPosition(int i, int j) {
        this.x = i;
        this.y = j;
    }

    @Override
    public void render(@Nonnull Minecraft minecraft, int i, int j, float f) {
        if (this.visible) {
            this.hovered = i >= this.x && j >= this.y && i < this.x + this.width && j < this.y + this.height;
            minecraft.getTextureManager().bind(this.textureLocation);
            GlStateManager.disableDepthTest();
            int k = this.x;
            int l = this.y;
            if (this.on) {
                k += this.width;
            }

            if (this.hovered) {
                l += this.height;
            }

            this.drawTexture(this.x, this.y, k, l, this.width, this.height);
            GlStateManager.enableDepthTest();
        }
    }
}

