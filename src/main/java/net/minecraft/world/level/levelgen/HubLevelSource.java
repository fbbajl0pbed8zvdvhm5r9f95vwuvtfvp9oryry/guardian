package net.minecraft.world.level.levelgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProcessorRule;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class HubLevelSource extends ChunkGenerator {
    public static final MapCodec<HubLevelSource> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(RegistryOps.retrieveElement(Biomes.HUB)).apply(instance, instance.stable(HubLevelSource::new))
    );
    public static final ResourceLocation CENTER_BASE_STRUCTURE = ResourceLocation.withDefaultNamespace("hub/center_base");
    public static final ResourceLocation CENTER_TOP_STRUCTURE = ResourceLocation.withDefaultNamespace("hub/center_hat");
    public static final ResourceLocation CORRIDOR_BASE_STRUCTURE = ResourceLocation.withDefaultNamespace("hub/corridor_base");
    public static final ResourceLocation CORRIDOR_TOP_STRUCTURE = ResourceLocation.withDefaultNamespace("hub/corridor_hat");
    private static final int BOTTOM_SECTION = 0;
    public static final StructureProcessor SKYIFIER = new RuleProcessor(
        List.of(new ProcessorRule(new BlockMatchTest(Blocks.BEDROCK), AlwaysTrueTest.INSTANCE, Blocks.SKY.defaultBlockState()))
    );

    public HubLevelSource(Holder.Reference<Biome> reference) {
        super(new FixedBiomeSource(reference));
    }

    @Override
    protected MapCodec<HubLevelSource> codec() {
        return CODEC;
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel worldGenLevel, ChunkAccess chunkAccess, StructureManager structureManager) {
        ChunkPos chunkPos = chunkAccess.getPos();
        StructureTemplateManager structureTemplateManager = worldGenLevel.getLevel().getStructureManager();
        if (chunkPos.z >= -1 && chunkPos.z <= 1) {
            LevelHeightAccessor levelHeightAccessor = chunkAccess.getHeightAccessorForGeneration();
            BoundingBox boundingBox = new BoundingBox(
                chunkPos.getMinBlockX(),
                levelHeightAccessor.getMinY(),
                chunkPos.getMinBlockZ(),
                chunkPos.getMaxBlockX(),
                levelHeightAccessor.getMaxY(),
                chunkPos.getMaxBlockZ()
            );
            if (chunkPos.x >= -1 && chunkPos.x <= 1) {
                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(-16, 0, -16);
                this.plaseChunk(worldGenLevel, structureTemplateManager, boundingBox, mutableBlockPos, CENTER_BASE_STRUCTURE, CENTER_TOP_STRUCTURE);
            } else if (chunkPos.x < -1) {
                BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos(chunkPos.x * 16, 0, -16);
                this.plaseChunk(worldGenLevel, structureTemplateManager, boundingBox, mutableBlockPos2, CORRIDOR_BASE_STRUCTURE, CORRIDOR_TOP_STRUCTURE);
            }
        }
    }

    private void plaseChunk(
        WorldGenLevel worldGenLevel,
        StructureTemplateManager structureTemplateManager,
        BoundingBox boundingBox,
        BlockPos.MutableBlockPos mutableBlockPos,
        ResourceLocation resourceLocation,
        ResourceLocation resourceLocation2
    ) {
        for (int i = 0; i < worldGenLevel.getMaxY() / 16; i++) {
            ResourceLocation resourceLocation3 = i == 0 ? resourceLocation : resourceLocation2;
            placeStructure(worldGenLevel, mutableBlockPos, boundingBox, structureTemplateManager, resourceLocation3);
            mutableBlockPos.move(Direction.UP, 16);
        }
    }

    private static void placeStructure(
        WorldGenLevel worldGenLevel,
        BlockPos blockPos,
        BoundingBox boundingBox,
        StructureTemplateManager structureTemplateManager,
        ResourceLocation resourceLocation
    ) {
        structureTemplateManager.get(resourceLocation)
            .ifPresent(
                structureTemplate -> {
                    WorldgenRandom worldgenRandom = new WorldgenRandom(new XoroshiroRandomSource(RandomSupport.generateUniqueSeed()));
                    worldgenRandom.setDecorationSeed(worldGenLevel.getSeed(), blockPos.getX(), blockPos.getZ());
                    structureTemplate.placeInWorld(
                        worldGenLevel, blockPos, blockPos, new StructurePlaceSettings().setBoundingBox(boundingBox).addProcessor(SKYIFIER), worldgenRandom, 0
                    );
                }
            );
    }

    @Override
    public void applyCarvers(
        WorldGenRegion worldGenRegion, long l, RandomState randomState, BiomeManager biomeManager, StructureManager structureManager, ChunkAccess chunkAccess
    ) {
    }

    @Override
    public void buildSurface(WorldGenRegion worldGenRegion, StructureManager structureManager, RandomState randomState, ChunkAccess chunkAccess) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion worldGenRegion) {
    }

    @Override
    public int getGenDepth() {
        return 0;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState randomState, StructureManager structureManager, ChunkAccess chunkAccess) {
        return CompletableFuture.completedFuture(chunkAccess);
    }

    @Override
    public int getSeaLevel() {
        return 0;
    }

    @Override
    public int getMinY() {
        return 0;
    }

    @Override
    public int getBaseHeight(int i, int j, Heightmap.Types types, LevelHeightAccessor levelHeightAccessor, RandomState randomState) {
        return 0;
    }

    @Override
    public NoiseColumn getBaseColumn(int i, int j, LevelHeightAccessor levelHeightAccessor, RandomState randomState) {
        return new NoiseColumn(0, new BlockState[0]);
    }

    @Override
    public void addDebugScreenInfo(List<String> list, RandomState randomState, BlockPos blockPos) {
    }
}

