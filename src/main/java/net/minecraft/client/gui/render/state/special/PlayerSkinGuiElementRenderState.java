package net.minecraft.client.gui.render.state.special;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiLayer;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public record PlayerSkinGuiElementRenderState(
    PlayerEntityModel playerModel,
    Identifier texture,
    float xRotation,
    float yRotation,
    float yPivot,
    int x1,
    int y1,
    int x2,
    int y2,
    float z,
    float scale,
    GuiLayer layer,
    @Nullable ScreenRect scissorArea
) implements SpecialGuiElementRenderState {
}

