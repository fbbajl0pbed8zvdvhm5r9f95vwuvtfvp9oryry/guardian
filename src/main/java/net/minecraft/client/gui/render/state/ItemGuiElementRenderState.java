package net.minecraft.client.gui.render.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.item.ItemRenderState;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
public record ItemGuiElementRenderState(
    String name, Matrix3x2f pose, ItemRenderState itemStackRenderState, int x, int y, @Nullable ScreenRect scissorArea, @Nullable ScreenRect bounds
) implements GuiElementRenderState {
    public ItemGuiElementRenderState(String name, Matrix3x2f pose, ItemRenderState itemStackRenderState, int x, int y, @Nullable ScreenRect scissorArea) {
        this(name, pose, itemStackRenderState, x, y, scissorArea, createBounds(x, y, pose, scissorArea));
    }

    @Nullable
    public static ScreenRect createBounds(int x, int y, Matrix3x2f pose, @Nullable ScreenRect scissorArea) {
        ScreenRect screenRect = new ScreenRect(x, y, 16, 16).transformEachVertex(pose);
        return scissorArea != null ? scissorArea.intersection(screenRect) : screenRect;
    }
}

