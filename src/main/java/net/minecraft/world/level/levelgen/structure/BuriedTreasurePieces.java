package net.minecraft.world.level.levelgen.structure;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class BuriedTreasurePieces {
    public static class BuriedTreasurePiece extends StructurePiece {
        public BuriedTreasurePiece(BlockPos pos) {
            super(StructurePieceType.BURIED_TREASURE_PIECE, 0);
            this.boundingBox = new BoundingBox(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ());
        }

        public BuriedTreasurePiece(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.BURIED_TREASURE_PIECE, compoundTag);
        }

        @Override
        protected void addAdditionalSaveData(CompoundTag compoundTag) {
        }

        @Override
        public boolean postProcess(
            WorldGenLevel level,
            StructureFeatureManager structureManager,
            ChunkGenerator chunkGenerator,
            Random random,
            BoundingBox box,
            ChunkPos chunkPos,
            BlockPos pos
        ) {
            int i = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, this.boundingBox.x0, this.boundingBox.z0);
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(this.boundingBox.x0, i, this.boundingBox.z0);

            while (mutableBlockPos.getY() > 0) {
                BlockState blockState = level.getBlockState(mutableBlockPos);
                BlockState blockState2 = level.getBlockState(mutableBlockPos.below());
                if (blockState2 == Blocks.SANDSTONE.defaultBlockState()
                    || blockState2 == Blocks.STONE.defaultBlockState()
                    || blockState2 == Blocks.ANDESITE.defaultBlockState()
                    || blockState2 == Blocks.GRANITE.defaultBlockState()
                    || blockState2 == Blocks.DIORITE.defaultBlockState()) {
                    BlockState blockState3 = !blockState.isAir() && !this.isLiquid(blockState) ? blockState : Blocks.SAND.defaultBlockState();

                    for (Direction direction : Direction.values()) {
                        BlockPos blockPos = mutableBlockPos.relative(direction);
                        BlockState blockState4 = level.getBlockState(blockPos);
                        if (blockState4.isAir() || this.isLiquid(blockState4)) {
                            BlockPos blockPos2 = blockPos.below();
                            BlockState blockState5 = level.getBlockState(blockPos2);
                            if ((blockState5.isAir() || this.isLiquid(blockState5)) && direction != Direction.UP) {
                                level.setBlock(blockPos, blockState2, 3);
                            } else {
                                level.setBlock(blockPos, blockState3, 3);
                            }
                        }
                    }

                    this.boundingBox = new BoundingBox(
                        mutableBlockPos.getX(),
                        mutableBlockPos.getY(),
                        mutableBlockPos.getZ(),
                        mutableBlockPos.getX(),
                        mutableBlockPos.getY(),
                        mutableBlockPos.getZ()
                    );
                    return this.createChest(level, box, random, mutableBlockPos, BuiltInLootTables.BURIED_TREASURE, null);
                }

                mutableBlockPos.move(0, -1, 0);
            }

            return false;
        }

        private boolean isLiquid(BlockState state) {
            return state == Blocks.WATER.defaultBlockState() || state == Blocks.LAVA.defaultBlockState();
        }
    }
}

