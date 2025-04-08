package net.minecraft.client.gui.render.state.special;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiLayer;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.util.profiler.ProfilerTiming;

@Environment(EnvType.CLIENT)
public record ProfilerChartGuiElementRenderState(
    List<ProfilerTiming> chartData, int x1, int y1, int x2, int y2, float z, GuiLayer layer, @Nullable ScreenRect scissorArea
) implements SpecialGuiElementRenderState {
    @Override
    public float scale() {
        return 1.0F;
    }
}

