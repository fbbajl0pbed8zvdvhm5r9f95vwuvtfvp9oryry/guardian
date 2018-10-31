package net.minecraft.unmapped;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.io.IOException;
import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.pack.PackType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_43624480 extends Screen {
    private static final Logger f_98665376 = LogManager.getLogger();
    private static final Identifier f_41876077 = new Identifier("textures/gui/title/mojang.png");
    private Identifier f_57176018;

    @Override
    protected void init() {
        try {
            InputStream inputStream = this.minecraft.getResourcePacks().getDefaultPack().getResource(PackType.CLIENT_RESOURCES, f_41876077);
            this.f_57176018 = this.minecraft.getTextureManager().register("logo", new DynamicTexture(NativeImage.read(inputStream)));
        } catch (IOException iOException) {
            f_98665376.error("Unable to load logo: {}", f_41876077, iOException);
        }
    }

    @Override
    public void removed() {
        this.minecraft.getTextureManager().close(this.f_57176018);
        this.f_57176018 = null;
    }

    @Override
    public void render(int i, int j, float f) {
        RenderTarget renderTarget = new RenderTarget(this.width, this.height, true, Minecraft.IS_MAC);
        renderTarget.bindWrite(false);
        this.minecraft.getTextureManager().bind(this.f_57176018);
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        GlStateManager.disableDepth();
        GlStateManager.enableBoundTexture();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        bufferBuilder.vertex(0.0, this.minecraft.window.getHeight(), 0.0).texture(0.0, 0.0).color(255, 255, 255, 255).nextVertex();
        bufferBuilder.vertex(this.minecraft.window.getWidth(), this.minecraft.window.getHeight(), 0.0).texture(0.0, 0.0).color(255, 255, 255, 255).nextVertex();
        bufferBuilder.vertex(this.minecraft.window.getWidth(), 0.0, 0.0).texture(0.0, 0.0).color(255, 255, 255, 255).nextVertex();
        bufferBuilder.vertex(0.0, 0.0, 0.0).texture(0.0, 0.0).color(255, 255, 255, 255).nextVertex();
        tessellator.end();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        int k = 256;
        int l = 256;
        this.minecraft
            .draw(
                (this.minecraft.window.getGuiScaledWidth() - 256) / 2,
                (this.minecraft.window.getGuiScaledHeight() - 256) / 2,
                0,
                0,
                256,
                256,
                255,
                255,
                255,
                255
            );
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        renderTarget.unbindWrite();
        renderTarget.draw(this.minecraft.window.getWidth(), this.minecraft.window.getHeight());
        GlStateManager.enableAlphaFunc();
        GlStateManager.alphaFunc(516, 0.1F);
    }
}

