package net.minecraft.client.gui.render.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.ScreenRect;

@Environment(EnvType.CLIENT)
public interface GuiElementRenderState {
    @Nullable
    ScreenRect bounds();
}

