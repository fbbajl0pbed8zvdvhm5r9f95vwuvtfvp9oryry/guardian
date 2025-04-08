package net.minecraft.client.gui.render.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.GuiLayer;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
public record GuiTextRenderState(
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
    @Nullable ScreenRectangle scissorArea
) {
}

