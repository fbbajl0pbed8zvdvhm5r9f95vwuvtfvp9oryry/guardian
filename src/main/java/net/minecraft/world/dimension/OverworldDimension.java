package net.minecraft.world.dimension;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.source.FixedBiomeSource;
import net.minecraft.world.biome.source.OverworldBiomeSource;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.DebugChunkGenerator;
import net.minecraft.world.gen.chunk.FlatChunkGenerator;
import net.minecraft.world.gen.chunk.OverworldChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.chunk.settings.DebugGeneratorSettings;
import net.minecraft.world.gen.chunk.settings.FlatChunkGeneratorSettings;
import net.minecraft.world.gen.chunk.settings.OverworldGeneratorSettings;

public class OverworldDimension extends Dimension {
    @Override
    public DimensionType getType() {
        return DimensionType.OVERWORLD;
    }

    @Override
    public boolean canChunkUnload(int i, int j) {
        return !this.world.isSpawnChunk(i, j);
    }

    @Override
    protected void initBiomeSource() {
        this.hasSkyLight = true;
    }

    @Override
    public ChunkGenerator<? extends ChunkGeneratorSettings> createChunkGenerator() {
        WorldGeneratorType worldGeneratorType = this.world.getData().getGeneratorType();
        if (worldGeneratorType == WorldGeneratorType.FLAT) {
            FlatChunkGeneratorSettings flatChunkGeneratorSettings = FlatChunkGeneratorSettings.of(this.world.getData().getGeneratorOptions());
            return new FlatChunkGenerator(
                this.world, new FixedBiomeSource(Biome.byId(flatChunkGeneratorSettings.getBiome(), Biomes.DEFAULT)), flatChunkGeneratorSettings
            );
        }

        if (worldGeneratorType == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            return new DebugChunkGenerator(this.world, new FixedBiomeSource(Biomes.PLAINS), new DebugGeneratorSettings());
        }

        OverworldGeneratorSettings overworldGeneratorSettings = new OverworldGeneratorSettings();
        return new OverworldChunkGenerator(this.world, new OverworldBiomeSource(this.world.getData(), overworldGeneratorSettings), overworldGeneratorSettings);
    }

    @Override
    public boolean isValidSpawnPoint(int i, int j) {
        BlockPos blockPos = new BlockPos(i, 0, j);
        return this.world.getBiome(blockPos).isValidSpawnBiome() ? true : this.world.getTopBlockState(blockPos).getBlock() == Blocks.GRASS_BLOCK;
    }

    @Override
    public float getTimeOfDay(long l, float f) {
        int i = (int)(l % 24000L);
        float g = (i + f) / 24000.0F - 0.25F;
        if (g < 0.0F) {
            g++;
        }

        if (g > 1.0F) {
            g--;
        }

        float h = g;
        g = 1.0F - (float)((Math.cos(g * Math.PI) + 1.0) / 2.0);
        return h + (g - h) / 3.0F;
    }

    @Override
    public boolean isNatural() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Vec3d getFogColor(float f, float g) {
        float h = MathHelper.cos(f * (float) (Math.PI * 2)) * 2.0F + 0.5F;
        h = MathHelper.clamp(h, 0.0F, 1.0F);
        float i = 0.7529412F;
        float j = 0.84705883F;
        float k = 1.0F;
        i *= h * 0.94F + 0.06F;
        j *= h * 0.94F + 0.06F;
        k *= h * 0.91F + 0.09F;
        return new Vec3d(i, j, k);
    }

    @Override
    public boolean hasSpawnPoint() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isFogThick(int i, int j) {
        return false;
    }
}

