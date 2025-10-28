package net.minecraft.client.render.fog;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.biome.Biome;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class AtmosphericFogModifier extends FogModifier {
    private static final int field_60795 = 8;
    private static final float field_60587 = -160.0F;
    private static final float field_60588 = -256.0F;
    private float fogMultiplier;

    @Override
    public int getFogColor(ClientWorld world, Camera camera, int viewDistance, float skyDarkness) {
        float f = MathHelper.clamp(MathHelper.cos(world.getSkyAngle(skyDarkness) * (float) (Math.PI * 2)) * 2.0F + 0.5F, 0.0F, 1.0F);
        Vec3d vec3d = world.getDimensionEffects()
            .adjustFogColor(
                new Vec3d(ColorHelper.toVector(camera.getEnvironmentAttributeInterpolator().get(EnvironmentAttributes.FOG_COLOR_VISUAL, skyDarkness))), f
            );
        float g = (float)vec3d.getX();
        float h = (float)vec3d.getY();
        float i = (float)vec3d.getZ();
        if (viewDistance >= 4) {
            float j = MathHelper.sin(world.getSkyAngleRadians(skyDarkness)) > 0.0F ? -1.0F : 1.0F;
            Vector3f vector3f = new Vector3f(j, 0.0F, 0.0F);
            float k = camera.getHorizontalPlane().dot(vector3f);
            if (k > 0.0F && world.getDimensionEffects().isSunRisingOrSetting(world.getSkyAngle(skyDarkness))) {
                int l = world.getDimensionEffects().getSkyColor(world.getSkyAngle(skyDarkness));
                k *= ColorHelper.getAlphaFloat(l);
                g = MathHelper.lerp(k, g, ColorHelper.getRedFloat(l));
                h = MathHelper.lerp(k, h, ColorHelper.getGreenFloat(l));
                i = MathHelper.lerp(k, i, ColorHelper.getBlueFloat(l));
            }
        }

        int m = world.getSkyColor(camera, skyDarkness);
        float n = ColorHelper.getRedFloat(m);
        float o = ColorHelper.getGreenFloat(m);
        float p = ColorHelper.getBlueFloat(m);
        float q = Math.min(
            camera.getEnvironmentAttributeInterpolator().get(EnvironmentAttributes.SKY_FOG_END_DISTANCE_VISUAL, skyDarkness) / 16.0F, viewDistance
        );
        float r = MathHelper.clampedLerp(0.25F, 1.0F, q / 32.0F);
        r = 1.0F - (float)Math.pow(r, 0.25);
        g += (n - g) * r;
        h += (o - h) * r;
        i += (p - i) * r;
        float s = world.getRainGradient(skyDarkness);
        if (s > 0.0F) {
            float t = 1.0F - s * 0.5F;
            float u = 1.0F - s * 0.4F;
            g *= t;
            h *= t;
            i *= u;
        }

        float v = world.getThunderGradient(skyDarkness);
        if (v > 0.0F) {
            float w = 1.0F - v * 0.5F;
            g *= w;
            h *= w;
            i *= w;
        }

        return ColorHelper.fromFloats(1.0F, g, h, i);
    }

    @Override
    public void applyStartEndModifier(FogData data, Camera camera, ClientWorld clientWorld, float f, RenderTickCounter renderTickCounter) {
        this.method_76304(camera, clientWorld, renderTickCounter);
        float g = renderTickCounter.getTickProgress(false);
        data.environmentalStart = camera.getEnvironmentAttributeInterpolator().get(EnvironmentAttributes.FOG_START_DISTANCE_VISUAL, g);
        data.environmentalEnd = camera.getEnvironmentAttributeInterpolator().get(EnvironmentAttributes.FOG_END_DISTANCE_VISUAL, g);
        data.environmentalStart = data.environmentalStart + -160.0F * this.fogMultiplier;
        data.environmentalEnd = data.environmentalEnd + -256.0F * this.fogMultiplier;
        data.skyEnd = Math.min(f, camera.getEnvironmentAttributeInterpolator().get(EnvironmentAttributes.SKY_FOG_END_DISTANCE_VISUAL, g));
        data.cloudEnd = Math.min(
            MinecraftClient.getInstance().options.getCloudRenderDistance().getValue() * 16,
            camera.getEnvironmentAttributeInterpolator().get(EnvironmentAttributes.CLOUD_FOG_END_DISTANCE_VISUAL, g)
        );
        if (MinecraftClient.getInstance().inGameHud.getBossBarHud().shouldThickenFog()) {
            data.environmentalStart = Math.min(data.environmentalStart, 10.0F);
            data.environmentalEnd = Math.min(data.environmentalEnd, 96.0F);
            data.skyEnd = data.environmentalEnd;
            data.cloudEnd = data.environmentalEnd;
        }
    }

    private void method_76304(Camera camera, ClientWorld clientWorld, RenderTickCounter renderTickCounter) {
        BlockPos blockPos = camera.getBlockPos();
        Biome biome = clientWorld.getBiome(blockPos).value();
        float f = renderTickCounter.getDynamicDeltaTicks();
        float g = renderTickCounter.getTickProgress(false);
        boolean bl = biome.hasPrecipitation();
        float h = MathHelper.clamp((clientWorld.getLightingProvider().get(LightType.SKY).getLightLevel(blockPos) - 8.0F) / 7.0F, 0.0F, 1.0F);
        float i = clientWorld.getRainGradient(g) * h * (bl ? 1.0F : 0.5F);
        this.fogMultiplier = this.fogMultiplier + (i - this.fogMultiplier) * f * 0.2F;
    }

    @Override
    public boolean shouldApply(@Nullable CameraSubmersionType submersionType, Entity cameraEntity) {
        return submersionType == CameraSubmersionType.ATMOSPHERIC;
    }
}

