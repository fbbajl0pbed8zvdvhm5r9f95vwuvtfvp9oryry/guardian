package net.minecraft.client.gui.render.state.special;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiLayer;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.model.ModelPart;
import net.minecraft.component.type.BannerPatternsComponent;
import net.minecraft.util.DyeColor;

@Environment(EnvType.CLIENT)
public record BannerResultGuiElementRenderState(
    ModelPart flag,
    DyeColor baseColor,
    BannerPatternsComponent resultBannerPatterns,
    int x1,
    int y1,
    int x2,
    int y2,
    float z,
    GuiLayer layer,
    @Nullable ScreenRect scissorArea
) implements SpecialGuiElementRenderState {
    @Override
    public float scale() {
        return 16.0F;
    }
}

