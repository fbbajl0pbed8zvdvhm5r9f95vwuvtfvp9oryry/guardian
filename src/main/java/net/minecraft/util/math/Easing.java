package net.minecraft.util.math;

public class Easing {
    public static float inOutSine(float value) {
        return -(MathHelper.cos((float) Math.PI * value) - 1.0F) / 2.0F;
    }

    public static float method_75044(float f) {
        float g = 1.70158F;
        float h = 2.70158F;
        return 1.0F + 2.70158F * MathHelper.cube(f - 1.0F) + 1.70158F * MathHelper.square(f - 1.0F);
    }

    public static float method_75045(float f) {
        return 1.0F - MathHelper.square(MathHelper.square(1.0F - f));
    }

    public static float method_75046(float f) {
        return 1.0F - MathHelper.cube(1.0F - f);
    }

    public static float method_75047(float f) {
        if (f < 0.5F) {
            return f == 0.0F ? 0.0F : (float)(Math.pow(2.0, 20.0 * f - 10.0) / 2.0);
        } else {
            return f == 1.0F ? 1.0F : (float)((2.0 - Math.pow(2.0, -20.0 * f + 10.0)) / 2.0);
        }
    }

    public static float method_75048(float f) {
        return f * f;
    }

    public static float method_75049(float f) {
        return (float)Math.sqrt(1.0F - MathHelper.square(f - 1.0F));
    }

    public static float method_75050(float f) {
        float g = (float) Math.PI * 4.0F / 9.0F;
        if (f == 0.0F) {
            return 0.0F;
        }

        if (f == 1.0F) {
            return 1.0F;
        }

        double d = Math.sin((20.0 * f - 11.125) * (float) Math.PI * 4.0F / 9.0F);
        return f < 0.5F ? (float)(-(Math.pow(2.0, 20.0 * f - 10.0) * d) / 2.0) : (float)(Math.pow(2.0, -20.0 * f + 10.0) * d / 2.0 + 1.0);
    }

    public static float method_75051(float f) {
        return (float)(-Math.sqrt(1.0F - f * f)) + 1.0F;
    }

    public static float method_75052(float f) {
        float g = 1.70158F;
        float h = 2.5949094F;
        if (f < 0.5F) {
            return 4.0F * f * f * (7.189819F * f - 2.5949094F) / 2.0F;
        }

        float i = 2.0F * f - 2.0F;
        return (i * i * (3.5949094F * i + 2.5949094F) + 2.0F) / 2.0F;
    }
}

