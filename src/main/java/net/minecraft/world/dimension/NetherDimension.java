package net.minecraft.world.dimension;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.FixedBiomeSource;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.gen.chunk.NetherChunkGenerator;

public class NetherDimension extends Dimension {
    @Override
    public void initBiomeSource() {
        this.biomeSource = new FixedBiomeSource(Biome.HELL, 0.0F);
        this.yeetsWater = true;
        this.noSky = true;
        this.id = -1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Vec3d getFogColor(float var1, float var2) {
        return new Vec3d(0.2F, 0.03F, 0.03F);
    }

    @Override
    protected void initBrightnessTable() {
        float var1 = 0.1F;

        for (int var2 = 0; var2 <= 15; var2++) {
            float var3 = 1.0F - var2 / 15.0F;
            this.brightnessTable[var2] = (1.0F - var3) / (var3 * 3.0F + 1.0F) * (1.0F - var1) + var1;
        }
    }

    @Override
    public ChunkSource createChunkGenerator() {
        return new NetherChunkGenerator(this.world, this.world.getData().allowStructures(), this.world.getSeed());
    }

    @Override
    public boolean isNatural() {
        return false;
    }

    @Override
    public boolean isValidSpawnPoint(int var1, int var2) {
        return false;
    }

    @Override
    public float getTimeOfDay(long var1, float var3) {
        return 0.5F;
    }

    @Override
    public boolean hasSpawnPoint() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isFogThick(int var1, int var2) {
        return true;
    }

    @Override
    public String getName() {
        return "Nether";
    }

    @Override
    public String getDataSuffix() {
        return "_nether";
    }

    @Override
    public WorldBorder createWorldBorder() {
        return new NetherDimension__80633447(this);
    }
}

