package net.minecraft.client.gui.screens;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.VanillaPackResources;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class LoadingOverlay extends Overlay {
    private static final ResourceLocation MOJANG_STUDIOS_LOGO_LOCATION = new ResourceLocation("textures/gui/title/mojangstudios.png");
    private static final int BRAND_BACKGROUND = FastColor.ARGB32.color(255, 239, 50, 61);
    private static final int BRAND_BACKGROUND_NO_ALPHA = BRAND_BACKGROUND & 16777215;
    private final Minecraft minecraft;
    private final ReloadInstance reload;
    private final Consumer<Optional<Throwable>> onFinish;
    private final boolean fadeIn;
    private float currentProgress;
    private long fadeOutStart = -1L;
    private long fadeInStart = -1L;

    public LoadingOverlay(Minecraft minecraft, ReloadInstance reload, Consumer<Optional<Throwable>> onFinish, boolean fadeIn) {
        this.minecraft = minecraft;
        this.reload = reload;
        this.onFinish = onFinish;
        this.fadeIn = fadeIn;
    }

    public static void registerTextures(Minecraft mc) {
        mc.getTextureManager().register(MOJANG_STUDIOS_LOGO_LOCATION, new LoadingOverlay.LogoTexture());
    }

    @Override
    public void render(PoseStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        int i = this.minecraft.getWindow().getGuiScaledWidth();
        int j = this.minecraft.getWindow().getGuiScaledHeight();
        long l = Util.getMillis();
        if (this.fadeIn && (this.reload.isApplying() || this.minecraft.screen != null) && this.fadeInStart == -1L) {
            this.fadeInStart = l;
        }

        float f = this.fadeOutStart > -1L ? (float)(l - this.fadeOutStart) / 1000.0F : -1.0F;
        float g = this.fadeInStart > -1L ? (float)(l - this.fadeInStart) / 500.0F : -1.0F;
        float h;
        if (f >= 1.0F) {
            if (this.minecraft.screen != null) {
                this.minecraft.screen.render(matrixStack, 0, 0, partialTicks);
            }

            int k = Mth.ceil((1.0F - Mth.clamp(f - 1.0F, 0.0F, 1.0F)) * 255.0F);
            fill(matrixStack, 0, 0, i, j, BRAND_BACKGROUND_NO_ALPHA | k << 24);
            h = 1.0F - Mth.clamp(f - 1.0F, 0.0F, 1.0F);
        } else if (this.fadeIn) {
            if (this.minecraft.screen != null && g < 1.0F) {
                this.minecraft.screen.render(matrixStack, mouseX, mouseY, partialTicks);
            }

            int m = Mth.ceil(Mth.clamp(g, 0.15, 1.0) * 255.0);
            fill(matrixStack, 0, 0, i, j, BRAND_BACKGROUND_NO_ALPHA | m << 24);
            h = Mth.clamp(g, 0.0F, 1.0F);
        } else {
            fill(matrixStack, 0, 0, i, j, BRAND_BACKGROUND);
            h = 1.0F;
        }

        int p = (int)(this.minecraft.getWindow().getGuiScaledWidth() * 0.5);
        int q = (int)(this.minecraft.getWindow().getGuiScaledHeight() * 0.5);
        double d = Math.min(this.minecraft.getWindow().getGuiScaledWidth() * 0.75, this.minecraft.getWindow().getGuiScaledHeight()) * 0.25;
        int r = (int)(d * 0.5);
        double e = d * 4.0;
        int s = (int)(e * 0.5);
        this.minecraft.getTextureManager().bind(MOJANG_STUDIOS_LOGO_LOCATION);
        RenderSystem.enableBlend();
        RenderSystem.blendEquation(32774);
        RenderSystem.blendFunc(770, 1);
        RenderSystem.alphaFunc(516, 0.0F);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, h);
        blit(matrixStack, p - s, q - r, s, (int)d, -0.0625F, 0.0F, 120, 60, 120, 120);
        blit(matrixStack, p, q - r, s, (int)d, 0.0625F, 60.0F, 120, 60, 120, 120);
        RenderSystem.defaultBlendFunc();
        RenderSystem.defaultAlphaFunc();
        RenderSystem.disableBlend();
        int t = (int)(this.minecraft.getWindow().getGuiScaledHeight() * 0.8325);
        float u = this.reload.getActualProgress();
        this.currentProgress = Mth.clamp(this.currentProgress * 0.95F + u * 0.050000012F, 0.0F, 1.0F);
        if (f < 1.0F) {
            this.drawProgressBar(matrixStack, i / 2 - s, t - 5, i / 2 + s, t + 5, 1.0F - Mth.clamp(f, 0.0F, 1.0F));
        }

        if (f >= 2.0F) {
            this.minecraft.setOverlay(null);
        }

        if (this.fadeOutStart == -1L && this.reload.isDone() && (!this.fadeIn || g >= 2.0F)) {
            try {
                this.reload.checkExceptions();
                this.onFinish.accept(Optional.empty());
            } catch (Throwable throwable) {
                this.onFinish.accept(Optional.of(throwable));
            }

            this.fadeOutStart = Util.getMillis();
            if (this.minecraft.screen != null) {
                this.minecraft.screen.init(this.minecraft, this.minecraft.getWindow().getGuiScaledWidth(), this.minecraft.getWindow().getGuiScaledHeight());
            }
        }
    }

    private void drawProgressBar(PoseStack poseStack, int i, int j, int k, int l, float partialTicks) {
        int m = Mth.ceil((k - i - 2) * this.currentProgress);
        int n = Math.round(partialTicks * 255.0F);
        int o = FastColor.ARGB32.color(n, 255, 255, 255);
        fill(poseStack, i + 1, j, k - 1, j + 1, o);
        fill(poseStack, i + 1, l, k - 1, l - 1, o);
        fill(poseStack, i, j, i + 1, l, o);
        fill(poseStack, k, j, k - 1, l, o);
        fill(poseStack, i + 2, j + 2, i + m, l - 2, o);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    static class LogoTexture extends SimpleTexture {
        public LogoTexture() {
            super(LoadingOverlay.MOJANG_STUDIOS_LOGO_LOCATION);
        }

        @Override
        protected SimpleTexture.TextureImage getTextureImage(ResourceManager resourceManager) {
            Minecraft minecraft = Minecraft.getInstance();
            VanillaPackResources vanillaPackResources = minecraft.getClientPackSource().getVanillaPack();

            try (InputStream inputStream = vanillaPackResources.getResource(PackType.CLIENT_RESOURCES, LoadingOverlay.MOJANG_STUDIOS_LOGO_LOCATION)) {
                return new SimpleTexture.TextureImage(new TextureMetadataSection(true, true), NativeImage.read(inputStream));
            } catch (IOException iOException) {
                return new SimpleTexture.TextureImage(iOException);
            }
        }
    }
}

