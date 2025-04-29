package net.minecraft.client.gui.render.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
public record GuiTextRenderState(
    TextRenderState textRenderState, Matrix3x2f pose, int x, int y, @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds
) implements ScreenArea {
    public GuiTextRenderState(TextRenderState textRenderState, Matrix3x2f matrix3x2f, int i, int j, @Nullable ScreenRectangle screenRectangle) {
        this(textRenderState, matrix3x2f, i, j, screenRectangle, getBounds(i, j, textRenderState, matrix3x2f, screenRectangle));
    }

    @Nullable
    public static ScreenRectangle getBounds(int i, int j, TextRenderState textRenderState, Matrix3x2f matrix3x2f, @Nullable ScreenRectangle screenRectangle) {
        ScreenRectangle screenRectangle2 = new ScreenRectangle(
                i - 1, j - 1, (int)Math.ceil(textRenderState.endX()) - (i - 1), j + textRenderState.lineHeight() - (j - 1)
            )
            .transformMaxBounds(matrix3x2f);
        return screenRectangle != null ? screenRectangle.intersection(screenRectangle2) : screenRectangle2;
    }
}

