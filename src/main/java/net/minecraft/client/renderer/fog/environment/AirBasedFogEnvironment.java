package net.minecraft.client.renderer.fog.environment;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public abstract class AirBasedFogEnvironment extends FogEnvironment {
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
        float s = 0.25F + 0.75F * i / 32.0F;
        s = 1.0F - (float)Math.pow(s, 0.25);
        h += (p - h) * s;
        j += (q - j) * s;
        k += (r - k) * s;
        float t = clientLevel.getRainLevel(f);
        if (t > 0.0F) {
            float u = 1.0F - t * 0.5F;
            float v = 1.0F - t * 0.4F;
            h *= u;
            j *= u;
            k *= v;
        }

        float w = clientLevel.getThunderLevel(f);
        if (w > 0.0F) {
            float x = 1.0F - w * 0.5F;
            h *= x;
            j *= x;
            k *= x;
        }

        return ARGB.colorFromFloat(1.0F, h, j, k);
    }
}

