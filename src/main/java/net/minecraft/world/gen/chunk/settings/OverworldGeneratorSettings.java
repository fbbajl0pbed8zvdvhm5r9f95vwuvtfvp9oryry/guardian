package net.minecraft.world.gen.chunk.settings;

public class OverworldGeneratorSettings extends BaseChunkGeneratorSettings {
    private final int biomeSize = 4;
    private final int riverSize = 4;
    private final int fixedBiome = -1;
    private final int seaLevel = 63;
    private final double depthNoiseScaleX = 200.0;
    private final double depthNoiseScaleZ = 200.0;
    private final double depthNoiseScaleExponent = 0.5;
    private final float coordinateScale = 684.412F;
    private final float heightScale = 684.412F;
    private final float mainNoiseScaleX = 80.0F;
    private final float mainNoiseScaleY = 160.0F;
    private final float mainNoiseScaleZ = 80.0F;
    private final float biomeDepthOffset = 0.0F;
    private final float biomeDepthWeight = 1.0F;
    private final float biomeScaleOffset = 0.0F;
    private final float biomeScaleWeight = 1.0F;
    private final double baseSize = 8.5;
    private final double stretchY = 12.0;
    private final double upperLimitScale = 512.0;
    private final double lowerLimitScale = 512.0;

    public int getBiomeSize() {
        return 4;
    }

    public int getRiverSize() {
        return 4;
    }

    public int getFixedBiome() {
        return -1;
    }

    public int getSeaLevel() {
        return 63;
    }

    public double getDepthNoiseScaleX() {
        return 200.0;
    }

    public double getDepthNoiseScaleZ() {
        return 200.0;
    }

    public double getDepthNoiseScaleComponent() {
        return 0.5;
    }

    public float getCoordinateScale() {
        return 684.412F;
    }

    public float getHeightScale() {
        return 684.412F;
    }

    public float getMainNoiseScaleX() {
        return 80.0F;
    }

    public float getMainNoiseScaleY() {
        return 160.0F;
    }

    public float getMainNoiseScaleZ() {
        return 80.0F;
    }

    public float getBiomeDepthOffset() {
        return 0.0F;
    }

    public float getBiomeDepthWeight() {
        return 1.0F;
    }

    public float getBiomeScaleOffset() {
        return 0.0F;
    }

    public float getBiomeScaleWeight() {
        return 1.0F;
    }

    public double getBaseSize() {
        return 8.5;
    }

    public double getStretchY() {
        return 12.0;
    }

    public double getUpperLimitScale() {
        return 512.0;
    }

    public double getLowerLimitScale() {
        return 512.0;
    }
}

