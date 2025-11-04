package net.minecraft.client.render.state;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.MoonPhase;
import net.minecraft.world.dimension.DimensionType;

@Environment(EnvType.CLIENT)
public class SkyRenderState {
    public DimensionType.Skybox field_64464 = DimensionType.Skybox.NONE;
    public boolean shouldRenderSkyDark;
    public float solarAngle;
    public float field_64465;
    public float field_64466;
    public float rainGradient;
    public float starBrightness;
    public int sunriseAndSunsetColor;
    public MoonPhase moonPhase = MoonPhase.FULL_MOON;
    public int skyColor;
    public float endFlashIntensity;
    public float endFlashPitch;
    public float endFlashYaw;

    public void clear() {
        this.field_64464 = DimensionType.Skybox.NONE;
    }
}

