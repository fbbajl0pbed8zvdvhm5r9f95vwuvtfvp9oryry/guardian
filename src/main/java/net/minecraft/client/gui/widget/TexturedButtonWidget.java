package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public abstract class TexturedButtonWidget extends ButtonWidget {
    private final Identifier texture;
    private final int u;
    private final int v;
    private final int hoveredOffsetV;

    public TexturedButtonWidget(int i, int j, int k, int l, int m, int n, int o, int p, Identifier identifier) {
        super(i, j, k, l, m, "");
        this.u = n;
        this.v = o;
        this.hoveredOffsetV = p;
        this.texture = identifier;
    }

    public void setPos(int i, int j) {
        this.x = i;
        this.y = j;
    }

    @Override
    public void render(int i, int j, float f) {
        if (this.visible) {
            this.hovered = i >= this.x && j >= this.y && i < this.x + this.width && j < this.y + this.height;
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.getTextureManager().bind(this.texture);
            GlStateManager.disableDepthTest();
            int k = this.u;
            int l = this.v;
            if (this.hovered) {
                l += this.hoveredOffsetV;
            }

            this.drawTexture(this.x, this.y, k, l, this.width, this.height);
            GlStateManager.enableDepthTest();
        }
    }
}

