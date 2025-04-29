package net.minecraft.client.gui.render.state.special;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.GuiElementRenderState;

@Environment(EnvType.CLIENT)
public interface SpecialGuiElementRenderState extends GuiElementRenderState {
    int x1();

    int x2();

    int y1();

    int y2();

    float scale();

    @Nullable
    ScreenRect scissorArea();

    @Nullable
    static ScreenRect createBounds(int x1, int y1, int x2, int y2, @Nullable ScreenRect scissorArea) {
        ScreenRect screenRect = new ScreenRect(x1, y1, x2 - x1, y2 - y1);
        return scissorArea != null ? scissorArea.intersection(screenRect) : screenRect;
    }
}

