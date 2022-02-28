package net.minecraft.world.level.levelgen.structure;

import java.util.Random;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;

public class NetherFossilPieces {
    private static final ResourceLocation[] FOSSILS = new ResourceLocation[]{
        new ResourceLocation("nether_fossils/fossil_1"),
        new ResourceLocation("nether_fossils/fossil_2"),
        new ResourceLocation("nether_fossils/fossil_3"),
        new ResourceLocation("nether_fossils/fossil_4"),
        new ResourceLocation("nether_fossils/fossil_5"),
        new ResourceLocation("nether_fossils/fossil_6"),
        new ResourceLocation("nether_fossils/fossil_7"),
        new ResourceLocation("nether_fossils/fossil_8"),
        new ResourceLocation("nether_fossils/fossil_9"),
        new ResourceLocation("nether_fossils/fossil_10"),
        new ResourceLocation("nether_fossils/fossil_11"),
        new ResourceLocation("nether_fossils/fossil_12"),
        new ResourceLocation("nether_fossils/fossil_13"),
        new ResourceLocation("nether_fossils/fossil_14")
    };

    public static void addPieces(StructureManager structureManager, StructurePieceAccessor pieces, Random random, BlockPos pos) {
        Rotation rotation = Rotation.getRandom(random);
        pieces.addPiece(new NetherFossilPieces.NetherFossilPiece(structureManager, Util.getRandom(FOSSILS, random), pos, rotation));
    }

    public static class NetherFossilPiece extends TemplateStructurePiece {
        public NetherFossilPiece(StructureManager structureManager, ResourceLocation location, BlockPos pos, Rotation rotation) {
            super(StructurePieceType.NETHER_FOSSIL, 0, structureManager, location, location.toString(), makeSettings(rotation), pos);
        }

        public NetherFossilPiece(StructureManager structureManager, CompoundTag tag) {
            super(StructurePieceType.NETHER_FOSSIL, tag, structureManager, resourceLocation -> makeSettings(Rotation.valueOf(tag.getString("Rot"))));
        }

        private static StructurePlaceSettings makeSettings(Rotation rotation) {
            return new StructurePlaceSettings().setRotation(rotation).setMirror(Mirror.NONE).addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putString("Rot", this.placeSettings.getRotation().name());
        }

        @Override
        protected void handleDataMarker(String marker, BlockPos pos, ServerLevelAccessor level, Random random, BoundingBox box) {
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
            box.encapsulate(this.template.getBoundingBox(this.placeSettings, this.templatePosition));
            super.postProcess(level, structureFeatureManager, chunkGenerator, random, box, chunkPos, pos);
        }
    }
}

