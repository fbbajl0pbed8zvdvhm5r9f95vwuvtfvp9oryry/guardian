package net.minecraft.client.gui.render.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiLayer;
import net.minecraft.client.gui.ScreenRect;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
public record TextGuiElementRenderState(
    TextRenderState textRenderState,
    Matrix3x2f pose,
    int x,
    int y,
    float backgroundZ,
    float textShadowZ,
    float effectShadowZ,
    float textZ,
    float effectZ,
    GuiLayer layer,
    @Nullable ScreenRect scissorArea
) {
}

