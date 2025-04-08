package net.minecraft.client.gui.render.state.pip;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.GuiLayer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public record GuiSkinRenderState(
    PlayerModel playerModel,
    ResourceLocation texture,
    float rotationX,
    float rotationY,
    float pivotY,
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

