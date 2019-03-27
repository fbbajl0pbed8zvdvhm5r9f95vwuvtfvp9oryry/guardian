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
    private final int f_0238509;
    private final int hoveredOffsetV;
    private final int f_0050946;

    public TexturedButtonWidget(int i, int j, int k, int l, int m, int n, int o, Identifier identifier, C_0818095.C_6298894 c_6298894) {
        this(i, j, k, l, m, n, o, identifier, 256, 256, c_6298894);
    }

    public TexturedButtonWidget(int i, int j, int k, int l, int m, int n, int o, Identifier identifier, int p, int q, C_0818095.C_6298894 c_6298894) {
        this(i, j, k, l, m, n, o, identifier, p, q, c_6298894, "");
    }

    public TexturedButtonWidget(
        int i, int j, int k, int l, int m, int n, int o, Identifier identifier, int p, int q, C_0818095.C_6298894 c_6298894, String string
    ) {
        super(i, j, k, l, string, c_6298894);
        this.hoveredOffsetV = p;
        this.f_0050946 = q;
        this.u = m;
        this.v = n;
        this.f_0238509 = o;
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
            k += this.f_0238509;
        }

        blit(this.x, this.y, this.u, k, this.width, this.height, this.hoveredOffsetV, this.f_0050946);
        GlStateManager.enableDepthTest();
    }
}

