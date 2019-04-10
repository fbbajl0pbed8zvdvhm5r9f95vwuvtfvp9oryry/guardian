package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_63776804 extends C_18392283 {
    private static final Identifier f_55517071 = new Identifier("textures/gui/checkbox.png");
    boolean f_13592922;

    public C_63776804(int i, int j, int k, int l, String string, boolean bl) {
        super(i, j, k, l, string);
        this.f_13592922 = bl;
    }

    @Override
    public void m_83430595() {
        this.f_13592922 = !this.f_13592922;
    }

    public boolean m_70700533() {
        return this.f_13592922;
    }

    @Override
    public void renderButton(int i, int j, float f) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.getTextureManager().bind(f_55517071);
        GlStateManager.enableDepth();
        TextRenderer textRenderer = minecraft.textRenderer;
        GlStateManager.color(1.0F, 1.0F, 1.0F, this.alpha);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.blendFactor(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        drawTexture(this.x, this.y, 0.0F, this.f_13592922 ? 20.0F : 0.0F, 20, this.height, 32, 64);
        this.renderBackground(minecraft, i, j);
        int k = 14737632;
        this.drawString(textRenderer, this.getMessage(), this.x + 24, this.y + (this.height - 8) / 2, 14737632 | MathHelper.ceil(this.alpha * 255.0F) << 24);
    }
}

