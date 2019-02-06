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
public class C_43624480 extends Screen {
    private static final Identifier f_41876077 = new Identifier("textures/gui/title/mojang.png");
    private final C_17695012 f_71851983;
    private final Consumer<C_43624480> f_60796754;
    private final C_95787742 f_24538912 = new C_95787742(TitleScreen.f_45531244);
    private float f_39821312;
    private long f_07172125 = -1L;

    public C_43624480(C_17695012 c_17695012, Consumer<C_43624480> consumer) {
        this.f_71851983 = c_17695012;
        this.f_60796754 = consumer;
    }

    @Override
    public void render(int i, int j, float f) {
        fill(0, 0, this.width, this.height, -1);
        long l = Utils.getTimeMillis();
        float g = this.f_07172125 > -1L ? (float)(l - this.f_07172125) / 1000.0F : 0.0F;
        if (g >= 1.0F) {
            this.f_24538912.m_22334914(f, MathHelper.clamp(g - 1.0F, 0.0F, 1.0F));
        }

        int k = (this.minecraft.window.getGuiScaledWidth() - 256) / 2;
        int m = (this.minecraft.window.getGuiScaledHeight() - 256) / 2;
        this.minecraft.getTextureManager().bind(f_41876077);
        GlStateManager.enableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F - MathHelper.clamp(g - 1.0F, 0.0F, 1.0F));
        this.drawTexture(k, m, 0, 0, 256, 256);
        if (g >= 1.0F) {
            this.minecraft.getTextureManager().bind(new Identifier("textures/gui/title/background/panorama_overlay.png"));
            GlStateManager.color(1.0F, 1.0F, 1.0F, MathHelper.ceil(MathHelper.clamp(g - 1.0F, 0.0F, 1.0F)));
            drawTexture(0, 0, 0.0F, 0.0F, 16, 128, this.width, this.height, 16.0F, 128.0F);
        }

        float h = (float)this.f_71851983.m_98266169() / this.f_71851983.m_41260802();
        this.f_39821312 = this.f_39821312 * 0.95F + h * 0.050000012F;
        if (g < 1.0F) {
            this.m_12125452(
                this.width / 2 - 150,
                this.height / 4 * 3,
                this.width / 2 + 150,
                this.height / 4 * 3 + 10,
                this.f_39821312,
                1.0F - MathHelper.clamp(g, 0.0F, 1.0F)
            );
        }

        if (g >= 2.0F) {
            this.f_60796754.accept(this);
        }

        if (this.f_07172125 == -1L && this.f_71851983.m_26364994() == C_34489637.DONE) {
            this.f_07172125 = Utils.getTimeMillis();
        }
    }

    private void m_12125452(int i, int j, int k, int l, float f, float g) {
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
                | (int)MathHelper.m_59757993(1.0F - g, 226.0F, 255.0F) << 16
                | (int)MathHelper.m_59757993(1.0F - g, 40.0F, 255.0F) << 8
                | (int)MathHelper.m_59757993(1.0F - g, 55.0F, 255.0F)
        );
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    public C_95787742 m_68212926() {
        return this.f_24538912;
    }
}

