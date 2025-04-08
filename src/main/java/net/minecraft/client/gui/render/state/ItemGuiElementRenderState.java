package net.minecraft.client.gui.render.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiLayer;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.item.ItemRenderState;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
public record ItemGuiElementRenderState(
    String name, Matrix3x2f pose, ItemRenderState itemStackRenderState, int x, int y, float z, GuiLayer layer, @Nullable ScreenRect scissorArea
) {
}

