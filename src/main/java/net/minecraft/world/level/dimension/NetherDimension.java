package net.minecraft.world.level.dimension;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.BiomeSourceType;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.FixedBiomeSourceSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorType;
import net.minecraft.world.level.levelgen.NetherGeneratorSettings;
import net.minecraft.world.phys.Vec3;

public class NetherDimension extends Dimension {
    private static final Vec3 NETHER_FOG_COLOR = new Vec3(0.20000000298023224, 0.029999999329447746, 0.029999999329447746);

    public NetherDimension(Level level, DimensionType dimensionType) {
        super(level, dimensionType);
        this.ultraWarm = true;
        this.hasCeiling = true;
    }

    @Environment(EnvType.CLIENT)
    public Vec3 getFogColor(float f, float g) {
        return NETHER_FOG_COLOR;
    }

    protected void updateLightRamp() {
        float f = 0.1F;

        for(int i = 0; i <= 15; ++i) {
            float g = 1.0F - (float)i / 15.0F;
            this.brightnessRamp[i] = (1.0F - g) / (g * 3.0F + 1.0F) * 0.9F + 0.1F;
        }

    }

    public ChunkGenerator<?> createRandomLevelGenerator() {
        NetherGeneratorSettings netherGeneratorSettings = (NetherGeneratorSettings)ChunkGeneratorType.CAVES.createSettings();
        netherGeneratorSettings.setDefaultBlock(Blocks.NETHERRACK.defaultBlockState());
        netherGeneratorSettings.setDefaultFluid(Blocks.LAVA.defaultBlockState());
        return ChunkGeneratorType.CAVES.create(this.level, BiomeSourceType.FIXED.create(((FixedBiomeSourceSettings)BiomeSourceType.FIXED.createSettings(this.level.getLevelData())).setBiome(Biomes.NETHER)), netherGeneratorSettings);
    }

    public boolean isNaturalDimension() {
        return false;
    }

    @Nullable
    public BlockPos getSpawnPosInChunk(ChunkPos chunkPos, boolean bl) {
        return null;
    }

    @Nullable
    public BlockPos getValidSpawnPosition(int i, int j, boolean bl) {
        return null;
    }

    public float getTimeOfDay(long l, float f) {
        return 0.5F;
    }

    public boolean mayRespawn() {
        return false;
    }

    public WorldBorder createWorldBorder() {
        return new WorldBorder() {
            public double getCenterX() {
                return super.getCenterX() / 8.0;
            }

            public double getCenterZ() {
                return super.getCenterZ() / 8.0;
            }
        };
    }

    @Environment(EnvType.CLIENT)
    public boolean isFoggyAt(int i, int j) {
        return true;
    }

    public DimensionType getType() {
        return DimensionType.NETHER;
    }
}

