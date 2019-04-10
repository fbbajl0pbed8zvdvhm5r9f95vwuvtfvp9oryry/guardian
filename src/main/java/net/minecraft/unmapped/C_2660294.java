package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_2660294 extends C_8936942 {
    private static final Identifier f_3613834 = new Identifier("textures/gui/checkbox.png");
    boolean f_6457853;

    public C_2660294(int i, int j, int k, int l, String string, boolean bl) {
        super(i, j, k, l, string);
        this.f_6457853 = bl;
    }

    @Override
    public void onPress() {
        this.f_6457853 = !this.f_6457853;
    }

    public boolean m_8549275() {
        return this.f_6457853;
    }

    @Override
    public void renderButton(int i, int j, float f) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.getTextureManager().bind(f_3613834);
        GlStateManager.enableDepthTest();
        TextRenderer textRenderer = minecraft.textRenderer;
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, this.alpha);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        blit(this.x, this.y, 0.0F, this.f_6457853 ? 20.0F : 0.0F, 20, this.height, 32, 64);
        this.renderBg(minecraft, i, j);
        int k = 14737632;
        this.drawString(textRenderer, this.getMessage(), this.x + 24, this.y + (this.height - 8) / 2, 14737632 | MathHelper.ceil(this.alpha * 255.0F) << 24);
    }
}

