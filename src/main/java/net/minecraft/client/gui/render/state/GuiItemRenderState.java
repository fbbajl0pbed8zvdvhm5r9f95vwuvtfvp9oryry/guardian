package net.minecraft.client.gui.render.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.GuiLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
public record GuiItemRenderState(
    String name, Matrix3x2f pose, ItemStackRenderState itemStackRenderState, int x, int y, float z, GuiLayer layer, @Nullable ScreenRectangle scissorArea
) {
}

