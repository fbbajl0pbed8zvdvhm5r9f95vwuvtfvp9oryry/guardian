package net.minecraft.world.dimension;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.source.BiomeSourceType;
import net.minecraft.world.biome.source.FixedBiomeSource;
import net.minecraft.world.biome.source.OverworldBiomeSource;
import net.minecraft.world.biome.source.settings.FixedBiomeSourceSettings;
import net.minecraft.world.biome.source.settings.LayeredBiomeSourceSettings;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.ChunkGeneratorType;
import net.minecraft.world.gen.chunk.DebugChunkGenerator;
import net.minecraft.world.gen.chunk.FlatChunkGenerator;
import net.minecraft.world.gen.chunk.NetherChunkGenerator;
import net.minecraft.world.gen.chunk.OverworldChunkGenerator;
import net.minecraft.world.gen.chunk.TheEndChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.chunk.settings.DebugGeneratorSettings;
import net.minecraft.world.gen.chunk.settings.FlatChunkGeneratorSettings;
import net.minecraft.world.gen.chunk.settings.NetherGeneratorSettings;
import net.minecraft.world.gen.chunk.settings.OverworldGeneratorSettings;
import net.minecraft.world.gen.chunk.settings.TheEndGeneratorSettings;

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
        JsonElement jsonElement = this.world.getData().getGeneratorOptions();
        ChunkGeneratorType<FlatChunkGeneratorSettings, FlatChunkGenerator> chunkGeneratorType = ChunkGeneratorType.FLAT;
        ChunkGeneratorType<DebugGeneratorSettings, DebugChunkGenerator> chunkGeneratorType2 = ChunkGeneratorType.DEBUG;
        ChunkGeneratorType<NetherGeneratorSettings, NetherChunkGenerator> chunkGeneratorType3 = ChunkGeneratorType.CAVES;
        ChunkGeneratorType<TheEndGeneratorSettings, TheEndChunkGenerator> chunkGeneratorType4 = ChunkGeneratorType.FLOATING_ISLANDS;
        ChunkGeneratorType<OverworldGeneratorSettings, OverworldChunkGenerator> chunkGeneratorType5 = ChunkGeneratorType.SURFACE;
        BiomeSourceType<FixedBiomeSourceSettings, FixedBiomeSource> biomeSourceType = BiomeSourceType.FIXED;
        BiomeSourceType<LayeredBiomeSourceSettings, OverworldBiomeSource> biomeSourceType2 = BiomeSourceType.VANILLA_LAYERED;
        if (worldGeneratorType == WorldGeneratorType.FLAT) {
            FlatChunkGeneratorSettings flatChunkGeneratorSettings = FlatChunkGeneratorSettings.m_64506989(jsonElement);
            FixedBiomeSourceSettings fixedBiomeSourceSettings = biomeSourceType.createSettings()
                .setBiome(Biome.byId(flatChunkGeneratorSettings.getBiome(), Biomes.DEFAULT));
            return chunkGeneratorType.create(this.world, biomeSourceType.create(fixedBiomeSourceSettings), flatChunkGeneratorSettings);
        }

        if (worldGeneratorType == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            FixedBiomeSourceSettings fixedBiomeSourceSettings2 = biomeSourceType.createSettings().setBiome(Biomes.PLAINS);
            return chunkGeneratorType2.create(this.world, biomeSourceType.create(fixedBiomeSourceSettings2), chunkGeneratorType2.createSettings());
        }

        if (worldGeneratorType == WorldGeneratorType.BUFFET) {
            FixedBiomeSourceSettings fixedBiomeSourceSettings3 = biomeSourceType.createSettings().setBiome(Biomes.OCEAN);
            FixedBiomeSource fixedBiomeSource = biomeSourceType.create(fixedBiomeSourceSettings3);
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            if (jsonObject.has("biome_source") && jsonObject.getAsJsonObject("biome_source").has("biomes")) {
                JsonArray jsonArray = jsonObject.getAsJsonObject("biome_source").getAsJsonArray("biomes");
                Biome biome = Biome.REGISTRY.get(new Identifier(jsonArray.get(0).getAsString()));
                fixedBiomeSourceSettings3 = biomeSourceType.createSettings().setBiome(biome != null ? biome : Biomes.OCEAN);
                fixedBiomeSource = biomeSourceType.create(fixedBiomeSourceSettings3);
            }

            if (jsonObject.has("chunk_generator") && jsonObject.getAsJsonObject("chunk_generator").has("type")) {
                Identifier identifier = new Identifier(jsonObject.getAsJsonObject("chunk_generator").getAsJsonPrimitive("type").getAsString());
                if (ChunkGeneratorType.CAVES.getKey().equals(identifier)) {
                    return chunkGeneratorType3.create(this.world, fixedBiomeSource, chunkGeneratorType3.createSettings());
                }

                if (ChunkGeneratorType.FLOATING_ISLANDS.getKey().equals(identifier)) {
                    return chunkGeneratorType4.create(this.world, fixedBiomeSource, chunkGeneratorType4.createSettings().setSpawnPoint(new BlockPos(0, 64, 0)));
                }
            }

            return chunkGeneratorType5.create(this.world, fixedBiomeSource, chunkGeneratorType5.createSettings());
        } else {
            OverworldGeneratorSettings overworldGeneratorSettings = chunkGeneratorType5.createSettings();
            LayeredBiomeSourceSettings layeredBiomeSourceSettings = biomeSourceType2.createSettings()
                .setWorldData(this.world.getData())
                .setGeneratorOptions(overworldGeneratorSettings);
            return chunkGeneratorType5.create(this.world, biomeSourceType2.create(layeredBiomeSourceSettings), overworldGeneratorSettings);
        }
    }

    @Override
    public boolean isValidSpawnPoint(int i, int j) {
        BlockPos blockPos = new BlockPos(i, 0, j);
        Biome biome = this.world.getBiome(blockPos);
        if (biome.isValidSpawnBiome()) {
            return true;
        } else {
            return !biome.getSurfaceBuilderConfig().getTopMaterial().is(BlockTags.VALID_SPAWN)
                ? false
                : this.world.getTopBlockState(blockPos).is(BlockTags.VALID_SPAWN);
        }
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

