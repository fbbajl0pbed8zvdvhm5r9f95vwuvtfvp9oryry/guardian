package net.minecraft.world.level.biome;

import com.google.common.hash.Hashing;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;

public class BiomeManager {
    static final int CHUNK_CENTER_QUART = QuartPos.fromBlock(8);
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

    public Biome getNoiseBiomeAtPosition(double x, double y, double z) {
        int i = QuartPos.fromBlock(Mth.floor(x));
        int j = QuartPos.fromBlock(Mth.floor(y));
        int k = QuartPos.fromBlock(Mth.floor(z));
        return this.getNoiseBiomeAtQuart(i, j, k);
    }

    public Biome getNoiseBiomeAtPosition(BlockPos pos) {
        int i = QuartPos.fromBlock(pos.getX());
        int j = QuartPos.fromBlock(pos.getY());
        int k = QuartPos.fromBlock(pos.getZ());
        return this.getNoiseBiomeAtQuart(i, j, k);
    }

    public Biome getNoiseBiomeAtQuart(int x, int y, int z) {
        return this.noiseBiomeSource.getNoiseBiome(x, y, z);
    }

    public Biome getPrimaryBiomeAtChunk(ChunkPos pos) {
        return this.noiseBiomeSource.getPrimaryBiome(pos);
    }

    public interface NoiseBiomeSource {
        Biome getNoiseBiome(int x, int y, int z);

        default Biome getPrimaryBiome(ChunkPos pos) {
            return this.getNoiseBiome(
                QuartPos.fromSection(pos.x) + BiomeManager.CHUNK_CENTER_QUART, 0, QuartPos.fromSection(pos.z) + BiomeManager.CHUNK_CENTER_QUART
            );
        }
    }
}

