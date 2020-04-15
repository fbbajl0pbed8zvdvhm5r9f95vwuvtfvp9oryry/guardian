package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.Dynamic;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.ChunkGeneratorSettings;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.RuinedPortalConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.RuinedPortalPiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class RuinedPortalFeature extends RandomScatteredFeature<RuinedPortalConfiguration> {
    private static final String[] STRUCTURE_LOCATION_PORTALS = new String[]{"ruined_portal/portal_1", "ruined_portal/portal_2", "ruined_portal/portal_3", "ruined_portal/portal_4", "ruined_portal/portal_5", "ruined_portal/portal_6", "ruined_portal/portal_7", "ruined_portal/portal_8", "ruined_portal/portal_9", "ruined_portal/portal_10"};
    private static final String[] STRUCTURE_LOCATION_GIANT_PORTALS = new String[]{"ruined_portal/giant_portal_1", "ruined_portal/giant_portal_2", "ruined_portal/giant_portal_3"};

    public RuinedPortalFeature(Function<Dynamic<?>, ? extends RuinedPortalConfiguration> function) {
        super(function);
    }

    public String getFeatureName() {
        return "Ruined_Portal";
    }

    public int getLookupRange() {
        return 3;
    }

    protected int getSpacing(DimensionType dimensionType, ChunkGeneratorSettings chunkGeneratorSettings) {
        return chunkGeneratorSettings.getRuinedPortalSpacing(dimensionType == DimensionType.NETHER);
    }

    protected int getSeparation(DimensionType dimensionType, ChunkGeneratorSettings chunkGeneratorSettings) {
        return chunkGeneratorSettings.getRuinedPortalSeparation(dimensionType == DimensionType.NETHER);
    }

    public StructureFeature.StructureStartFactory getStartFactory() {
        return FeatureStart::new;
    }

    protected int getRandomSalt(ChunkGeneratorSettings chunkGeneratorSettings) {
        return 34222645;
    }

    private static boolean isCold(BlockPos blockPos, Biome biome) {
        return biome.getTemperature(blockPos) < 0.15F;
    }

    private static int findSuitableY(Random random, ChunkGenerator<?> chunkGenerator, RuinedPortalPiece.VerticalPlacement verticalPlacement, boolean bl, int i, int j, BoundingBox boundingBox) {
        int s;
        if (verticalPlacement == RuinedPortalPiece.VerticalPlacement.IN_NETHER) {
            if (bl) {
                s = randomIntInclusive(random, 32, 100);
            } else if (random.nextFloat() < 0.5F) {
                s = randomIntInclusive(random, 27, 29);
            } else {
                s = randomIntInclusive(random, 29, 100);
            }
        } else {
            int p;
            if (verticalPlacement == RuinedPortalPiece.VerticalPlacement.IN_MOUNTAIN) {
                p = i - j;
                s = getRandomWithinInterval(random, 70, p);
            } else if (verticalPlacement == RuinedPortalPiece.VerticalPlacement.UNDERGROUND) {
                p = i - j;
                s = getRandomWithinInterval(random, 15, p);
            } else if (verticalPlacement == RuinedPortalPiece.VerticalPlacement.PARTLY_BURIED) {
                s = i - j + randomIntInclusive(random, 2, 8);
            } else {
                s = i;
            }
        }

        List<BlockPos> list = ImmutableList.of(new BlockPos(boundingBox.x0, 0, boundingBox.z0), new BlockPos(boundingBox.x1, 0, boundingBox.z0), new BlockPos(boundingBox.x0, 0, boundingBox.z1), new BlockPos(boundingBox.x1, 0, boundingBox.z1));
        List<BlockGetter> list2 = (List)list.stream().map((blockPos) -> {
            return chunkGenerator.getBaseColumn(blockPos.getX(), blockPos.getZ());
        }).collect(Collectors.toList());
        Heightmap.Types types = verticalPlacement == RuinedPortalPiece.VerticalPlacement.ON_OCEAN_FLOOR ? Heightmap.Types.OCEAN_FLOOR_WG : Heightmap.Types.WORLD_SURFACE_WG;

        int t;
        for(t = s; t > 15; --t) {
            int u = 0;
            Iterator var13 = list2.iterator();

            while(var13.hasNext()) {
                BlockGetter blockGetter = (BlockGetter)var13.next();
                if (types.isOpaque().test(blockGetter.getBlockState(new BlockPos(0, t, 0)))) {
                    ++u;
                    if (u == 3) {
                        return t;
                    }
                }
            }
        }

        return t;
    }

    private static int randomIntInclusive(Random random, int i, int j) {
        return random.nextInt(j - i + 1) + i;
    }

    private static int getRandomWithinInterval(Random random, int i, int j) {
        return i < j ? randomIntInclusive(random, i, j) : j;
    }

    public static enum Type {
        STANDARD("standard"),
        DESERT("desert"),
        JUNGLE("jungle"),
        SWAMP("swamp"),
        MOUNTAIN("mountain"),
        OCEAN("ocean"),
        NETHER("nether");

        private static final Map<String, Type> BY_NAME = (Map)Arrays.stream(values()).collect(Collectors.toMap(Type::getName, (type) -> {
            return type;
        }));
        private final String name;

        private Type(String string) {
            this.name = string;
        }

        public String getName() {
            return this.name;
        }

        public static Type byName(String string) {
            return (Type)BY_NAME.get(string);
        }
    }

    public static class FeatureStart extends StructureStart {
        protected FeatureStart(StructureFeature<?> structureFeature, int i, int j, BoundingBox boundingBox, int k, long l) {
            super(structureFeature, i, j, boundingBox, k, l);
        }

        public void generatePieces(ChunkGenerator<?> chunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            RuinedPortalConfiguration ruinedPortalConfiguration = (RuinedPortalConfiguration)chunkGenerator.getStructureConfiguration(biome, Feature.RUINED_PORTAL);
            if (ruinedPortalConfiguration != null) {
                RuinedPortalPiece.Properties properties = new RuinedPortalPiece.Properties();
                RuinedPortalPiece.VerticalPlacement verticalPlacement6;
                if (ruinedPortalConfiguration.portalType == RuinedPortalFeature.Type.DESERT) {
                    verticalPlacement6 = RuinedPortalPiece.VerticalPlacement.PARTLY_BURIED;
                    properties.airPocket = false;
                    properties.mossiness = 0.0F;
                } else if (ruinedPortalConfiguration.portalType == RuinedPortalFeature.Type.JUNGLE) {
                    verticalPlacement6 = RuinedPortalPiece.VerticalPlacement.ON_LAND_SURFACE;
                    properties.airPocket = this.random.nextFloat() < 0.5F;
                    properties.mossiness = 0.8F;
                    properties.overgrown = true;
                    properties.vines = true;
                } else if (ruinedPortalConfiguration.portalType == RuinedPortalFeature.Type.SWAMP) {
                    verticalPlacement6 = RuinedPortalPiece.VerticalPlacement.ON_OCEAN_FLOOR;
                    properties.airPocket = false;
                    properties.mossiness = 0.5F;
                    properties.vines = true;
                } else {
                    boolean bl2;
                    if (ruinedPortalConfiguration.portalType == RuinedPortalFeature.Type.MOUNTAIN) {
                        bl2 = this.random.nextFloat() < 0.5F;
                        verticalPlacement6 = bl2 ? RuinedPortalPiece.VerticalPlacement.IN_MOUNTAIN : RuinedPortalPiece.VerticalPlacement.ON_LAND_SURFACE;
                        properties.airPocket = bl2 || this.random.nextFloat() < 0.5F;
                    } else if (ruinedPortalConfiguration.portalType == RuinedPortalFeature.Type.OCEAN) {
                        verticalPlacement6 = RuinedPortalPiece.VerticalPlacement.ON_OCEAN_FLOOR;
                        properties.airPocket = false;
                        properties.mossiness = 0.8F;
                    } else if (ruinedPortalConfiguration.portalType == RuinedPortalFeature.Type.NETHER) {
                        verticalPlacement6 = RuinedPortalPiece.VerticalPlacement.IN_NETHER;
                        properties.airPocket = this.random.nextFloat() < 0.5F;
                        properties.mossiness = 0.0F;
                        properties.replaceWithBlackstone = true;
                    } else {
                        bl2 = this.random.nextFloat() < 0.5F;
                        verticalPlacement6 = bl2 ? RuinedPortalPiece.VerticalPlacement.UNDERGROUND : RuinedPortalPiece.VerticalPlacement.ON_LAND_SURFACE;
                        properties.airPocket = bl2 || this.random.nextFloat() < 0.5F;
                    }
                }

                ResourceLocation resourceLocation2;
                if (this.random.nextFloat() < 0.05F) {
                    resourceLocation2 = new ResourceLocation(RuinedPortalFeature.STRUCTURE_LOCATION_GIANT_PORTALS[this.random.nextInt(RuinedPortalFeature.STRUCTURE_LOCATION_GIANT_PORTALS.length)]);
                } else {
                    resourceLocation2 = new ResourceLocation(RuinedPortalFeature.STRUCTURE_LOCATION_PORTALS[this.random.nextInt(RuinedPortalFeature.STRUCTURE_LOCATION_PORTALS.length)]);
                }

                StructureTemplate structureTemplate = structureManager.getOrCreate(resourceLocation2);
                Rotation rotation = (Rotation)Util.getRandom((Object[])Rotation.values(), this.random);
                Mirror mirror = this.random.nextFloat() < 0.5F ? Mirror.NONE : Mirror.FRONT_BACK;
                BlockPos blockPos = new BlockPos(structureTemplate.getSize().getX() / 2, 0, structureTemplate.getSize().getZ() / 2);
                BlockPos blockPos2 = (new ChunkPos(i, j)).getWorldPosition();
                BoundingBox boundingBox = structureTemplate.getBoundingBox(blockPos2, rotation, blockPos, mirror);
                Vec3i vec3i = boundingBox.getCenter();
                int k = vec3i.getX();
                int l = vec3i.getZ();
                int m = chunkGenerator.getBaseHeight(k, l, RuinedPortalPiece.getHeightMapType(verticalPlacement6)) - 1;
                int n = RuinedPortalFeature.findSuitableY(this.random, chunkGenerator, verticalPlacement6, properties.airPocket, m, boundingBox.getYSpan(), boundingBox);
                BlockPos blockPos3 = new BlockPos(blockPos2.getX(), n, blockPos2.getZ());
                if (ruinedPortalConfiguration.portalType == RuinedPortalFeature.Type.MOUNTAIN || ruinedPortalConfiguration.portalType == RuinedPortalFeature.Type.OCEAN || ruinedPortalConfiguration.portalType == RuinedPortalFeature.Type.STANDARD) {
                    properties.cold = RuinedPortalFeature.isCold(blockPos3, biome);
                }

                this.pieces.add(new RuinedPortalPiece(blockPos3, verticalPlacement6, properties, resourceLocation2, structureTemplate, rotation, mirror, blockPos));
                this.calculateBoundingBox();
            }
        }
    }
}

