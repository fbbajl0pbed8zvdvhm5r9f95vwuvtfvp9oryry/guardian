package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_0818095;

@Environment(EnvType.CLIENT)
public class TexturedButtonWidget extends C_0818095 {
    private final Identifier texture;
    private final int u;
    private final int v;
    private final int hoveredOffsetV;

    public TexturedButtonWidget(int i, int j, int k, int l, int m, int n, int o, Identifier identifier, C_0818095.C_6298894 c_6298894) {
        super(i, j, k, l, "", c_6298894);
        this.u = m;
        this.v = n;
        this.hoveredOffsetV = o;
        this.texture = identifier;
    }

    public void setPos(int i, int j) {
        this.x = i;
        this.y = j;
    }

    @Override
    public void renderButton(int i, int j, float f) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.getTextureManager().bind(this.texture);
        GlStateManager.disableDepthTest();
        int k = this.v;
        if (this.isHovered()) {
            k += this.hoveredOffsetV;
        }

        this.blit(this.x, this.y, this.u, k, this.width, this.height);
        GlStateManager.enableDepthTest();
    }
}

