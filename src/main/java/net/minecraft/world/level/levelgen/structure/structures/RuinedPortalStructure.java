package net.minecraft.world.level.levelgen.structure.structures;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.util.Function8;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class RuinedPortalStructure extends Structure {
    private static final String[] STRUCTURE_LOCATION_PORTALS = new String[]{"ruined_portal/portal_1", "ruined_portal/portal_2", "ruined_portal/portal_3", "ruined_portal/portal_4", "ruined_portal/portal_5", "ruined_portal/portal_6", "ruined_portal/portal_7", "ruined_portal/portal_8", "ruined_portal/portal_9", "ruined_portal/portal_10"};
    private static final String[] STRUCTURE_LOCATION_GIANT_PORTALS = new String[]{"ruined_portal/giant_portal_1", "ruined_portal/giant_portal_2", "ruined_portal/giant_portal_3"};
    private static final float PROBABILITY_OF_GIANT_PORTAL = 0.05F;
    private static final int MIN_Y_INDEX = 15;
    private final List<Setup> setups;
    public static final Codec<RuinedPortalStructure> CODEC = RecordCodecBuilder.create((instance) -> {
        return codec(instance).and((App)ExtraCodecs.nonEmptyList(RuinedPortalStructure.Setup.CODEC.listOf()).fieldOf("setups").forGetter((ruinedPortalStructure) -> {
            return ruinedPortalStructure.setups;
        })).apply(instance, (Function5)(RuinedPortalStructure::new));
    });

    public RuinedPortalStructure(HolderSet<Biome> holderSet, Map<MobCategory, StructureSpawnOverride> map, GenerationStep.Decoration decoration, boolean bl, List<Setup> list) {
        super(holderSet, map, decoration, bl);
        this.setups = list;
    }

    public RuinedPortalStructure(HolderSet<Biome> holderSet, Map<MobCategory, StructureSpawnOverride> map, GenerationStep.Decoration decoration, boolean bl, Setup setup) {
        this(holderSet, map, decoration, bl, List.of(setup));
    }

    public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext generationContext) {
        RuinedPortalPiece.Properties properties = new RuinedPortalPiece.Properties();
        WorldgenRandom worldgenRandom = generationContext.random();
        Setup setup = null;
        if (this.setups.size() > 1) {
            float f = 0.0F;

            Setup setup2;
            for(Iterator var6 = this.setups.iterator(); var6.hasNext(); f += setup2.weight()) {
                setup2 = (Setup)var6.next();
            }

            float g = worldgenRandom.nextFloat();
            Iterator var22 = this.setups.iterator();

            while(var22.hasNext()) {
                Setup setup3 = (Setup)var22.next();
                g -= setup3.weight() / f;
                if (g < 0.0F) {
                    setup = setup3;
                    break;
                }
            }
        } else {
            setup = (Setup)this.setups.get(0);
        }

        if (setup == null) {
            throw new IllegalStateException();
        } else {
            properties.airPocket = sample(worldgenRandom, setup.airPocketProbability());
            properties.mossiness = setup.mossiness();
            properties.overgrown = setup.overgrown();
            properties.vines = setup.vines();
            properties.replaceWithBlackstone = setup.replaceWithBlackstone();
            ResourceLocation resourceLocation2;
            if (worldgenRandom.nextFloat() < 0.05F) {
                resourceLocation2 = new ResourceLocation(STRUCTURE_LOCATION_GIANT_PORTALS[worldgenRandom.nextInt(STRUCTURE_LOCATION_GIANT_PORTALS.length)]);
            } else {
                resourceLocation2 = new ResourceLocation(STRUCTURE_LOCATION_PORTALS[worldgenRandom.nextInt(STRUCTURE_LOCATION_PORTALS.length)]);
            }

            StructureTemplate structureTemplate = generationContext.structureTemplateManager().getOrCreate(resourceLocation2);
            Rotation rotation = (Rotation)Util.getRandom((Object[])Rotation.values(), worldgenRandom);
            Mirror mirror = worldgenRandom.nextFloat() < 0.5F ? Mirror.NONE : Mirror.FRONT_BACK;
            BlockPos blockPos = new BlockPos(structureTemplate.getSize().getX() / 2, 0, structureTemplate.getSize().getZ() / 2);
            ChunkGenerator chunkGenerator = generationContext.chunkGenerator();
            LevelHeightAccessor levelHeightAccessor = generationContext.heightAccessor();
            RandomState randomState = generationContext.randomState();
            BlockPos blockPos2 = generationContext.chunkPos().getWorldPosition();
            BoundingBox boundingBox = structureTemplate.getBoundingBox(blockPos2, rotation, blockPos, mirror);
            BlockPos blockPos3 = boundingBox.getCenter();
            int i = chunkGenerator.getBaseHeight(blockPos3.getX(), blockPos3.getZ(), RuinedPortalPiece.getHeightMapType(setup.placement()), levelHeightAccessor, randomState) - 1;
            int j = findSuitableY(worldgenRandom, chunkGenerator, setup.placement(), properties.airPocket, i, boundingBox.getYSpan(), boundingBox, levelHeightAccessor, randomState);
            BlockPos blockPos4 = new BlockPos(blockPos2.getX(), j, blockPos2.getZ());
            return Optional.of(new Structure.GenerationStub(blockPos4, (structurePiecesBuilder) -> {
                if (setup.canBeCold()) {
                    properties.cold = isCold(blockPos4, generationContext.chunkGenerator().getBiomeSource().getNoiseBiome(QuartPos.fromBlock(blockPos4.getX()), QuartPos.fromBlock(blockPos4.getY()), QuartPos.fromBlock(blockPos4.getZ()), randomState.sampler()));
                }

                structurePiecesBuilder.addPiece(new RuinedPortalPiece(generationContext.structureTemplateManager(), blockPos4, setup.placement(), properties, resourceLocation2, structureTemplate, rotation, mirror, blockPos));
            }));
        }
    }

    private static boolean sample(WorldgenRandom worldgenRandom, float f) {
        if (f == 0.0F) {
            return false;
        } else if (f == 1.0F) {
            return true;
        } else {
            return worldgenRandom.nextFloat() < f;
        }
    }

    private static boolean isCold(BlockPos blockPos, Holder<Biome> holder) {
        return ((Biome)holder.value()).coldEnoughToSnow(blockPos);
    }

    private static int findSuitableY(Random random, ChunkGenerator chunkGenerator, RuinedPortalPiece.VerticalPlacement verticalPlacement, boolean bl, int i, int j, BoundingBox boundingBox, LevelHeightAccessor levelHeightAccessor, RandomState randomState) {
        int k = levelHeightAccessor.getMinBuildHeight() + 15;
        int t;
        if (verticalPlacement == RuinedPortalPiece.VerticalPlacement.IN_NETHER) {
            if (bl) {
                t = Mth.randomBetweenInclusive(random, 32, 100);
            } else if (random.nextFloat() < 0.5F) {
                t = Mth.randomBetweenInclusive(random, 27, 29);
            } else {
                t = Mth.randomBetweenInclusive(random, 29, 100);
            }
        } else {
            int q;
            if (verticalPlacement == RuinedPortalPiece.VerticalPlacement.IN_MOUNTAIN) {
                q = i - j;
                t = getRandomWithinInterval(random, 70, q);
            } else if (verticalPlacement == RuinedPortalPiece.VerticalPlacement.UNDERGROUND) {
                q = i - j;
                t = getRandomWithinInterval(random, k, q);
            } else if (verticalPlacement == RuinedPortalPiece.VerticalPlacement.PARTLY_BURIED) {
                t = i - j + Mth.randomBetweenInclusive(random, 2, 8);
            } else {
                t = i;
            }
        }

        List<BlockPos> list = ImmutableList.of(new BlockPos(boundingBox.minX(), 0, boundingBox.minZ()), new BlockPos(boundingBox.maxX(), 0, boundingBox.minZ()), new BlockPos(boundingBox.minX(), 0, boundingBox.maxZ()), new BlockPos(boundingBox.maxX(), 0, boundingBox.maxZ()));
        List<NoiseColumn> list2 = (List)list.stream().map((blockPos) -> {
            return chunkGenerator.getBaseColumn(blockPos.getX(), blockPos.getZ(), levelHeightAccessor, randomState);
        }).collect(Collectors.toList());
        Heightmap.Types types = verticalPlacement == RuinedPortalPiece.VerticalPlacement.ON_OCEAN_FLOOR ? Heightmap.Types.OCEAN_FLOOR_WG : Heightmap.Types.WORLD_SURFACE_WG;

        int u;
        for(u = t; u > k; --u) {
            int v = 0;
            Iterator var16 = list2.iterator();

            while(var16.hasNext()) {
                NoiseColumn noiseColumn = (NoiseColumn)var16.next();
                BlockState blockState = noiseColumn.getBlock(u);
                if (types.isOpaque().test(blockState)) {
                    ++v;
                    if (v == 3) {
                        return u;
                    }
                }
            }
        }

        return u;
    }

    private static int getRandomWithinInterval(Random random, int i, int j) {
        return i < j ? Mth.randomBetweenInclusive(random, i, j) : j;
    }

    public StructureType<?> type() {
        return StructureType.RUINED_PORTAL;
    }

    public static record Setup(RuinedPortalPiece.VerticalPlacement placement, float airPocketProbability, float mossiness, boolean overgrown, boolean vines, boolean canBeCold, boolean replaceWithBlackstone, float weight) {
        public static final Codec<Setup> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(RuinedPortalPiece.VerticalPlacement.CODEC.fieldOf("placement").forGetter(Setup::placement), Codec.floatRange(0.0F, 1.0F).fieldOf("air_pocket_probability").forGetter(Setup::airPocketProbability), Codec.floatRange(0.0F, 1.0F).fieldOf("mossiness").forGetter(Setup::mossiness), Codec.BOOL.fieldOf("overgrown").forGetter(Setup::overgrown), Codec.BOOL.fieldOf("vines").forGetter(Setup::vines), Codec.BOOL.fieldOf("can_be_cold").forGetter(Setup::canBeCold), Codec.BOOL.fieldOf("replace_with_blackstone").forGetter(Setup::replaceWithBlackstone), ExtraCodecs.POSITIVE_FLOAT.fieldOf("weight").forGetter(Setup::weight)).apply(instance, (Function8)(Setup::new));
        });

        public Setup(RuinedPortalPiece.VerticalPlacement verticalPlacement, float f, float g, boolean bl, boolean bl2, boolean bl3, boolean bl4, float h) {
            this.placement = verticalPlacement;
            this.airPocketProbability = f;
            this.mossiness = g;
            this.overgrown = bl;
            this.vines = bl2;
            this.canBeCold = bl3;
            this.replaceWithBlackstone = bl4;
            this.weight = h;
        }

        public RuinedPortalPiece.VerticalPlacement placement() {
            return this.placement;
        }

        public float airPocketProbability() {
            return this.airPocketProbability;
        }

        public float mossiness() {
            return this.mossiness;
        }

        public boolean overgrown() {
            return this.overgrown;
        }

        public boolean vines() {
            return this.vines;
        }

        public boolean canBeCold() {
            return this.canBeCold;
        }

        public boolean replaceWithBlackstone() {
            return this.replaceWithBlackstone;
        }

        public float weight() {
            return this.weight;
        }
    }
}

