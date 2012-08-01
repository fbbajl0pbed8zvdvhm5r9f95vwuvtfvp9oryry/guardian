package net.minecraft.world.biome;

public class BiomeCache__Entry {
    public float[] temperatures;
    public float[] downfalls;
    public Biome[] biomes;
    public int chunkX;
    public int chunkZ;
    public long timeOfCreation;

    public BiomeCache__Entry(BiomeCache var1, int var2, int var3) {
        this.cache = var1;
        this.temperatures = new float[256];
        this.downfalls = new float[256];
        this.biomes = new Biome[256];
        this.chunkX = var2;
        this.chunkZ = var3;
        BiomeCache.getBiomeSource(var1).getTemperatures(this.temperatures, var2 << 4, var3 << 4, 16, 16);
        BiomeCache.getBiomeSource(var1).getDownfalls(this.downfalls, var2 << 4, var3 << 4, 16, 16);
        BiomeCache.getBiomeSource(var1).getBiomes(this.biomes, var2 << 4, var3 << 4, 16, 16, false);
    }

    public Biome getBiome(int var1, int var2) {
        return this.biomes[var1 & 15 | (var2 & 15) << 4];
    }
}

