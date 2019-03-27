package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_01559903;

@Environment(EnvType.CLIENT)
public class TexturedButtonWidget extends C_01559903 {
    private final Identifier texture;
    private final int u;
    private final int v;
    private final int f_13237264;
    private final int hoveredOffsetV;
    private final int f_39871863;

    public TexturedButtonWidget(int i, int j, int k, int l, int m, int n, int o, Identifier identifier, C_01559903.C_55920227 c_55920227) {
        this(i, j, k, l, m, n, o, identifier, 256, 256, c_55920227);
    }

    public TexturedButtonWidget(int i, int j, int k, int l, int m, int n, int o, Identifier identifier, int p, int q, C_01559903.C_55920227 c_55920227) {
        this(i, j, k, l, m, n, o, identifier, p, q, c_55920227, "");
    }

    public TexturedButtonWidget(
        int i, int j, int k, int l, int m, int n, int o, Identifier identifier, int p, int q, C_01559903.C_55920227 c_55920227, String string
    ) {
        super(i, j, k, l, string, c_55920227);
        this.hoveredOffsetV = p;
        this.f_39871863 = q;
        this.u = m;
        this.v = n;
        this.f_13237264 = o;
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
        GlStateManager.disableDepth();
        int k = this.v;
        if (this.isHovered()) {
            k += this.f_13237264;
        }

        drawTexture(this.x, this.y, this.u, k, this.width, this.height, this.hoveredOffsetV, this.f_39871863);
        GlStateManager.enableDepth();
    }
}

