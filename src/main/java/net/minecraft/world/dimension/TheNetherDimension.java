package net.minecraft.world.dimension;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4685;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.SingletonBiomeSource;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.ChunkProvider;
import net.minecraft.world.chunk.NetherChunkGenerator;

public class TheNetherDimension extends Dimension {
    @Override
    public void init() {
        this.biomeSource = new SingletonBiomeSource(Biome.HELL, 0.0F);
        this.waterVaporizes = true;
        this.hasNoSkylight = true;
        this.dimensionType = -1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Vec3d getFogColor(float var1, float var2) {
        return new Vec3d(0.2F, 0.03F, 0.03F);
    }

    @Override
    protected void initializeLightLevelToBrightness() {
        float var1 = 0.1F;

        for (int var2 = 0; var2 <= 15; var2++) {
            float var3 = 1.0F - var2 / 15.0F;
            this.lightLevelToBrightness[var2] = (1.0F - var3) / (var3 * 3.0F + 1.0F) * (1.0F - var1) + var1;
        }
    }

    @Override
    public ChunkProvider createChunkGenerator() {
        return new NetherChunkGenerator(this.world, this.world.getLevelProperties().hasStructures(), this.world.getSeed());
    }

    @Override
    public boolean canPlayersSleep() {
        return false;
    }

    @Override
    public boolean isSpawnableBlock(int var1, int var2) {
        return false;
    }

    @Override
    public float getSkyAngle(long var1, float var3) {
        return 0.5F;
    }

    @Override
    public boolean containsWorldSpawn() {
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
    public String getPersistentStateSuffix() {
        return "_nether";
    }

    @Override
    public WorldBorder createWorldBorder() {
        return new class_4685(this);
    }
}

