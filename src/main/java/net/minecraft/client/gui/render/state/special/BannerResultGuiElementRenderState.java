package net.minecraft.client.gui.render.state.special;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
    @Nullable ScreenRect scissorArea,
    @Nullable ScreenRect bounds
) implements SpecialGuiElementRenderState {
    public BannerResultGuiElementRenderState(
        ModelPart modelPart, DyeColor dyeColor, BannerPatternsComponent bannerPatternsComponent, int i, int j, int k, int l, @Nullable ScreenRect screenRect
    ) {
        this(modelPart, dyeColor, bannerPatternsComponent, i, j, k, l, screenRect, SpecialGuiElementRenderState.createBounds(i, j, k, l, screenRect));
    }

    @Override
    public float scale() {
        return 16.0F;
    }
}

