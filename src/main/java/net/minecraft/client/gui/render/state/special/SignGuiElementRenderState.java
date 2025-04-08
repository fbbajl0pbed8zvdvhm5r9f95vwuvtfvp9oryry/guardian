package net.minecraft.client.gui.render.state.special;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.WoodType;
import net.minecraft.client.gui.GuiLayer;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.model.Model;

@Environment(EnvType.CLIENT)
public record SignGuiElementRenderState(
    Model signModel, WoodType woodType, int x1, int y1, int x2, int y2, float z, float scale, GuiLayer layer, @Nullable ScreenRect scissorArea
) implements SpecialGuiElementRenderState {
}

