package net.minecraft.client.gui.render.state.pip;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.state.ScreenArea;

@Environment(EnvType.CLIENT)
public interface PictureInPictureRenderState extends ScreenArea {
    int x0();

    int x1();

    int y0();

    int y1();

    float scale();

    @Nullable
    ScreenRectangle scissorArea();

    @Nullable
    static ScreenRectangle getBounds(int i, int j, int k, int l, @Nullable ScreenRectangle screenRectangle) {
        ScreenRectangle screenRectangle2 = new ScreenRectangle(i, j, k - i, l - j);
        return screenRectangle != null ? screenRectangle.intersection(screenRectangle2) : screenRectangle2;
    }
}

