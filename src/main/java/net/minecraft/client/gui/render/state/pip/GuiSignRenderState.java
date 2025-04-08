package net.minecraft.client.gui.render.state.pip;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.GuiLayer;
import net.minecraft.client.model.Model;
import net.minecraft.world.level.block.state.properties.WoodType;

@Environment(EnvType.CLIENT)
public record GuiSignRenderState(
    Model signModel, WoodType woodType, int x0, int y0, int x1, int y1, float z, float scale, GuiLayer layer, @Nullable ScreenRectangle scissorArea
) implements PictureInPictureRenderState {
}

