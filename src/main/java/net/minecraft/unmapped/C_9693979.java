package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Overlay;
import net.minecraft.client.render.texture.SimpleTexture;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.pack.BuiltInPack;
import net.minecraft.resource.pack.PackType;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_9693979 extends Overlay {
    private static final Identifier f_1483492 = new Identifier("textures/gui/title/mojang.png");
    private final Minecraft f_2617813;
    private final C_3804018 f_6936383;
    private final Runnable f_3669027;
    private final boolean f_6866613;
    private float f_8435522;
    private long f_3844869 = -1L;
    private long f_4286558 = -1L;

    public C_9693979(Minecraft minecraft, C_3804018 c_3804018, Runnable runnable, boolean bl) {
        this.f_2617813 = minecraft;
        this.f_6936383 = c_3804018;
        this.f_3669027 = runnable;
        this.f_6866613 = bl;
    }

    public static void m_1346469(Minecraft minecraft) {
        minecraft.getTextureManager().register(f_1483492, new C_9693979.C_0196340());
    }

    @Override
    public void render(int i, int j, float f) {
        int k = this.f_2617813.window.getGuiScaledWidth();
        int l = this.f_2617813.window.getGuiScaledHeight();
        long m = Utils.getTimeMillis();
        if (this.f_6866613 && (this.f_6936383.m_9404959() || this.f_2617813.screen != null) && this.f_4286558 == -1L) {
            this.f_4286558 = m;
        }

        float g = this.f_3844869 > -1L ? (float)(m - this.f_3844869) / 1000.0F : -1.0F;
        float h = this.f_4286558 > -1L ? (float)(m - this.f_4286558) / 500.0F : -1.0F;
        float o;
        if (g >= 1.0F) {
            if (this.f_2617813.screen != null) {
                this.f_2617813.screen.render(0, 0, f);
            }

            int n = MathHelper.ceil((1.0F - MathHelper.clamp(g - 1.0F, 0.0F, 1.0F)) * 255.0F);
            fill(0, 0, k, l, 16777215 | n << 24);
            o = 1.0F - MathHelper.clamp(g - 1.0F, 0.0F, 1.0F);
        } else if (this.f_6866613) {
            if (this.f_2617813.screen != null && h < 1.0F) {
                this.f_2617813.screen.render(i, j, f);
            }

            int p = MathHelper.ceil(MathHelper.clamp(h, 0.15, 1.0) * 255.0);
            fill(0, 0, k, l, 16777215 | p << 24);
            o = MathHelper.clamp(h, 0.0F, 1.0F);
        } else {
            fill(0, 0, k, l, -1);
            o = 1.0F;
        }

        int s = (this.f_2617813.window.getGuiScaledWidth() - 256) / 2;
        int t = (this.f_2617813.window.getGuiScaledHeight() - 256) / 2;
        this.f_2617813.getTextureManager().bind(f_1483492);
        GlStateManager.enableBlend();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, o);
        this.drawTexture(s, t, 0, 0, 256, 256);
        float u = this.f_6936383.m_5506368();
        this.f_8435522 = this.f_8435522 * 0.95F + u * 0.050000012F;
        if (g < 1.0F) {
            this.m_5771320(k / 2 - 150, l / 4 * 3, k / 2 + 150, l / 4 * 3 + 10, this.f_8435522, 1.0F - MathHelper.clamp(g, 0.0F, 1.0F));
        }

        if (g >= 2.0F) {
            this.f_2617813.m_3146205(null);
        }

        if (this.f_3844869 == -1L && this.f_6936383.m_8959263() && (!this.f_6866613 || h >= 2.0F)) {
            this.f_6936383.m_7024814();
            this.f_3844869 = Utils.getTimeMillis();
            this.f_3669027.run();
            if (this.f_2617813.screen != null) {
                this.f_2617813.screen.init(this.f_2617813, this.f_2617813.window.getGuiScaledWidth(), this.f_2617813.window.getGuiScaledHeight());
            }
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
    public boolean isPauseScreen() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    static class C_0196340 extends SimpleTexture {
        public C_0196340() {
            super(C_9693979.f_1483492);
        }

        @Override
        protected SimpleTexture.C_9355505 m_8770517(ResourceManager resourceManager) {
            Minecraft minecraft = Minecraft.getInstance();
            BuiltInPack builtInPack = minecraft.getResourcePacks().getDefaultPack();

            try (InputStream inputStream = builtInPack.getResource(PackType.CLIENT_RESOURCES, C_9693979.f_1483492)) {
                return new SimpleTexture.C_9355505(null, NativeImage.read(inputStream));
            } catch (IOException iOException) {
                return new SimpleTexture.C_9355505(iOException);
            }
        }
    }
}

