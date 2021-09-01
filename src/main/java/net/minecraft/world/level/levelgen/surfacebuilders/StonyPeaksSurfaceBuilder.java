package net.minecraft.world.level.levelgen.surfacebuilders;

import com.mojang.serialization.Codec;

public class StonyPeaksSurfaceBuilder extends StripedStoneSurfaceBuilder {
    private static final float STRIPE_MATERIAL_THRESHOLD = 0.025F;

    public StonyPeaksSurfaceBuilder(Codec<SurfaceBuilderBaseConfiguration> codec) {
        super(codec);
    }

    protected SurfaceBuilderBaseConfiguration getStripeMaterial(double d) {
        SurfaceBuilderBaseConfiguration surfaceBuilderBaseConfiguration4;
        if (d < -0.02500000037252903) {
            surfaceBuilderBaseConfiguration4 = SurfaceBuilder.CONFIG_CALCITE;
        } else if (d < 0.0) {
            surfaceBuilderBaseConfiguration4 = SurfaceBuilder.CONFIG_ANDESITE;
        } else if (d < 0.02500000037252903) {
            surfaceBuilderBaseConfiguration4 = SurfaceBuilder.CONFIG_GRAVEL;
        } else {
            surfaceBuilderBaseConfiguration4 = SurfaceBuilder.CONFIG_GRANITE;
        }

        return surfaceBuilderBaseConfiguration4;
    }
}

