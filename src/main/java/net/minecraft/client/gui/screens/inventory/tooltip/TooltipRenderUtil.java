package net.minecraft.client.gui.screens.inventory.tooltip;

import com.mojang.blaze3d.vertex.BufferBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class TooltipRenderUtil {
    public static final int MOUSE_OFFSET = 12;
    private static final int PADDING = 3;
    public static final int PADDING_LEFT = 3;
    public static final int PADDING_RIGHT = 3;
    public static final int PADDING_TOP = 3;
    public static final int PADDING_BOTTOM = 3;
    private static final int BACKGROUND_COLOR = -267386864;
    private static final int BORDER_COLOR_TOP = 1347420415;
    private static final int BORDER_COLOR_BOTTOM = 1344798847;

    public static void renderTooltipBackground(
        TooltipRenderUtil.BlitPainter painter, Matrix4f matrix, BufferBuilder bufferBuilder, int x, int y, int width, int height, int z
    ) {
        int i = x - 3;
        int j = y - 3;
        int k = width + 3 + 3;
        int l = height + 3 + 3;
        renderHorizontalLine(painter, matrix, bufferBuilder, i, j - 1, k, z, -267386864);
        renderHorizontalLine(painter, matrix, bufferBuilder, i, j + l, k, z, -267386864);
        renderRectangle(painter, matrix, bufferBuilder, i, j, k, l, z, -267386864);
        renderVerticalLine(painter, matrix, bufferBuilder, i - 1, j, l, z, -267386864);
        renderVerticalLine(painter, matrix, bufferBuilder, i + k, j, l, z, -267386864);
        renderFrameGradient(painter, matrix, bufferBuilder, i, j + 1, k, l, z, 1347420415, 1344798847);
    }

    private static void renderFrameGradient(
        TooltipRenderUtil.BlitPainter painter,
        Matrix4f matrix,
        BufferBuilder bufferBuilder,
        int x,
        int y,
        int width,
        int height,
        int z,
        int topColor,
        int bottomColor
    ) {
        renderVerticalLineGradient(painter, matrix, bufferBuilder, x, y, height - 2, z, topColor, bottomColor);
        renderVerticalLineGradient(painter, matrix, bufferBuilder, x + width - 1, y, height - 2, z, topColor, bottomColor);
        renderHorizontalLine(painter, matrix, bufferBuilder, x, y - 1, width, z, topColor);
        renderHorizontalLine(painter, matrix, bufferBuilder, x, y - 1 + height - 1, width, z, bottomColor);
    }

    private static void renderVerticalLine(
        TooltipRenderUtil.BlitPainter painter, Matrix4f matrix, BufferBuilder bufferBuilder, int x, int y, int length, int z, int color
    ) {
        painter.blit(matrix, bufferBuilder, x, y, x + 1, y + length, z, color, color);
    }

    private static void renderVerticalLineGradient(
        TooltipRenderUtil.BlitPainter painter, Matrix4f matrix, BufferBuilder bufferBuilder, int x, int y, int length, int z, int topColor, int bottomColor
    ) {
        painter.blit(matrix, bufferBuilder, x, y, x + 1, y + length, z, topColor, bottomColor);
    }

    private static void renderHorizontalLine(
        TooltipRenderUtil.BlitPainter painter, Matrix4f matrix, BufferBuilder bufferBuilder, int x, int y, int length, int z, int color
    ) {
        painter.blit(matrix, bufferBuilder, x, y, x + length, y + 1, z, color, color);
    }

    private static void renderRectangle(
        TooltipRenderUtil.BlitPainter painter, Matrix4f matrix, BufferBuilder bufferBuilder, int x, int y, int width, int height, int z, int color
    ) {
        painter.blit(matrix, bufferBuilder, x, y, x + width, y + height, z, color, color);
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface BlitPainter {
        void blit(Matrix4f matrix, BufferBuilder bufferBuilder, int x1, int x2, int y1, int y2, int z, int topColor, int bottomColor);
    }
}

