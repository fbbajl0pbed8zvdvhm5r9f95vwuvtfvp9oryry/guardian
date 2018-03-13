package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.structure.template.StructureManager;

public class DesertTemplePiece extends TemplePiece {
    private final boolean[] hasChest = new boolean[4];

    public static void register() {
        StructureRegistry.registerPiece(DesertTemplePiece.class, "TeDP");
    }

    public DesertTemplePiece() {
    }

    public DesertTemplePiece(Random random, int i, int j) {
        super(random, i, 64, j, 21, 15, 21);
    }

    @Override
    protected void writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        nbtCompound.putBoolean("hasPlacedChest0", this.hasChest[0]);
        nbtCompound.putBoolean("hasPlacedChest1", this.hasChest[1]);
        nbtCompound.putBoolean("hasPlacedChest2", this.hasChest[2]);
        nbtCompound.putBoolean("hasPlacedChest3", this.hasChest[3]);
    }

    @Override
    protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
        super.readNbt(nbtCompound, structureManager);
        this.hasChest[0] = nbtCompound.getBoolean("hasPlacedChest0");
        this.hasChest[1] = nbtCompound.getBoolean("hasPlacedChest1");
        this.hasChest[2] = nbtCompound.getBoolean("hasPlacedChest2");
        this.hasChest[3] = nbtCompound.getBoolean("hasPlacedChest3");
    }

    @Override
    public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
        this.fillWithOutline(
            worldAccess, structureBox, 0, -4, 0, this.width - 1, 0, this.depth - 1, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false
        );

        for (int i = 1; i <= 9; i++) {
            this.fillWithOutline(
                worldAccess,
                structureBox,
                i,
                i,
                i,
                this.width - 1 - i,
                i,
                this.depth - 1 - i,
                Blocks.SANDSTONE.defaultState(),
                Blocks.SANDSTONE.defaultState(),
                false
            );
            this.fillWithOutline(
                worldAccess,
                structureBox,
                i + 1,
                i,
                i + 1,
                this.width - 2 - i,
                i,
                this.depth - 2 - i,
                Blocks.AIR.defaultState(),
                Blocks.AIR.defaultState(),
                false
            );
        }

        for (int j = 0; j < this.width; j++) {
            for (int k = 0; k < this.depth; k++) {
                int l = -5;
                this.fillColumnDown(worldAccess, Blocks.SANDSTONE.defaultState(), j, -5, k, structureBox);
            }
        }

        BlockState blockState = Blocks.SANDSTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.NORTH);
        BlockState blockState2 = Blocks.SANDSTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.SOUTH);
        BlockState blockState3 = Blocks.SANDSTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.EAST);
        BlockState blockState4 = Blocks.SANDSTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.WEST);
        this.fillWithOutline(worldAccess, structureBox, 0, 0, 0, 4, 9, 4, Blocks.SANDSTONE.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 1, 10, 1, 3, 10, 3, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
        this.setBlockState(worldAccess, blockState, 2, 10, 0, structureBox);
        this.setBlockState(worldAccess, blockState2, 2, 10, 4, structureBox);
        this.setBlockState(worldAccess, blockState3, 0, 10, 2, structureBox);
        this.setBlockState(worldAccess, blockState4, 4, 10, 2, structureBox);
        this.fillWithOutline(
            worldAccess, structureBox, this.width - 5, 0, 0, this.width - 1, 9, 4, Blocks.SANDSTONE.defaultState(), Blocks.AIR.defaultState(), false
        );
        this.fillWithOutline(
            worldAccess, structureBox, this.width - 4, 10, 1, this.width - 2, 10, 3, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false
        );
        this.setBlockState(worldAccess, blockState, this.width - 3, 10, 0, structureBox);
        this.setBlockState(worldAccess, blockState2, this.width - 3, 10, 4, structureBox);
        this.setBlockState(worldAccess, blockState3, this.width - 5, 10, 2, structureBox);
        this.setBlockState(worldAccess, blockState4, this.width - 1, 10, 2, structureBox);
        this.fillWithOutline(worldAccess, structureBox, 8, 0, 0, 12, 4, 4, Blocks.SANDSTONE.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 9, 1, 0, 11, 3, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), 9, 1, 1, structureBox);
        this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), 9, 2, 1, structureBox);
        this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), 9, 3, 1, structureBox);
        this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), 10, 3, 1, structureBox);
        this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), 11, 3, 1, structureBox);
        this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), 11, 2, 1, structureBox);
        this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), 11, 1, 1, structureBox);
        this.fillWithOutline(worldAccess, structureBox, 4, 1, 1, 8, 3, 3, Blocks.SANDSTONE.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 4, 1, 2, 8, 2, 2, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 12, 1, 1, 16, 3, 3, Blocks.SANDSTONE.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 12, 1, 2, 16, 2, 2, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(
            worldAccess, structureBox, 5, 4, 5, this.width - 6, 4, this.depth - 6, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false
        );
        this.fillWithOutline(worldAccess, structureBox, 9, 4, 9, 11, 4, 11, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 8, 1, 8, 8, 3, 8, Blocks.CUT_SANDSTONE.defaultState(), Blocks.CUT_SANDSTONE.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 12, 1, 8, 12, 3, 8, Blocks.CUT_SANDSTONE.defaultState(), Blocks.CUT_SANDSTONE.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 8, 1, 12, 8, 3, 12, Blocks.CUT_SANDSTONE.defaultState(), Blocks.CUT_SANDSTONE.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 12, 1, 12, 12, 3, 12, Blocks.CUT_SANDSTONE.defaultState(), Blocks.CUT_SANDSTONE.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 1, 1, 5, 4, 4, 11, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
        this.fillWithOutline(
            worldAccess, structureBox, this.width - 5, 1, 5, this.width - 2, 4, 11, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false
        );
        this.fillWithOutline(worldAccess, structureBox, 6, 7, 9, 6, 7, 11, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
        this.fillWithOutline(
            worldAccess, structureBox, this.width - 7, 7, 9, this.width - 7, 7, 11, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false
        );
        this.fillWithOutline(worldAccess, structureBox, 5, 5, 9, 5, 7, 11, Blocks.CUT_SANDSTONE.defaultState(), Blocks.CUT_SANDSTONE.defaultState(), false);
        this.fillWithOutline(
            worldAccess,
            structureBox,
            this.width - 6,
            5,
            9,
            this.width - 6,
            7,
            11,
            Blocks.CUT_SANDSTONE.defaultState(),
            Blocks.CUT_SANDSTONE.defaultState(),
            false
        );
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 5, 5, 10, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 5, 6, 10, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 6, 6, 10, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), this.width - 6, 5, 10, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), this.width - 6, 6, 10, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), this.width - 7, 6, 10, structureBox);
        this.fillWithOutline(worldAccess, structureBox, 2, 4, 4, 2, 6, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, this.width - 3, 4, 4, this.width - 3, 6, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.setBlockState(worldAccess, blockState, 2, 4, 5, structureBox);
        this.setBlockState(worldAccess, blockState, 2, 3, 4, structureBox);
        this.setBlockState(worldAccess, blockState, this.width - 3, 4, 5, structureBox);
        this.setBlockState(worldAccess, blockState, this.width - 3, 3, 4, structureBox);
        this.fillWithOutline(worldAccess, structureBox, 1, 1, 3, 2, 2, 3, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
        this.fillWithOutline(
            worldAccess, structureBox, this.width - 3, 1, 3, this.width - 2, 2, 3, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false
        );
        this.setBlockState(worldAccess, Blocks.SANDSTONE.defaultState(), 1, 1, 2, structureBox);
        this.setBlockState(worldAccess, Blocks.SANDSTONE.defaultState(), this.width - 2, 1, 2, structureBox);
        this.setBlockState(worldAccess, Blocks.SANDSTONE_SLAB.defaultState(), 1, 2, 2, structureBox);
        this.setBlockState(worldAccess, Blocks.SANDSTONE_SLAB.defaultState(), this.width - 2, 2, 2, structureBox);
        this.setBlockState(worldAccess, blockState4, 2, 1, 2, structureBox);
        this.setBlockState(worldAccess, blockState3, this.width - 3, 1, 2, structureBox);
        this.fillWithOutline(worldAccess, structureBox, 4, 3, 5, 4, 3, 18, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
        this.fillWithOutline(
            worldAccess, structureBox, this.width - 5, 3, 5, this.width - 5, 3, 17, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false
        );
        this.fillWithOutline(worldAccess, structureBox, 3, 1, 5, 4, 2, 16, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(
            worldAccess, structureBox, this.width - 6, 1, 5, this.width - 5, 2, 16, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false
        );

        for (int m = 5; m <= 17; m += 2) {
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), 4, 1, m, structureBox);
            this.setBlockState(worldAccess, Blocks.CHISELED_SANDSTONE.defaultState(), 4, 2, m, structureBox);
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), this.width - 5, 1, m, structureBox);
            this.setBlockState(worldAccess, Blocks.CHISELED_SANDSTONE.defaultState(), this.width - 5, 2, m, structureBox);
        }

        this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), 10, 0, 7, structureBox);
        this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), 10, 0, 8, structureBox);
        this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), 9, 0, 9, structureBox);
        this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), 11, 0, 9, structureBox);
        this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), 8, 0, 10, structureBox);
        this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), 12, 0, 10, structureBox);
        this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), 7, 0, 10, structureBox);
        this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), 13, 0, 10, structureBox);
        this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), 9, 0, 11, structureBox);
        this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), 11, 0, 11, structureBox);
        this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), 10, 0, 12, structureBox);
        this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), 10, 0, 13, structureBox);
        this.setBlockState(worldAccess, Blocks.BLUE_TERRACOTTA.defaultState(), 10, 0, 10, structureBox);

        for (int n = 0; n <= this.width - 1; n += this.width - 1) {
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), n, 2, 1, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), n, 2, 2, structureBox);
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), n, 2, 3, structureBox);
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), n, 3, 1, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), n, 3, 2, structureBox);
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), n, 3, 3, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), n, 4, 1, structureBox);
            this.setBlockState(worldAccess, Blocks.CHISELED_SANDSTONE.defaultState(), n, 4, 2, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), n, 4, 3, structureBox);
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), n, 5, 1, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), n, 5, 2, structureBox);
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), n, 5, 3, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), n, 6, 1, structureBox);
            this.setBlockState(worldAccess, Blocks.CHISELED_SANDSTONE.defaultState(), n, 6, 2, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), n, 6, 3, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), n, 7, 1, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), n, 7, 2, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), n, 7, 3, structureBox);
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), n, 8, 1, structureBox);
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), n, 8, 2, structureBox);
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), n, 8, 3, structureBox);
        }

        for (int o = 2; o <= this.width - 3; o += this.width - 3 - 2) {
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), o - 1, 2, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), o, 2, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), o + 1, 2, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), o - 1, 3, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), o, 3, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), o + 1, 3, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), o - 1, 4, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.CHISELED_SANDSTONE.defaultState(), o, 4, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), o + 1, 4, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), o - 1, 5, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), o, 5, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), o + 1, 5, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), o - 1, 6, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.CHISELED_SANDSTONE.defaultState(), o, 6, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), o + 1, 6, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), o - 1, 7, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), o, 7, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), o + 1, 7, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), o - 1, 8, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), o, 8, 0, structureBox);
            this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), o + 1, 8, 0, structureBox);
        }

        this.fillWithOutline(worldAccess, structureBox, 8, 4, 0, 12, 6, 0, Blocks.CUT_SANDSTONE.defaultState(), Blocks.CUT_SANDSTONE.defaultState(), false);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 8, 6, 0, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 12, 6, 0, structureBox);
        this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), 9, 5, 0, structureBox);
        this.setBlockState(worldAccess, Blocks.CHISELED_SANDSTONE.defaultState(), 10, 5, 0, structureBox);
        this.setBlockState(worldAccess, Blocks.ORANGE_TERRACOTTA.defaultState(), 11, 5, 0, structureBox);
        this.fillWithOutline(worldAccess, structureBox, 8, -14, 8, 12, -11, 12, Blocks.CUT_SANDSTONE.defaultState(), Blocks.CUT_SANDSTONE.defaultState(), false);
        this.fillWithOutline(
            worldAccess, structureBox, 8, -10, 8, 12, -10, 12, Blocks.CHISELED_SANDSTONE.defaultState(), Blocks.CHISELED_SANDSTONE.defaultState(), false
        );
        this.fillWithOutline(worldAccess, structureBox, 8, -9, 8, 12, -9, 12, Blocks.CUT_SANDSTONE.defaultState(), Blocks.CUT_SANDSTONE.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 8, -8, 8, 12, -1, 12, Blocks.SANDSTONE.defaultState(), Blocks.SANDSTONE.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 9, -11, 9, 11, -1, 11, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.setBlockState(worldAccess, Blocks.STONE_PRESSURE_PLATE.defaultState(), 10, -11, 10, structureBox);
        this.fillWithOutline(worldAccess, structureBox, 9, -13, 9, 11, -13, 11, Blocks.TNT.defaultState(), Blocks.AIR.defaultState(), false);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 8, -11, 10, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 8, -10, 10, structureBox);
        this.setBlockState(worldAccess, Blocks.CHISELED_SANDSTONE.defaultState(), 7, -10, 10, structureBox);
        this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), 7, -11, 10, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 12, -11, 10, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 12, -10, 10, structureBox);
        this.setBlockState(worldAccess, Blocks.CHISELED_SANDSTONE.defaultState(), 13, -10, 10, structureBox);
        this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), 13, -11, 10, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 10, -11, 8, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 10, -10, 8, structureBox);
        this.setBlockState(worldAccess, Blocks.CHISELED_SANDSTONE.defaultState(), 10, -10, 7, structureBox);
        this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), 10, -11, 7, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 10, -11, 12, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 10, -10, 12, structureBox);
        this.setBlockState(worldAccess, Blocks.CHISELED_SANDSTONE.defaultState(), 10, -10, 13, structureBox);
        this.setBlockState(worldAccess, Blocks.CUT_SANDSTONE.defaultState(), 10, -11, 13, structureBox);

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (!this.hasChest[direction.getIdHorizontal()]) {
                int p = direction.getOffsetX() * 2;
                int q = direction.getOffsetZ() * 2;
                this.hasChest[direction.getIdHorizontal()] = this.placeChestWithLoot(
                    worldAccess, structureBox, random, 10 + p, -11, 10 + q, BuiltInLootTables.DESERT_PYRAMID
                );
            }
        }

        return true;
    }
}

