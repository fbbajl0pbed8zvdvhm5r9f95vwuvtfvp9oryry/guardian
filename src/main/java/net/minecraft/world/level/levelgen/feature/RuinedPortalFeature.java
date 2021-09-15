package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.RuinedPortalConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.RuinedPortalPiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class RuinedPortalFeature extends StructureFeature<RuinedPortalConfiguration> {
    static final String[] STRUCTURE_LOCATION_PORTALS = new String[]{"ruined_portal/portal_1", "ruined_portal/portal_2", "ruined_portal/portal_3", "ruined_portal/portal_4", "ruined_portal/portal_5", "ruined_portal/portal_6", "ruined_portal/portal_7", "ruined_portal/portal_8", "ruined_portal/portal_9", "ruined_portal/portal_10"};
    static final String[] STRUCTURE_LOCATION_GIANT_PORTALS = new String[]{"ruined_portal/giant_portal_1", "ruined_portal/giant_portal_2", "ruined_portal/giant_portal_3"};
    private static final float PROBABILITY_OF_GIANT_PORTAL = 0.05F;
    private static final float PROBABILITY_OF_AIR_POCKET = 0.5F;
    private static final float PROBABILITY_OF_UNDERGROUND = 0.5F;
    private static final float UNDERWATER_MOSSINESS = 0.8F;
    private static final float JUNGLE_MOSSINESS = 0.8F;
    private static final float SWAMP_MOSSINESS = 0.5F;
    private static final int MIN_Y_INDEX = 15;

    public RuinedPortalFeature(Codec<RuinedPortalConfiguration> codec) {
        super(codec);
    }

    public StructureFeature.StructureStartFactory<RuinedPortalConfiguration> getStartFactory() {
        return FeatureStart::new;
    }

    static boolean isCold(BlockPos blockPos, Biome biome) {
        return biome.getTemperature(blockPos) < 0.15F;
    }

    static int findSuitableY(Random random, ChunkGenerator chunkGenerator, RuinedPortalPiece.VerticalPlacement verticalPlacement, boolean bl, int i, int j, BoundingBox boundingBox, LevelHeightAccessor levelHeightAccessor) {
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
            return chunkGenerator.getBaseColumn(blockPos.getX(), blockPos.getZ(), levelHeightAccessor);
        }).collect(Collectors.toList());
        Heightmap.Types types = verticalPlacement == RuinedPortalPiece.VerticalPlacement.ON_OCEAN_FLOOR ? Heightmap.Types.OCEAN_FLOOR_WG : Heightmap.Types.WORLD_SURFACE_WG;

        int u;
        for(u = t; u > k; --u) {
            int v = 0;
            Iterator var15 = list2.iterator();

            while(var15.hasNext()) {
                NoiseColumn noiseColumn = (NoiseColumn)var15.next();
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

    public static enum Type implements StringRepresentable {
        STANDARD("standard"),
        DESERT("desert"),
        JUNGLE("jungle"),
        SWAMP("swamp"),
        MOUNTAIN("mountain"),
        OCEAN("ocean"),
        NETHER("nether");

        public static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values, Type::byName);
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

        public String getSerializedName() {
            return this.name;
        }
    }

    public static class FeatureStart extends StructureStart<RuinedPortalConfiguration> {
        protected FeatureStart(StructureFeature<RuinedPortalConfiguration> structureFeature, ChunkPos chunkPos, int i, long l) {
            super(structureFeature, chunkPos, i, l);
        }

        public void generatePieces(RegistryAccess registryAccess, ChunkGenerator chunkGenerator, StructureManager structureManager, ChunkPos chunkPos, RuinedPortalConfiguration ruinedPortalConfiguration, LevelHeightAccessor levelHeightAccessor, Predicate<Biome> predicate) {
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
            BlockPos blockPos2 = chunkPos.getWorldPosition();
            BoundingBox boundingBox = structureTemplate.getBoundingBox(blockPos2, rotation, blockPos, mirror);
            BlockPos blockPos3 = boundingBox.getCenter();
            int i = blockPos3.getX();
            int j = blockPos3.getZ();
            int k = chunkGenerator.getBaseHeight(i, j, RuinedPortalPiece.getHeightMapType(verticalPlacement6), levelHeightAccessor) - 1;
            int l = RuinedPortalFeature.findSuitableY(this.random, chunkGenerator, verticalPlacement6, properties.airPocket, k, boundingBox.getYSpan(), boundingBox, levelHeightAccessor);
            BlockPos blockPos4 = new BlockPos(blockPos2.getX(), l, blockPos2.getZ());
            if (predicate.test(chunkGenerator.getNoiseBiome(QuartPos.fromBlock(blockPos4.getX()), QuartPos.fromBlock(blockPos4.getY()), QuartPos.fromBlock(blockPos4.getZ())))) {
                if (ruinedPortalConfiguration.portalType == RuinedPortalFeature.Type.MOUNTAIN || ruinedPortalConfiguration.portalType == RuinedPortalFeature.Type.OCEAN || ruinedPortalConfiguration.portalType == RuinedPortalFeature.Type.STANDARD) {
                    properties.cold = RuinedPortalFeature.isCold(blockPos4, chunkGenerator.getNoiseBiome(QuartPos.fromBlock(blockPos4.getX()), QuartPos.fromBlock(blockPos4.getY()), QuartPos.fromBlock(blockPos4.getZ())));
                }

                this.addPiece(new RuinedPortalPiece(structureManager, blockPos4, verticalPlacement6, properties, resourceLocation2, structureTemplate, rotation, mirror, blockPos));
            }
        }
    }
}

