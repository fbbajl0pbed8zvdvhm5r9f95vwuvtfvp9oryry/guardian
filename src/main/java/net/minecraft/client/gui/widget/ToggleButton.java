package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ToggleButton extends ButtonWidget {
    protected Identifier textureLocation;
    protected boolean on;
    protected int x;
    protected int y;
    protected int width;
    protected int height;

    public ToggleButton(int i, int j, int k, int l, boolean bl) {
        super(i, j, k, l, "");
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
    public void renderButton(int i, int j, float f) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.getTextureManager().bind(this.textureLocation);
        GlStateManager.disableDepthTest();
        int k = this.x;
        int l = this.y;
        if (this.on) {
            k += this.width;
        }

        if (this.isHovered()) {
            l += this.height;
        }

        this.drawTexture(this.x, this.y, k, l, this.width, this.height);
        GlStateManager.enableDepthTest();
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (this.active && this.visible) {
            if (i == 0) {
                boolean bl = this.isMouseOver(d, e);
                if (bl) {
                    this.playClickSound(Minecraft.getInstance().getSoundManager());
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }
}

