package net.minecraft.world.dimension;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.JsonOps;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.biome.source.BiomeSourceType;
import net.minecraft.world.biome.source.CheckerboardBiomeSource;
import net.minecraft.world.biome.source.FixedBiomeSource;
import net.minecraft.world.biome.source.OverworldBiomeSource;
import net.minecraft.world.biome.source.settings.CheckerboardBiomeSourceSettings;
import net.minecraft.world.biome.source.settings.FixedBiomeSourceSettings;
import net.minecraft.world.biome.source.settings.LayeredBiomeSourceSettings;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.WorldChunk;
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
        return !this.world.isSpawnChunk(i, j) && super.canChunkUnload(i, j);
    }

    @Override
    protected void initBiomeSource() {
        this.hasSkyLight = true;
    }

    @Override
    public ChunkGenerator<? extends ChunkGeneratorSettings> createChunkGenerator() {
        WorldGeneratorType worldGeneratorType = this.world.getData().getGeneratorType();
        ChunkGeneratorType<FlatChunkGeneratorSettings, FlatChunkGenerator> chunkGeneratorType = ChunkGeneratorType.FLAT;
        ChunkGeneratorType<DebugGeneratorSettings, DebugChunkGenerator> chunkGeneratorType2 = ChunkGeneratorType.DEBUG;
        ChunkGeneratorType<NetherGeneratorSettings, NetherChunkGenerator> chunkGeneratorType3 = ChunkGeneratorType.CAVES;
        ChunkGeneratorType<TheEndGeneratorSettings, TheEndChunkGenerator> chunkGeneratorType4 = ChunkGeneratorType.FLOATING_ISLANDS;
        ChunkGeneratorType<OverworldGeneratorSettings, OverworldChunkGenerator> chunkGeneratorType5 = ChunkGeneratorType.SURFACE;
        BiomeSourceType<FixedBiomeSourceSettings, FixedBiomeSource> biomeSourceType = BiomeSourceType.FIXED;
        BiomeSourceType<LayeredBiomeSourceSettings, OverworldBiomeSource> biomeSourceType2 = BiomeSourceType.VANILLA_LAYERED;
        BiomeSourceType<CheckerboardBiomeSourceSettings, CheckerboardBiomeSource> biomeSourceType3 = BiomeSourceType.CHECKERBOARD;
        if (worldGeneratorType == WorldGeneratorType.FLAT) {
            FlatChunkGeneratorSettings flatChunkGeneratorSettings = FlatChunkGeneratorSettings.m_26458840(
                new Dynamic<>(NbtOps.INSTANCE, this.world.getData().getGeneratorOptions())
            );
            FixedBiomeSourceSettings fixedBiomeSourceSettings = biomeSourceType.createSettings().setBiome(flatChunkGeneratorSettings.getBiome());
            return chunkGeneratorType.create(this.world, biomeSourceType.create(fixedBiomeSourceSettings), flatChunkGeneratorSettings);
        }

        if (worldGeneratorType == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            FixedBiomeSourceSettings fixedBiomeSourceSettings2 = biomeSourceType.createSettings().setBiome(Biomes.PLAINS);
            return chunkGeneratorType2.create(this.world, biomeSourceType.create(fixedBiomeSourceSettings2), chunkGeneratorType2.createSettings());
        }

        if (worldGeneratorType != WorldGeneratorType.BUFFET) {
            OverworldGeneratorSettings overworldGeneratorSettings2 = chunkGeneratorType5.createSettings();
            LayeredBiomeSourceSettings layeredBiomeSourceSettings2 = biomeSourceType2.createSettings()
                .setWorldData(this.world.getData())
                .setGeneratorOptions(overworldGeneratorSettings2);
            return chunkGeneratorType5.create(this.world, biomeSourceType2.create(layeredBiomeSourceSettings2), overworldGeneratorSettings2);
        }

        BiomeSource biomeSource = null;
        JsonElement jsonElement = Dynamic.convert(NbtOps.INSTANCE, JsonOps.INSTANCE, this.world.getData().getGeneratorOptions());
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        if (jsonObject.has("biome_source")
            && jsonObject.getAsJsonObject("biome_source").has("type")
            && jsonObject.getAsJsonObject("biome_source").has("options")) {
            Identifier identifier = new Identifier(jsonObject.getAsJsonObject("biome_source").getAsJsonPrimitive("type").getAsString());
            JsonObject jsonObject2 = jsonObject.getAsJsonObject("biome_source").getAsJsonObject("options");
            Biome[] biomes = new Biome[]{Biomes.OCEAN};
            if (jsonObject2.has("biomes")) {
                JsonArray jsonArray = jsonObject2.getAsJsonArray("biomes");
                biomes = jsonArray.size() > 0 ? new Biome[jsonArray.size()] : new Biome[]{Biomes.OCEAN};

                for (int i = 0; i < jsonArray.size(); i++) {
                    Biome biome = Registry.BIOME.get(new Identifier(jsonArray.get(i).getAsString()));
                    biomes[i] = biome != null ? biome : Biomes.OCEAN;
                }
            }

            if (BiomeSourceType.FIXED.getKey().equals(identifier)) {
                FixedBiomeSourceSettings fixedBiomeSourceSettings3 = biomeSourceType.createSettings().setBiome(biomes[0]);
                biomeSource = biomeSourceType.create(fixedBiomeSourceSettings3);
            }

            if (BiomeSourceType.CHECKERBOARD.getKey().equals(identifier)) {
                int j = jsonObject2.has("size") ? jsonObject2.getAsJsonPrimitive("size").getAsInt() : 2;
                CheckerboardBiomeSourceSettings checkerboardBiomeSourceSettings = biomeSourceType3.createSettings().setBiomes(biomes).setSize(j);
                biomeSource = biomeSourceType3.create(checkerboardBiomeSourceSettings);
            }

            if (BiomeSourceType.VANILLA_LAYERED.getKey().equals(identifier)) {
                LayeredBiomeSourceSettings layeredBiomeSourceSettings = biomeSourceType2.createSettings()
                    .setGeneratorOptions(new OverworldGeneratorSettings())
                    .setWorldData(this.world.getData());
                biomeSource = biomeSourceType2.create(layeredBiomeSourceSettings);
            }
        }

        if (biomeSource == null) {
            biomeSource = biomeSourceType.create(biomeSourceType.createSettings().setBiome(Biomes.OCEAN));
        }

        BlockState blockState = Blocks.STONE.defaultState();
        BlockState blockState2 = Blocks.WATER.defaultState();
        if (jsonObject.has("chunk_generator") && jsonObject.getAsJsonObject("chunk_generator").has("options")) {
            if (jsonObject.getAsJsonObject("chunk_generator").getAsJsonObject("options").has("default_block")) {
                String string = jsonObject.getAsJsonObject("chunk_generator").getAsJsonObject("options").getAsJsonPrimitive("default_block").getAsString();
                Block block = Registry.BLOCK.getOrDefault(new Identifier(string));
                if (block != null) {
                    blockState = block.defaultState();
                }
            }

            if (jsonObject.getAsJsonObject("chunk_generator").getAsJsonObject("options").has("default_fluid")) {
                String string2 = jsonObject.getAsJsonObject("chunk_generator").getAsJsonObject("options").getAsJsonPrimitive("default_fluid").getAsString();
                Block block2 = Registry.BLOCK.getOrDefault(new Identifier(string2));
                if (block2 != null) {
                    blockState2 = block2.defaultState();
                }
            }
        }

        if (jsonObject.has("chunk_generator") && jsonObject.getAsJsonObject("chunk_generator").has("type")) {
            Identifier identifier2 = new Identifier(jsonObject.getAsJsonObject("chunk_generator").getAsJsonPrimitive("type").getAsString());
            if (ChunkGeneratorType.CAVES.getKey().equals(identifier2)) {
                NetherGeneratorSettings netherGeneratorSettings = chunkGeneratorType3.createSettings();
                netherGeneratorSettings.setDefaultBlock(blockState);
                netherGeneratorSettings.setDefaultFluid(blockState2);
                return chunkGeneratorType3.create(this.world, biomeSource, netherGeneratorSettings);
            }

            if (ChunkGeneratorType.FLOATING_ISLANDS.getKey().equals(identifier2)) {
                TheEndGeneratorSettings theEndGeneratorSettings = chunkGeneratorType4.createSettings();
                theEndGeneratorSettings.setSpawnPoint(new BlockPos(0, 64, 0));
                theEndGeneratorSettings.setDefaultBlock(blockState);
                theEndGeneratorSettings.setDefaultFluid(blockState2);
                return chunkGeneratorType4.create(this.world, biomeSource, theEndGeneratorSettings);
            }
        }

        OverworldGeneratorSettings overworldGeneratorSettings = chunkGeneratorType5.createSettings();
        overworldGeneratorSettings.setDefaultBlock(blockState);
        overworldGeneratorSettings.setDefaultFluid(blockState2);
        return chunkGeneratorType5.create(this.world, biomeSource, overworldGeneratorSettings);
    }

    @Nullable
    @Override
    public BlockPos findValidSpawnPoint(ChunkPos chunkPos, boolean bl) {
        for (int i = chunkPos.getMinBlockPosX(); i <= chunkPos.getMaxBlockPosX(); i++) {
            for (int j = chunkPos.getMinBlockPosZ(); j <= chunkPos.getMaxBlockPosZ(); j++) {
                BlockPos blockPos = this.findValidSpawnPos(i, j, bl);
                if (blockPos != null) {
                    return blockPos;
                }
            }
        }

        return null;
    }

    @Nullable
    @Override
    public BlockPos findValidSpawnPos(int i, int j, boolean bl) {
        BlockPos.Mutable mutable = new BlockPos.Mutable(i, 0, j);
        Biome biome = this.world.getBiome(mutable);
        BlockState blockState = biome.getSurfaceBuilderConfig().getTopMaterial();
        if (bl && !blockState.getBlock().is(BlockTags.VALID_SPAWN)) {
            return null;
        }

        WorldChunk worldChunk = this.world.getChunkAt(i >> 4, j >> 4);
        int k = worldChunk.getHeight(HeightMap.Type.MOTION_BLOCKING, i & 15, j & 15);
        if (k < 0) {
            return null;
        }

        if (worldChunk.getHeight(HeightMap.Type.WORLD_SURFACE, i & 15, j & 15) > worldChunk.getHeight(HeightMap.Type.OCEAN_FLOOR, i & 15, j & 15)) {
            return null;
        }

        for (int l = k + 1; l >= 0; l--) {
            mutable.set(i, l, j);
            BlockState blockState2 = this.world.getBlockState(mutable);
            if (!blockState2.getFluidState().isEmpty()) {
                break;
            }

            if (blockState2.equals(blockState)) {
                return mutable.up().immutable();
            }
        }

        return null;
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

