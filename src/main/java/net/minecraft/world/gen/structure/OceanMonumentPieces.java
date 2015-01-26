package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.PrismarineBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class OceanMonumentPieces {
    public static void register() {
        StructureRegistry.registerPiece(OceanMonumentPieces.OceanMonument.class, "OMB");
        StructureRegistry.registerPiece(OceanMonumentPieces.CoreRoom.class, "OMCR");
        StructureRegistry.registerPiece(OceanMonumentPieces.DoubleWidthXRoom.class, "OMDXR");
        StructureRegistry.registerPiece(OceanMonumentPieces.DoubleHeightWidthXRoom.class, "OMDXYR");
        StructureRegistry.registerPiece(OceanMonumentPieces.DoubleHeightRoom.class, "OMDYR");
        StructureRegistry.registerPiece(OceanMonumentPieces.DoubleHeightWidthZRoom.class, "OMDYZR");
        StructureRegistry.registerPiece(OceanMonumentPieces.DoubleWidthZRoom.class, "OMDZR");
        StructureRegistry.registerPiece(OceanMonumentPieces.MonumentEntry.class, "OMEntry");
        StructureRegistry.registerPiece(OceanMonumentPieces.Penthouse.class, "OMPenthouse");
        StructureRegistry.registerPiece(OceanMonumentPieces.SimpleRoom.class, "OMSimple");
        StructureRegistry.registerPiece(OceanMonumentPieces.SimpleTopRoom.class, "OMSimpleT");
    }

    public static class CoreRoom extends OceanMonumentPieces.OceanMonumentPiece {
        public CoreRoom() {
        }

        public CoreRoom(Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition, Random random) {
            super(1, direction, pieceDefinition, 2, 2, 2);
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            this.replaceFiller(world, structureBox, 1, 8, 0, 14, 8, 14, BASE);
            int i = 7;
            BlockState blockState = BASE_LIGHT;
            this.fillWithOutline(world, structureBox, 0, i, 0, 0, i, 15, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 15, i, 0, 15, i, 15, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 1, i, 0, 15, i, 0, blockState, blockState, false);
            this.fillWithOutline(world, structureBox, 1, i, 15, 14, i, 15, blockState, blockState, false);

            for (int j = 1; j <= 6; j++) {
                blockState = BASE_LIGHT;
                if (j == 2 || j == 6) {
                    blockState = BASE;
                }

                for (int k = 0; k <= 15; k += 15) {
                    this.fillWithOutline(world, structureBox, k, j, 0, k, j, 1, blockState, blockState, false);
                    this.fillWithOutline(world, structureBox, k, j, 6, k, j, 9, blockState, blockState, false);
                    this.fillWithOutline(world, structureBox, k, j, 14, k, j, 15, blockState, blockState, false);
                }

                this.fillWithOutline(world, structureBox, 1, j, 0, 1, j, 0, blockState, blockState, false);
                this.fillWithOutline(world, structureBox, 6, j, 0, 9, j, 0, blockState, blockState, false);
                this.fillWithOutline(world, structureBox, 14, j, 0, 14, j, 0, blockState, blockState, false);
                this.fillWithOutline(world, structureBox, 1, j, 15, 14, j, 15, blockState, blockState, false);
            }

            this.fillWithOutline(world, structureBox, 6, 3, 6, 9, 6, 9, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(world, structureBox, 7, 4, 7, 8, 5, 8, Blocks.GOLD_BLOCK.defaultState(), Blocks.GOLD_BLOCK.defaultState(), false);

            for (int l = 3; l <= 6; l += 3) {
                for (int m = 6; m <= 9; m += 3) {
                    this.setBlockState(world, LIGHT_SOURCE, m, l, 6, structureBox);
                    this.setBlockState(world, LIGHT_SOURCE, m, l, 9, structureBox);
                }
            }

            this.fillWithOutline(world, structureBox, 5, 1, 6, 5, 2, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 5, 1, 9, 5, 2, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 10, 1, 6, 10, 2, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 10, 1, 9, 10, 2, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 6, 1, 5, 6, 2, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 9, 1, 5, 9, 2, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 6, 1, 10, 6, 2, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 9, 1, 10, 9, 2, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 5, 2, 5, 5, 6, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 5, 2, 10, 5, 6, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 10, 2, 5, 10, 6, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 10, 2, 10, 10, 6, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 5, 7, 1, 5, 7, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 10, 7, 1, 10, 7, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 5, 7, 9, 5, 7, 14, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 10, 7, 9, 10, 7, 14, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 7, 5, 6, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 7, 10, 6, 7, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 9, 7, 5, 14, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 9, 7, 10, 14, 7, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 2, 1, 2, 2, 1, 3, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 3, 1, 2, 3, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 13, 1, 2, 13, 1, 3, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 12, 1, 2, 12, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 2, 1, 12, 2, 1, 13, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 3, 1, 13, 3, 1, 13, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 13, 1, 12, 13, 1, 13, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 12, 1, 13, 12, 1, 13, BASE_LIGHT, BASE_LIGHT, false);
            return true;
        }
    }

    public static class DoubleHeightRoom extends OceanMonumentPieces.OceanMonumentPiece {
        public DoubleHeightRoom() {
        }

        public DoubleHeightRoom(Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition, Random random) {
            super(1, direction, pieceDefinition, 1, 2, 1);
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.pieceDefinition.index / 25 > 0) {
                this.generateFloor(world, structureBox, 0, 0, this.pieceDefinition.hasEntrance[Direction.DOWN.getId()]);
            }

            OceanMonumentPieces.PieceDefinition pieceDefinition = this.pieceDefinition.connections[Direction.UP.getId()];
            if (pieceDefinition.connections[Direction.UP.getId()] == null) {
                this.replaceFiller(world, structureBox, 1, 8, 1, 6, 8, 6, BASE);
            }

            this.fillWithOutline(world, structureBox, 0, 4, 0, 0, 4, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 7, 4, 0, 7, 4, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 4, 0, 6, 4, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 4, 7, 6, 4, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 2, 4, 1, 2, 4, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 4, 2, 1, 4, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 5, 4, 1, 5, 4, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 6, 4, 2, 6, 4, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 2, 4, 5, 2, 4, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 4, 5, 1, 4, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 5, 4, 5, 5, 4, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 6, 4, 5, 6, 4, 5, BASE_LIGHT, BASE_LIGHT, false);
            OceanMonumentPieces.PieceDefinition pieceDefinition2 = this.pieceDefinition;

            for (int i = 1; i <= 5; i += 4) {
                int j = 0;
                if (pieceDefinition2.hasEntrance[Direction.SOUTH.getId()]) {
                    this.fillWithOutline(world, structureBox, 2, i, j, 2, i + 2, j, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 5, i, j, 5, i + 2, j, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 3, i + 2, j, 4, i + 2, j, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.fillWithOutline(world, structureBox, 0, i, j, 7, i + 2, j, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 0, i + 1, j, 7, i + 1, j, BASE, BASE, false);
                }

                int var9 = 7;
                if (pieceDefinition2.hasEntrance[Direction.NORTH.getId()]) {
                    this.fillWithOutline(world, structureBox, 2, i, var9, 2, i + 2, var9, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 5, i, var9, 5, i + 2, var9, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 3, i + 2, var9, 4, i + 2, var9, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.fillWithOutline(world, structureBox, 0, i, var9, 7, i + 2, var9, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 0, i + 1, var9, 7, i + 1, var9, BASE, BASE, false);
                }

                int k = 0;
                if (pieceDefinition2.hasEntrance[Direction.WEST.getId()]) {
                    this.fillWithOutline(world, structureBox, k, i, 2, k, i + 2, 2, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, k, i, 5, k, i + 2, 5, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, k, i + 2, 3, k, i + 2, 4, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.fillWithOutline(world, structureBox, k, i, 0, k, i + 2, 7, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, k, i + 1, 0, k, i + 1, 7, BASE, BASE, false);
                }

                int var10 = 7;
                if (pieceDefinition2.hasEntrance[Direction.EAST.getId()]) {
                    this.fillWithOutline(world, structureBox, var10, i, 2, var10, i + 2, 2, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, var10, i, 5, var10, i + 2, 5, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, var10, i + 2, 3, var10, i + 2, 4, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.fillWithOutline(world, structureBox, var10, i, 0, var10, i + 2, 7, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, var10, i + 1, 0, var10, i + 1, 7, BASE, BASE, false);
                }

                pieceDefinition2 = pieceDefinition;
            }

            return true;
        }
    }

    static class DoubleHeightRoomFitter implements OceanMonumentPieces.RoomFitter {
        private DoubleHeightRoomFitter() {
        }

        @Override
        public boolean fits(OceanMonumentPieces.PieceDefinition pieceDefinition) {
            return pieceDefinition.hasEntrance[Direction.UP.getId()] && !pieceDefinition.connections[Direction.UP.getId()].claimed;
        }

        @Override
        public OceanMonumentPieces.OceanMonumentPiece create(Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition, Random random) {
            OceanMonumentPieces.PieceDefinition pieceDefinition2 = pieceDefinition;
            pieceDefinition2.claimed = true;
            pieceDefinition2.connections[Direction.UP.getId()].claimed = true;
            return new OceanMonumentPieces.DoubleHeightRoom(direction, pieceDefinition2, random);
        }
    }

    public static class DoubleHeightWidthXRoom extends OceanMonumentPieces.OceanMonumentPiece {
        public DoubleHeightWidthXRoom() {
        }

        public DoubleHeightWidthXRoom(Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition, Random random) {
            super(1, direction, pieceDefinition, 2, 2, 1);
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            OceanMonumentPieces.PieceDefinition pieceDefinition = this.pieceDefinition.connections[Direction.EAST.getId()];
            OceanMonumentPieces.PieceDefinition pieceDefinition2 = this.pieceDefinition;
            OceanMonumentPieces.PieceDefinition pieceDefinition3 = pieceDefinition2.connections[Direction.UP.getId()];
            OceanMonumentPieces.PieceDefinition pieceDefinition4 = pieceDefinition.connections[Direction.UP.getId()];
            if (this.pieceDefinition.index / 25 > 0) {
                this.generateFloor(world, structureBox, 8, 0, pieceDefinition.hasEntrance[Direction.DOWN.getId()]);
                this.generateFloor(world, structureBox, 0, 0, pieceDefinition2.hasEntrance[Direction.DOWN.getId()]);
            }

            if (pieceDefinition3.connections[Direction.UP.getId()] == null) {
                this.replaceFiller(world, structureBox, 1, 8, 1, 7, 8, 6, BASE);
            }

            if (pieceDefinition4.connections[Direction.UP.getId()] == null) {
                this.replaceFiller(world, structureBox, 8, 8, 1, 14, 8, 6, BASE);
            }

            for (int i = 1; i <= 7; i++) {
                BlockState blockState = BASE_LIGHT;
                if (i == 2 || i == 6) {
                    blockState = BASE;
                }

                this.fillWithOutline(world, structureBox, 0, i, 0, 0, i, 7, blockState, blockState, false);
                this.fillWithOutline(world, structureBox, 15, i, 0, 15, i, 7, blockState, blockState, false);
                this.fillWithOutline(world, structureBox, 1, i, 0, 15, i, 0, blockState, blockState, false);
                this.fillWithOutline(world, structureBox, 1, i, 7, 14, i, 7, blockState, blockState, false);
            }

            this.fillWithOutline(world, structureBox, 2, 1, 3, 2, 7, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 3, 1, 2, 4, 7, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 3, 1, 5, 4, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 13, 1, 3, 13, 7, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 11, 1, 2, 12, 7, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 11, 1, 5, 12, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 5, 1, 3, 5, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 10, 1, 3, 10, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 5, 7, 2, 10, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 5, 5, 2, 5, 7, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 10, 5, 2, 10, 7, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 5, 5, 5, 5, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 10, 5, 5, 10, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.setBlockState(world, BASE_LIGHT, 6, 6, 2, structureBox);
            this.setBlockState(world, BASE_LIGHT, 9, 6, 2, structureBox);
            this.setBlockState(world, BASE_LIGHT, 6, 6, 5, structureBox);
            this.setBlockState(world, BASE_LIGHT, 9, 6, 5, structureBox);
            this.fillWithOutline(world, structureBox, 5, 4, 3, 6, 4, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 9, 4, 3, 10, 4, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.setBlockState(world, LIGHT_SOURCE, 5, 4, 2, structureBox);
            this.setBlockState(world, LIGHT_SOURCE, 5, 4, 5, structureBox);
            this.setBlockState(world, LIGHT_SOURCE, 10, 4, 2, structureBox);
            this.setBlockState(world, LIGHT_SOURCE, 10, 4, 5, structureBox);
            if (pieceDefinition2.hasEntrance[Direction.SOUTH.getId()]) {
                this.fillWithOutline(world, structureBox, 3, 1, 0, 4, 2, 0, FILLER, FILLER, false);
            }

            if (pieceDefinition2.hasEntrance[Direction.NORTH.getId()]) {
                this.fillWithOutline(world, structureBox, 3, 1, 7, 4, 2, 7, FILLER, FILLER, false);
            }

            if (pieceDefinition2.hasEntrance[Direction.WEST.getId()]) {
                this.fillWithOutline(world, structureBox, 0, 1, 3, 0, 2, 4, FILLER, FILLER, false);
            }

            if (pieceDefinition.hasEntrance[Direction.SOUTH.getId()]) {
                this.fillWithOutline(world, structureBox, 11, 1, 0, 12, 2, 0, FILLER, FILLER, false);
            }

            if (pieceDefinition.hasEntrance[Direction.NORTH.getId()]) {
                this.fillWithOutline(world, structureBox, 11, 1, 7, 12, 2, 7, FILLER, FILLER, false);
            }

            if (pieceDefinition.hasEntrance[Direction.EAST.getId()]) {
                this.fillWithOutline(world, structureBox, 15, 1, 3, 15, 2, 4, FILLER, FILLER, false);
            }

            if (pieceDefinition3.hasEntrance[Direction.SOUTH.getId()]) {
                this.fillWithOutline(world, structureBox, 3, 5, 0, 4, 6, 0, FILLER, FILLER, false);
            }

            if (pieceDefinition3.hasEntrance[Direction.NORTH.getId()]) {
                this.fillWithOutline(world, structureBox, 3, 5, 7, 4, 6, 7, FILLER, FILLER, false);
            }

            if (pieceDefinition3.hasEntrance[Direction.WEST.getId()]) {
                this.fillWithOutline(world, structureBox, 0, 5, 3, 0, 6, 4, FILLER, FILLER, false);
            }

            if (pieceDefinition4.hasEntrance[Direction.SOUTH.getId()]) {
                this.fillWithOutline(world, structureBox, 11, 5, 0, 12, 6, 0, FILLER, FILLER, false);
            }

            if (pieceDefinition4.hasEntrance[Direction.NORTH.getId()]) {
                this.fillWithOutline(world, structureBox, 11, 5, 7, 12, 6, 7, FILLER, FILLER, false);
            }

            if (pieceDefinition4.hasEntrance[Direction.EAST.getId()]) {
                this.fillWithOutline(world, structureBox, 15, 5, 3, 15, 6, 4, FILLER, FILLER, false);
            }

            return true;
        }
    }

    static class DoubleHeightWidthXRoomFitter implements OceanMonumentPieces.RoomFitter {
        private DoubleHeightWidthXRoomFitter() {
        }

        @Override
        public boolean fits(OceanMonumentPieces.PieceDefinition pieceDefinition) {
            if (pieceDefinition.hasEntrance[Direction.EAST.getId()]
                && !pieceDefinition.connections[Direction.EAST.getId()].claimed
                && pieceDefinition.hasEntrance[Direction.UP.getId()]
                && !pieceDefinition.connections[Direction.UP.getId()].claimed) {
                OceanMonumentPieces.PieceDefinition pieceDefinition2 = pieceDefinition.connections[Direction.EAST.getId()];
                return pieceDefinition2.hasEntrance[Direction.UP.getId()] && !pieceDefinition2.connections[Direction.UP.getId()].claimed;
            } else {
                return false;
            }
        }

        @Override
        public OceanMonumentPieces.OceanMonumentPiece create(Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition, Random random) {
            pieceDefinition.claimed = true;
            pieceDefinition.connections[Direction.EAST.getId()].claimed = true;
            pieceDefinition.connections[Direction.UP.getId()].claimed = true;
            pieceDefinition.connections[Direction.EAST.getId()].connections[Direction.UP.getId()].claimed = true;
            return new OceanMonumentPieces.DoubleHeightWidthXRoom(direction, pieceDefinition, random);
        }
    }

    public static class DoubleHeightWidthZRoom extends OceanMonumentPieces.OceanMonumentPiece {
        public DoubleHeightWidthZRoom() {
        }

        public DoubleHeightWidthZRoom(Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition, Random random) {
            super(1, direction, pieceDefinition, 1, 2, 2);
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            OceanMonumentPieces.PieceDefinition pieceDefinition = this.pieceDefinition.connections[Direction.NORTH.getId()];
            OceanMonumentPieces.PieceDefinition pieceDefinition2 = this.pieceDefinition;
            OceanMonumentPieces.PieceDefinition pieceDefinition3 = pieceDefinition.connections[Direction.UP.getId()];
            OceanMonumentPieces.PieceDefinition pieceDefinition4 = pieceDefinition2.connections[Direction.UP.getId()];
            if (this.pieceDefinition.index / 25 > 0) {
                this.generateFloor(world, structureBox, 0, 8, pieceDefinition.hasEntrance[Direction.DOWN.getId()]);
                this.generateFloor(world, structureBox, 0, 0, pieceDefinition2.hasEntrance[Direction.DOWN.getId()]);
            }

            if (pieceDefinition4.connections[Direction.UP.getId()] == null) {
                this.replaceFiller(world, structureBox, 1, 8, 1, 6, 8, 7, BASE);
            }

            if (pieceDefinition3.connections[Direction.UP.getId()] == null) {
                this.replaceFiller(world, structureBox, 1, 8, 8, 6, 8, 14, BASE);
            }

            for (int i = 1; i <= 7; i++) {
                BlockState blockState = BASE_LIGHT;
                if (i == 2 || i == 6) {
                    blockState = BASE;
                }

                this.fillWithOutline(world, structureBox, 0, i, 0, 0, i, 15, blockState, blockState, false);
                this.fillWithOutline(world, structureBox, 7, i, 0, 7, i, 15, blockState, blockState, false);
                this.fillWithOutline(world, structureBox, 1, i, 0, 6, i, 0, blockState, blockState, false);
                this.fillWithOutline(world, structureBox, 1, i, 15, 6, i, 15, blockState, blockState, false);
            }

            for (int j = 1; j <= 7; j++) {
                BlockState blockState2 = BASE_DARK;
                if (j == 2 || j == 6) {
                    blockState2 = LIGHT_SOURCE;
                }

                this.fillWithOutline(world, structureBox, 3, j, 7, 4, j, 8, blockState2, blockState2, false);
            }

            if (pieceDefinition2.hasEntrance[Direction.SOUTH.getId()]) {
                this.fillWithOutline(world, structureBox, 3, 1, 0, 4, 2, 0, FILLER, FILLER, false);
            }

            if (pieceDefinition2.hasEntrance[Direction.EAST.getId()]) {
                this.fillWithOutline(world, structureBox, 7, 1, 3, 7, 2, 4, FILLER, FILLER, false);
            }

            if (pieceDefinition2.hasEntrance[Direction.WEST.getId()]) {
                this.fillWithOutline(world, structureBox, 0, 1, 3, 0, 2, 4, FILLER, FILLER, false);
            }

            if (pieceDefinition.hasEntrance[Direction.NORTH.getId()]) {
                this.fillWithOutline(world, structureBox, 3, 1, 15, 4, 2, 15, FILLER, FILLER, false);
            }

            if (pieceDefinition.hasEntrance[Direction.WEST.getId()]) {
                this.fillWithOutline(world, structureBox, 0, 1, 11, 0, 2, 12, FILLER, FILLER, false);
            }

            if (pieceDefinition.hasEntrance[Direction.EAST.getId()]) {
                this.fillWithOutline(world, structureBox, 7, 1, 11, 7, 2, 12, FILLER, FILLER, false);
            }

            if (pieceDefinition4.hasEntrance[Direction.SOUTH.getId()]) {
                this.fillWithOutline(world, structureBox, 3, 5, 0, 4, 6, 0, FILLER, FILLER, false);
            }

            if (pieceDefinition4.hasEntrance[Direction.EAST.getId()]) {
                this.fillWithOutline(world, structureBox, 7, 5, 3, 7, 6, 4, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 5, 4, 2, 6, 4, 5, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 6, 1, 2, 6, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 6, 1, 5, 6, 3, 5, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (pieceDefinition4.hasEntrance[Direction.WEST.getId()]) {
                this.fillWithOutline(world, structureBox, 0, 5, 3, 0, 6, 4, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 1, 4, 2, 2, 4, 5, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 1, 1, 2, 1, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 1, 1, 5, 1, 3, 5, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (pieceDefinition3.hasEntrance[Direction.NORTH.getId()]) {
                this.fillWithOutline(world, structureBox, 3, 5, 15, 4, 6, 15, FILLER, FILLER, false);
            }

            if (pieceDefinition3.hasEntrance[Direction.WEST.getId()]) {
                this.fillWithOutline(world, structureBox, 0, 5, 11, 0, 6, 12, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 1, 4, 10, 2, 4, 13, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 1, 1, 10, 1, 3, 10, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 1, 1, 13, 1, 3, 13, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (pieceDefinition3.hasEntrance[Direction.EAST.getId()]) {
                this.fillWithOutline(world, structureBox, 7, 5, 11, 7, 6, 12, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 5, 4, 10, 6, 4, 13, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 6, 1, 10, 6, 3, 10, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 6, 1, 13, 6, 3, 13, BASE_LIGHT, BASE_LIGHT, false);
            }

            return true;
        }
    }

    static class DoubleHeightWidthZRoomFitter implements OceanMonumentPieces.RoomFitter {
        private DoubleHeightWidthZRoomFitter() {
        }

        @Override
        public boolean fits(OceanMonumentPieces.PieceDefinition pieceDefinition) {
            if (pieceDefinition.hasEntrance[Direction.NORTH.getId()]
                && !pieceDefinition.connections[Direction.NORTH.getId()].claimed
                && pieceDefinition.hasEntrance[Direction.UP.getId()]
                && !pieceDefinition.connections[Direction.UP.getId()].claimed) {
                OceanMonumentPieces.PieceDefinition pieceDefinition2 = pieceDefinition.connections[Direction.NORTH.getId()];
                return pieceDefinition2.hasEntrance[Direction.UP.getId()] && !pieceDefinition2.connections[Direction.UP.getId()].claimed;
            } else {
                return false;
            }
        }

        @Override
        public OceanMonumentPieces.OceanMonumentPiece create(Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition, Random random) {
            pieceDefinition.claimed = true;
            pieceDefinition.connections[Direction.NORTH.getId()].claimed = true;
            pieceDefinition.connections[Direction.UP.getId()].claimed = true;
            pieceDefinition.connections[Direction.NORTH.getId()].connections[Direction.UP.getId()].claimed = true;
            return new OceanMonumentPieces.DoubleHeightWidthZRoom(direction, pieceDefinition, random);
        }
    }

    public static class DoubleWidthXRoom extends OceanMonumentPieces.OceanMonumentPiece {
        public DoubleWidthXRoom() {
        }

        public DoubleWidthXRoom(Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition, Random random) {
            super(1, direction, pieceDefinition, 2, 1, 1);
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            OceanMonumentPieces.PieceDefinition pieceDefinition = this.pieceDefinition.connections[Direction.EAST.getId()];
            OceanMonumentPieces.PieceDefinition pieceDefinition2 = this.pieceDefinition;
            if (this.pieceDefinition.index / 25 > 0) {
                this.generateFloor(world, structureBox, 8, 0, pieceDefinition.hasEntrance[Direction.DOWN.getId()]);
                this.generateFloor(world, structureBox, 0, 0, pieceDefinition2.hasEntrance[Direction.DOWN.getId()]);
            }

            if (pieceDefinition2.connections[Direction.UP.getId()] == null) {
                this.replaceFiller(world, structureBox, 1, 4, 1, 7, 4, 6, BASE);
            }

            if (pieceDefinition.connections[Direction.UP.getId()] == null) {
                this.replaceFiller(world, structureBox, 8, 4, 1, 14, 4, 6, BASE);
            }

            this.fillWithOutline(world, structureBox, 0, 3, 0, 0, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 15, 3, 0, 15, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 3, 0, 15, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 3, 7, 14, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 0, 2, 7, BASE, BASE, false);
            this.fillWithOutline(world, structureBox, 15, 2, 0, 15, 2, 7, BASE, BASE, false);
            this.fillWithOutline(world, structureBox, 1, 2, 0, 15, 2, 0, BASE, BASE, false);
            this.fillWithOutline(world, structureBox, 1, 2, 7, 14, 2, 7, BASE, BASE, false);
            this.fillWithOutline(world, structureBox, 0, 1, 0, 0, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 15, 1, 0, 15, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 1, 0, 15, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 1, 7, 14, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 5, 1, 0, 10, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 6, 2, 0, 9, 2, 3, BASE, BASE, false);
            this.fillWithOutline(world, structureBox, 5, 3, 0, 10, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.setBlockState(world, LIGHT_SOURCE, 6, 2, 3, structureBox);
            this.setBlockState(world, LIGHT_SOURCE, 9, 2, 3, structureBox);
            if (pieceDefinition2.hasEntrance[Direction.SOUTH.getId()]) {
                this.fillWithOutline(world, structureBox, 3, 1, 0, 4, 2, 0, FILLER, FILLER, false);
            }

            if (pieceDefinition2.hasEntrance[Direction.NORTH.getId()]) {
                this.fillWithOutline(world, structureBox, 3, 1, 7, 4, 2, 7, FILLER, FILLER, false);
            }

            if (pieceDefinition2.hasEntrance[Direction.WEST.getId()]) {
                this.fillWithOutline(world, structureBox, 0, 1, 3, 0, 2, 4, FILLER, FILLER, false);
            }

            if (pieceDefinition.hasEntrance[Direction.SOUTH.getId()]) {
                this.fillWithOutline(world, structureBox, 11, 1, 0, 12, 2, 0, FILLER, FILLER, false);
            }

            if (pieceDefinition.hasEntrance[Direction.NORTH.getId()]) {
                this.fillWithOutline(world, structureBox, 11, 1, 7, 12, 2, 7, FILLER, FILLER, false);
            }

            if (pieceDefinition.hasEntrance[Direction.EAST.getId()]) {
                this.fillWithOutline(world, structureBox, 15, 1, 3, 15, 2, 4, FILLER, FILLER, false);
            }

            return true;
        }
    }

    static class DoubleWidthXRoomFitter implements OceanMonumentPieces.RoomFitter {
        private DoubleWidthXRoomFitter() {
        }

        @Override
        public boolean fits(OceanMonumentPieces.PieceDefinition pieceDefinition) {
            return pieceDefinition.hasEntrance[Direction.EAST.getId()] && !pieceDefinition.connections[Direction.EAST.getId()].claimed;
        }

        @Override
        public OceanMonumentPieces.OceanMonumentPiece create(Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition, Random random) {
            OceanMonumentPieces.PieceDefinition pieceDefinition2 = pieceDefinition;
            pieceDefinition2.claimed = true;
            pieceDefinition2.connections[Direction.EAST.getId()].claimed = true;
            return new OceanMonumentPieces.DoubleWidthXRoom(direction, pieceDefinition2, random);
        }
    }

    public static class DoubleWidthZRoom extends OceanMonumentPieces.OceanMonumentPiece {
        public DoubleWidthZRoom() {
        }

        public DoubleWidthZRoom(Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition, Random random) {
            super(1, direction, pieceDefinition, 1, 1, 2);
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            OceanMonumentPieces.PieceDefinition pieceDefinition = this.pieceDefinition.connections[Direction.NORTH.getId()];
            OceanMonumentPieces.PieceDefinition pieceDefinition2 = this.pieceDefinition;
            if (this.pieceDefinition.index / 25 > 0) {
                this.generateFloor(world, structureBox, 0, 8, pieceDefinition.hasEntrance[Direction.DOWN.getId()]);
                this.generateFloor(world, structureBox, 0, 0, pieceDefinition2.hasEntrance[Direction.DOWN.getId()]);
            }

            if (pieceDefinition2.connections[Direction.UP.getId()] == null) {
                this.replaceFiller(world, structureBox, 1, 4, 1, 6, 4, 7, BASE);
            }

            if (pieceDefinition.connections[Direction.UP.getId()] == null) {
                this.replaceFiller(world, structureBox, 1, 4, 8, 6, 4, 14, BASE);
            }

            this.fillWithOutline(world, structureBox, 0, 3, 0, 0, 3, 15, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 7, 3, 0, 7, 3, 15, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 3, 0, 7, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 3, 15, 6, 3, 15, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 0, 2, 15, BASE, BASE, false);
            this.fillWithOutline(world, structureBox, 7, 2, 0, 7, 2, 15, BASE, BASE, false);
            this.fillWithOutline(world, structureBox, 1, 2, 0, 7, 2, 0, BASE, BASE, false);
            this.fillWithOutline(world, structureBox, 1, 2, 15, 6, 2, 15, BASE, BASE, false);
            this.fillWithOutline(world, structureBox, 0, 1, 0, 0, 1, 15, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 7, 1, 0, 7, 1, 15, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 1, 0, 7, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 1, 15, 6, 1, 15, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 1, 1, 1, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 6, 1, 1, 6, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 3, 1, 1, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 6, 3, 1, 6, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 1, 13, 1, 1, 14, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 6, 1, 13, 6, 1, 14, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 3, 13, 1, 3, 14, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 6, 3, 13, 6, 3, 14, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 2, 1, 6, 2, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 5, 1, 6, 5, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 2, 1, 9, 2, 3, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 5, 1, 9, 5, 3, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 3, 2, 6, 4, 2, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 3, 2, 9, 4, 2, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 2, 2, 7, 2, 2, 8, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 5, 2, 7, 5, 2, 8, BASE_LIGHT, BASE_LIGHT, false);
            this.setBlockState(world, LIGHT_SOURCE, 2, 2, 5, structureBox);
            this.setBlockState(world, LIGHT_SOURCE, 5, 2, 5, structureBox);
            this.setBlockState(world, LIGHT_SOURCE, 2, 2, 10, structureBox);
            this.setBlockState(world, LIGHT_SOURCE, 5, 2, 10, structureBox);
            this.setBlockState(world, BASE_LIGHT, 2, 3, 5, structureBox);
            this.setBlockState(world, BASE_LIGHT, 5, 3, 5, structureBox);
            this.setBlockState(world, BASE_LIGHT, 2, 3, 10, structureBox);
            this.setBlockState(world, BASE_LIGHT, 5, 3, 10, structureBox);
            if (pieceDefinition2.hasEntrance[Direction.SOUTH.getId()]) {
                this.fillWithOutline(world, structureBox, 3, 1, 0, 4, 2, 0, FILLER, FILLER, false);
            }

            if (pieceDefinition2.hasEntrance[Direction.EAST.getId()]) {
                this.fillWithOutline(world, structureBox, 7, 1, 3, 7, 2, 4, FILLER, FILLER, false);
            }

            if (pieceDefinition2.hasEntrance[Direction.WEST.getId()]) {
                this.fillWithOutline(world, structureBox, 0, 1, 3, 0, 2, 4, FILLER, FILLER, false);
            }

            if (pieceDefinition.hasEntrance[Direction.NORTH.getId()]) {
                this.fillWithOutline(world, structureBox, 3, 1, 15, 4, 2, 15, FILLER, FILLER, false);
            }

            if (pieceDefinition.hasEntrance[Direction.WEST.getId()]) {
                this.fillWithOutline(world, structureBox, 0, 1, 11, 0, 2, 12, FILLER, FILLER, false);
            }

            if (pieceDefinition.hasEntrance[Direction.EAST.getId()]) {
                this.fillWithOutline(world, structureBox, 7, 1, 11, 7, 2, 12, FILLER, FILLER, false);
            }

            return true;
        }
    }

    static class DoubleWidthZRoomFitter implements OceanMonumentPieces.RoomFitter {
        private DoubleWidthZRoomFitter() {
        }

        @Override
        public boolean fits(OceanMonumentPieces.PieceDefinition pieceDefinition) {
            return pieceDefinition.hasEntrance[Direction.NORTH.getId()] && !pieceDefinition.connections[Direction.NORTH.getId()].claimed;
        }

        @Override
        public OceanMonumentPieces.OceanMonumentPiece create(Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition, Random random) {
            OceanMonumentPieces.PieceDefinition pieceDefinition2 = pieceDefinition;
            if (!pieceDefinition.hasEntrance[Direction.NORTH.getId()] || pieceDefinition.connections[Direction.NORTH.getId()].claimed) {
                pieceDefinition2 = pieceDefinition.connections[Direction.SOUTH.getId()];
            }

            pieceDefinition2.claimed = true;
            pieceDefinition2.connections[Direction.NORTH.getId()].claimed = true;
            return new OceanMonumentPieces.DoubleWidthZRoom(direction, pieceDefinition2, random);
        }
    }

    public static class MonumentEntry extends OceanMonumentPieces.OceanMonumentPiece {
        public MonumentEntry() {
        }

        public MonumentEntry(Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition) {
            super(1, direction, pieceDefinition, 1, 1, 1);
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            this.fillWithOutline(world, structureBox, 0, 3, 0, 2, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 5, 3, 0, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 1, 2, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 6, 2, 0, 7, 2, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 0, 1, 0, 0, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 7, 1, 0, 7, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 0, 1, 7, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 1, 0, 2, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 5, 1, 0, 6, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            if (this.pieceDefinition.hasEntrance[Direction.NORTH.getId()]) {
                this.fillWithOutline(world, structureBox, 3, 1, 7, 4, 2, 7, FILLER, FILLER, false);
            }

            if (this.pieceDefinition.hasEntrance[Direction.WEST.getId()]) {
                this.fillWithOutline(world, structureBox, 0, 1, 3, 1, 2, 4, FILLER, FILLER, false);
            }

            if (this.pieceDefinition.hasEntrance[Direction.EAST.getId()]) {
                this.fillWithOutline(world, structureBox, 6, 1, 3, 7, 2, 4, FILLER, FILLER, false);
            }

            return true;
        }
    }

    public static class OceanMonument extends OceanMonumentPieces.OceanMonumentPiece {
        private OceanMonumentPieces.PieceDefinition source;
        private OceanMonumentPieces.PieceDefinition core;
        private List<OceanMonumentPieces.OceanMonumentPiece> children = Lists.newArrayList();

        public OceanMonument() {
        }

        public OceanMonument(Random random, int i, int j, Direction direction) {
            super(0);
            this.facing = direction;
            switch (this.facing) {
                case NORTH:
                case SOUTH:
                    this.bounds = new StructureBox(i, 39, j, i + 58 - 1, 61, j + 58 - 1);
                    break;
                default:
                    this.bounds = new StructureBox(i, 39, j, i + 58 - 1, 61, j + 58 - 1);
            }

            List<OceanMonumentPieces.PieceDefinition> list = this.createPieceLayout(random);
            this.source.claimed = true;
            this.children.add(new OceanMonumentPieces.MonumentEntry(this.facing, this.source));
            this.children.add(new OceanMonumentPieces.CoreRoom(this.facing, this.core, random));
            List<OceanMonumentPieces.RoomFitter> list2 = Lists.newArrayList();
            list2.add(new OceanMonumentPieces.DoubleHeightWidthXRoomFitter());
            list2.add(new OceanMonumentPieces.DoubleHeightWidthZRoomFitter());
            list2.add(new OceanMonumentPieces.DoubleWidthZRoomFitter());
            list2.add(new OceanMonumentPieces.DoubleWidthXRoomFitter());
            list2.add(new OceanMonumentPieces.DoubleHeightRoomFitter());
            list2.add(new OceanMonumentPieces.SimpleTopRoomFitter());
            list2.add(new OceanMonumentPieces.SimpleRoomFitter());

            for (OceanMonumentPieces.PieceDefinition pieceDefinition : list) {
                if (!pieceDefinition.claimed && !pieceDefinition.isSpecial()) {
                    for (OceanMonumentPieces.RoomFitter roomFitter : list2) {
                        if (roomFitter.fits(pieceDefinition)) {
                            this.children.add(roomFitter.create(this.facing, pieceDefinition, random));
                            break;
                        }
                    }
                }
            }

            int k = this.bounds.minY;
            int l = this.transformX(9, 22);
            int m = this.transformZ(9, 22);

            for (OceanMonumentPieces.OceanMonumentPiece oceanMonumentPiece : this.children) {
                oceanMonumentPiece.getBounds().move(l, k, m);
            }

            StructureBox structureBox = StructureBox.of(
                this.transformX(1, 1), this.transformY(1), this.transformZ(1, 1), this.transformX(23, 21), this.transformY(8), this.transformZ(23, 21)
            );
            StructureBox structureBox2 = StructureBox.of(
                this.transformX(34, 1), this.transformY(1), this.transformZ(34, 1), this.transformX(56, 21), this.transformY(8), this.transformZ(56, 21)
            );
            StructureBox structureBox3 = StructureBox.of(
                this.transformX(22, 22), this.transformY(13), this.transformZ(22, 22), this.transformX(35, 35), this.transformY(17), this.transformZ(35, 35)
            );
            int n = random.nextInt();
            this.children.add(new OceanMonumentPieces.WingRoom(this.facing, structureBox, n++));
            this.children.add(new OceanMonumentPieces.WingRoom(this.facing, structureBox2, n++));
            this.children.add(new OceanMonumentPieces.Penthouse(this.facing, structureBox3));
        }

        private List<OceanMonumentPieces.PieceDefinition> createPieceLayout(Random random) {
            OceanMonumentPieces.PieceDefinition[] pieceDefinitions = new OceanMonumentPieces.PieceDefinition[75];

            for (int i = 0; i < 5; i++) {
                for (int j = 0; j < 4; j++) {
                    int k = 0;
                    int l = getPieceIndex(i, k, j);
                    pieceDefinitions[l] = new OceanMonumentPieces.PieceDefinition(l);
                }
            }

            for (int m = 0; m < 5; m++) {
                for (int n = 0; n < 4; n++) {
                    int o = 1;
                    int p = getPieceIndex(m, o, n);
                    pieceDefinitions[p] = new OceanMonumentPieces.PieceDefinition(p);
                }
            }

            for (int q = 1; q < 4; q++) {
                for (int r = 0; r < 2; r++) {
                    int s = 2;
                    int t = getPieceIndex(q, s, r);
                    pieceDefinitions[t] = new OceanMonumentPieces.PieceDefinition(t);
                }
            }

            this.source = pieceDefinitions[SOURCE_INDEX];

            for (int u = 0; u < 5; u++) {
                for (int v = 0; v < 5; v++) {
                    for (int w = 0; w < 3; w++) {
                        int x = getPieceIndex(u, w, v);
                        if (pieceDefinitions[x] != null) {
                            for (Direction direction : Direction.values()) {
                                int ab = u + direction.getOffsetX();
                                int bb = w + direction.getOffsetY();
                                int cb = v + direction.getOffsetZ();
                                if (ab >= 0 && ab < 5 && cb >= 0 && cb < 5 && bb >= 0 && bb < 3) {
                                    int db = getPieceIndex(ab, bb, cb);
                                    if (pieceDefinitions[db] != null) {
                                        if (cb != v) {
                                            pieceDefinitions[x].updateConnection(direction.getOpposite(), pieceDefinitions[db]);
                                        } else {
                                            pieceDefinitions[x].updateConnection(direction, pieceDefinitions[db]);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            OceanMonumentPieces.PieceDefinition pieceDefinition;
            pieceDefinitions[TOP_CONNECT_INDEX].updateConnection(Direction.UP, pieceDefinition = new OceanMonumentPieces.PieceDefinition(1003));
            OceanMonumentPieces.PieceDefinition pieceDefinition2;
            pieceDefinitions[LEFT_CONNECT_INDEX].updateConnection(Direction.SOUTH, pieceDefinition2 = new OceanMonumentPieces.PieceDefinition(1001));
            OceanMonumentPieces.PieceDefinition pieceDefinition3;
            pieceDefinitions[RIGHT_CONNECT_INDEX].updateConnection(Direction.SOUTH, pieceDefinition3 = new OceanMonumentPieces.PieceDefinition(1002));
            pieceDefinition.claimed = true;
            pieceDefinition2.claimed = true;
            pieceDefinition3.claimed = true;
            this.source.source = true;
            this.core = pieceDefinitions[getPieceIndex(random.nextInt(4), 0, 2)];
            this.core.claimed = true;
            this.core.connections[Direction.EAST.getId()].claimed = true;
            this.core.connections[Direction.NORTH.getId()].claimed = true;
            this.core.connections[Direction.EAST.getId()].connections[Direction.NORTH.getId()].claimed = true;
            this.core.connections[Direction.UP.getId()].claimed = true;
            this.core.connections[Direction.EAST.getId()].connections[Direction.UP.getId()].claimed = true;
            this.core.connections[Direction.NORTH.getId()].connections[Direction.UP.getId()].claimed = true;
            this.core.connections[Direction.EAST.getId()].connections[Direction.NORTH.getId()].connections[Direction.UP.getId()].claimed = true;
            List<OceanMonumentPieces.PieceDefinition> list = Lists.newArrayList();

            for (OceanMonumentPieces.PieceDefinition pieceDefinition4 : pieceDefinitions) {
                if (pieceDefinition4 != null) {
                    pieceDefinition4.updateEntrances();
                    list.add(pieceDefinition4);
                }
            }

            pieceDefinition.updateEntrances();
            Collections.shuffle(list, random);
            int gb = 1;

            for (OceanMonumentPieces.PieceDefinition pieceDefinition5 : list) {
                int hb = 0;
                int ib = 0;

                while (hb < 2 && ib < 5) {
                    ib++;
                    int jb = random.nextInt(6);
                    if (pieceDefinition5.hasEntrance[jb]) {
                        int kb = Direction.byId(jb).getOpposite().getId();
                        pieceDefinition5.hasEntrance[jb] = false;
                        pieceDefinition5.connections[jb].hasEntrance[kb] = false;
                        if (pieceDefinition5.findSource(gb++) && pieceDefinition5.connections[jb].findSource(gb++)) {
                            hb++;
                        } else {
                            pieceDefinition5.hasEntrance[jb] = true;
                            pieceDefinition5.connections[jb].hasEntrance[kb] = true;
                        }
                    }
                }
            }

            list.add(pieceDefinition);
            list.add(pieceDefinition2);
            list.add(pieceDefinition3);
            return list;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            this.generateWing(false, 0, world, random, structureBox);
            this.generateWing(true, 33, world, random, structureBox);
            this.generateEntranceArch(world, random, structureBox);
            this.generateEntranceWall(world, random, structureBox);
            this.generateRoof(world, random, structureBox);
            this.generateLowerWall(world, random, structureBox);
            this.generateMiddleWall(world, random, structureBox);
            this.generateUpperWall(world, random, structureBox);

            for (int i = 0; i < 7; i++) {
                int j = 0;

                while (j < 7) {
                    if (j == 0 && i == 3) {
                        j = 6;
                    }

                    int k = i * 9;
                    int l = j * 9;

                    for (int m = 0; m < 4; m++) {
                        for (int n = 0; n < 4; n++) {
                            this.setBlockState(world, BASE_LIGHT, k + m, 0, l + n, structureBox);
                            this.fillColumnDown(world, BASE_LIGHT, k + m, -1, l + n, structureBox);
                        }
                    }

                    if (i != 0 && i != 6) {
                        j += 6;
                    } else {
                        j++;
                    }
                }
            }

            for (int o = 0; o < 5; o++) {
                this.fillWithOutline(world, structureBox, -1 - o, 0 + o * 2, -1 - o, -1 - o, 23, 58 + o, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 58 + o, 0 + o * 2, -1 - o, 58 + o, 23, 58 + o, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 0 - o, 0 + o * 2, -1 - o, 57 + o, 23, -1 - o, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 0 - o, 0 + o * 2, 58 + o, 57 + o, 23, 58 + o, FILLER, FILLER, false);
            }

            for (OceanMonumentPieces.OceanMonumentPiece oceanMonumentPiece : this.children) {
                if (oceanMonumentPiece.getBounds().intersects(structureBox)) {
                    oceanMonumentPiece.postProcess(world, random, structureBox);
                }
            }

            return true;
        }

        private void generateWing(boolean bl, int i, World world, Random random, StructureBox structureBox) {
            int j = 24;
            if (this.intersects(structureBox, i, 0, i + 23, 20)) {
                this.fillWithOutline(world, structureBox, i + 0, 0, 0, i + 24, 0, 20, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, i + 0, 1, 0, i + 24, 10, 20, FILLER, FILLER, false);

                for (int k = 0; k < 4; k++) {
                    this.fillWithOutline(world, structureBox, i + k, k + 1, k, i + k, k + 1, 20, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, i + k + 7, k + 5, k + 7, i + k + 7, k + 5, 20, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, i + 17 - k, k + 5, k + 7, i + 17 - k, k + 5, 20, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, i + 24 - k, k + 1, k, i + 24 - k, k + 1, 20, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, i + k + 1, k + 1, k, i + 23 - k, k + 1, k, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, i + k + 8, k + 5, k + 7, i + 16 - k, k + 5, k + 7, BASE_LIGHT, BASE_LIGHT, false);
                }

                this.fillWithOutline(world, structureBox, i + 4, 4, 4, i + 6, 4, 20, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, i + 7, 4, 4, i + 17, 4, 6, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, i + 18, 4, 4, i + 20, 4, 20, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, i + 11, 8, 11, i + 13, 8, 20, BASE, BASE, false);
                this.setBlockState(world, BASE_DECO, i + 12, 9, 12, structureBox);
                this.setBlockState(world, BASE_DECO, i + 12, 9, 15, structureBox);
                this.setBlockState(world, BASE_DECO, i + 12, 9, 18, structureBox);
                int l = bl ? i + 19 : i + 5;
                int m = bl ? i + 5 : i + 19;

                for (int n = 20; n >= 5; n -= 3) {
                    this.setBlockState(world, BASE_DECO, l, 5, n, structureBox);
                }

                for (int o = 19; o >= 7; o -= 3) {
                    this.setBlockState(world, BASE_DECO, m, 5, o, structureBox);
                }

                for (int p = 0; p < 4; p++) {
                    int q = bl ? i + (24 - (17 - p * 3)) : i + 17 - p * 3;
                    this.setBlockState(world, BASE_DECO, q, 5, 5, structureBox);
                }

                this.setBlockState(world, BASE_DECO, m, 5, 5, structureBox);
                this.fillWithOutline(world, structureBox, i + 11, 1, 12, i + 13, 7, 12, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, i + 12, 1, 11, i + 12, 7, 13, BASE, BASE, false);
            }
        }

        private void generateEntranceArch(World world, Random random, StructureBox structureBox) {
            if (this.intersects(structureBox, 22, 5, 35, 17)) {
                this.fillWithOutline(world, structureBox, 25, 0, 0, 32, 8, 20, FILLER, FILLER, false);

                for (int i = 0; i < 4; i++) {
                    this.fillWithOutline(world, structureBox, 24, 2, 5 + i * 4, 24, 4, 5 + i * 4, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 22, 4, 5 + i * 4, 23, 4, 5 + i * 4, BASE_LIGHT, BASE_LIGHT, false);
                    this.setBlockState(world, BASE_LIGHT, 25, 5, 5 + i * 4, structureBox);
                    this.setBlockState(world, BASE_LIGHT, 26, 6, 5 + i * 4, structureBox);
                    this.setBlockState(world, LIGHT_SOURCE, 26, 5, 5 + i * 4, structureBox);
                    this.fillWithOutline(world, structureBox, 33, 2, 5 + i * 4, 33, 4, 5 + i * 4, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 34, 4, 5 + i * 4, 35, 4, 5 + i * 4, BASE_LIGHT, BASE_LIGHT, false);
                    this.setBlockState(world, BASE_LIGHT, 32, 5, 5 + i * 4, structureBox);
                    this.setBlockState(world, BASE_LIGHT, 31, 6, 5 + i * 4, structureBox);
                    this.setBlockState(world, LIGHT_SOURCE, 31, 5, 5 + i * 4, structureBox);
                    this.fillWithOutline(world, structureBox, 27, 6, 5 + i * 4, 30, 6, 5 + i * 4, BASE, BASE, false);
                }
            }
        }

        private void generateEntranceWall(World world, Random random, StructureBox structureBox) {
            if (this.intersects(structureBox, 15, 20, 42, 21)) {
                this.fillWithOutline(world, structureBox, 15, 0, 21, 42, 0, 21, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 26, 1, 21, 31, 3, 21, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 21, 12, 21, 36, 12, 21, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 17, 11, 21, 40, 11, 21, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 16, 10, 21, 41, 10, 21, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 15, 7, 21, 42, 9, 21, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 16, 6, 21, 41, 6, 21, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 17, 5, 21, 40, 5, 21, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 21, 4, 21, 36, 4, 21, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 22, 3, 21, 26, 3, 21, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 31, 3, 21, 35, 3, 21, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 23, 2, 21, 25, 2, 21, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 32, 2, 21, 34, 2, 21, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 28, 4, 20, 29, 4, 21, BASE_LIGHT, BASE_LIGHT, false);
                this.setBlockState(world, BASE_LIGHT, 27, 3, 21, structureBox);
                this.setBlockState(world, BASE_LIGHT, 30, 3, 21, structureBox);
                this.setBlockState(world, BASE_LIGHT, 26, 2, 21, structureBox);
                this.setBlockState(world, BASE_LIGHT, 31, 2, 21, structureBox);
                this.setBlockState(world, BASE_LIGHT, 25, 1, 21, structureBox);
                this.setBlockState(world, BASE_LIGHT, 32, 1, 21, structureBox);

                for (int i = 0; i < 7; i++) {
                    this.setBlockState(world, BASE_DARK, 28 - i, 6 + i, 21, structureBox);
                    this.setBlockState(world, BASE_DARK, 29 + i, 6 + i, 21, structureBox);
                }

                for (int j = 0; j < 4; j++) {
                    this.setBlockState(world, BASE_DARK, 28 - j, 9 + j, 21, structureBox);
                    this.setBlockState(world, BASE_DARK, 29 + j, 9 + j, 21, structureBox);
                }

                this.setBlockState(world, BASE_DARK, 28, 12, 21, structureBox);
                this.setBlockState(world, BASE_DARK, 29, 12, 21, structureBox);

                for (int k = 0; k < 3; k++) {
                    this.setBlockState(world, BASE_DARK, 22 - k * 2, 8, 21, structureBox);
                    this.setBlockState(world, BASE_DARK, 22 - k * 2, 9, 21, structureBox);
                    this.setBlockState(world, BASE_DARK, 35 + k * 2, 8, 21, structureBox);
                    this.setBlockState(world, BASE_DARK, 35 + k * 2, 9, 21, structureBox);
                }

                this.fillWithOutline(world, structureBox, 15, 13, 21, 42, 15, 21, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 15, 1, 21, 15, 6, 21, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 16, 1, 21, 16, 5, 21, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 17, 1, 21, 20, 4, 21, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 21, 1, 21, 21, 3, 21, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 22, 1, 21, 22, 2, 21, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 23, 1, 21, 24, 1, 21, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 42, 1, 21, 42, 6, 21, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 41, 1, 21, 41, 5, 21, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 37, 1, 21, 40, 4, 21, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 36, 1, 21, 36, 3, 21, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 35, 1, 21, 35, 2, 21, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 33, 1, 21, 34, 1, 21, FILLER, FILLER, false);
            }
        }

        private void generateRoof(World world, Random random, StructureBox structureBox) {
            if (this.intersects(structureBox, 21, 21, 36, 36)) {
                this.fillWithOutline(world, structureBox, 21, 0, 22, 36, 0, 36, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 21, 1, 22, 36, 23, 36, FILLER, FILLER, false);

                for (int i = 0; i < 4; i++) {
                    this.fillWithOutline(world, structureBox, 21 + i, 13 + i, 21 + i, 36 - i, 13 + i, 21 + i, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 21 + i, 13 + i, 36 - i, 36 - i, 13 + i, 36 - i, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 21 + i, 13 + i, 22 + i, 21 + i, 13 + i, 35 - i, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 36 - i, 13 + i, 22 + i, 36 - i, 13 + i, 35 - i, BASE_LIGHT, BASE_LIGHT, false);
                }

                this.fillWithOutline(world, structureBox, 25, 16, 25, 32, 16, 32, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 25, 17, 25, 25, 19, 25, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 32, 17, 25, 32, 19, 25, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 25, 17, 32, 25, 19, 32, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 32, 17, 32, 32, 19, 32, BASE_LIGHT, BASE_LIGHT, false);
                this.setBlockState(world, BASE_LIGHT, 26, 20, 26, structureBox);
                this.setBlockState(world, BASE_LIGHT, 27, 21, 27, structureBox);
                this.setBlockState(world, LIGHT_SOURCE, 27, 20, 27, structureBox);
                this.setBlockState(world, BASE_LIGHT, 26, 20, 31, structureBox);
                this.setBlockState(world, BASE_LIGHT, 27, 21, 30, structureBox);
                this.setBlockState(world, LIGHT_SOURCE, 27, 20, 30, structureBox);
                this.setBlockState(world, BASE_LIGHT, 31, 20, 31, structureBox);
                this.setBlockState(world, BASE_LIGHT, 30, 21, 30, structureBox);
                this.setBlockState(world, LIGHT_SOURCE, 30, 20, 30, structureBox);
                this.setBlockState(world, BASE_LIGHT, 31, 20, 26, structureBox);
                this.setBlockState(world, BASE_LIGHT, 30, 21, 27, structureBox);
                this.setBlockState(world, LIGHT_SOURCE, 30, 20, 27, structureBox);
                this.fillWithOutline(world, structureBox, 28, 21, 27, 29, 21, 27, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 27, 21, 28, 27, 21, 29, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 28, 21, 30, 29, 21, 30, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 30, 21, 28, 30, 21, 29, BASE, BASE, false);
            }
        }

        private void generateLowerWall(World world, Random random, StructureBox structureBox) {
            if (this.intersects(structureBox, 0, 21, 6, 58)) {
                this.fillWithOutline(world, structureBox, 0, 0, 21, 6, 0, 57, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 0, 1, 21, 6, 7, 57, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 4, 4, 21, 6, 4, 53, BASE, BASE, false);

                for (int i = 0; i < 4; i++) {
                    this.fillWithOutline(world, structureBox, i, i + 1, 21, i, i + 1, 57 - i, BASE_LIGHT, BASE_LIGHT, false);
                }

                for (int j = 23; j < 53; j += 3) {
                    this.setBlockState(world, BASE_DECO, 5, 5, j, structureBox);
                }

                this.setBlockState(world, BASE_DECO, 5, 5, 52, structureBox);

                for (int k = 0; k < 4; k++) {
                    this.fillWithOutline(world, structureBox, k, k + 1, 21, k, k + 1, 57 - k, BASE_LIGHT, BASE_LIGHT, false);
                }

                this.fillWithOutline(world, structureBox, 4, 1, 52, 6, 3, 52, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 5, 1, 51, 5, 3, 53, BASE, BASE, false);
            }

            if (this.intersects(structureBox, 51, 21, 58, 58)) {
                this.fillWithOutline(world, structureBox, 51, 0, 21, 57, 0, 57, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 51, 1, 21, 57, 7, 57, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 51, 4, 21, 53, 4, 53, BASE, BASE, false);

                for (int l = 0; l < 4; l++) {
                    this.fillWithOutline(world, structureBox, 57 - l, l + 1, 21, 57 - l, l + 1, 57 - l, BASE_LIGHT, BASE_LIGHT, false);
                }

                for (int m = 23; m < 53; m += 3) {
                    this.setBlockState(world, BASE_DECO, 52, 5, m, structureBox);
                }

                this.setBlockState(world, BASE_DECO, 52, 5, 52, structureBox);
                this.fillWithOutline(world, structureBox, 51, 1, 52, 53, 3, 52, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 52, 1, 51, 52, 3, 53, BASE, BASE, false);
            }

            if (this.intersects(structureBox, 0, 51, 57, 57)) {
                this.fillWithOutline(world, structureBox, 7, 0, 51, 50, 0, 57, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 7, 1, 51, 50, 10, 57, FILLER, FILLER, false);

                for (int n = 0; n < 4; n++) {
                    this.fillWithOutline(world, structureBox, n + 1, n + 1, 57 - n, 56 - n, n + 1, 57 - n, BASE_LIGHT, BASE_LIGHT, false);
                }
            }
        }

        private void generateMiddleWall(World world, Random random, StructureBox structureBox) {
            if (this.intersects(structureBox, 7, 21, 13, 50)) {
                this.fillWithOutline(world, structureBox, 7, 0, 21, 13, 0, 50, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 7, 1, 21, 13, 10, 50, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 11, 8, 21, 13, 8, 53, BASE, BASE, false);

                for (int i = 0; i < 4; i++) {
                    this.fillWithOutline(world, structureBox, i + 7, i + 5, 21, i + 7, i + 5, 54, BASE_LIGHT, BASE_LIGHT, false);
                }

                for (int j = 21; j <= 45; j += 3) {
                    this.setBlockState(world, BASE_DECO, 12, 9, j, structureBox);
                }
            }

            if (this.intersects(structureBox, 44, 21, 50, 54)) {
                this.fillWithOutline(world, structureBox, 44, 0, 21, 50, 0, 50, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 44, 1, 21, 50, 10, 50, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 44, 8, 21, 46, 8, 53, BASE, BASE, false);

                for (int k = 0; k < 4; k++) {
                    this.fillWithOutline(world, structureBox, 50 - k, k + 5, 21, 50 - k, k + 5, 54, BASE_LIGHT, BASE_LIGHT, false);
                }

                for (int l = 21; l <= 45; l += 3) {
                    this.setBlockState(world, BASE_DECO, 45, 9, l, structureBox);
                }
            }

            if (this.intersects(structureBox, 8, 44, 49, 54)) {
                this.fillWithOutline(world, structureBox, 14, 0, 44, 43, 0, 50, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 14, 1, 44, 43, 10, 50, FILLER, FILLER, false);

                for (int m = 12; m <= 45; m += 3) {
                    this.setBlockState(world, BASE_DECO, m, 9, 45, structureBox);
                    this.setBlockState(world, BASE_DECO, m, 9, 52, structureBox);
                    if (m == 12 || m == 18 || m == 24 || m == 33 || m == 39 || m == 45) {
                        this.setBlockState(world, BASE_DECO, m, 9, 47, structureBox);
                        this.setBlockState(world, BASE_DECO, m, 9, 50, structureBox);
                        this.setBlockState(world, BASE_DECO, m, 10, 45, structureBox);
                        this.setBlockState(world, BASE_DECO, m, 10, 46, structureBox);
                        this.setBlockState(world, BASE_DECO, m, 10, 51, structureBox);
                        this.setBlockState(world, BASE_DECO, m, 10, 52, structureBox);
                        this.setBlockState(world, BASE_DECO, m, 11, 47, structureBox);
                        this.setBlockState(world, BASE_DECO, m, 11, 50, structureBox);
                        this.setBlockState(world, BASE_DECO, m, 12, 48, structureBox);
                        this.setBlockState(world, BASE_DECO, m, 12, 49, structureBox);
                    }
                }

                for (int n = 0; n < 3; n++) {
                    this.fillWithOutline(world, structureBox, 8 + n, 5 + n, 54, 49 - n, 5 + n, 54, BASE, BASE, false);
                }

                this.fillWithOutline(world, structureBox, 11, 8, 54, 46, 8, 54, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 14, 8, 44, 43, 8, 53, BASE, BASE, false);
            }
        }

        private void generateUpperWall(World world, Random random, StructureBox structureBox) {
            if (this.intersects(structureBox, 14, 21, 20, 43)) {
                this.fillWithOutline(world, structureBox, 14, 0, 21, 20, 0, 43, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 14, 1, 22, 20, 14, 43, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 18, 12, 22, 20, 12, 39, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 18, 12, 21, 20, 12, 21, BASE_LIGHT, BASE_LIGHT, false);

                for (int i = 0; i < 4; i++) {
                    this.fillWithOutline(world, structureBox, i + 14, i + 9, 21, i + 14, i + 9, 43 - i, BASE_LIGHT, BASE_LIGHT, false);
                }

                for (int j = 23; j <= 39; j += 3) {
                    this.setBlockState(world, BASE_DECO, 19, 13, j, structureBox);
                }
            }

            if (this.intersects(structureBox, 37, 21, 43, 43)) {
                this.fillWithOutline(world, structureBox, 37, 0, 21, 43, 0, 43, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 37, 1, 22, 43, 14, 43, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 37, 12, 22, 39, 12, 39, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 37, 12, 21, 39, 12, 21, BASE_LIGHT, BASE_LIGHT, false);

                for (int k = 0; k < 4; k++) {
                    this.fillWithOutline(world, structureBox, 43 - k, k + 9, 21, 43 - k, k + 9, 43 - k, BASE_LIGHT, BASE_LIGHT, false);
                }

                for (int l = 23; l <= 39; l += 3) {
                    this.setBlockState(world, BASE_DECO, 38, 13, l, structureBox);
                }
            }

            if (this.intersects(structureBox, 15, 37, 42, 43)) {
                this.fillWithOutline(world, structureBox, 21, 0, 37, 36, 0, 43, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 21, 1, 37, 36, 14, 43, FILLER, FILLER, false);
                this.fillWithOutline(world, structureBox, 21, 12, 37, 36, 12, 39, BASE, BASE, false);

                for (int m = 0; m < 4; m++) {
                    this.fillWithOutline(world, structureBox, 15 + m, m + 9, 43 - m, 42 - m, m + 9, 43 - m, BASE_LIGHT, BASE_LIGHT, false);
                }

                for (int n = 21; n <= 36; n += 3) {
                    this.setBlockState(world, BASE_DECO, n, 13, 38, structureBox);
                }
            }
        }
    }

    public abstract static class OceanMonumentPiece extends StructurePiece {
        protected static final BlockState BASE = Blocks.PRISMARINE.getStateFromMetadata(PrismarineBlock.ROUGH_VARIANT);
        protected static final BlockState BASE_LIGHT = Blocks.PRISMARINE.getStateFromMetadata(PrismarineBlock.BRICKS_VARIANT);
        protected static final BlockState BASE_DARK = Blocks.PRISMARINE.getStateFromMetadata(PrismarineBlock.DARK_VARIANT);
        protected static final BlockState BASE_DECO = BASE_LIGHT;
        protected static final BlockState LIGHT_SOURCE = Blocks.SEA_LANTERN.defaultState();
        protected static final BlockState FILLER = Blocks.WATER.defaultState();
        protected static final int SOURCE_INDEX = getPieceIndex(2, 0, 0);
        protected static final int TOP_CONNECT_INDEX = getPieceIndex(2, 2, 0);
        protected static final int LEFT_CONNECT_INDEX = getPieceIndex(0, 1, 0);
        protected static final int RIGHT_CONNECT_INDEX = getPieceIndex(4, 1, 0);
        protected OceanMonumentPieces.PieceDefinition pieceDefinition;

        protected static final int getPieceIndex(int i, int j, int k) {
            return j * 25 + k * 5 + i;
        }

        public OceanMonumentPiece() {
            super(0);
        }

        public OceanMonumentPiece(int i) {
            super(i);
        }

        public OceanMonumentPiece(Direction direction, StructureBox structureBox) {
            super(1);
            this.facing = direction;
            this.bounds = structureBox;
        }

        protected OceanMonumentPiece(int i, Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition, int j, int k, int l) {
            super(i);
            this.facing = direction;
            this.pieceDefinition = pieceDefinition;
            int m = pieceDefinition.index;
            int n = m % 5;
            int o = m / 5 % 5;
            int p = m / 25;
            if (direction != Direction.NORTH && direction != Direction.SOUTH) {
                this.bounds = new StructureBox(0, 0, 0, l * 8 - 1, k * 4 - 1, j * 8 - 1);
            } else {
                this.bounds = new StructureBox(0, 0, 0, j * 8 - 1, k * 4 - 1, l * 8 - 1);
            }

            switch (direction) {
                case NORTH:
                    this.bounds.move(n * 8, p * 4, -(o + l) * 8 + 1);
                    break;
                case SOUTH:
                    this.bounds.move(n * 8, p * 4, o * 8);
                    break;
                case WEST:
                    this.bounds.move(-(o + l) * 8 + 1, p * 4, n * 8);
                    break;
                default:
                    this.bounds.move(o * 8, p * 4, n * 8);
            }
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound) {
        }

        protected void generateFloor(World world, StructureBox structureBox, int i, int j, boolean bl) {
            if (bl) {
                this.fillWithOutline(world, structureBox, i + 0, 0, j + 0, i + 2, 0, j + 8 - 1, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, i + 5, 0, j + 0, i + 8 - 1, 0, j + 8 - 1, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, i + 3, 0, j + 0, i + 4, 0, j + 2, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, i + 3, 0, j + 5, i + 4, 0, j + 8 - 1, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, i + 3, 0, j + 2, i + 4, 0, j + 2, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, i + 3, 0, j + 5, i + 4, 0, j + 5, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, i + 2, 0, j + 3, i + 2, 0, j + 4, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, i + 5, 0, j + 3, i + 5, 0, j + 4, BASE_LIGHT, BASE_LIGHT, false);
            } else {
                this.fillWithOutline(world, structureBox, i + 0, 0, j + 0, i + 8 - 1, 0, j + 8 - 1, BASE, BASE, false);
            }
        }

        protected void replaceFiller(World world, StructureBox structureBox, int i, int j, int k, int l, int m, int n, BlockState blockState) {
            for (int o = j; o <= m; o++) {
                for (int p = i; p <= l; p++) {
                    for (int q = k; q <= n; q++) {
                        if (this.getBlockState(world, p, o, q, structureBox) == FILLER) {
                            this.setBlockState(world, blockState, p, o, q, structureBox);
                        }
                    }
                }
            }
        }

        protected boolean intersects(StructureBox structureBox, int i, int j, int k, int l) {
            int m = this.transformX(i, j);
            int n = this.transformZ(i, j);
            int o = this.transformX(k, l);
            int p = this.transformZ(k, l);
            return structureBox.intersects(Math.min(m, o), Math.min(n, p), Math.max(m, o), Math.max(n, p));
        }

        protected boolean spawnElderGuardian(World world, StructureBox structureBox, int i, int j, int k) {
            int l = this.transformX(i, k);
            int m = this.transformY(j);
            int n = this.transformZ(i, k);
            if (structureBox.contains(new BlockPos(l, m, n))) {
                GuardianEntity guardianEntity = new GuardianEntity(world);
                guardianEntity.setElder(true);
                guardianEntity.heal(guardianEntity.getMaxHealth());
                guardianEntity.setPositionAndAngles(l + 0.5, m, n + 0.5, 0.0F, 0.0F);
                guardianEntity.initialize(world.getLocalDifficulty(new BlockPos(guardianEntity)), null);
                world.addEntity(guardianEntity);
                return true;
            } else {
                return false;
            }
        }
    }

    public static class Penthouse extends OceanMonumentPieces.OceanMonumentPiece {
        public Penthouse() {
        }

        public Penthouse(Direction direction, StructureBox structureBox) {
            super(direction, structureBox);
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            this.fillWithOutline(world, structureBox, 2, -1, 2, 11, -1, 11, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 0, -1, 0, 1, -1, 11, BASE, BASE, false);
            this.fillWithOutline(world, structureBox, 12, -1, 0, 13, -1, 11, BASE, BASE, false);
            this.fillWithOutline(world, structureBox, 2, -1, 0, 11, -1, 1, BASE, BASE, false);
            this.fillWithOutline(world, structureBox, 2, -1, 12, 11, -1, 13, BASE, BASE, false);
            this.fillWithOutline(world, structureBox, 0, 0, 0, 0, 0, 13, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 13, 0, 0, 13, 0, 13, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 0, 0, 12, 0, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 0, 13, 12, 0, 13, BASE_LIGHT, BASE_LIGHT, false);

            for (int i = 2; i <= 11; i += 3) {
                this.setBlockState(world, LIGHT_SOURCE, 0, 0, i, structureBox);
                this.setBlockState(world, LIGHT_SOURCE, 13, 0, i, structureBox);
                this.setBlockState(world, LIGHT_SOURCE, i, 0, 0, structureBox);
            }

            this.fillWithOutline(world, structureBox, 2, 0, 3, 4, 0, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 9, 0, 3, 11, 0, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 4, 0, 9, 9, 0, 11, BASE_LIGHT, BASE_LIGHT, false);
            this.setBlockState(world, BASE_LIGHT, 5, 0, 8, structureBox);
            this.setBlockState(world, BASE_LIGHT, 8, 0, 8, structureBox);
            this.setBlockState(world, BASE_LIGHT, 10, 0, 10, structureBox);
            this.setBlockState(world, BASE_LIGHT, 3, 0, 10, structureBox);
            this.fillWithOutline(world, structureBox, 3, 0, 3, 3, 0, 7, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(world, structureBox, 10, 0, 3, 10, 0, 7, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(world, structureBox, 6, 0, 10, 7, 0, 10, BASE_DARK, BASE_DARK, false);
            int j = 3;

            for (int k = 0; k < 2; k++) {
                for (int l = 2; l <= 8; l += 3) {
                    this.fillWithOutline(world, structureBox, j, 0, l, j, 2, l, BASE_LIGHT, BASE_LIGHT, false);
                }

                j = 10;
            }

            this.fillWithOutline(world, structureBox, 5, 0, 10, 5, 2, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 8, 0, 10, 8, 2, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 6, -1, 7, 7, -1, 8, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(world, structureBox, 6, -1, 3, 7, -1, 4, FILLER, FILLER, false);
            this.spawnElderGuardian(world, structureBox, 6, 1, 6);
            return true;
        }
    }

    static class PieceDefinition {
        int index;
        OceanMonumentPieces.PieceDefinition[] connections = new OceanMonumentPieces.PieceDefinition[6];
        boolean[] hasEntrance = new boolean[6];
        boolean claimed;
        boolean source;
        int scanIndex;

        public PieceDefinition(int i) {
            this.index = i;
        }

        public void updateConnection(Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition) {
            this.connections[direction.getId()] = pieceDefinition;
            pieceDefinition.connections[direction.getOpposite().getId()] = this;
        }

        public void updateEntrances() {
            for (int i = 0; i < 6; i++) {
                this.hasEntrance[i] = this.connections[i] != null;
            }
        }

        public boolean findSource(int i) {
            if (this.source) {
                return true;
            }

            this.scanIndex = i;

            for (int j = 0; j < 6; j++) {
                if (this.connections[j] != null && this.hasEntrance[j] && this.connections[j].scanIndex != i && this.connections[j].findSource(i)) {
                    return true;
                }
            }

            return false;
        }

        public boolean isSpecial() {
            return this.index >= 75;
        }

        public int countEntrances() {
            int i = 0;

            for (int j = 0; j < 6; j++) {
                if (this.hasEntrance[j]) {
                    i++;
                }
            }

            return i;
        }
    }

    interface RoomFitter {
        boolean fits(OceanMonumentPieces.PieceDefinition pieceDefinition);

        OceanMonumentPieces.OceanMonumentPiece create(Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition, Random random);
    }

    public static class SimpleRoom extends OceanMonumentPieces.OceanMonumentPiece {
        private int design;

        public SimpleRoom() {
        }

        public SimpleRoom(Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition, Random random) {
            super(1, direction, pieceDefinition, 1, 1, 1);
            this.design = random.nextInt(3);
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.pieceDefinition.index / 25 > 0) {
                this.generateFloor(world, structureBox, 0, 0, this.pieceDefinition.hasEntrance[Direction.DOWN.getId()]);
            }

            if (this.pieceDefinition.connections[Direction.UP.getId()] == null) {
                this.replaceFiller(world, structureBox, 1, 4, 1, 6, 4, 6, BASE);
            }

            boolean bl = this.design != 0
                && random.nextBoolean()
                && !this.pieceDefinition.hasEntrance[Direction.DOWN.getId()]
                && !this.pieceDefinition.hasEntrance[Direction.UP.getId()]
                && this.pieceDefinition.countEntrances() > 1;
            if (this.design == 0) {
                this.fillWithOutline(world, structureBox, 0, 1, 0, 2, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 0, 3, 0, 2, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 0, 2, 0, 0, 2, 2, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 1, 2, 0, 2, 2, 0, BASE, BASE, false);
                this.setBlockState(world, LIGHT_SOURCE, 1, 2, 1, structureBox);
                this.fillWithOutline(world, structureBox, 5, 1, 0, 7, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 5, 3, 0, 7, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 7, 2, 0, 7, 2, 2, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 5, 2, 0, 6, 2, 0, BASE, BASE, false);
                this.setBlockState(world, LIGHT_SOURCE, 6, 2, 1, structureBox);
                this.fillWithOutline(world, structureBox, 0, 1, 5, 2, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 0, 3, 5, 2, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 0, 2, 5, 0, 2, 7, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 1, 2, 7, 2, 2, 7, BASE, BASE, false);
                this.setBlockState(world, LIGHT_SOURCE, 1, 2, 6, structureBox);
                this.fillWithOutline(world, structureBox, 5, 1, 5, 7, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 5, 3, 5, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 7, 2, 5, 7, 2, 7, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 5, 2, 7, 6, 2, 7, BASE, BASE, false);
                this.setBlockState(world, LIGHT_SOURCE, 6, 2, 6, structureBox);
                if (this.pieceDefinition.hasEntrance[Direction.SOUTH.getId()]) {
                    this.fillWithOutline(world, structureBox, 3, 3, 0, 4, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.fillWithOutline(world, structureBox, 3, 3, 0, 4, 3, 1, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 3, 2, 0, 4, 2, 0, BASE, BASE, false);
                    this.fillWithOutline(world, structureBox, 3, 1, 0, 4, 1, 1, BASE_LIGHT, BASE_LIGHT, false);
                }

                if (this.pieceDefinition.hasEntrance[Direction.NORTH.getId()]) {
                    this.fillWithOutline(world, structureBox, 3, 3, 7, 4, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.fillWithOutline(world, structureBox, 3, 3, 6, 4, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 3, 2, 7, 4, 2, 7, BASE, BASE, false);
                    this.fillWithOutline(world, structureBox, 3, 1, 6, 4, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                }

                if (this.pieceDefinition.hasEntrance[Direction.WEST.getId()]) {
                    this.fillWithOutline(world, structureBox, 0, 3, 3, 0, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.fillWithOutline(world, structureBox, 0, 3, 3, 1, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 0, 2, 3, 0, 2, 4, BASE, BASE, false);
                    this.fillWithOutline(world, structureBox, 0, 1, 3, 1, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
                }

                if (this.pieceDefinition.hasEntrance[Direction.EAST.getId()]) {
                    this.fillWithOutline(world, structureBox, 7, 3, 3, 7, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.fillWithOutline(world, structureBox, 6, 3, 3, 7, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 7, 2, 3, 7, 2, 4, BASE, BASE, false);
                    this.fillWithOutline(world, structureBox, 6, 1, 3, 7, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
                }
            } else if (this.design == 1) {
                this.fillWithOutline(world, structureBox, 2, 1, 2, 2, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 2, 1, 5, 2, 3, 5, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 5, 1, 5, 5, 3, 5, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 5, 1, 2, 5, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.setBlockState(world, LIGHT_SOURCE, 2, 2, 2, structureBox);
                this.setBlockState(world, LIGHT_SOURCE, 2, 2, 5, structureBox);
                this.setBlockState(world, LIGHT_SOURCE, 5, 2, 5, structureBox);
                this.setBlockState(world, LIGHT_SOURCE, 5, 2, 2, structureBox);
                this.fillWithOutline(world, structureBox, 0, 1, 0, 1, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 0, 1, 1, 0, 3, 1, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 0, 1, 7, 1, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 0, 1, 6, 0, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 6, 1, 7, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 7, 1, 6, 7, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 6, 1, 0, 7, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 7, 1, 1, 7, 3, 1, BASE_LIGHT, BASE_LIGHT, false);
                this.setBlockState(world, BASE, 1, 2, 0, structureBox);
                this.setBlockState(world, BASE, 0, 2, 1, structureBox);
                this.setBlockState(world, BASE, 1, 2, 7, structureBox);
                this.setBlockState(world, BASE, 0, 2, 6, structureBox);
                this.setBlockState(world, BASE, 6, 2, 7, structureBox);
                this.setBlockState(world, BASE, 7, 2, 6, structureBox);
                this.setBlockState(world, BASE, 6, 2, 0, structureBox);
                this.setBlockState(world, BASE, 7, 2, 1, structureBox);
                if (!this.pieceDefinition.hasEntrance[Direction.SOUTH.getId()]) {
                    this.fillWithOutline(world, structureBox, 1, 3, 0, 6, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 1, 2, 0, 6, 2, 0, BASE, BASE, false);
                    this.fillWithOutline(world, structureBox, 1, 1, 0, 6, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
                }

                if (!this.pieceDefinition.hasEntrance[Direction.NORTH.getId()]) {
                    this.fillWithOutline(world, structureBox, 1, 3, 7, 6, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 1, 2, 7, 6, 2, 7, BASE, BASE, false);
                    this.fillWithOutline(world, structureBox, 1, 1, 7, 6, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                }

                if (!this.pieceDefinition.hasEntrance[Direction.WEST.getId()]) {
                    this.fillWithOutline(world, structureBox, 0, 3, 1, 0, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 0, 2, 1, 0, 2, 6, BASE, BASE, false);
                    this.fillWithOutline(world, structureBox, 0, 1, 1, 0, 1, 6, BASE_LIGHT, BASE_LIGHT, false);
                }

                if (!this.pieceDefinition.hasEntrance[Direction.EAST.getId()]) {
                    this.fillWithOutline(world, structureBox, 7, 3, 1, 7, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, 7, 2, 1, 7, 2, 6, BASE, BASE, false);
                    this.fillWithOutline(world, structureBox, 7, 1, 1, 7, 1, 6, BASE_LIGHT, BASE_LIGHT, false);
                }
            } else if (this.design == 2) {
                this.fillWithOutline(world, structureBox, 0, 1, 0, 0, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 7, 1, 0, 7, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 1, 1, 0, 6, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 1, 1, 7, 6, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 0, 2, 0, 0, 2, 7, BASE_DARK, BASE_DARK, false);
                this.fillWithOutline(world, structureBox, 7, 2, 0, 7, 2, 7, BASE_DARK, BASE_DARK, false);
                this.fillWithOutline(world, structureBox, 1, 2, 0, 6, 2, 0, BASE_DARK, BASE_DARK, false);
                this.fillWithOutline(world, structureBox, 1, 2, 7, 6, 2, 7, BASE_DARK, BASE_DARK, false);
                this.fillWithOutline(world, structureBox, 0, 3, 0, 0, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 7, 3, 0, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 1, 3, 0, 6, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 1, 3, 7, 6, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 0, 1, 3, 0, 2, 4, BASE_DARK, BASE_DARK, false);
                this.fillWithOutline(world, structureBox, 7, 1, 3, 7, 2, 4, BASE_DARK, BASE_DARK, false);
                this.fillWithOutline(world, structureBox, 3, 1, 0, 4, 2, 0, BASE_DARK, BASE_DARK, false);
                this.fillWithOutline(world, structureBox, 3, 1, 7, 4, 2, 7, BASE_DARK, BASE_DARK, false);
                if (this.pieceDefinition.hasEntrance[Direction.SOUTH.getId()]) {
                    this.fillWithOutline(world, structureBox, 3, 1, 0, 4, 2, 0, FILLER, FILLER, false);
                }

                if (this.pieceDefinition.hasEntrance[Direction.NORTH.getId()]) {
                    this.fillWithOutline(world, structureBox, 3, 1, 7, 4, 2, 7, FILLER, FILLER, false);
                }

                if (this.pieceDefinition.hasEntrance[Direction.WEST.getId()]) {
                    this.fillWithOutline(world, structureBox, 0, 1, 3, 0, 2, 4, FILLER, FILLER, false);
                }

                if (this.pieceDefinition.hasEntrance[Direction.EAST.getId()]) {
                    this.fillWithOutline(world, structureBox, 7, 1, 3, 7, 2, 4, FILLER, FILLER, false);
                }
            }

            if (bl) {
                this.fillWithOutline(world, structureBox, 3, 1, 3, 4, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 3, 2, 3, 4, 2, 4, BASE, BASE, false);
                this.fillWithOutline(world, structureBox, 3, 3, 3, 4, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
            }

            return true;
        }
    }

    static class SimpleRoomFitter implements OceanMonumentPieces.RoomFitter {
        private SimpleRoomFitter() {
        }

        @Override
        public boolean fits(OceanMonumentPieces.PieceDefinition pieceDefinition) {
            return true;
        }

        @Override
        public OceanMonumentPieces.OceanMonumentPiece create(Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition, Random random) {
            pieceDefinition.claimed = true;
            return new OceanMonumentPieces.SimpleRoom(direction, pieceDefinition, random);
        }
    }

    public static class SimpleTopRoom extends OceanMonumentPieces.OceanMonumentPiece {
        public SimpleTopRoom() {
        }

        public SimpleTopRoom(Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition, Random random) {
            super(1, direction, pieceDefinition, 1, 1, 1);
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.pieceDefinition.index / 25 > 0) {
                this.generateFloor(world, structureBox, 0, 0, this.pieceDefinition.hasEntrance[Direction.DOWN.getId()]);
            }

            if (this.pieceDefinition.connections[Direction.UP.getId()] == null) {
                this.replaceFiller(world, structureBox, 1, 4, 1, 6, 4, 6, BASE);
            }

            for (int i = 1; i <= 6; i++) {
                for (int j = 1; j <= 6; j++) {
                    if (random.nextInt(3) != 0) {
                        int k = 2 + (random.nextInt(4) == 0 ? 0 : 1);
                        this.fillWithOutline(
                            world, structureBox, i, k, j, i, 3, j, Blocks.SPONGE.getStateFromMetadata(1), Blocks.SPONGE.getStateFromMetadata(1), false
                        );
                    }
                }
            }

            this.fillWithOutline(world, structureBox, 0, 1, 0, 0, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 7, 1, 0, 7, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 1, 0, 6, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 1, 7, 6, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 0, 2, 7, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(world, structureBox, 7, 2, 0, 7, 2, 7, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(world, structureBox, 1, 2, 0, 6, 2, 0, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(world, structureBox, 1, 2, 7, 6, 2, 7, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(world, structureBox, 0, 3, 0, 0, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 7, 3, 0, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 3, 0, 6, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 1, 3, 7, 6, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(world, structureBox, 0, 1, 3, 0, 2, 4, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(world, structureBox, 7, 1, 3, 7, 2, 4, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(world, structureBox, 3, 1, 0, 4, 2, 0, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(world, structureBox, 3, 1, 7, 4, 2, 7, BASE_DARK, BASE_DARK, false);
            if (this.pieceDefinition.hasEntrance[Direction.SOUTH.getId()]) {
                this.fillWithOutline(world, structureBox, 3, 1, 0, 4, 2, 0, FILLER, FILLER, false);
            }

            return true;
        }
    }

    static class SimpleTopRoomFitter implements OceanMonumentPieces.RoomFitter {
        private SimpleTopRoomFitter() {
        }

        @Override
        public boolean fits(OceanMonumentPieces.PieceDefinition pieceDefinition) {
            return !pieceDefinition.hasEntrance[Direction.WEST.getId()]
                && !pieceDefinition.hasEntrance[Direction.EAST.getId()]
                && !pieceDefinition.hasEntrance[Direction.NORTH.getId()]
                && !pieceDefinition.hasEntrance[Direction.SOUTH.getId()]
                && !pieceDefinition.hasEntrance[Direction.UP.getId()];
        }

        @Override
        public OceanMonumentPieces.OceanMonumentPiece create(Direction direction, OceanMonumentPieces.PieceDefinition pieceDefinition, Random random) {
            pieceDefinition.claimed = true;
            return new OceanMonumentPieces.SimpleTopRoom(direction, pieceDefinition, random);
        }
    }

    public static class WingRoom extends OceanMonumentPieces.OceanMonumentPiece {
        private int design;

        public WingRoom() {
        }

        public WingRoom(Direction direction, StructureBox structureBox, int i) {
            super(direction, structureBox);
            this.design = i & 1;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.design == 0) {
                for (int i = 0; i < 4; i++) {
                    this.fillWithOutline(world, structureBox, 10 - i, 3 - i, 20 - i, 12 + i, 3 - i, 20, BASE_LIGHT, BASE_LIGHT, false);
                }

                this.fillWithOutline(world, structureBox, 7, 0, 6, 15, 0, 16, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 6, 0, 6, 6, 3, 20, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 16, 0, 6, 16, 3, 20, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 7, 1, 7, 7, 1, 20, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 15, 1, 7, 15, 1, 20, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 7, 1, 6, 9, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 13, 1, 6, 15, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 8, 1, 7, 9, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 13, 1, 7, 14, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 9, 0, 5, 13, 0, 5, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 10, 0, 7, 12, 0, 7, BASE_DARK, BASE_DARK, false);
                this.fillWithOutline(world, structureBox, 8, 0, 10, 8, 0, 12, BASE_DARK, BASE_DARK, false);
                this.fillWithOutline(world, structureBox, 14, 0, 10, 14, 0, 12, BASE_DARK, BASE_DARK, false);

                for (int j = 18; j >= 7; j -= 3) {
                    this.setBlockState(world, LIGHT_SOURCE, 6, 3, j, structureBox);
                    this.setBlockState(world, LIGHT_SOURCE, 16, 3, j, structureBox);
                }

                this.setBlockState(world, LIGHT_SOURCE, 10, 0, 10, structureBox);
                this.setBlockState(world, LIGHT_SOURCE, 12, 0, 10, structureBox);
                this.setBlockState(world, LIGHT_SOURCE, 10, 0, 12, structureBox);
                this.setBlockState(world, LIGHT_SOURCE, 12, 0, 12, structureBox);
                this.setBlockState(world, LIGHT_SOURCE, 8, 3, 6, structureBox);
                this.setBlockState(world, LIGHT_SOURCE, 14, 3, 6, structureBox);
                this.setBlockState(world, BASE_LIGHT, 4, 2, 4, structureBox);
                this.setBlockState(world, LIGHT_SOURCE, 4, 1, 4, structureBox);
                this.setBlockState(world, BASE_LIGHT, 4, 0, 4, structureBox);
                this.setBlockState(world, BASE_LIGHT, 18, 2, 4, structureBox);
                this.setBlockState(world, LIGHT_SOURCE, 18, 1, 4, structureBox);
                this.setBlockState(world, BASE_LIGHT, 18, 0, 4, structureBox);
                this.setBlockState(world, BASE_LIGHT, 4, 2, 18, structureBox);
                this.setBlockState(world, LIGHT_SOURCE, 4, 1, 18, structureBox);
                this.setBlockState(world, BASE_LIGHT, 4, 0, 18, structureBox);
                this.setBlockState(world, BASE_LIGHT, 18, 2, 18, structureBox);
                this.setBlockState(world, LIGHT_SOURCE, 18, 1, 18, structureBox);
                this.setBlockState(world, BASE_LIGHT, 18, 0, 18, structureBox);
                this.setBlockState(world, BASE_LIGHT, 9, 7, 20, structureBox);
                this.setBlockState(world, BASE_LIGHT, 13, 7, 20, structureBox);
                this.fillWithOutline(world, structureBox, 6, 0, 21, 7, 4, 21, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 15, 0, 21, 16, 4, 21, BASE_LIGHT, BASE_LIGHT, false);
                this.spawnElderGuardian(world, structureBox, 11, 2, 16);
            } else if (this.design == 1) {
                this.fillWithOutline(world, structureBox, 9, 3, 18, 13, 3, 20, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 9, 0, 18, 9, 2, 18, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(world, structureBox, 13, 0, 18, 13, 2, 18, BASE_LIGHT, BASE_LIGHT, false);
                int k = 9;
                int l = 20;
                int m = 5;

                for (int n = 0; n < 2; n++) {
                    this.setBlockState(world, BASE_LIGHT, k, m + 1, l, structureBox);
                    this.setBlockState(world, LIGHT_SOURCE, k, m, l, structureBox);
                    this.setBlockState(world, BASE_LIGHT, k, m - 1, l, structureBox);
                    k = 13;
                }

                this.fillWithOutline(world, structureBox, 7, 3, 7, 15, 3, 14, BASE_LIGHT, BASE_LIGHT, false);
                int var10 = 10;

                for (int o = 0; o < 2; o++) {
                    this.fillWithOutline(world, structureBox, var10, 0, 10, var10, 6, 10, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, var10, 0, 12, var10, 6, 12, BASE_LIGHT, BASE_LIGHT, false);
                    this.setBlockState(world, LIGHT_SOURCE, var10, 0, 10, structureBox);
                    this.setBlockState(world, LIGHT_SOURCE, var10, 0, 12, structureBox);
                    this.setBlockState(world, LIGHT_SOURCE, var10, 4, 10, structureBox);
                    this.setBlockState(world, LIGHT_SOURCE, var10, 4, 12, structureBox);
                    var10 = 12;
                }

                var10 = 8;

                for (int p = 0; p < 2; p++) {
                    this.fillWithOutline(world, structureBox, var10, 0, 7, var10, 2, 7, BASE_LIGHT, BASE_LIGHT, false);
                    this.fillWithOutline(world, structureBox, var10, 0, 14, var10, 2, 14, BASE_LIGHT, BASE_LIGHT, false);
                    var10 = 14;
                }

                this.fillWithOutline(world, structureBox, 8, 3, 8, 8, 3, 13, BASE_DARK, BASE_DARK, false);
                this.fillWithOutline(world, structureBox, 14, 3, 8, 14, 3, 13, BASE_DARK, BASE_DARK, false);
                this.spawnElderGuardian(world, structureBox, 11, 5, 13);
            }

            return true;
        }
    }
}

