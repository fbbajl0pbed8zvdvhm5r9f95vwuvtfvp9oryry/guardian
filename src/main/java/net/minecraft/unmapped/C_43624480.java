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
public class C_43624480 extends Overlay {
    private static final Identifier f_41876077 = new Identifier("textures/gui/title/mojang.png");
    private final Minecraft f_52331677;
    private final C_17695012 f_71851983;
    private final Runnable f_95921069;
    private final boolean f_66045331;
    private float f_39821312;
    private long f_07172125 = -1L;
    private long f_46015837 = -1L;

    public C_43624480(Minecraft minecraft, C_17695012 c_17695012, Runnable runnable, boolean bl) {
        this.f_52331677 = minecraft;
        this.f_71851983 = c_17695012;
        this.f_95921069 = runnable;
        this.f_66045331 = bl;
    }

    public static void m_71071465(Minecraft minecraft) {
        minecraft.getTextureManager().register(f_41876077, new C_43624480.C_27450608());
    }

    @Override
    public void render(int i, int j, float f) {
        int k = this.f_52331677.window.getGuiScaledWidth();
        int l = this.f_52331677.window.getGuiScaledHeight();
        long m = Utils.getTimeMillis();
        if (this.f_66045331 && (this.f_71851983.m_16882347() || this.f_52331677.screen != null) && this.f_46015837 == -1L) {
            this.f_46015837 = m;
        }

        float g = this.f_07172125 > -1L ? (float)(m - this.f_07172125) / 1000.0F : -1.0F;
        float h = this.f_46015837 > -1L ? (float)(m - this.f_46015837) / 500.0F : -1.0F;
        float o;
        if (g >= 1.0F) {
            if (this.f_52331677.screen != null) {
                this.f_52331677.screen.render(0, 0, f);
            }

            int n = MathHelper.ceil((1.0F - MathHelper.clamp(g - 1.0F, 0.0F, 1.0F)) * 255.0F);
            fill(0, 0, k, l, 16777215 | n << 24);
            o = 1.0F - MathHelper.clamp(g - 1.0F, 0.0F, 1.0F);
        } else if (this.f_66045331) {
            if (this.f_52331677.screen != null && h < 1.0F) {
                this.f_52331677.screen.render(i, j, f);
            }

            int p = MathHelper.ceil(MathHelper.clamp(h, 0.15, 1.0) * 255.0);
            fill(0, 0, k, l, 16777215 | p << 24);
            o = MathHelper.clamp(h, 0.0F, 1.0F);
        } else {
            fill(0, 0, k, l, -1);
            o = 1.0F;
        }

        int s = (this.f_52331677.window.getGuiScaledWidth() - 256) / 2;
        int t = (this.f_52331677.window.getGuiScaledHeight() - 256) / 2;
        this.f_52331677.getTextureManager().bind(f_41876077);
        GlStateManager.enableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, o);
        this.drawTexture(s, t, 0, 0, 256, 256);
        float u = this.f_71851983.m_98266169();
        this.f_39821312 = this.f_39821312 * 0.95F + u * 0.050000012F;
        if (g < 1.0F) {
            this.m_12125452(k / 2 - 150, l / 4 * 3, k / 2 + 150, l / 4 * 3 + 10, this.f_39821312, 1.0F - MathHelper.clamp(g, 0.0F, 1.0F));
        }

        if (g >= 2.0F) {
            this.f_52331677.m_63463220(null);
        }

        if (this.f_07172125 == -1L && this.f_71851983.m_77649850() && (!this.f_66045331 || h >= 2.0F)) {
            this.f_71851983.m_29451477();
            this.f_07172125 = Utils.getTimeMillis();
            this.f_95921069.run();
            if (this.f_52331677.screen != null) {
                this.f_52331677.screen.init(this.f_52331677, this.f_52331677.window.getGuiScaledWidth(), this.f_52331677.window.getGuiScaledHeight());
            }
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
    public boolean isPauseScreen() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    static class C_27450608 extends SimpleTexture {
        public C_27450608() {
            super(C_43624480.f_41876077);
        }

        @Override
        protected SimpleTexture.C_87673425 m_84315009(ResourceManager resourceManager) {
            Minecraft minecraft = Minecraft.getInstance();
            BuiltInPack builtInPack = minecraft.getResourcePacks().getDefaultPack();

            try (InputStream inputStream = builtInPack.getResource(PackType.CLIENT_RESOURCES, C_43624480.f_41876077)) {
                return new SimpleTexture.C_87673425(null, NativeImage.read(inputStream));
            } catch (IOException iOException) {
                return new SimpleTexture.C_87673425(iOException);
            }
        }
    }
}

