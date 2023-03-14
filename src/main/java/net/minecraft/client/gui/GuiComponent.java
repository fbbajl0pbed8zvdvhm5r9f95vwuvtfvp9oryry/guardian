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
import com.mojang.math.Divisor;
import it.unimi.dsi.fastutil.ints.IntIterator;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public abstract class GuiComponent {
    public static final ResourceLocation BACKGROUND_LOCATION = new ResourceLocation("textures/gui/options_background.png");
    public static final ResourceLocation STATS_ICON_LOCATION = new ResourceLocation("textures/gui/container/stats_icons.png");
    public static final ResourceLocation GUI_ICONS_LOCATION = new ResourceLocation("textures/gui/icons.png");
    public static final ResourceLocation LIGHT_DIRT_BACKGROUND = new ResourceLocation("textures/gui/light_dirt_background.png");
    private static final GuiComponent.ScissorStack SCISSOR_STACK = new GuiComponent.ScissorStack();

    protected static void hLine(PoseStack poseStack, int minX, int maxX, int y, int color) {
        if (maxX < minX) {
            int i = minX;
            minX = maxX;
            maxX = i;
        }

        fill(poseStack, minX, y, maxX + 1, y + 1, color);
    }

    protected static void vLine(PoseStack poseStack, int x, int minY, int maxY, int color) {
        if (maxY < minY) {
            int i = minY;
            minY = maxY;
            maxY = i;
        }

        fill(poseStack, x, minY + 1, x + 1, maxY, color);
    }

    public static void enableScissor(int minX, int minY, int maxX, int maxY) {
        applyScissor(SCISSOR_STACK.push(new ScreenRectangle(minX, minY, maxX - minX, maxY - minY)));
    }

    public static void disableScissor() {
        applyScissor(SCISSOR_STACK.pop());
    }

    private static void applyScissor(@Nullable ScreenRectangle rectangle) {
        if (rectangle != null) {
            Window window = Minecraft.getInstance().getWindow();
            int i = window.getHeight();
            double d = window.getGuiScale();
            double e = rectangle.left() * d;
            double f = i - rectangle.bottom() * d;
            double g = rectangle.width() * d;
            double h = rectangle.height() * d;
            RenderSystem.enableScissor((int)e, (int)f, Math.max(0, (int)g), Math.max(0, (int)h));
        } else {
            RenderSystem.disableScissor();
        }
    }

    public static void fill(PoseStack poseStack, int minX, int minY, int maxX, int maxY, int color) {
        fill(poseStack, minX, minY, maxX, maxY, 0, color);
    }

    public static void fill(PoseStack poseStack, int minX, int minY, int maxX, int maxY, int z, int color) {
        Matrix4f matrix4f = poseStack.last().pose();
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

        float f = FastColor.ARGB32.alpha(color) / 255.0F;
        float g = FastColor.ARGB32.red(color) / 255.0F;
        float h = FastColor.ARGB32.green(color) / 255.0F;
        float k = FastColor.ARGB32.blue(color) / 255.0F;
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        bufferBuilder.vertex(matrix4f, minX, minY, z).color(g, h, k, f).endVertex();
        bufferBuilder.vertex(matrix4f, minX, maxY, z).color(g, h, k, f).endVertex();
        bufferBuilder.vertex(matrix4f, maxX, maxY, z).color(g, h, k, f).endVertex();
        bufferBuilder.vertex(matrix4f, maxX, minY, z).color(g, h, k, f).endVertex();
        BufferUploader.drawWithShader(bufferBuilder.end());
        RenderSystem.disableBlend();
    }

    protected static void fillGradient(PoseStack poseStack, int x1, int y1, int x2, int y2, int colorFrom, int colorTo) {
        fillGradient(poseStack, x1, y1, x2, y2, colorFrom, colorTo, 0);
    }

    protected static void fillGradient(PoseStack poseStack, int x1, int y1, int x2, int y2, int colorFrom, int colorTo, int blitOffset) {
        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        fillGradient(poseStack.last().pose(), bufferBuilder, x1, y1, x2, y2, blitOffset, colorFrom, colorTo);
        tesselator.end();
        RenderSystem.disableBlend();
    }

    protected static void fillGradient(Matrix4f matrix, BufferBuilder builder, int x1, int y1, int x2, int y2, int blitOffset, int colorA, int colorB) {
        float f = FastColor.ARGB32.alpha(colorA) / 255.0F;
        float g = FastColor.ARGB32.red(colorA) / 255.0F;
        float h = FastColor.ARGB32.green(colorA) / 255.0F;
        float i = FastColor.ARGB32.blue(colorA) / 255.0F;
        float j = FastColor.ARGB32.alpha(colorB) / 255.0F;
        float k = FastColor.ARGB32.red(colorB) / 255.0F;
        float l = FastColor.ARGB32.green(colorB) / 255.0F;
        float m = FastColor.ARGB32.blue(colorB) / 255.0F;
        builder.vertex(matrix, x1, y1, blitOffset).color(g, h, i, f).endVertex();
        builder.vertex(matrix, x1, y2, blitOffset).color(k, l, m, j).endVertex();
        builder.vertex(matrix, x2, y2, blitOffset).color(k, l, m, j).endVertex();
        builder.vertex(matrix, x2, y1, blitOffset).color(g, h, i, f).endVertex();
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

    public static void blitOutlineBlack(int width, int height, BiConsumer<Integer, Integer> boxXYConsumer) {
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
        RenderSystem.defaultBlendFunc();
        boxXYConsumer.accept(width, height);
    }

    public static void blit(PoseStack poseStack, int x, int y, int blitOffset, int width, int height, TextureAtlasSprite sprite) {
        innerBlit(poseStack.last().pose(), x, x + width, y, y + height, blitOffset, sprite.getU0(), sprite.getU1(), sprite.getV0(), sprite.getV1());
    }

    public static void blit(
        PoseStack poseStack, int x, int y, int blitOffset, int width, int height, TextureAtlasSprite sprite, float red, float green, float blue, float alpha
    ) {
        innerBlit(
            poseStack.last().pose(),
            x,
            x + width,
            y,
            y + height,
            blitOffset,
            sprite.getU0(),
            sprite.getU1(),
            sprite.getV0(),
            sprite.getV1(),
            red,
            green,
            blue,
            alpha
        );
    }

    public static void renderOutline(PoseStack poseStack, int x, int y, int width, int height, int color) {
        fill(poseStack, x, y, x + width, y + 1, color);
        fill(poseStack, x, y + height - 1, x + width, y + height, color);
        fill(poseStack, x, y + 1, x + 1, y + height - 1, color);
        fill(poseStack, x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    public static void blit(PoseStack poseStack, int x, int y, int uOffset, int vOffset, int uWidth, int vHeight) {
        blit(poseStack, x, y, 0, uOffset, vOffset, uWidth, vHeight, 256, 256);
    }

    public static void blit(
        PoseStack poseStack, int x, int y, int blitOffset, float uOffset, float vOffset, int uWidth, int vHeight, int textureHeight, int textureWidth
    ) {
        blit(poseStack, x, x + uWidth, y, y + vHeight, blitOffset, uWidth, vHeight, uOffset, vOffset, textureHeight, textureWidth);
    }

    public static void blit(
        PoseStack poseStack, int x, int y, int width, int height, float uOffset, float vOffset, int uWidth, int vHeight, int textureWidth, int textureHeight
    ) {
        blit(poseStack, x, x + width, y, y + height, 0, uWidth, vHeight, uOffset, vOffset, textureWidth, textureHeight);
    }

    public static void blit(PoseStack poseStack, int x, int y, float uOffset, float vOffset, int width, int height, int textureWidth, int textureHeight) {
        blit(poseStack, x, y, width, height, uOffset, vOffset, width, height, textureWidth, textureHeight);
    }

    private static void blit(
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
        bufferBuilder.vertex(matrix, x1, y1, blitOffset).uv(minU, minV).endVertex();
        bufferBuilder.vertex(matrix, x1, y2, blitOffset).uv(minU, maxV).endVertex();
        bufferBuilder.vertex(matrix, x2, y2, blitOffset).uv(maxU, maxV).endVertex();
        bufferBuilder.vertex(matrix, x2, y1, blitOffset).uv(maxU, minV).endVertex();
        BufferUploader.drawWithShader(bufferBuilder.end());
    }

    private static void innerBlit(
        Matrix4f matrix,
        int x1,
        int x2,
        int y1,
        int y2,
        int blitOffset,
        float minU,
        float maxU,
        float minV,
        float maxV,
        float red,
        float green,
        float blue,
        float alpha
    ) {
        RenderSystem.setShader(GameRenderer::getPositionColorTexShader);
        RenderSystem.enableBlend();
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX);
        bufferBuilder.vertex(matrix, x1, y1, blitOffset).color(red, green, blue, alpha).uv(minU, minV).endVertex();
        bufferBuilder.vertex(matrix, x1, y2, blitOffset).color(red, green, blue, alpha).uv(minU, maxV).endVertex();
        bufferBuilder.vertex(matrix, x2, y2, blitOffset).color(red, green, blue, alpha).uv(maxU, maxV).endVertex();
        bufferBuilder.vertex(matrix, x2, y1, blitOffset).color(red, green, blue, alpha).uv(maxU, minV).endVertex();
        BufferUploader.drawWithShader(bufferBuilder.end());
        RenderSystem.disableBlend();
    }

    public static void blitNineSliced(
        PoseStack poseStack,
        int targetX,
        int targetY,
        int targetWidth,
        int targetHeight,
        int sliceSize,
        int sourceWidth,
        int sourceHeight,
        int sourceX,
        int sourceY
    ) {
        blitNineSliced(
            poseStack, targetX, targetY, targetWidth, targetHeight, sliceSize, sliceSize, sliceSize, sliceSize, sourceWidth, sourceHeight, sourceX, sourceY
        );
    }

    public static void blitNineSliced(
        PoseStack poseStack,
        int targetX,
        int targetY,
        int targetWidth,
        int targetHeight,
        int sliceWidth,
        int sliceHeight,
        int sourceWidth,
        int sourceHeight,
        int sourceX,
        int sourceY
    ) {
        blitNineSliced(
            poseStack,
            targetX,
            targetY,
            targetWidth,
            targetHeight,
            sliceWidth,
            sliceHeight,
            sliceWidth,
            sliceHeight,
            sourceWidth,
            sourceHeight,
            sourceX,
            sourceY
        );
    }

    public static void blitNineSliced(
        PoseStack poseStack,
        int targetX,
        int targetY,
        int targetWidth,
        int targetHeight,
        int cornerWidth,
        int cornerHeight,
        int edgeWidth,
        int edgeHeight,
        int sourceWidth,
        int sourceHeight,
        int sourceX,
        int sourceY
    ) {
        cornerWidth = Math.min(cornerWidth, targetWidth / 2);
        edgeWidth = Math.min(edgeWidth, targetWidth / 2);
        cornerHeight = Math.min(cornerHeight, targetHeight / 2);
        edgeHeight = Math.min(edgeHeight, targetHeight / 2);
        if (targetWidth == sourceWidth && targetHeight == sourceHeight) {
            blit(poseStack, targetX, targetY, sourceX, sourceY, targetWidth, targetHeight);
        } else if (targetHeight == sourceHeight) {
            blit(poseStack, targetX, targetY, sourceX, sourceY, cornerWidth, targetHeight);
            blitRepeating(
                poseStack,
                targetX + cornerWidth,
                targetY,
                targetWidth - edgeWidth - cornerWidth,
                targetHeight,
                sourceX + cornerWidth,
                sourceY,
                sourceWidth - edgeWidth - cornerWidth,
                sourceHeight
            );
            blit(poseStack, targetX + targetWidth - edgeWidth, targetY, sourceX + sourceWidth - edgeWidth, sourceY, edgeWidth, targetHeight);
        } else if (targetWidth == sourceWidth) {
            blit(poseStack, targetX, targetY, sourceX, sourceY, targetWidth, cornerHeight);
            blitRepeating(
                poseStack,
                targetX,
                targetY + cornerHeight,
                targetWidth,
                targetHeight - edgeHeight - cornerHeight,
                sourceX,
                sourceY + cornerHeight,
                sourceWidth,
                sourceHeight - edgeHeight - cornerHeight
            );
            blit(poseStack, targetX, targetY + targetHeight - edgeHeight, sourceX, sourceY + sourceHeight - edgeHeight, targetWidth, edgeHeight);
        } else {
            blit(poseStack, targetX, targetY, sourceX, sourceY, cornerWidth, cornerHeight);
            blitRepeating(
                poseStack,
                targetX + cornerWidth,
                targetY,
                targetWidth - edgeWidth - cornerWidth,
                cornerHeight,
                sourceX + cornerWidth,
                sourceY,
                sourceWidth - edgeWidth - cornerWidth,
                cornerHeight
            );
            blit(poseStack, targetX + targetWidth - edgeWidth, targetY, sourceX + sourceWidth - edgeWidth, sourceY, edgeWidth, cornerHeight);
            blit(poseStack, targetX, targetY + targetHeight - edgeHeight, sourceX, sourceY + sourceHeight - edgeHeight, cornerWidth, edgeHeight);
            blitRepeating(
                poseStack,
                targetX + cornerWidth,
                targetY + targetHeight - edgeHeight,
                targetWidth - edgeWidth - cornerWidth,
                edgeHeight,
                sourceX + cornerWidth,
                sourceY + sourceHeight - edgeHeight,
                sourceWidth - edgeWidth - cornerWidth,
                edgeHeight
            );
            blit(
                poseStack,
                targetX + targetWidth - edgeWidth,
                targetY + targetHeight - edgeHeight,
                sourceX + sourceWidth - edgeWidth,
                sourceY + sourceHeight - edgeHeight,
                edgeWidth,
                edgeHeight
            );
            blitRepeating(
                poseStack,
                targetX,
                targetY + cornerHeight,
                cornerWidth,
                targetHeight - edgeHeight - cornerHeight,
                sourceX,
                sourceY + cornerHeight,
                cornerWidth,
                sourceHeight - edgeHeight - cornerHeight
            );
            blitRepeating(
                poseStack,
                targetX + cornerWidth,
                targetY + cornerHeight,
                targetWidth - edgeWidth - cornerWidth,
                targetHeight - edgeHeight - cornerHeight,
                sourceX + cornerWidth,
                sourceY + cornerHeight,
                sourceWidth - edgeWidth - cornerWidth,
                sourceHeight - edgeHeight - cornerHeight
            );
            blitRepeating(
                poseStack,
                targetX + targetWidth - edgeWidth,
                targetY + cornerHeight,
                cornerWidth,
                targetHeight - edgeHeight - cornerHeight,
                sourceX + sourceWidth - edgeWidth,
                sourceY + cornerHeight,
                edgeWidth,
                sourceHeight - edgeHeight - cornerHeight
            );
        }
    }

    public static void blitRepeating(
        PoseStack poseStack, int targetX, int targetY, int targetWidth, int targetHeight, int sourceX, int sourceY, int sourceWidth, int sourceHeight
    ) {
        int i = targetX;
        IntIterator intIterator = slices(targetWidth, sourceWidth);

        while (intIterator.hasNext()) {
            int j = intIterator.nextInt();
            int k = (sourceWidth - j) / 2;
            int l = targetY;
            IntIterator intIterator2 = slices(targetHeight, sourceHeight);

            while (intIterator2.hasNext()) {
                int m = intIterator2.nextInt();
                int n = (sourceHeight - m) / 2;
                blit(poseStack, i, l, sourceX + k, sourceY + n, j, m);
                l += m;
            }

            i += j;
        }
    }

    private static IntIterator slices(int i, int j) {
        int k = Mth.positiveCeilDiv(i, j);
        return new Divisor(i, k);
    }

    @Environment(EnvType.CLIENT)
    static class ScissorStack {
        private final Deque<ScreenRectangle> stack = new ArrayDeque<>();

        public ScreenRectangle push(ScreenRectangle rectangle) {
            ScreenRectangle screenRectangle = this.stack.peekLast();
            if (screenRectangle != null) {
                ScreenRectangle screenRectangle2 = Objects.requireNonNullElse(rectangle.intersection(screenRectangle), ScreenRectangle.empty());
                this.stack.addLast(screenRectangle2);
                return screenRectangle2;
            } else {
                this.stack.addLast(rectangle);
                return rectangle;
            }
        }

        @Nullable
        public ScreenRectangle pop() {
            if (this.stack.isEmpty()) {
                throw new IllegalStateException("Scissor stack underflow");
            }

            this.stack.removeLast();
            return this.stack.peekLast();
        }
    }
}

