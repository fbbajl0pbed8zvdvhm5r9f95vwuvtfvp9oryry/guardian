package net.minecraft.world.level.levelgen;

public class NetherGeneratorSettings extends NoiseGeneratorSettings {
    public NetherGeneratorSettings(ChunkGeneratorSettings chunkGeneratorSettings) {
        super(chunkGeneratorSettings);
        chunkGeneratorSettings.ruinedPortalSpacing = 25;
        chunkGeneratorSettings.ruinedPortalSeparation = 10;
    }

    public int getBedrockFloorPosition() {
        return 0;
    }

    public int getBedrockRoofPosition() {
        return 127;
    }
}

