package net.minecraft.client.gui.render.state.pip;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.GuiLayer;
import net.minecraft.client.model.BookModel;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public record GuiBookModelRenderState(
    BookModel bookModel,
    ResourceLocation texture,
    float open,
    float flip,
    int x0,
    int y0,
    int x1,
    int y1,
    float z,
    float scale,
    GuiLayer layer,
    @Nullable ScreenRectangle scissorArea
) implements PictureInPictureRenderState {
}

