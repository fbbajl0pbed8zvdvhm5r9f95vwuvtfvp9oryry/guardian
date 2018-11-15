package net.minecraft.world.dimension;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.source.BiomeSourceType;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.ChunkGeneratorType;
import net.minecraft.world.gen.chunk.settings.NetherGeneratorSettings;

public class NetherDimension extends Dimension {
    public NetherDimension(World world, DimensionType dimensionType) {
        super(world, dimensionType);
        this.yeetsWater = true;
        this.hasCeiling = true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Vec3d getFogColor(float f, float g) {
        return new Vec3d(0.2F, 0.03F, 0.03F);
    }

    @Override
    protected void initBrightnessTable() {
        float f = 0.1F;

        for (int i = 0; i <= 15; i++) {
            float g = 1.0F - i / 15.0F;
            this.brightnessTable[i] = (1.0F - g) / (g * 3.0F + 1.0F) * 0.9F + 0.1F;
        }
    }

    @Override
    public AbstractChunkGenerator<?> createChunkGenerator() {
        NetherGeneratorSettings netherGeneratorSettings = ChunkGeneratorType.CAVES.createSettings();
        netherGeneratorSettings.setDefaultBlock(Blocks.NETHERRACK.defaultState());
        netherGeneratorSettings.setDefaultFluid(Blocks.LAVA.defaultState());
        return ChunkGeneratorType.CAVES
            .create(this.world, BiomeSourceType.FIXED.create(BiomeSourceType.FIXED.createSettings().setBiome(Biomes.HELL)), netherGeneratorSettings);
    }

    @Override
    public boolean isNatural() {
        return false;
    }

    @Nullable
    @Override
    public BlockPos findValidSpawnPoint(ChunkPos chunkPos, boolean bl) {
        return null;
    }

    @Nullable
    @Override
    public BlockPos findValidSpawnPos(int i, int j, boolean bl) {
        return null;
    }

    @Override
    public float getTimeOfDay(long l, float f) {
        return 0.5F;
    }

    @Override
    public boolean hasSpawnPoint() {
        return false;
    }

    @Override
    public WorldBorder createWorldBorder() {
        return new WorldBorder() {
            @Override
            public double getCenterX() {
                return super.getCenterX() / 8.0;
            }

            @Override
            public double getCenterZ() {
                return super.getCenterZ() / 8.0;
            }
        };
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isFogThick(int i, int j) {
        return true;
    }

    @Override
    public DimensionType getType() {
        return DimensionType.NETHER;
    }
}

