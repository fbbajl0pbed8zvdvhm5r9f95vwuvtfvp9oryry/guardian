package net.minecraft.client.gui.render.state.special;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.ItemGuiElementRenderState;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
public record OversizedItemGuiElementRenderState(ItemGuiElementRenderState guiItemRenderState, int x1, int y1, int x2, int y2)
    implements SpecialGuiElementRenderState {
    @Override
    public float scale() {
        return 16.0F;
    }

    @Override
    public Matrix3x2f method_72127() {
        return this.guiItemRenderState.method_72120();
    }

    @Nullable
    @Override
    public ScreenRect scissorArea() {
        return this.guiItemRenderState.method_72124();
    }

    @Nullable
    @Override
    public ScreenRect bounds() {
        return this.guiItemRenderState.bounds();
    }
}

