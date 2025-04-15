package net.minecraft.client.gui.render.state.special;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.ScreenRect;

@Environment(EnvType.CLIENT)
public interface SpecialGuiElementRenderState {
    int x1();

    int x2();

    int y1();

    int y2();

    float scale();

    @Nullable
    ScreenRect scissorArea();
}

