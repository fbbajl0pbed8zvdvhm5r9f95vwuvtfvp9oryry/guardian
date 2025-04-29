package net.minecraft.client.gui.render.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
public record GuiItemRenderState(
    String name,
    Matrix3x2f pose,
    ItemStackRenderState itemStackRenderState,
    int x,
    int y,
    @Nullable ScreenRectangle scissorArea,
    @Nullable ScreenRectangle bounds
) implements ScreenArea {
    public GuiItemRenderState(
        String string, Matrix3x2f matrix3x2f, ItemStackRenderState itemStackRenderState, int i, int j, @Nullable ScreenRectangle screenRectangle
    ) {
        this(string, matrix3x2f, itemStackRenderState, i, j, screenRectangle, getBounds(i, j, matrix3x2f, screenRectangle));
    }

    @Nullable
    public static ScreenRectangle getBounds(int i, int j, Matrix3x2f matrix3x2f, @Nullable ScreenRectangle screenRectangle) {
        ScreenRectangle screenRectangle2 = new ScreenRectangle(i, j, 16, 16).transformMaxBounds(matrix3x2f);
        return screenRectangle != null ? screenRectangle.intersection(screenRectangle2) : screenRectangle2;
    }
}

