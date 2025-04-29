package net.minecraft.client.gui.render.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.ScreenRect;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
public record TextGuiElementRenderState(
    TextRenderState textRenderState, Matrix3x2f pose, int x, int y, @Nullable ScreenRect scissorArea, @Nullable ScreenRect bounds
) implements GuiElementRenderState {
    public TextGuiElementRenderState(TextRenderState textRenderState, Matrix3x2f pose, int x, int y, @Nullable ScreenRect scissorArea) {
        this(textRenderState, pose, x, y, scissorArea, createBounds(x, y, textRenderState, pose, scissorArea));
    }

    @Nullable
    public static ScreenRect createBounds(int x, int y, TextRenderState textRenderState, Matrix3x2f pose, @Nullable ScreenRect scissorArea) {
        ScreenRect screenRect = new ScreenRect(x - 1, y - 1, (int)Math.ceil(textRenderState.endX()) - (x - 1), y + textRenderState.lineHeight() - (y - 1))
            .transformEachVertex(pose);
        return scissorArea != null ? scissorArea.intersection(screenRect) : screenRect;
    }
}

