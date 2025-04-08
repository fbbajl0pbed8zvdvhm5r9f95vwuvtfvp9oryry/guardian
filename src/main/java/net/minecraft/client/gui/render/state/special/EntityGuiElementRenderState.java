package net.minecraft.client.gui.render.state.special;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiLayer;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.entity.state.EntityRenderState;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public record EntityGuiElementRenderState(
    EntityRenderState renderState,
    Vector3f translation,
    Quaternionf rotation,
    @Nullable Quaternionf overrideCameraAngle,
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

