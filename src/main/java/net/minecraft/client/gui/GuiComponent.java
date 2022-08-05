package net.minecraft.client.gui;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Matrix4f;
import java.util.function.BiConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

@Environment(EnvType.CLIENT)
public abstract class GuiComponent {
    public static final ResourceLocation BACKGROUND_LOCATION = new ResourceLocation("textures/gui/options_background.png");
    public static final ResourceLocation STATS_ICON_LOCATION = new ResourceLocation("textures/gui/container/stats_icons.png");
    public static final ResourceLocation GUI_ICONS_LOCATION = new ResourceLocation("textures/gui/icons.png");
    private int blitOffset;

    protected void hLine(PoseStack poseStack, int minX, int maxX, int y, int color) {
        if (maxX < minX) {
            int i = minX;
            minX = maxX;
            maxX = i;
        }

        fill(poseStack, minX, y, maxX + 1, y + 1, color);
    }

    protected void vLine(PoseStack poseStack, int x, int minY, int maxY, int color) {
        if (maxY < minY) {
            int i = minY;
            minY = maxY;
            maxY = i;
        }

        fill(poseStack, x, minY + 1, x + 1, maxY, color);
    }

    public static void enableScissor(int i, int j, int k, int l) {
        Window window = Minecraft.getInstance().getWindow();
        int m = window.getHeight();
        double d = window.getGuiScale();
        double e = i * d;
        double f = m - l * d;
        double g = (k - i) * d;
        double h = (l - j) * d;
        RenderSystem.enableScissor((int)e, (int)f, Math.max(0, (int)g), Math.max(0, (int)h));
    }

    public static void disableScissor() {
        RenderSystem.disableScissor();
    }

    public static void fill(PoseStack poseStack, int minX, int minY, int maxX, int maxY, int color) {
        innerFill(poseStack.last().pose(), minX, minY, maxX, maxY, color);
    }

    private static void innerFill(Matrix4f matrix, int minX, int minY, int maxX, int maxY, int color) {
        if (minX < maxX) {
            int i = minX;
            minX = maxX;
            maxX = i;
        }

        if (minY < maxY) {
            int j = minY;
            minY = maxY;
            maxY = j;
        }

        float f = (color >> 24 & 0xFF) / 255.0F;
        float g = (color >> 16 & 0xFF) / 255.0F;
        float h = (color >> 8 & 0xFF) / 255.0F;
        float k = (color & 0xFF) / 255.0F;
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        RenderSystem.enableBlend();
        RenderSystem.disableTexture();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        bufferBuilder.vertex(matrix, minX, maxY, 0.0F).color(g, h, k, f).endVertex();
        bufferBuilder.vertex(matrix, maxX, maxY, 0.0F).color(g, h, k, f).endVertex();
        bufferBuilder.vertex(matrix, maxX, minY, 0.0F).color(g, h, k, f).endVertex();
        bufferBuilder.vertex(matrix, minX, minY, 0.0F).color(g, h, k, f).endVertex();
        BufferUploader.drawWithShader(bufferBuilder.end());
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }

    protected void fillGradient(PoseStack poseStack, int x1, int y1, int x2, int y2, int colorFrom, int colorTo) {
        fillGradient(poseStack, x1, y1, x2, y2, colorFrom, colorTo, this.blitOffset);
    }

    protected static void fillGradient(PoseStack poseStack, int x1, int y1, int x2, int y2, int colorFrom, int colorTo, int blitOffset) {
        RenderSystem.disableTexture();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        fillGradient(poseStack.last().pose(), bufferBuilder, x1, y1, x2, y2, blitOffset, colorFrom, colorTo);
        tesselator.end();
        RenderSystem.disableBlend();
        RenderSystem.enableTexture();
    }

    protected static void fillGradient(Matrix4f matrix, BufferBuilder builder, int x1, int y1, int x2, int y2, int blitOffset, int colorA, int colorB) {
        float f = (colorA >> 24 & 0xFF) / 255.0F;
        float g = (colorA >> 16 & 0xFF) / 255.0F;
        float h = (colorA >> 8 & 0xFF) / 255.0F;
        float i = (colorA & 0xFF) / 255.0F;
        float j = (colorB >> 24 & 0xFF) / 255.0F;
        float k = (colorB >> 16 & 0xFF) / 255.0F;
        float l = (colorB >> 8 & 0xFF) / 255.0F;
        float m = (colorB & 0xFF) / 255.0F;
        builder.vertex(matrix, x2, y1, blitOffset).color(g, h, i, f).endVertex();
        builder.vertex(matrix, x1, y1, blitOffset).color(g, h, i, f).endVertex();
        builder.vertex(matrix, x1, y2, blitOffset).color(k, l, m, j).endVertex();
        builder.vertex(matrix, x2, y2, blitOffset).color(k, l, m, j).endVertex();
    }

    public static void drawCenteredString(PoseStack poseStack, Font font, String text, int x, int y, int color) {
        font.drawShadow(poseStack, text, x - font.width(text) / 2, y, color);
    }

    public static void drawCenteredString(PoseStack poseStack, Font font, Component text, int x, int y, int color) {
        FormattedCharSequence formattedCharSequence = text.getVisualOrderText();
        font.drawShadow(poseStack, formattedCharSequence, x - font.width(formattedCharSequence) / 2, y, color);
    }

    public static void drawCenteredString(PoseStack poseStack, Font font, FormattedCharSequence text, int x, int y, int color) {
        font.drawShadow(poseStack, text, x - font.width(text) / 2, y, color);
    }

    public static void drawString(PoseStack poseStack, Font font, String text, int x, int y, int color) {
        font.drawShadow(poseStack, text, x, y, color);
    }

    public static void drawString(PoseStack poseStack, Font font, FormattedCharSequence text, int x, int y, int color) {
        font.drawShadow(poseStack, text, x, y, color);
    }

    public static void drawString(PoseStack poseStack, Font font, Component text, int x, int y, int color) {
        font.drawShadow(poseStack, text, x, y, color);
    }

    public void blitOutlineBlack(int width, int height, BiConsumer<Integer, Integer> boxXYConsumer) {
        RenderSystem.blendFuncSeparate(
            GlStateManager.SourceFactor.ZERO,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA
        );
        boxXYConsumer.accept(width + 1, height);
        boxXYConsumer.accept(width - 1, height);
        boxXYConsumer.accept(width, height + 1);
        boxXYConsumer.accept(width, height - 1);
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        boxXYConsumer.accept(width, height);
    }

    public static void blit(PoseStack poseStack, int x, int y, int blitOffset, int width, int height, TextureAtlasSprite sprite) {
        innerBlit(poseStack.last().pose(), x, x + width, y, y + height, blitOffset, sprite.getU0(), sprite.getU1(), sprite.getV0(), sprite.getV1());
    }

    public void blit(PoseStack poseStack, int x, int y, int uOffset, int vOffset, int uWidth, int vHeight) {
        blit(poseStack, x, y, this.blitOffset, uOffset, vOffset, uWidth, vHeight, 256, 256);
    }

    public static void blit(
        PoseStack poseStack, int x, int y, int blitOffset, float uOffset, float vOffset, int uWidth, int vHeight, int textureHeight, int textureWidth
    ) {
        innerBlit(poseStack, x, x + uWidth, y, y + vHeight, blitOffset, uWidth, vHeight, uOffset, vOffset, textureHeight, textureWidth);
    }

    public static void blit(
        PoseStack poseStack, int x, int y, int width, int height, float uOffset, float vOffset, int uWidth, int vHeight, int textureWidth, int textureHeight
    ) {
        innerBlit(poseStack, x, x + width, y, y + height, 0, uWidth, vHeight, uOffset, vOffset, textureWidth, textureHeight);
    }

    public static void blit(PoseStack poseStack, int x, int y, float uOffset, float vOffset, int width, int height, int textureWidth, int textureHeight) {
        blit(poseStack, x, y, width, height, uOffset, vOffset, width, height, textureWidth, textureHeight);
    }

    private static void innerBlit(
        PoseStack poseStack,
        int x1,
        int x2,
        int y1,
        int y2,
        int blitOffset,
        int uWidth,
        int vHeight,
        float uOffset,
        float vOffset,
        int textureWidth,
        int textureHeight
    ) {
        innerBlit(
            poseStack.last().pose(),
            x1,
            x2,
            y1,
            y2,
            blitOffset,
            (uOffset + 0.0F) / textureWidth,
            (uOffset + uWidth) / textureWidth,
            (vOffset + 0.0F) / textureHeight,
            (vOffset + vHeight) / textureHeight
        );
    }

    private static void innerBlit(Matrix4f matrix, int x1, int x2, int y1, int y2, int blitOffset, float minU, float maxU, float minV, float maxV) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(matrix, x1, y2, blitOffset).uv(minU, maxV).endVertex();
        bufferBuilder.vertex(matrix, x2, y2, blitOffset).uv(maxU, maxV).endVertex();
        bufferBuilder.vertex(matrix, x2, y1, blitOffset).uv(maxU, minV).endVertex();
        bufferBuilder.vertex(matrix, x1, y1, blitOffset).uv(minU, minV).endVertex();
        BufferUploader.drawWithShader(bufferBuilder.end());
    }

    public int getBlitOffset() {
        return this.blitOffset;
    }

    public void setBlitOffset(int blitOffset) {
        this.blitOffset = blitOffset;
    }
}

