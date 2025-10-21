package net.minecraft.client.render.fog;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public abstract class StandardFogModifier extends FogModifier {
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
        float q = 0.25F + 0.75F * viewDistance / 32.0F;
        q = 1.0F - (float)Math.pow(q, 0.25);
        g += (n - g) * q;
        h += (o - h) * q;
        i += (p - i) * q;
        float r = world.getRainGradient(skyDarkness);
        if (r > 0.0F) {
            float s = 1.0F - r * 0.5F;
            float t = 1.0F - r * 0.4F;
            g *= s;
            h *= s;
            i *= t;
        }

        float u = world.getThunderGradient(skyDarkness);
        if (u > 0.0F) {
            float v = 1.0F - u * 0.5F;
            g *= v;
            h *= v;
            i *= v;
        }

        return ColorHelper.fromFloats(1.0F, g, h, i);
    }
}

