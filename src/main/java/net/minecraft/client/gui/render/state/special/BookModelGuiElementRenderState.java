package net.minecraft.client.gui.render.state.special;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.entity.model.BookModel;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public record BookModelGuiElementRenderState(
    BookModel bookModel,
    Identifier texture,
    float open,
    float flip,
    int x1,
    int y1,
    int x2,
    int y2,
    float scale,
    @Nullable ScreenRect scissorArea,
    @Nullable ScreenRect bounds
) implements SpecialGuiElementRenderState {
    public BookModelGuiElementRenderState(
        BookModel bookModel, Identifier identifier, float f, float g, int i, int j, int k, int l, float h, @Nullable ScreenRect screenRect
    ) {
        this(bookModel, identifier, f, g, i, j, k, l, h, screenRect, SpecialGuiElementRenderState.createBounds(i, j, k, l, screenRect));
    }
}

