package net.minecraft.world.gen.chunk;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_62232938;
import net.minecraft.unmapped.C_68119914;
import net.minecraft.unmapped.C_76000158;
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
    private final C_68119914 f_20510559 = new C_68119914();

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
            C_62232938<?>[] c_62232938s = FlatChunkGeneratorSettings.STRUCTURES.get(string);
            if (c_62232938s != null) {
                for (C_62232938<?> c_62232938 : c_62232938s) {
                    flatBiome.addFeature(FlatChunkGeneratorSettings.STRUCTURES_GENERATION_STEP.get(c_62232938), c_62232938);
                    C_62232938<?> c_622329382 = ((ConfiguredFeature)c_62232938.f_27609132).feature;
                    if (c_622329382.f_72759072 instanceof StructureFeature) {
                        StructureFeature<Configuration> structureFeature = (StructureFeature<Configuration>)c_622329382.f_72759072;
                        Configuration configuration = biome.getStructureConfig(structureFeature);
                        flatBiome.addStructure(
                            structureFeature, configuration != null ? configuration : FlatChunkGeneratorSettings.STRUCTURE_CONFIGURATIONS.get(c_62232938)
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
                    for (C_62232938<?> c_622329383 : biome.getFeatures(decoration)) {
                        flatBiome.addFeature(decoration, c_622329383);
                    }
                }
            }
        }

        BlockState[] blockStates = this.config.getBlocks();

        for (int i = 0; i < blockStates.length; i++) {
            BlockState blockState = blockStates[i];
            if (blockState != null && !HeightMap.Type.MOTION_BLOCKING.m_55058504().test(blockState)) {
                this.config.m_36491317(i);
                flatBiome.addFeature(
                    GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
                    Biome.configureFeature(Feature.FILL_LAYER, new C_76000158(i, blockState), FeatureDecorator.NOPE, DecoratorConfiguration.NONE)
                );
            }
        }

        return flatBiome;
    }

    @Override
    public void m_64016995(ChunkAccess chunkAccess) {
    }

    @Override
    public int m_91293047() {
        ChunkAccess chunkAccess = this.world.m_94964779(0, 0);
        return chunkAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, 8, 8);
    }

    @Override
    protected Biome m_64814714(ChunkAccess chunkAccess) {
        return this.biome;
    }

    @Override
    protected Biome m_48692507(WorldGenRegion worldGenRegion, BlockPos blockPos) {
        return this.biome;
    }

    @Override
    public void m_77550574(WorldAccess worldAccess, ChunkAccess chunkAccess) {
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
    public int m_07203520(int i, int j, HeightMap.Type type) {
        BlockState[] blockStates = this.config.getBlocks();

        for (int k = blockStates.length - 1; k >= 0; k--) {
            BlockState blockState = blockStates[k];
            if (blockState != null && type.m_55058504().test(blockState)) {
                return k + 1;
            }
        }

        return 0;
    }

    @Override
    public void m_24100391(ServerWorld serverWorld, boolean bl, boolean bl2) {
        this.phantomSpawner.tick(serverWorld, bl, bl2);
        this.f_20510559.m_11633928(serverWorld, bl, bl2);
    }

    @Override
    public boolean m_00739587(Biome biome, StructureFeature<? extends Configuration> structureFeature) {
        return this.biome.hasStructure(structureFeature);
    }

    @Nullable
    @Override
    public <C extends Configuration> C m_00609418(Biome biome, StructureFeature<C> structureFeature) {
        return this.biome.getStructureConfig(structureFeature);
    }

    @Nullable
    @Override
    public BlockPos m_03677617(World world, String string, BlockPos blockPos, int i, boolean bl) {
        return !this.config.getFeatures().keySet().contains(string.toLowerCase(Locale.ROOT)) ? null : super.m_03677617(world, string, blockPos, i, bl);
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

