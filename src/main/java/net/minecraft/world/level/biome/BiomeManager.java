package net.minecraft.world.level.biome;

import com.google.common.hash.Hashing;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

public class BiomeManager {
    private final BiomeManager.NoiseBiomeSource noiseBiomeSource;
    private final long biomeZoomSeed;
    private final BiomeZoomer zoomer;

    public BiomeManager(BiomeManager.NoiseBiomeSource noiseBiomeSource, long biomeZoomSeed, BiomeZoomer zoomer) {
        this.noiseBiomeSource = noiseBiomeSource;
        this.biomeZoomSeed = biomeZoomSeed;
        this.zoomer = zoomer;
    }

    public static long obfuscateSeed(long seed) {
        return Hashing.sha256().hashLong(seed).asLong();
    }

    public BiomeManager withDifferentSource(BiomeSource newProvider) {
        return new BiomeManager(newProvider, this.biomeZoomSeed, this.zoomer);
    }

    public Biome getBiome(BlockPos pos) {
        return this.zoomer.getBiome(this.biomeZoomSeed, pos.getX(), pos.getY(), pos.getZ(), this.noiseBiomeSource);
    }

    @Environment(EnvType.CLIENT)
    public Biome getNoiseBiomeAtPosition(double x, double y, double z) {
        int i = Mth.floor(x) >> 2;
        int j = Mth.floor(y) >> 2;
        int k = Mth.floor(z) >> 2;
        return this.getNoiseBiomeAtQuart(i, j, k);
    }

    @Environment(EnvType.CLIENT)
    public Biome getNoiseBiomeAtPosition(BlockPos pos) {
        int i = pos.getX() >> 2;
        int j = pos.getY() >> 2;
        int k = pos.getZ() >> 2;
        return this.getNoiseBiomeAtQuart(i, j, k);
    }

    @Environment(EnvType.CLIENT)
    public Biome getNoiseBiomeAtQuart(int x, int y, int z) {
        return this.noiseBiomeSource.getNoiseBiome(x, y, z);
    }

    public interface NoiseBiomeSource {
        Biome getNoiseBiome(int x, int y, int z);
    }
}

