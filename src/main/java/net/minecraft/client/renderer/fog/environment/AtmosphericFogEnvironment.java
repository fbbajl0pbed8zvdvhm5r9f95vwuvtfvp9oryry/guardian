package net.minecraft.client.renderer.fog.environment;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class AtmosphericFogEnvironment extends FogEnvironment {
    private static final int MIN_RAIN_FOG_SKY_LIGHT = 8;
    private static final float RAIN_FOG_START_OFFSET = -160.0F;
    private static final float RAIN_FOG_END_OFFSET = -256.0F;
    private float rainFogMultiplier;

    @Override
    public int getBaseColor(ClientLevel clientLevel, Camera camera, int i, float f) {
        float g = Mth.clamp(Mth.cos(clientLevel.getTimeOfDay(f) * (float) (Math.PI * 2)) * 2.0F + 0.5F, 0.0F, 1.0F);
        Vec3 vec3 = clientLevel.effects()
            .getBrightnessDependentFogColor(new Vec3(ARGB.vector3fFromRGB24(camera.attributeProbe().getValue(EnvironmentAttributes.FOG_COLOR, f))), g);
        float h = (float)vec3.x();
        float j = (float)vec3.y();
        float k = (float)vec3.z();
        if (i >= 4) {
            float l = Mth.sin(clientLevel.getSunAngle(f)) > 0.0F ? -1.0F : 1.0F;
            Vector3f vector3f = new Vector3f(l, 0.0F, 0.0F);
            float m = camera.forwardVector().dot(vector3f);
            if (m > 0.0F && clientLevel.effects().isSunriseOrSunset(clientLevel.getTimeOfDay(f))) {
                int n = clientLevel.effects().getSunriseOrSunsetColor(clientLevel.getTimeOfDay(f));
                m *= ARGB.alphaFloat(n);
                h = Mth.lerp(m, h, ARGB.redFloat(n));
                j = Mth.lerp(m, j, ARGB.greenFloat(n));
                k = Mth.lerp(m, k, ARGB.blueFloat(n));
            }
        }

        int o = clientLevel.getSkyColor(camera, f);
        float p = ARGB.redFloat(o);
        float q = ARGB.greenFloat(o);
        float r = ARGB.blueFloat(o);
        float s = Math.min(camera.attributeProbe().getValue(EnvironmentAttributes.SKY_FOG_END_DISTANCE, f) / 16.0F, i);
        float t = Mth.clampedLerp(0.25F, 1.0F, s / 32.0F);
        t = 1.0F - (float)Math.pow(t, 0.25);
        h += (p - h) * t;
        j += (q - j) * t;
        k += (r - k) * t;
        float u = clientLevel.getRainLevel(f);
        if (u > 0.0F) {
            float v = 1.0F - u * 0.5F;
            float w = 1.0F - u * 0.4F;
            h *= v;
            j *= v;
            k *= w;
        }

        float x = clientLevel.getThunderLevel(f);
        if (x > 0.0F) {
            float y = 1.0F - x * 0.5F;
            h *= y;
            j *= y;
            k *= y;
        }

        return ARGB.colorFromFloat(1.0F, h, j, k);
    }

    @Override
    public void setupFog(FogData fogData, Camera camera, ClientLevel clientLevel, float f, DeltaTracker deltaTracker) {
        this.updateRainFogState(camera, clientLevel, deltaTracker);
        float g = deltaTracker.getGameTimeDeltaPartialTick(false);
        fogData.environmentalStart = camera.attributeProbe().getValue(EnvironmentAttributes.FOG_START_DISTANCE, g);
        fogData.environmentalEnd = camera.attributeProbe().getValue(EnvironmentAttributes.FOG_END_DISTANCE, g);
        fogData.environmentalStart = fogData.environmentalStart + -160.0F * this.rainFogMultiplier;
        fogData.environmentalEnd = fogData.environmentalEnd + -256.0F * this.rainFogMultiplier;
        fogData.skyEnd = Math.min(f, camera.attributeProbe().getValue(EnvironmentAttributes.SKY_FOG_END_DISTANCE, g));
        fogData.cloudEnd = Math.min(
            Minecraft.getInstance().options.cloudRange().get() * 16, camera.attributeProbe().getValue(EnvironmentAttributes.CLOUD_FOG_END_DISTANCE, g)
        );
        if (Minecraft.getInstance().gui.getBossOverlay().shouldCreateWorldFog()) {
            fogData.environmentalStart = Math.min(fogData.environmentalStart, 10.0F);
            fogData.environmentalEnd = Math.min(fogData.environmentalEnd, 96.0F);
            fogData.skyEnd = fogData.environmentalEnd;
            fogData.cloudEnd = fogData.environmentalEnd;
        }
    }

    private void updateRainFogState(Camera camera, ClientLevel clientLevel, DeltaTracker deltaTracker) {
        BlockPos blockPos = camera.blockPosition();
        Biome biome = clientLevel.getBiome(blockPos).value();
        float f = deltaTracker.getGameTimeDeltaTicks();
        float g = deltaTracker.getGameTimeDeltaPartialTick(false);
        boolean bl = biome.hasPrecipitation();
        float h = Mth.clamp((clientLevel.getLightEngine().getLayerListener(LightLayer.SKY).getLightValue(blockPos) - 8.0F) / 7.0F, 0.0F, 1.0F);
        float i = clientLevel.getRainLevel(g) * h * (bl ? 1.0F : 0.5F);
        this.rainFogMultiplier = this.rainFogMultiplier + (i - this.rainFogMultiplier) * f * 0.2F;
    }

    @Override
    public boolean isApplicable(@Nullable FogType fogType, Entity entity) {
        return fogType == FogType.ATMOSPHERIC;
    }
}

