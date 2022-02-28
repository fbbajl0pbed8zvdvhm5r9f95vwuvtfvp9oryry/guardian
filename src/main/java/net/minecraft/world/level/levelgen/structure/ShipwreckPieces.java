package net.minecraft.world.level.levelgen.structure;

import java.util.Map;
import java.util.Random;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.ShipwreckConfiguration;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class ShipwreckPieces {
    static final BlockPos PIVOT = new BlockPos(4, 0, 15);
    private static final ResourceLocation[] STRUCTURE_LOCATION_BEACHED = new ResourceLocation[]{
        new ResourceLocation("shipwreck/with_mast"),
        new ResourceLocation("shipwreck/sideways_full"),
        new ResourceLocation("shipwreck/sideways_fronthalf"),
        new ResourceLocation("shipwreck/sideways_backhalf"),
        new ResourceLocation("shipwreck/rightsideup_full"),
        new ResourceLocation("shipwreck/rightsideup_fronthalf"),
        new ResourceLocation("shipwreck/rightsideup_backhalf"),
        new ResourceLocation("shipwreck/with_mast_degraded"),
        new ResourceLocation("shipwreck/rightsideup_full_degraded"),
        new ResourceLocation("shipwreck/rightsideup_fronthalf_degraded"),
        new ResourceLocation("shipwreck/rightsideup_backhalf_degraded")
    };
    private static final ResourceLocation[] STRUCTURE_LOCATION_OCEAN = new ResourceLocation[]{
        new ResourceLocation("shipwreck/with_mast"),
        new ResourceLocation("shipwreck/upsidedown_full"),
        new ResourceLocation("shipwreck/upsidedown_fronthalf"),
        new ResourceLocation("shipwreck/upsidedown_backhalf"),
        new ResourceLocation("shipwreck/sideways_full"),
        new ResourceLocation("shipwreck/sideways_fronthalf"),
        new ResourceLocation("shipwreck/sideways_backhalf"),
        new ResourceLocation("shipwreck/rightsideup_full"),
        new ResourceLocation("shipwreck/rightsideup_fronthalf"),
        new ResourceLocation("shipwreck/rightsideup_backhalf"),
        new ResourceLocation("shipwreck/with_mast_degraded"),
        new ResourceLocation("shipwreck/upsidedown_full_degraded"),
        new ResourceLocation("shipwreck/upsidedown_fronthalf_degraded"),
        new ResourceLocation("shipwreck/upsidedown_backhalf_degraded"),
        new ResourceLocation("shipwreck/sideways_full_degraded"),
        new ResourceLocation("shipwreck/sideways_fronthalf_degraded"),
        new ResourceLocation("shipwreck/sideways_backhalf_degraded"),
        new ResourceLocation("shipwreck/rightsideup_full_degraded"),
        new ResourceLocation("shipwreck/rightsideup_fronthalf_degraded"),
        new ResourceLocation("shipwreck/rightsideup_backhalf_degraded")
    };
    static final Map<String, ResourceLocation> MARKERS_TO_LOOT = Map.of(
        "map_chest",
        BuiltInLootTables.SHIPWRECK_MAP,
        "treasure_chest",
        BuiltInLootTables.SHIPWRECK_TREASURE,
        "supply_chest",
        BuiltInLootTables.SHIPWRECK_SUPPLY
    );

    public static void addPieces(
        StructureManager structureManager, BlockPos pos, Rotation rotation, StructurePieceAccessor pieces, Random random, ShipwreckConfiguration config
    ) {
        ResourceLocation resourceLocation = Util.getRandom(config.isBeached ? STRUCTURE_LOCATION_BEACHED : STRUCTURE_LOCATION_OCEAN, random);
        pieces.addPiece(new ShipwreckPieces.ShipwreckPiece(structureManager, resourceLocation, pos, rotation, config.isBeached));
    }

    public static class ShipwreckPiece extends TemplateStructurePiece {
        private final boolean isBeached;

        public ShipwreckPiece(StructureManager structureManager, ResourceLocation location, BlockPos pos, Rotation rotation, boolean isBeached) {
            super(StructurePieceType.SHIPWRECK_PIECE, 0, structureManager, location, location.toString(), makeSettings(rotation), pos);
            this.isBeached = isBeached;
        }

        public ShipwreckPiece(StructureManager structureManager, CompoundTag tag) {
            super(StructurePieceType.SHIPWRECK_PIECE, tag, structureManager, resourceLocation -> makeSettings(Rotation.valueOf(tag.getString("Rot"))));
            this.isBeached = tag.getBoolean("isBeached");
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putBoolean("isBeached", this.isBeached);
            tag.putString("Rot", this.placeSettings.getRotation().name());
        }

        private static StructurePlaceSettings makeSettings(Rotation rotation) {
            return new StructurePlaceSettings()
                .setRotation(rotation)
                .setMirror(Mirror.NONE)
                .setRotationPivot(ShipwreckPieces.PIVOT)
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
        }

        @Override
        protected void handleDataMarker(String marker, BlockPos pos, ServerLevelAccessor level, Random random, BoundingBox box) {
            ResourceLocation resourceLocation = ShipwreckPieces.MARKERS_TO_LOOT.get(marker);
            if (resourceLocation != null) {
                RandomizableContainerBlockEntity.setLootTable(level, random, pos.below(), resourceLocation);
            }
        }

        @Override
        public void postProcess(
            WorldGenLevel level,
            StructureFeatureManager structureFeatureManager,
            ChunkGenerator chunkGenerator,
            Random random,
            BoundingBox box,
            ChunkPos chunkPos,
            BlockPos pos
        ) {
            int i = level.getMaxBuildHeight();
            int j = 0;
            Vec3i vec3i = this.template.getSize();
            Heightmap.Types types = this.isBeached ? Heightmap.Types.WORLD_SURFACE_WG : Heightmap.Types.OCEAN_FLOOR_WG;
            int k = vec3i.getX() * vec3i.getZ();
            if (k == 0) {
                j = level.getHeight(types, this.templatePosition.getX(), this.templatePosition.getZ());
            } else {
                BlockPos blockPos = this.templatePosition.offset(vec3i.getX() - 1, 0, vec3i.getZ() - 1);

                for (BlockPos blockPos2 : BlockPos.betweenClosed(this.templatePosition, blockPos)) {
                    int l = level.getHeight(types, blockPos2.getX(), blockPos2.getZ());
                    j += l;
                    i = Math.min(i, l);
                }

                j /= k;
            }

            int m = this.isBeached ? i - vec3i.getY() / 2 - random.nextInt(3) : j;
            this.templatePosition = new BlockPos(this.templatePosition.getX(), m, this.templatePosition.getZ());
            super.postProcess(level, structureFeatureManager, chunkGenerator, random, box, chunkPos, pos);
        }
    }
}

