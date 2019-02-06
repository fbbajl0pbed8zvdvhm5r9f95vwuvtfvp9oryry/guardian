package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_9693979 extends Screen {
    private static final Identifier f_1483492 = new Identifier("textures/gui/title/mojang.png");
    private final C_3804018 f_6936383;
    private final Consumer<C_9693979> f_7598868;
    private final C_7960165 f_2218942 = new C_7960165(TitleScreen.f_3637898);
    private float f_8435522;
    private long f_3844869 = -1L;

    public C_9693979(C_3804018 c_3804018, Consumer<C_9693979> consumer) {
        this.f_6936383 = c_3804018;
        this.f_7598868 = consumer;
    }

    @Override
    public void render(int i, int j, float f) {
        fill(0, 0, this.width, this.height, -1);
        long l = Utils.getTimeMillis();
        float g = this.f_3844869 > -1L ? (float)(l - this.f_3844869) / 1000.0F : 0.0F;
        if (g >= 1.0F) {
            this.f_2218942.m_3725073(f, MathHelper.clamp(g - 1.0F, 0.0F, 1.0F));
        }

        int k = (this.minecraft.window.getGuiScaledWidth() - 256) / 2;
        int m = (this.minecraft.window.getGuiScaledHeight() - 256) / 2;
        this.minecraft.getTextureManager().bind(f_1483492);
        GlStateManager.enableBlend();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F - MathHelper.clamp(g - 1.0F, 0.0F, 1.0F));
        this.drawTexture(k, m, 0, 0, 256, 256);
        if (g >= 1.0F) {
            this.minecraft.getTextureManager().bind(new Identifier("textures/gui/title/background/panorama_overlay.png"));
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, MathHelper.ceil(MathHelper.clamp(g - 1.0F, 0.0F, 1.0F)));
            drawTexture(0, 0, 0.0F, 0.0F, 16, 128, this.width, this.height, 16.0F, 128.0F);
        }

        float h = (float)this.f_6936383.m_5506368() / this.f_6936383.m_8048295();
        this.f_8435522 = this.f_8435522 * 0.95F + h * 0.050000012F;
        if (g < 1.0F) {
            this.m_5771320(
                this.width / 2 - 150,
                this.height / 4 * 3,
                this.width / 2 + 150,
                this.height / 4 * 3 + 10,
                this.f_8435522,
                1.0F - MathHelper.clamp(g, 0.0F, 1.0F)
            );
        }

        if (g >= 2.0F) {
            this.f_7598868.accept(this);
        }

        if (this.f_3844869 == -1L && this.f_6936383.m_6591174() == C_5231057.f_2117923) {
            this.f_3844869 = Utils.getTimeMillis();
        }
    }

    private void m_5771320(int i, int j, int k, int l, float f, float g) {
        int m = MathHelper.ceil((k - i - 2) * f);
        fill(
            i - 1,
            j - 1,
            k + 1,
            l + 1,
            0xFF000000 | Math.round((1.0F - g) * 255.0F) << 16 | Math.round((1.0F - g) * 255.0F) << 8 | Math.round((1.0F - g) * 255.0F)
        );
        fill(i, j, k, l, -1);
        fill(
            i + 1,
            j + 1,
            i + m,
            l - 1,
            0xFF000000
                | (int)MathHelper.m_0266501(1.0F - g, 226.0F, 255.0F) << 16
                | (int)MathHelper.m_0266501(1.0F - g, 40.0F, 255.0F) << 8
                | (int)MathHelper.m_0266501(1.0F - g, 55.0F, 255.0F)
        );
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    public C_7960165 m_7243027() {
        return this.f_2218942;
    }
}

