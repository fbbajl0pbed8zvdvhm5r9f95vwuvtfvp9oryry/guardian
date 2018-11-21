package net.minecraft.unmapped;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.StructurePiece;
import net.minecraft.world.gen.structure.template.StructureManager;

public class C_29814673 {
    public static class C_80458775 extends StructurePiece {
        public C_80458775(BlockPos blockPos) {
            super(C_16447690.f_11602386, 0);
            this.bounds = new StructureBox(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX(), blockPos.getY(), blockPos.getZ());
        }

        public C_80458775(StructureManager structureManager, NbtCompound nbtCompound) {
            super(C_16447690.f_11602386, nbtCompound);
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
        }

        @Override
        public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            int i = worldAccess.getHeight(HeightMap.Type.OCEAN_FLOOR_WORLDGEN, this.bounds.minX, this.bounds.minZ);
            BlockPos.Mutable mutable = new BlockPos.Mutable(this.bounds.minX, i, this.bounds.minZ);

            while (mutable.getY() > 0) {
                BlockState blockState = worldAccess.getBlockState(mutable);
                BlockState blockState2 = worldAccess.getBlockState(mutable.down());
                if (blockState2 == Blocks.SANDSTONE.defaultState()
                    || blockState2 == Blocks.STONE.defaultState()
                    || blockState2 == Blocks.ANDESITE.defaultState()
                    || blockState2 == Blocks.GRANITE.defaultState()
                    || blockState2 == Blocks.DIORITE.defaultState()) {
                    BlockState blockState3 = !blockState.isAir() && !this.m_84051680(blockState) ? blockState : Blocks.SAND.defaultState();

                    for (Direction direction : Direction.values()) {
                        BlockPos blockPos = mutable.offset(direction);
                        BlockState blockState4 = worldAccess.getBlockState(blockPos);
                        if (blockState4.isAir() || this.m_84051680(blockState4)) {
                            BlockPos blockPos2 = blockPos.down();
                            BlockState blockState5 = worldAccess.getBlockState(blockPos2);
                            if ((blockState5.isAir() || this.m_84051680(blockState5)) && direction != Direction.UP) {
                                worldAccess.setBlockState(blockPos, blockState2, 3);
                            } else {
                                worldAccess.setBlockState(blockPos, blockState3, 3);
                            }
                        }
                    }

                    return this.placeChestWithLoot(
                        worldAccess,
                        structureBox,
                        random,
                        new BlockPos(this.bounds.minX, mutable.getY(), this.bounds.minZ),
                        BuiltInLootTables.BURIED_TREASURE,
                        null
                    );
                }

                mutable.move(0, -1, 0);
            }

            return false;
        }

        private boolean m_84051680(BlockState blockState) {
            return blockState == Blocks.WATER.defaultState() || blockState == Blocks.LAVA.defaultState();
        }
    }
}

