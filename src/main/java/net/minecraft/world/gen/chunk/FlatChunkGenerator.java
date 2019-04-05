package net.minecraft.world.gen.chunk;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_2633669;
import net.minecraft.unmapped.C_3152949;
import net.minecraft.unmapped.C_4041168;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.chunk.settings.FlatChunkGeneratorSettings;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.spawner.PhantomSpawner;
import net.minecraft.world.gen.structure.StructureFeature;
import net.minecraft.world.gen.surface.ConfiguredSurfaceBuilder;

public class FlatChunkGenerator extends AbstractChunkGenerator<FlatChunkGeneratorSettings> {
    private final Biome biome;
    private final PhantomSpawner phantomSpawner = new PhantomSpawner();
    private final C_2633669 f_4317899 = new C_2633669();

    public FlatChunkGenerator(WorldAccess worldAccess, BiomeSource biomeSource, FlatChunkGeneratorSettings flatChunkGeneratorSettings) {
        super(worldAccess, biomeSource, flatChunkGeneratorSettings);
        this.biome = this.configureBiome();
    }

    private Biome configureBiome() {
        Biome biome = this.config.getBiome();
        FlatChunkGenerator.FlatBiome flatBiome = new FlatChunkGenerator.FlatBiome(
            biome.getSurfaceBuilder(),
            biome.getPrecipitation(),
            biome.getBiomeCategory(),
            biome.getDepth(),
            biome.getScale(),
            biome.getTemperature(),
            biome.getDownfall(),
            biome.getWaterColor(),
            biome.getWaterFogColor(),
            biome.getParent()
        );
        Map<String, Map<String, String>> map = this.config.getFeatures();

        for (String string : map.keySet()) {
            C_3152949<?>[] c_3152949s = FlatChunkGeneratorSettings.STRUCTURES.get(string);
            if (c_3152949s != null) {
                for (C_3152949<?> c_3152949 : c_3152949s) {
                    flatBiome.addFeature(FlatChunkGeneratorSettings.STRUCTURES_GENERATION_STEP.get(c_3152949), c_3152949);
                    C_3152949<?> c_31529492 = ((ConfiguredFeature)c_3152949.f_2408151).feature;
                    if (c_31529492.f_9334621 instanceof StructureFeature) {
                        StructureFeature<Configuration> structureFeature = (StructureFeature<Configuration>)c_31529492.f_9334621;
                        Configuration configuration = biome.getStructureConfig(structureFeature);
                        flatBiome.addStructure(
                            structureFeature, configuration != null ? configuration : FlatChunkGeneratorSettings.STRUCTURE_CONFIGURATIONS.get(c_3152949)
                        );
                    }
                }
            }
        }

        boolean bl = (!this.config.hasVoidPlatform() || biome == Biomes.VOID) && map.containsKey("decoration");
        if (bl) {
            List<GenerationStep.Decoration> list = Lists.newArrayList();
            list.add(GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
            list.add(GenerationStep.Decoration.SURFACE_STRUCTURES);

            for (GenerationStep.Decoration decoration : GenerationStep.Decoration.values()) {
                if (!list.contains(decoration)) {
                    for (C_3152949<?> c_31529493 : biome.getFeatures(decoration)) {
                        flatBiome.addFeature(decoration, c_31529493);
                    }
                }
            }
        }

        BlockState[] blockStates = this.config.getBlocks();

        for (int i = 0; i < blockStates.length; i++) {
            BlockState blockState = blockStates[i];
            if (blockState != null && !HeightMap.Type.MOTION_BLOCKING.m_0461588().test(blockState)) {
                this.config.m_7195432(i);
                flatBiome.addFeature(
                    GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
                    Biome.configureFeature(Feature.f_7937065, new C_4041168(i, blockState), FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
                );
            }
        }

        return flatBiome;
    }

    @Override
    public void m_6667540(ChunkAccess chunkAccess) {
    }

    @Override
    public int m_8170306() {
        ChunkAccess chunkAccess = this.world.m_0668165(0, 0);
        return chunkAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, 8, 8);
    }

    @Override
    protected Biome m_0947745(ChunkAccess chunkAccess) {
        return this.biome;
    }

    @Override
    protected Biome m_6245897(WorldGenRegion worldGenRegion, BlockPos blockPos) {
        return this.biome;
    }

    @Override
    public void m_6318238(WorldAccess worldAccess, ChunkAccess chunkAccess) {
        BlockState[] blockStates = this.config.getBlocks();
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        HeightMap heightMap = chunkAccess.getHeightMap(HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
        HeightMap heightMap2 = chunkAccess.getHeightMap(HeightMap.Type.WORLD_SURFACE_WORLDGEN);

        for (int i = 0; i < blockStates.length; i++) {
            BlockState blockState = blockStates[i];
            if (blockState != null) {
                for (int j = 0; j < 16; j++) {
                    for (int k = 0; k < 16; k++) {
                        chunkAccess.setBlockState(mutable.set(j, i, k), blockState, false);
                        heightMap.update(j, i, k, blockState);
                        heightMap2.update(j, i, k, blockState);
                    }
                }
            }
        }
    }

    @Override
    public int m_4186031(int i, int j, HeightMap.Type type) {
        BlockState[] blockStates = this.config.getBlocks();

        for (int k = blockStates.length - 1; k >= 0; k--) {
            BlockState blockState = blockStates[k];
            if (blockState != null && type.m_0461588().test(blockState)) {
                return k + 1;
            }
        }

        return 0;
    }

    @Override
    public void m_2645757(ServerWorld serverWorld, boolean bl, boolean bl2) {
        this.phantomSpawner.tick(serverWorld, bl, bl2);
        this.f_4317899.m_1689049(serverWorld, bl, bl2);
    }

    @Override
    public boolean m_6816261(Biome biome, StructureFeature<? extends Configuration> structureFeature) {
        return this.biome.hasStructure(structureFeature);
    }

    @Nullable
    @Override
    public <C extends Configuration> C m_0567507(Biome biome, StructureFeature<C> structureFeature) {
        return this.biome.getStructureConfig(structureFeature);
    }

    @Nullable
    @Override
    public BlockPos m_9732051(World world, String string, BlockPos blockPos, int i, boolean bl) {
        return !this.config.getFeatures().keySet().contains(string.toLowerCase(Locale.ROOT)) ? null : super.m_9732051(world, string, blockPos, i, bl);
    }

    class FlatBiome extends Biome {
        protected FlatBiome(
            ConfiguredSurfaceBuilder<?> configuredSurfaceBuilder,
            Biome.Precipitation precipitation,
            Biome.BiomeCategory biomeCategory,
            float f,
            float g,
            float h,
            float i,
            int j,
            int k,
            String string
        ) {
            super(
                new Biome.Builder()
                    .setSurfaceBuilder(configuredSurfaceBuilder)
                    .setPrecipitation(precipitation)
                    .setBiomeCategory(biomeCategory)
                    .setDepth(f)
                    .setScale(g)
                    .setTemperature(h)
                    .setDownfall(i)
                    .setWaterColor(j)
                    .setWaterFogColor(k)
                    .setParent(string)
            );
        }
    }
}

