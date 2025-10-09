package net.minecraft.client.renderer.state;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.level.MoonPhase;

@Environment(EnvType.CLIENT)
public class SkyRenderState {
    public DimensionSpecialEffects.SkyType skyType = DimensionSpecialEffects.SkyType.NONE;
    public boolean isSunriseOrSunset;
    public boolean shouldRenderDarkDisc;
    public float sunAngle;
    public float timeOfDay;
    public float rainBrightness;
    public float starBrightness;
    public int sunriseAndSunsetColor;
    public MoonPhase moonPhase = MoonPhase.FULL_MOON;
    public int skyColor;
    public float endFlashIntensity;
    public float endFlashXAngle;
    public float endFlashYAngle;

    public void reset() {
        this.skyType = DimensionSpecialEffects.SkyType.NONE;
    }
}

