package net.minecraft.world.level.levelgen.structure.structures;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

public class OceanMonumentPieces {
    private OceanMonumentPieces() {
    }

    private static class FitDoubleYZRoom implements MonumentRoomFitter {
        FitDoubleYZRoom() {
        }

        public boolean fits(RoomDefinition roomDefinition) {
            if (roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()] && !roomDefinition.connections[Direction.NORTH.get3DDataValue()].claimed && roomDefinition.hasOpening[Direction.UP.get3DDataValue()] && !roomDefinition.connections[Direction.UP.get3DDataValue()].claimed) {
                RoomDefinition roomDefinition2 = roomDefinition.connections[Direction.NORTH.get3DDataValue()];
                return roomDefinition2.hasOpening[Direction.UP.get3DDataValue()] && !roomDefinition2.connections[Direction.UP.get3DDataValue()].claimed;
            } else {
                return false;
            }
        }

        public OceanMonumentPiece create(Direction direction, RoomDefinition roomDefinition, RandomSource randomSource) {
            roomDefinition.claimed = true;
            roomDefinition.connections[Direction.NORTH.get3DDataValue()].claimed = true;
            roomDefinition.connections[Direction.UP.get3DDataValue()].claimed = true;
            roomDefinition.connections[Direction.NORTH.get3DDataValue()].connections[Direction.UP.get3DDataValue()].claimed = true;
            return new OceanMonumentDoubleYZRoom(direction, roomDefinition);
        }
    }

    private static class FitDoubleXYRoom implements MonumentRoomFitter {
        FitDoubleXYRoom() {
        }

        public boolean fits(RoomDefinition roomDefinition) {
            if (roomDefinition.hasOpening[Direction.EAST.get3DDataValue()] && !roomDefinition.connections[Direction.EAST.get3DDataValue()].claimed && roomDefinition.hasOpening[Direction.UP.get3DDataValue()] && !roomDefinition.connections[Direction.UP.get3DDataValue()].claimed) {
                RoomDefinition roomDefinition2 = roomDefinition.connections[Direction.EAST.get3DDataValue()];
                return roomDefinition2.hasOpening[Direction.UP.get3DDataValue()] && !roomDefinition2.connections[Direction.UP.get3DDataValue()].claimed;
            } else {
                return false;
            }
        }

        public OceanMonumentPiece create(Direction direction, RoomDefinition roomDefinition, RandomSource randomSource) {
            roomDefinition.claimed = true;
            roomDefinition.connections[Direction.EAST.get3DDataValue()].claimed = true;
            roomDefinition.connections[Direction.UP.get3DDataValue()].claimed = true;
            roomDefinition.connections[Direction.EAST.get3DDataValue()].connections[Direction.UP.get3DDataValue()].claimed = true;
            return new OceanMonumentDoubleXYRoom(direction, roomDefinition);
        }
    }

    private static class FitDoubleZRoom implements MonumentRoomFitter {
        FitDoubleZRoom() {
        }

        public boolean fits(RoomDefinition roomDefinition) {
            return roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()] && !roomDefinition.connections[Direction.NORTH.get3DDataValue()].claimed;
        }

        public OceanMonumentPiece create(Direction direction, RoomDefinition roomDefinition, RandomSource randomSource) {
            RoomDefinition roomDefinition2 = roomDefinition;
            if (!roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()] || roomDefinition.connections[Direction.NORTH.get3DDataValue()].claimed) {
                roomDefinition2 = roomDefinition.connections[Direction.SOUTH.get3DDataValue()];
            }

            roomDefinition2.claimed = true;
            roomDefinition2.connections[Direction.NORTH.get3DDataValue()].claimed = true;
            return new OceanMonumentDoubleZRoom(direction, roomDefinition2);
        }
    }

    private static class FitDoubleXRoom implements MonumentRoomFitter {
        FitDoubleXRoom() {
        }

        public boolean fits(RoomDefinition roomDefinition) {
            return roomDefinition.hasOpening[Direction.EAST.get3DDataValue()] && !roomDefinition.connections[Direction.EAST.get3DDataValue()].claimed;
        }

        public OceanMonumentPiece create(Direction direction, RoomDefinition roomDefinition, RandomSource randomSource) {
            roomDefinition.claimed = true;
            roomDefinition.connections[Direction.EAST.get3DDataValue()].claimed = true;
            return new OceanMonumentDoubleXRoom(direction, roomDefinition);
        }
    }

    private static class FitDoubleYRoom implements MonumentRoomFitter {
        FitDoubleYRoom() {
        }

        public boolean fits(RoomDefinition roomDefinition) {
            return roomDefinition.hasOpening[Direction.UP.get3DDataValue()] && !roomDefinition.connections[Direction.UP.get3DDataValue()].claimed;
        }

        public OceanMonumentPiece create(Direction direction, RoomDefinition roomDefinition, RandomSource randomSource) {
            roomDefinition.claimed = true;
            roomDefinition.connections[Direction.UP.get3DDataValue()].claimed = true;
            return new OceanMonumentDoubleYRoom(direction, roomDefinition);
        }
    }

    static class FitSimpleTopRoom implements MonumentRoomFitter {
        public boolean fits(RoomDefinition roomDefinition) {
            return !roomDefinition.hasOpening[Direction.WEST.get3DDataValue()] && !roomDefinition.hasOpening[Direction.EAST.get3DDataValue()] && !roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()] && !roomDefinition.hasOpening[Direction.SOUTH.get3DDataValue()] && !roomDefinition.hasOpening[Direction.UP.get3DDataValue()];
        }

        public OceanMonumentPiece create(Direction direction, RoomDefinition roomDefinition, RandomSource randomSource) {
            roomDefinition.claimed = true;
            return new OceanMonumentSimpleTopRoom(direction, roomDefinition);
        }
    }

    private static class FitSimpleRoom implements MonumentRoomFitter {
        FitSimpleRoom() {
        }

        public boolean fits(RoomDefinition roomDefinition) {
            return true;
        }

        public OceanMonumentPiece create(Direction direction, RoomDefinition roomDefinition, RandomSource randomSource) {
            roomDefinition.claimed = true;
            return new OceanMonumentSimpleRoom(direction, roomDefinition, randomSource);
        }
    }

    interface MonumentRoomFitter {
        boolean fits(RoomDefinition var1);

        OceanMonumentPiece create(Direction var1, RoomDefinition var2, RandomSource var3);
    }

    private static class RoomDefinition {
        final int index;
        final RoomDefinition[] connections = new RoomDefinition[6];
        final boolean[] hasOpening = new boolean[6];
        boolean claimed;
        boolean isSource;
        private int scanIndex;

        public RoomDefinition(int i) {
            this.index = i;
        }

        public void setConnection(Direction direction, RoomDefinition roomDefinition) {
            this.connections[direction.get3DDataValue()] = roomDefinition;
            roomDefinition.connections[direction.getOpposite().get3DDataValue()] = this;
        }

        public void updateOpenings() {
            for(int i = 0; i < 6; ++i) {
                this.hasOpening[i] = this.connections[i] != null;
            }

        }

        public boolean findSource(int i) {
            if (this.isSource) {
                return true;
            } else {
                this.scanIndex = i;

                for(int j = 0; j < 6; ++j) {
                    if (this.connections[j] != null && this.hasOpening[j] && this.connections[j].scanIndex != i && this.connections[j].findSource(i)) {
                        return true;
                    }
                }

                return false;
            }
        }

        public boolean isSpecial() {
            return this.index >= 75;
        }

        public int countOpenings() {
            int i = 0;

            for(int j = 0; j < 6; ++j) {
                if (this.hasOpening[j]) {
                    ++i;
                }
            }

            return i;
        }
    }

    public static class OceanMonumentPenthouse extends OceanMonumentPiece {
        public OceanMonumentPenthouse(Direction direction, BoundingBox boundingBox) {
            super(StructurePieceType.OCEAN_MONUMENT_PENTHOUSE, direction, 1, boundingBox);
        }

        public OceanMonumentPenthouse(CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_PENTHOUSE, compoundTag);
        }

        public void postProcess(WorldGenLevel worldGenLevel, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource randomSource, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            this.generateBox(worldGenLevel, boundingBox, 2, -1, 2, 11, -1, 11, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 0, -1, 0, 1, -1, 11, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(worldGenLevel, boundingBox, 12, -1, 0, 13, -1, 11, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(worldGenLevel, boundingBox, 2, -1, 0, 11, -1, 1, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(worldGenLevel, boundingBox, 2, -1, 12, 11, -1, 13, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(worldGenLevel, boundingBox, 0, 0, 0, 0, 0, 13, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 13, 0, 0, 13, 0, 13, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 0, 0, 12, 0, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 0, 13, 12, 0, 13, BASE_LIGHT, BASE_LIGHT, false);

            for(int i = 2; i <= 11; i += 3) {
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 0, 0, i, boundingBox);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 13, 0, i, boundingBox);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, i, 0, 0, boundingBox);
            }

            this.generateBox(worldGenLevel, boundingBox, 2, 0, 3, 4, 0, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 9, 0, 3, 11, 0, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 4, 0, 9, 9, 0, 11, BASE_LIGHT, BASE_LIGHT, false);
            this.placeBlock(worldGenLevel, BASE_LIGHT, 5, 0, 8, boundingBox);
            this.placeBlock(worldGenLevel, BASE_LIGHT, 8, 0, 8, boundingBox);
            this.placeBlock(worldGenLevel, BASE_LIGHT, 10, 0, 10, boundingBox);
            this.placeBlock(worldGenLevel, BASE_LIGHT, 3, 0, 10, boundingBox);
            this.generateBox(worldGenLevel, boundingBox, 3, 0, 3, 3, 0, 7, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(worldGenLevel, boundingBox, 10, 0, 3, 10, 0, 7, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(worldGenLevel, boundingBox, 6, 0, 10, 7, 0, 10, BASE_BLACK, BASE_BLACK, false);
            int j = 3;

            for(int k = 0; k < 2; ++k) {
                for(int l = 2; l <= 8; l += 3) {
                    this.generateBox(worldGenLevel, boundingBox, j, 0, l, j, 2, l, BASE_LIGHT, BASE_LIGHT, false);
                }

                j = 10;
            }

            this.generateBox(worldGenLevel, boundingBox, 5, 0, 10, 5, 2, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 8, 0, 10, 8, 2, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 6, -1, 7, 7, -1, 8, BASE_BLACK, BASE_BLACK, false);
            this.generateWaterBox(worldGenLevel, boundingBox, 6, -1, 3, 7, -1, 4);
            this.spawnElder(worldGenLevel, boundingBox, 6, 1, 6);
        }
    }

    public static class OceanMonumentWingRoom extends OceanMonumentPiece {
        private int mainDesign;

        public OceanMonumentWingRoom(Direction direction, BoundingBox boundingBox, int i) {
            super(StructurePieceType.OCEAN_MONUMENT_WING_ROOM, direction, 1, boundingBox);
            this.mainDesign = i & 1;
        }

        public OceanMonumentWingRoom(CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_WING_ROOM, compoundTag);
        }

        public void postProcess(WorldGenLevel worldGenLevel, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource randomSource, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            if (this.mainDesign == 0) {
                int j;
                for(j = 0; j < 4; ++j) {
                    this.generateBox(worldGenLevel, boundingBox, 10 - j, 3 - j, 20 - j, 12 + j, 3 - j, 20, BASE_LIGHT, BASE_LIGHT, false);
                }

                this.generateBox(worldGenLevel, boundingBox, 7, 0, 6, 15, 0, 16, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 6, 0, 6, 6, 3, 20, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 16, 0, 6, 16, 3, 20, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 7, 1, 7, 7, 1, 20, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 15, 1, 7, 15, 1, 20, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 7, 1, 6, 9, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 13, 1, 6, 15, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 8, 1, 7, 9, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 13, 1, 7, 14, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 9, 0, 5, 13, 0, 5, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 10, 0, 7, 12, 0, 7, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(worldGenLevel, boundingBox, 8, 0, 10, 8, 0, 12, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(worldGenLevel, boundingBox, 14, 0, 10, 14, 0, 12, BASE_BLACK, BASE_BLACK, false);

                for(j = 18; j >= 7; j -= 3) {
                    this.placeBlock(worldGenLevel, LAMP_BLOCK, 6, 3, j, boundingBox);
                    this.placeBlock(worldGenLevel, LAMP_BLOCK, 16, 3, j, boundingBox);
                }

                this.placeBlock(worldGenLevel, LAMP_BLOCK, 10, 0, 10, boundingBox);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 12, 0, 10, boundingBox);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 10, 0, 12, boundingBox);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 12, 0, 12, boundingBox);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 8, 3, 6, boundingBox);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 14, 3, 6, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 4, 2, 4, boundingBox);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 4, 1, 4, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 4, 0, 4, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 18, 2, 4, boundingBox);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 18, 1, 4, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 18, 0, 4, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 4, 2, 18, boundingBox);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 4, 1, 18, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 4, 0, 18, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 18, 2, 18, boundingBox);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 18, 1, 18, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 18, 0, 18, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 9, 7, 20, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 13, 7, 20, boundingBox);
                this.generateBox(worldGenLevel, boundingBox, 6, 0, 21, 7, 4, 21, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 15, 0, 21, 16, 4, 21, BASE_LIGHT, BASE_LIGHT, false);
                this.spawnElder(worldGenLevel, boundingBox, 11, 2, 16);
            } else if (this.mainDesign == 1) {
                this.generateBox(worldGenLevel, boundingBox, 9, 3, 18, 13, 3, 20, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 9, 0, 18, 9, 2, 18, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 13, 0, 18, 13, 2, 18, BASE_LIGHT, BASE_LIGHT, false);
                int k = 9;
                int l = true;
                int m = true;

                int p;
                for(p = 0; p < 2; ++p) {
                    this.placeBlock(worldGenLevel, BASE_LIGHT, k, 6, 20, boundingBox);
                    this.placeBlock(worldGenLevel, LAMP_BLOCK, k, 5, 20, boundingBox);
                    this.placeBlock(worldGenLevel, BASE_LIGHT, k, 4, 20, boundingBox);
                    k = 13;
                }

                this.generateBox(worldGenLevel, boundingBox, 7, 3, 7, 15, 3, 14, BASE_LIGHT, BASE_LIGHT, false);
                k = 10;

                for(p = 0; p < 2; ++p) {
                    this.generateBox(worldGenLevel, boundingBox, k, 0, 10, k, 6, 10, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, k, 0, 12, k, 6, 12, BASE_LIGHT, BASE_LIGHT, false);
                    this.placeBlock(worldGenLevel, LAMP_BLOCK, k, 0, 10, boundingBox);
                    this.placeBlock(worldGenLevel, LAMP_BLOCK, k, 0, 12, boundingBox);
                    this.placeBlock(worldGenLevel, LAMP_BLOCK, k, 4, 10, boundingBox);
                    this.placeBlock(worldGenLevel, LAMP_BLOCK, k, 4, 12, boundingBox);
                    k = 12;
                }

                k = 8;

                for(p = 0; p < 2; ++p) {
                    this.generateBox(worldGenLevel, boundingBox, k, 0, 7, k, 2, 7, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, k, 0, 14, k, 2, 14, BASE_LIGHT, BASE_LIGHT, false);
                    k = 14;
                }

                this.generateBox(worldGenLevel, boundingBox, 8, 3, 8, 8, 3, 13, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(worldGenLevel, boundingBox, 14, 3, 8, 14, 3, 13, BASE_BLACK, BASE_BLACK, false);
                this.spawnElder(worldGenLevel, boundingBox, 11, 5, 13);
            }

        }
    }

    public static class OceanMonumentCoreRoom extends OceanMonumentPiece {
        public OceanMonumentCoreRoom(Direction direction, RoomDefinition roomDefinition) {
            super(StructurePieceType.OCEAN_MONUMENT_CORE_ROOM, 1, direction, roomDefinition, 2, 2, 2);
        }

        public OceanMonumentCoreRoom(CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_CORE_ROOM, compoundTag);
        }

        public void postProcess(WorldGenLevel worldGenLevel, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource randomSource, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            this.generateBoxOnFillOnly(worldGenLevel, boundingBox, 1, 8, 0, 14, 8, 14, BASE_GRAY);
            int i = true;
            BlockState blockState2 = BASE_LIGHT;
            this.generateBox(worldGenLevel, boundingBox, 0, 7, 0, 0, 7, 15, blockState2, blockState2, false);
            this.generateBox(worldGenLevel, boundingBox, 15, 7, 0, 15, 7, 15, blockState2, blockState2, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 7, 0, 15, 7, 0, blockState2, blockState2, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 7, 15, 14, 7, 15, blockState2, blockState2, false);

            int l;
            for(l = 1; l <= 6; ++l) {
                blockState2 = BASE_LIGHT;
                if (l == 2 || l == 6) {
                    blockState2 = BASE_GRAY;
                }

                for(int k = 0; k <= 15; k += 15) {
                    this.generateBox(worldGenLevel, boundingBox, k, l, 0, k, l, 1, blockState2, blockState2, false);
                    this.generateBox(worldGenLevel, boundingBox, k, l, 6, k, l, 9, blockState2, blockState2, false);
                    this.generateBox(worldGenLevel, boundingBox, k, l, 14, k, l, 15, blockState2, blockState2, false);
                }

                this.generateBox(worldGenLevel, boundingBox, 1, l, 0, 1, l, 0, blockState2, blockState2, false);
                this.generateBox(worldGenLevel, boundingBox, 6, l, 0, 9, l, 0, blockState2, blockState2, false);
                this.generateBox(worldGenLevel, boundingBox, 14, l, 0, 14, l, 0, blockState2, blockState2, false);
                this.generateBox(worldGenLevel, boundingBox, 1, l, 15, 14, l, 15, blockState2, blockState2, false);
            }

            this.generateBox(worldGenLevel, boundingBox, 6, 3, 6, 9, 6, 9, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(worldGenLevel, boundingBox, 7, 4, 7, 8, 5, 8, Blocks.GOLD_BLOCK.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState(), false);

            for(l = 3; l <= 6; l += 3) {
                for(int m = 6; m <= 9; m += 3) {
                    this.placeBlock(worldGenLevel, LAMP_BLOCK, m, l, 6, boundingBox);
                    this.placeBlock(worldGenLevel, LAMP_BLOCK, m, l, 9, boundingBox);
                }
            }

            this.generateBox(worldGenLevel, boundingBox, 5, 1, 6, 5, 2, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 5, 1, 9, 5, 2, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 10, 1, 6, 10, 2, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 10, 1, 9, 10, 2, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 6, 1, 5, 6, 2, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 9, 1, 5, 9, 2, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 6, 1, 10, 6, 2, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 9, 1, 10, 9, 2, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 5, 2, 5, 5, 6, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 5, 2, 10, 5, 6, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 10, 2, 5, 10, 6, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 10, 2, 10, 10, 6, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 5, 7, 1, 5, 7, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 10, 7, 1, 10, 7, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 5, 7, 9, 5, 7, 14, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 10, 7, 9, 10, 7, 14, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 7, 5, 6, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 7, 10, 6, 7, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 9, 7, 5, 14, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 9, 7, 10, 14, 7, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 2, 1, 2, 2, 1, 3, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 3, 1, 2, 3, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 13, 1, 2, 13, 1, 3, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 12, 1, 2, 12, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 2, 1, 12, 2, 1, 13, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 3, 1, 13, 3, 1, 13, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 13, 1, 12, 13, 1, 13, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 12, 1, 13, 12, 1, 13, BASE_LIGHT, BASE_LIGHT, false);
        }
    }

    public static class OceanMonumentDoubleYZRoom extends OceanMonumentPiece {
        public OceanMonumentDoubleYZRoom(Direction direction, RoomDefinition roomDefinition) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_YZ_ROOM, 1, direction, roomDefinition, 1, 2, 2);
        }

        public OceanMonumentDoubleYZRoom(CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_YZ_ROOM, compoundTag);
        }

        public void postProcess(WorldGenLevel worldGenLevel, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource randomSource, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            RoomDefinition roomDefinition = this.roomDefinition.connections[Direction.NORTH.get3DDataValue()];
            RoomDefinition roomDefinition2 = this.roomDefinition;
            RoomDefinition roomDefinition3 = roomDefinition.connections[Direction.UP.get3DDataValue()];
            RoomDefinition roomDefinition4 = roomDefinition2.connections[Direction.UP.get3DDataValue()];
            if (this.roomDefinition.index / 25 > 0) {
                this.generateDefaultFloor(worldGenLevel, boundingBox, 0, 8, roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]);
                this.generateDefaultFloor(worldGenLevel, boundingBox, 0, 0, roomDefinition2.hasOpening[Direction.DOWN.get3DDataValue()]);
            }

            if (roomDefinition4.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(worldGenLevel, boundingBox, 1, 8, 1, 6, 8, 7, BASE_GRAY);
            }

            if (roomDefinition3.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(worldGenLevel, boundingBox, 1, 8, 8, 6, 8, 14, BASE_GRAY);
            }

            int j;
            BlockState blockState2;
            for(j = 1; j <= 7; ++j) {
                blockState2 = BASE_LIGHT;
                if (j == 2 || j == 6) {
                    blockState2 = BASE_GRAY;
                }

                this.generateBox(worldGenLevel, boundingBox, 0, j, 0, 0, j, 15, blockState2, blockState2, false);
                this.generateBox(worldGenLevel, boundingBox, 7, j, 0, 7, j, 15, blockState2, blockState2, false);
                this.generateBox(worldGenLevel, boundingBox, 1, j, 0, 6, j, 0, blockState2, blockState2, false);
                this.generateBox(worldGenLevel, boundingBox, 1, j, 15, 6, j, 15, blockState2, blockState2, false);
            }

            for(j = 1; j <= 7; ++j) {
                blockState2 = BASE_BLACK;
                if (j == 2 || j == 6) {
                    blockState2 = LAMP_BLOCK;
                }

                this.generateBox(worldGenLevel, boundingBox, 3, j, 7, 4, j, 8, blockState2, blockState2, false);
            }

            if (roomDefinition2.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 3, 1, 0, 4, 2, 0);
            }

            if (roomDefinition2.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 7, 1, 3, 7, 2, 4);
            }

            if (roomDefinition2.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 0, 1, 3, 0, 2, 4);
            }

            if (roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 3, 1, 15, 4, 2, 15);
            }

            if (roomDefinition.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 0, 1, 11, 0, 2, 12);
            }

            if (roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 7, 1, 11, 7, 2, 12);
            }

            if (roomDefinition4.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 3, 5, 0, 4, 6, 0);
            }

            if (roomDefinition4.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 7, 5, 3, 7, 6, 4);
                this.generateBox(worldGenLevel, boundingBox, 5, 4, 2, 6, 4, 5, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 6, 1, 2, 6, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 6, 1, 5, 6, 3, 5, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (roomDefinition4.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 0, 5, 3, 0, 6, 4);
                this.generateBox(worldGenLevel, boundingBox, 1, 4, 2, 2, 4, 5, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 1, 1, 2, 1, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 1, 1, 5, 1, 3, 5, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (roomDefinition3.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 3, 5, 15, 4, 6, 15);
            }

            if (roomDefinition3.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 0, 5, 11, 0, 6, 12);
                this.generateBox(worldGenLevel, boundingBox, 1, 4, 10, 2, 4, 13, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 1, 1, 10, 1, 3, 10, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 1, 1, 13, 1, 3, 13, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (roomDefinition3.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 7, 5, 11, 7, 6, 12);
                this.generateBox(worldGenLevel, boundingBox, 5, 4, 10, 6, 4, 13, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 6, 1, 10, 6, 3, 10, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 6, 1, 13, 6, 3, 13, BASE_LIGHT, BASE_LIGHT, false);
            }

        }
    }

    public static class OceanMonumentDoubleXYRoom extends OceanMonumentPiece {
        public OceanMonumentDoubleXYRoom(Direction direction, RoomDefinition roomDefinition) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_XY_ROOM, 1, direction, roomDefinition, 2, 2, 1);
        }

        public OceanMonumentDoubleXYRoom(CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_XY_ROOM, compoundTag);
        }

        public void postProcess(WorldGenLevel worldGenLevel, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource randomSource, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            RoomDefinition roomDefinition = this.roomDefinition.connections[Direction.EAST.get3DDataValue()];
            RoomDefinition roomDefinition2 = this.roomDefinition;
            RoomDefinition roomDefinition3 = roomDefinition2.connections[Direction.UP.get3DDataValue()];
            RoomDefinition roomDefinition4 = roomDefinition.connections[Direction.UP.get3DDataValue()];
            if (this.roomDefinition.index / 25 > 0) {
                this.generateDefaultFloor(worldGenLevel, boundingBox, 8, 0, roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]);
                this.generateDefaultFloor(worldGenLevel, boundingBox, 0, 0, roomDefinition2.hasOpening[Direction.DOWN.get3DDataValue()]);
            }

            if (roomDefinition3.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(worldGenLevel, boundingBox, 1, 8, 1, 7, 8, 6, BASE_GRAY);
            }

            if (roomDefinition4.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(worldGenLevel, boundingBox, 8, 8, 1, 14, 8, 6, BASE_GRAY);
            }

            for(int i = 1; i <= 7; ++i) {
                BlockState blockState = BASE_LIGHT;
                if (i == 2 || i == 6) {
                    blockState = BASE_GRAY;
                }

                this.generateBox(worldGenLevel, boundingBox, 0, i, 0, 0, i, 7, blockState, blockState, false);
                this.generateBox(worldGenLevel, boundingBox, 15, i, 0, 15, i, 7, blockState, blockState, false);
                this.generateBox(worldGenLevel, boundingBox, 1, i, 0, 15, i, 0, blockState, blockState, false);
                this.generateBox(worldGenLevel, boundingBox, 1, i, 7, 14, i, 7, blockState, blockState, false);
            }

            this.generateBox(worldGenLevel, boundingBox, 2, 1, 3, 2, 7, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 3, 1, 2, 4, 7, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 3, 1, 5, 4, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 13, 1, 3, 13, 7, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 11, 1, 2, 12, 7, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 11, 1, 5, 12, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 5, 1, 3, 5, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 10, 1, 3, 10, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 5, 7, 2, 10, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 5, 5, 2, 5, 7, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 10, 5, 2, 10, 7, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 5, 5, 5, 5, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 10, 5, 5, 10, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.placeBlock(worldGenLevel, BASE_LIGHT, 6, 6, 2, boundingBox);
            this.placeBlock(worldGenLevel, BASE_LIGHT, 9, 6, 2, boundingBox);
            this.placeBlock(worldGenLevel, BASE_LIGHT, 6, 6, 5, boundingBox);
            this.placeBlock(worldGenLevel, BASE_LIGHT, 9, 6, 5, boundingBox);
            this.generateBox(worldGenLevel, boundingBox, 5, 4, 3, 6, 4, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 9, 4, 3, 10, 4, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.placeBlock(worldGenLevel, LAMP_BLOCK, 5, 4, 2, boundingBox);
            this.placeBlock(worldGenLevel, LAMP_BLOCK, 5, 4, 5, boundingBox);
            this.placeBlock(worldGenLevel, LAMP_BLOCK, 10, 4, 2, boundingBox);
            this.placeBlock(worldGenLevel, LAMP_BLOCK, 10, 4, 5, boundingBox);
            if (roomDefinition2.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 3, 1, 0, 4, 2, 0);
            }

            if (roomDefinition2.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 3, 1, 7, 4, 2, 7);
            }

            if (roomDefinition2.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 0, 1, 3, 0, 2, 4);
            }

            if (roomDefinition.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 11, 1, 0, 12, 2, 0);
            }

            if (roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 11, 1, 7, 12, 2, 7);
            }

            if (roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 15, 1, 3, 15, 2, 4);
            }

            if (roomDefinition3.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 3, 5, 0, 4, 6, 0);
            }

            if (roomDefinition3.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 3, 5, 7, 4, 6, 7);
            }

            if (roomDefinition3.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 0, 5, 3, 0, 6, 4);
            }

            if (roomDefinition4.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 11, 5, 0, 12, 6, 0);
            }

            if (roomDefinition4.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 11, 5, 7, 12, 6, 7);
            }

            if (roomDefinition4.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 15, 5, 3, 15, 6, 4);
            }

        }
    }

    public static class OceanMonumentDoubleZRoom extends OceanMonumentPiece {
        public OceanMonumentDoubleZRoom(Direction direction, RoomDefinition roomDefinition) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_Z_ROOM, 1, direction, roomDefinition, 1, 1, 2);
        }

        public OceanMonumentDoubleZRoom(CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_Z_ROOM, compoundTag);
        }

        public void postProcess(WorldGenLevel worldGenLevel, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource randomSource, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            RoomDefinition roomDefinition = this.roomDefinition.connections[Direction.NORTH.get3DDataValue()];
            RoomDefinition roomDefinition2 = this.roomDefinition;
            if (this.roomDefinition.index / 25 > 0) {
                this.generateDefaultFloor(worldGenLevel, boundingBox, 0, 8, roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]);
                this.generateDefaultFloor(worldGenLevel, boundingBox, 0, 0, roomDefinition2.hasOpening[Direction.DOWN.get3DDataValue()]);
            }

            if (roomDefinition2.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(worldGenLevel, boundingBox, 1, 4, 1, 6, 4, 7, BASE_GRAY);
            }

            if (roomDefinition.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(worldGenLevel, boundingBox, 1, 4, 8, 6, 4, 14, BASE_GRAY);
            }

            this.generateBox(worldGenLevel, boundingBox, 0, 3, 0, 0, 3, 15, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 7, 3, 0, 7, 3, 15, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 3, 0, 7, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 3, 15, 6, 3, 15, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 0, 2, 0, 0, 2, 15, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(worldGenLevel, boundingBox, 7, 2, 0, 7, 2, 15, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 2, 0, 7, 2, 0, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 2, 15, 6, 2, 15, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(worldGenLevel, boundingBox, 0, 1, 0, 0, 1, 15, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 7, 1, 0, 7, 1, 15, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 1, 0, 7, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 1, 15, 6, 1, 15, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 1, 1, 1, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 6, 1, 1, 6, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 3, 1, 1, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 6, 3, 1, 6, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 1, 13, 1, 1, 14, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 6, 1, 13, 6, 1, 14, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 3, 13, 1, 3, 14, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 6, 3, 13, 6, 3, 14, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 2, 1, 6, 2, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 5, 1, 6, 5, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 2, 1, 9, 2, 3, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 5, 1, 9, 5, 3, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 3, 2, 6, 4, 2, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 3, 2, 9, 4, 2, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 2, 2, 7, 2, 2, 8, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 5, 2, 7, 5, 2, 8, BASE_LIGHT, BASE_LIGHT, false);
            this.placeBlock(worldGenLevel, LAMP_BLOCK, 2, 2, 5, boundingBox);
            this.placeBlock(worldGenLevel, LAMP_BLOCK, 5, 2, 5, boundingBox);
            this.placeBlock(worldGenLevel, LAMP_BLOCK, 2, 2, 10, boundingBox);
            this.placeBlock(worldGenLevel, LAMP_BLOCK, 5, 2, 10, boundingBox);
            this.placeBlock(worldGenLevel, BASE_LIGHT, 2, 3, 5, boundingBox);
            this.placeBlock(worldGenLevel, BASE_LIGHT, 5, 3, 5, boundingBox);
            this.placeBlock(worldGenLevel, BASE_LIGHT, 2, 3, 10, boundingBox);
            this.placeBlock(worldGenLevel, BASE_LIGHT, 5, 3, 10, boundingBox);
            if (roomDefinition2.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 3, 1, 0, 4, 2, 0);
            }

            if (roomDefinition2.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 7, 1, 3, 7, 2, 4);
            }

            if (roomDefinition2.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 0, 1, 3, 0, 2, 4);
            }

            if (roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 3, 1, 15, 4, 2, 15);
            }

            if (roomDefinition.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 0, 1, 11, 0, 2, 12);
            }

            if (roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 7, 1, 11, 7, 2, 12);
            }

        }
    }

    public static class OceanMonumentDoubleXRoom extends OceanMonumentPiece {
        public OceanMonumentDoubleXRoom(Direction direction, RoomDefinition roomDefinition) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_X_ROOM, 1, direction, roomDefinition, 2, 1, 1);
        }

        public OceanMonumentDoubleXRoom(CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_X_ROOM, compoundTag);
        }

        public void postProcess(WorldGenLevel worldGenLevel, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource randomSource, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            RoomDefinition roomDefinition = this.roomDefinition.connections[Direction.EAST.get3DDataValue()];
            RoomDefinition roomDefinition2 = this.roomDefinition;
            if (this.roomDefinition.index / 25 > 0) {
                this.generateDefaultFloor(worldGenLevel, boundingBox, 8, 0, roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]);
                this.generateDefaultFloor(worldGenLevel, boundingBox, 0, 0, roomDefinition2.hasOpening[Direction.DOWN.get3DDataValue()]);
            }

            if (roomDefinition2.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(worldGenLevel, boundingBox, 1, 4, 1, 7, 4, 6, BASE_GRAY);
            }

            if (roomDefinition.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(worldGenLevel, boundingBox, 8, 4, 1, 14, 4, 6, BASE_GRAY);
            }

            this.generateBox(worldGenLevel, boundingBox, 0, 3, 0, 0, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 15, 3, 0, 15, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 3, 0, 15, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 3, 7, 14, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 0, 2, 0, 0, 2, 7, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(worldGenLevel, boundingBox, 15, 2, 0, 15, 2, 7, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 2, 0, 15, 2, 0, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 2, 7, 14, 2, 7, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(worldGenLevel, boundingBox, 0, 1, 0, 0, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 15, 1, 0, 15, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 1, 0, 15, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 1, 7, 14, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 5, 1, 0, 10, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 6, 2, 0, 9, 2, 3, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(worldGenLevel, boundingBox, 5, 3, 0, 10, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.placeBlock(worldGenLevel, LAMP_BLOCK, 6, 2, 3, boundingBox);
            this.placeBlock(worldGenLevel, LAMP_BLOCK, 9, 2, 3, boundingBox);
            if (roomDefinition2.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 3, 1, 0, 4, 2, 0);
            }

            if (roomDefinition2.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 3, 1, 7, 4, 2, 7);
            }

            if (roomDefinition2.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 0, 1, 3, 0, 2, 4);
            }

            if (roomDefinition.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 11, 1, 0, 12, 2, 0);
            }

            if (roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 11, 1, 7, 12, 2, 7);
            }

            if (roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 15, 1, 3, 15, 2, 4);
            }

        }
    }

    public static class OceanMonumentDoubleYRoom extends OceanMonumentPiece {
        public OceanMonumentDoubleYRoom(Direction direction, RoomDefinition roomDefinition) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_Y_ROOM, 1, direction, roomDefinition, 1, 2, 1);
        }

        public OceanMonumentDoubleYRoom(CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_Y_ROOM, compoundTag);
        }

        public void postProcess(WorldGenLevel worldGenLevel, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource randomSource, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            if (this.roomDefinition.index / 25 > 0) {
                this.generateDefaultFloor(worldGenLevel, boundingBox, 0, 0, this.roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]);
            }

            RoomDefinition roomDefinition = this.roomDefinition.connections[Direction.UP.get3DDataValue()];
            if (roomDefinition.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(worldGenLevel, boundingBox, 1, 8, 1, 6, 8, 6, BASE_GRAY);
            }

            this.generateBox(worldGenLevel, boundingBox, 0, 4, 0, 0, 4, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 7, 4, 0, 7, 4, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 4, 0, 6, 4, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 4, 7, 6, 4, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 2, 4, 1, 2, 4, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 4, 2, 1, 4, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 5, 4, 1, 5, 4, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 6, 4, 2, 6, 4, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 2, 4, 5, 2, 4, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 4, 5, 1, 4, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 5, 4, 5, 5, 4, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 6, 4, 5, 6, 4, 5, BASE_LIGHT, BASE_LIGHT, false);
            RoomDefinition roomDefinition2 = this.roomDefinition;

            for(int i = 1; i <= 5; i += 4) {
                int j = 0;
                if (roomDefinition2.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                    this.generateBox(worldGenLevel, boundingBox, 2, i, j, 2, i + 2, j, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 5, i, j, 5, i + 2, j, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 3, i + 2, j, 4, i + 2, j, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.generateBox(worldGenLevel, boundingBox, 0, i, j, 7, i + 2, j, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 0, i + 1, j, 7, i + 1, j, BASE_GRAY, BASE_GRAY, false);
                }

                j = 7;
                if (roomDefinition2.hasOpening[Direction.NORTH.get3DDataValue()]) {
                    this.generateBox(worldGenLevel, boundingBox, 2, i, j, 2, i + 2, j, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 5, i, j, 5, i + 2, j, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 3, i + 2, j, 4, i + 2, j, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.generateBox(worldGenLevel, boundingBox, 0, i, j, 7, i + 2, j, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 0, i + 1, j, 7, i + 1, j, BASE_GRAY, BASE_GRAY, false);
                }

                int k = 0;
                if (roomDefinition2.hasOpening[Direction.WEST.get3DDataValue()]) {
                    this.generateBox(worldGenLevel, boundingBox, k, i, 2, k, i + 2, 2, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, k, i, 5, k, i + 2, 5, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, k, i + 2, 3, k, i + 2, 4, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.generateBox(worldGenLevel, boundingBox, k, i, 0, k, i + 2, 7, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, k, i + 1, 0, k, i + 1, 7, BASE_GRAY, BASE_GRAY, false);
                }

                k = 7;
                if (roomDefinition2.hasOpening[Direction.EAST.get3DDataValue()]) {
                    this.generateBox(worldGenLevel, boundingBox, k, i, 2, k, i + 2, 2, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, k, i, 5, k, i + 2, 5, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, k, i + 2, 3, k, i + 2, 4, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.generateBox(worldGenLevel, boundingBox, k, i, 0, k, i + 2, 7, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, k, i + 1, 0, k, i + 1, 7, BASE_GRAY, BASE_GRAY, false);
                }

                roomDefinition2 = roomDefinition;
            }

        }
    }

    public static class OceanMonumentSimpleTopRoom extends OceanMonumentPiece {
        public OceanMonumentSimpleTopRoom(Direction direction, RoomDefinition roomDefinition) {
            super(StructurePieceType.OCEAN_MONUMENT_SIMPLE_TOP_ROOM, 1, direction, roomDefinition, 1, 1, 1);
        }

        public OceanMonumentSimpleTopRoom(CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_SIMPLE_TOP_ROOM, compoundTag);
        }

        public void postProcess(WorldGenLevel worldGenLevel, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource randomSource, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            if (this.roomDefinition.index / 25 > 0) {
                this.generateDefaultFloor(worldGenLevel, boundingBox, 0, 0, this.roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]);
            }

            if (this.roomDefinition.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(worldGenLevel, boundingBox, 1, 4, 1, 6, 4, 6, BASE_GRAY);
            }

            for(int i = 1; i <= 6; ++i) {
                for(int j = 1; j <= 6; ++j) {
                    if (randomSource.nextInt(3) != 0) {
                        int k = 2 + (randomSource.nextInt(4) == 0 ? 0 : 1);
                        BlockState blockState = Blocks.WET_SPONGE.defaultBlockState();
                        this.generateBox(worldGenLevel, boundingBox, i, k, j, i, 3, j, blockState, blockState, false);
                    }
                }
            }

            this.generateBox(worldGenLevel, boundingBox, 0, 1, 0, 0, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 7, 1, 0, 7, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 1, 0, 6, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 1, 7, 6, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 0, 2, 0, 0, 2, 7, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(worldGenLevel, boundingBox, 7, 2, 0, 7, 2, 7, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 2, 0, 6, 2, 0, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 2, 7, 6, 2, 7, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(worldGenLevel, boundingBox, 0, 3, 0, 0, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 7, 3, 0, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 3, 0, 6, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 3, 7, 6, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 0, 1, 3, 0, 2, 4, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(worldGenLevel, boundingBox, 7, 1, 3, 7, 2, 4, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(worldGenLevel, boundingBox, 3, 1, 0, 4, 2, 0, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(worldGenLevel, boundingBox, 3, 1, 7, 4, 2, 7, BASE_BLACK, BASE_BLACK, false);
            if (this.roomDefinition.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 3, 1, 0, 4, 2, 0);
            }

        }
    }

    public static class OceanMonumentSimpleRoom extends OceanMonumentPiece {
        private int mainDesign;

        public OceanMonumentSimpleRoom(Direction direction, RoomDefinition roomDefinition, RandomSource randomSource) {
            super(StructurePieceType.OCEAN_MONUMENT_SIMPLE_ROOM, 1, direction, roomDefinition, 1, 1, 1);
            this.mainDesign = randomSource.nextInt(3);
        }

        public OceanMonumentSimpleRoom(CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_SIMPLE_ROOM, compoundTag);
        }

        public void postProcess(WorldGenLevel worldGenLevel, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource randomSource, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            if (this.roomDefinition.index / 25 > 0) {
                this.generateDefaultFloor(worldGenLevel, boundingBox, 0, 0, this.roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]);
            }

            if (this.roomDefinition.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(worldGenLevel, boundingBox, 1, 4, 1, 6, 4, 6, BASE_GRAY);
            }

            boolean bl = this.mainDesign != 0 && randomSource.nextBoolean() && !this.roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()] && !this.roomDefinition.hasOpening[Direction.UP.get3DDataValue()] && this.roomDefinition.countOpenings() > 1;
            if (this.mainDesign == 0) {
                this.generateBox(worldGenLevel, boundingBox, 0, 1, 0, 2, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 0, 3, 0, 2, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 0, 2, 0, 0, 2, 2, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 1, 2, 0, 2, 2, 0, BASE_GRAY, BASE_GRAY, false);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 1, 2, 1, boundingBox);
                this.generateBox(worldGenLevel, boundingBox, 5, 1, 0, 7, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 5, 3, 0, 7, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 7, 2, 0, 7, 2, 2, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 5, 2, 0, 6, 2, 0, BASE_GRAY, BASE_GRAY, false);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 6, 2, 1, boundingBox);
                this.generateBox(worldGenLevel, boundingBox, 0, 1, 5, 2, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 0, 3, 5, 2, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 0, 2, 5, 0, 2, 7, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 1, 2, 7, 2, 2, 7, BASE_GRAY, BASE_GRAY, false);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 1, 2, 6, boundingBox);
                this.generateBox(worldGenLevel, boundingBox, 5, 1, 5, 7, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 5, 3, 5, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 7, 2, 5, 7, 2, 7, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 5, 2, 7, 6, 2, 7, BASE_GRAY, BASE_GRAY, false);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 6, 2, 6, boundingBox);
                if (this.roomDefinition.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                    this.generateBox(worldGenLevel, boundingBox, 3, 3, 0, 4, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.generateBox(worldGenLevel, boundingBox, 3, 3, 0, 4, 3, 1, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 3, 2, 0, 4, 2, 0, BASE_GRAY, BASE_GRAY, false);
                    this.generateBox(worldGenLevel, boundingBox, 3, 1, 0, 4, 1, 1, BASE_LIGHT, BASE_LIGHT, false);
                }

                if (this.roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
                    this.generateBox(worldGenLevel, boundingBox, 3, 3, 7, 4, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.generateBox(worldGenLevel, boundingBox, 3, 3, 6, 4, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 3, 2, 7, 4, 2, 7, BASE_GRAY, BASE_GRAY, false);
                    this.generateBox(worldGenLevel, boundingBox, 3, 1, 6, 4, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                }

                if (this.roomDefinition.hasOpening[Direction.WEST.get3DDataValue()]) {
                    this.generateBox(worldGenLevel, boundingBox, 0, 3, 3, 0, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.generateBox(worldGenLevel, boundingBox, 0, 3, 3, 1, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 0, 2, 3, 0, 2, 4, BASE_GRAY, BASE_GRAY, false);
                    this.generateBox(worldGenLevel, boundingBox, 0, 1, 3, 1, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
                }

                if (this.roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
                    this.generateBox(worldGenLevel, boundingBox, 7, 3, 3, 7, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.generateBox(worldGenLevel, boundingBox, 6, 3, 3, 7, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 7, 2, 3, 7, 2, 4, BASE_GRAY, BASE_GRAY, false);
                    this.generateBox(worldGenLevel, boundingBox, 6, 1, 3, 7, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
                }
            } else if (this.mainDesign == 1) {
                this.generateBox(worldGenLevel, boundingBox, 2, 1, 2, 2, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 2, 1, 5, 2, 3, 5, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 5, 1, 5, 5, 3, 5, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 5, 1, 2, 5, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 2, 2, 2, boundingBox);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 2, 2, 5, boundingBox);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 5, 2, 5, boundingBox);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 5, 2, 2, boundingBox);
                this.generateBox(worldGenLevel, boundingBox, 0, 1, 0, 1, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 0, 1, 1, 0, 3, 1, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 0, 1, 7, 1, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 0, 1, 6, 0, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 6, 1, 7, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 7, 1, 6, 7, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 6, 1, 0, 7, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 7, 1, 1, 7, 3, 1, BASE_LIGHT, BASE_LIGHT, false);
                this.placeBlock(worldGenLevel, BASE_GRAY, 1, 2, 0, boundingBox);
                this.placeBlock(worldGenLevel, BASE_GRAY, 0, 2, 1, boundingBox);
                this.placeBlock(worldGenLevel, BASE_GRAY, 1, 2, 7, boundingBox);
                this.placeBlock(worldGenLevel, BASE_GRAY, 0, 2, 6, boundingBox);
                this.placeBlock(worldGenLevel, BASE_GRAY, 6, 2, 7, boundingBox);
                this.placeBlock(worldGenLevel, BASE_GRAY, 7, 2, 6, boundingBox);
                this.placeBlock(worldGenLevel, BASE_GRAY, 6, 2, 0, boundingBox);
                this.placeBlock(worldGenLevel, BASE_GRAY, 7, 2, 1, boundingBox);
                if (!this.roomDefinition.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                    this.generateBox(worldGenLevel, boundingBox, 1, 3, 0, 6, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 1, 2, 0, 6, 2, 0, BASE_GRAY, BASE_GRAY, false);
                    this.generateBox(worldGenLevel, boundingBox, 1, 1, 0, 6, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
                }

                if (!this.roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
                    this.generateBox(worldGenLevel, boundingBox, 1, 3, 7, 6, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 1, 2, 7, 6, 2, 7, BASE_GRAY, BASE_GRAY, false);
                    this.generateBox(worldGenLevel, boundingBox, 1, 1, 7, 6, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                }

                if (!this.roomDefinition.hasOpening[Direction.WEST.get3DDataValue()]) {
                    this.generateBox(worldGenLevel, boundingBox, 0, 3, 1, 0, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 0, 2, 1, 0, 2, 6, BASE_GRAY, BASE_GRAY, false);
                    this.generateBox(worldGenLevel, boundingBox, 0, 1, 1, 0, 1, 6, BASE_LIGHT, BASE_LIGHT, false);
                }

                if (!this.roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
                    this.generateBox(worldGenLevel, boundingBox, 7, 3, 1, 7, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 7, 2, 1, 7, 2, 6, BASE_GRAY, BASE_GRAY, false);
                    this.generateBox(worldGenLevel, boundingBox, 7, 1, 1, 7, 1, 6, BASE_LIGHT, BASE_LIGHT, false);
                }
            } else if (this.mainDesign == 2) {
                this.generateBox(worldGenLevel, boundingBox, 0, 1, 0, 0, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 7, 1, 0, 7, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 1, 1, 0, 6, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 1, 1, 7, 6, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 0, 2, 0, 0, 2, 7, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(worldGenLevel, boundingBox, 7, 2, 0, 7, 2, 7, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(worldGenLevel, boundingBox, 1, 2, 0, 6, 2, 0, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(worldGenLevel, boundingBox, 1, 2, 7, 6, 2, 7, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(worldGenLevel, boundingBox, 0, 3, 0, 0, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 7, 3, 0, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 1, 3, 0, 6, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 1, 3, 7, 6, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 0, 1, 3, 0, 2, 4, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(worldGenLevel, boundingBox, 7, 1, 3, 7, 2, 4, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(worldGenLevel, boundingBox, 3, 1, 0, 4, 2, 0, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(worldGenLevel, boundingBox, 3, 1, 7, 4, 2, 7, BASE_BLACK, BASE_BLACK, false);
                if (this.roomDefinition.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                    this.generateWaterBox(worldGenLevel, boundingBox, 3, 1, 0, 4, 2, 0);
                }

                if (this.roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
                    this.generateWaterBox(worldGenLevel, boundingBox, 3, 1, 7, 4, 2, 7);
                }

                if (this.roomDefinition.hasOpening[Direction.WEST.get3DDataValue()]) {
                    this.generateWaterBox(worldGenLevel, boundingBox, 0, 1, 3, 0, 2, 4);
                }

                if (this.roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
                    this.generateWaterBox(worldGenLevel, boundingBox, 7, 1, 3, 7, 2, 4);
                }
            }

            if (bl) {
                this.generateBox(worldGenLevel, boundingBox, 3, 1, 3, 4, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 3, 2, 3, 4, 2, 4, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 3, 3, 3, 4, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
            }

        }
    }

    public static class OceanMonumentEntryRoom extends OceanMonumentPiece {
        public OceanMonumentEntryRoom(Direction direction, RoomDefinition roomDefinition) {
            super(StructurePieceType.OCEAN_MONUMENT_ENTRY_ROOM, 1, direction, roomDefinition, 1, 1, 1);
        }

        public OceanMonumentEntryRoom(CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_ENTRY_ROOM, compoundTag);
        }

        public void postProcess(WorldGenLevel worldGenLevel, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource randomSource, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            this.generateBox(worldGenLevel, boundingBox, 0, 3, 0, 2, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 5, 3, 0, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 0, 2, 0, 1, 2, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 6, 2, 0, 7, 2, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 0, 1, 0, 0, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 7, 1, 0, 7, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 0, 1, 7, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 1, 1, 0, 2, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(worldGenLevel, boundingBox, 5, 1, 0, 6, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            if (this.roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 3, 1, 7, 4, 2, 7);
            }

            if (this.roomDefinition.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 0, 1, 3, 1, 2, 4);
            }

            if (this.roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(worldGenLevel, boundingBox, 6, 1, 3, 7, 2, 4);
            }

        }
    }

    public static class MonumentBuilding extends OceanMonumentPiece {
        private static final int WIDTH = 58;
        private static final int HEIGHT = 22;
        private static final int DEPTH = 58;
        public static final int BIOME_RANGE_CHECK = 29;
        private static final int TOP_POSITION = 61;
        private RoomDefinition sourceRoom;
        private RoomDefinition coreRoom;
        private final List<OceanMonumentPiece> childPieces = Lists.newArrayList();

        public MonumentBuilding(RandomSource randomSource, int i, int j, Direction direction) {
            super(StructurePieceType.OCEAN_MONUMENT_BUILDING, direction, 0, makeBoundingBox(i, 39, j, direction, 58, 23, 58));
            this.setOrientation(direction);
            List<RoomDefinition> list = this.generateRoomGraph(randomSource);
            this.sourceRoom.claimed = true;
            this.childPieces.add(new OceanMonumentEntryRoom(direction, this.sourceRoom));
            this.childPieces.add(new OceanMonumentCoreRoom(direction, this.coreRoom));
            List<MonumentRoomFitter> list2 = Lists.newArrayList();
            list2.add(new FitDoubleXYRoom());
            list2.add(new FitDoubleYZRoom());
            list2.add(new FitDoubleZRoom());
            list2.add(new FitDoubleXRoom());
            list2.add(new FitDoubleYRoom());
            list2.add(new FitSimpleTopRoom());
            list2.add(new FitSimpleRoom());
            Iterator var7 = list.iterator();

            while(true) {
                while(true) {
                    RoomDefinition roomDefinition;
                    do {
                        do {
                            if (!var7.hasNext()) {
                                BlockPos blockPos = this.getWorldPos(9, 0, 22);
                                Iterator var13 = this.childPieces.iterator();

                                while(var13.hasNext()) {
                                    OceanMonumentPiece oceanMonumentPiece = (OceanMonumentPiece)var13.next();
                                    oceanMonumentPiece.getBoundingBox().move(blockPos);
                                }

                                BoundingBox boundingBox = BoundingBox.fromCorners(this.getWorldPos(1, 1, 1), this.getWorldPos(23, 8, 21));
                                BoundingBox boundingBox2 = BoundingBox.fromCorners(this.getWorldPos(34, 1, 1), this.getWorldPos(56, 8, 21));
                                BoundingBox boundingBox3 = BoundingBox.fromCorners(this.getWorldPos(22, 13, 22), this.getWorldPos(35, 17, 35));
                                int k = randomSource.nextInt();
                                this.childPieces.add(new OceanMonumentWingRoom(direction, boundingBox, k++));
                                this.childPieces.add(new OceanMonumentWingRoom(direction, boundingBox2, k++));
                                this.childPieces.add(new OceanMonumentPenthouse(direction, boundingBox3));
                                return;
                            }

                            roomDefinition = (RoomDefinition)var7.next();
                        } while(roomDefinition.claimed);
                    } while(roomDefinition.isSpecial());

                    Iterator var9 = list2.iterator();

                    while(var9.hasNext()) {
                        MonumentRoomFitter monumentRoomFitter = (MonumentRoomFitter)var9.next();
                        if (monumentRoomFitter.fits(roomDefinition)) {
                            this.childPieces.add(monumentRoomFitter.create(direction, roomDefinition, randomSource));
                            break;
                        }
                    }
                }
            }
        }

        public MonumentBuilding(CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_BUILDING, compoundTag);
        }

        private List<RoomDefinition> generateRoomGraph(RandomSource randomSource) {
            RoomDefinition[] roomDefinitions = new RoomDefinition[75];

            int u;
            int v;
            boolean s;
            int x;
            for(u = 0; u < 5; ++u) {
                for(v = 0; v < 4; ++v) {
                    s = false;
                    x = getRoomIndex(u, 0, v);
                    roomDefinitions[x] = new RoomDefinition(x);
                }
            }

            for(u = 0; u < 5; ++u) {
                for(v = 0; v < 4; ++v) {
                    s = true;
                    x = getRoomIndex(u, 1, v);
                    roomDefinitions[x] = new RoomDefinition(x);
                }
            }

            for(u = 1; u < 4; ++u) {
                for(v = 0; v < 2; ++v) {
                    s = true;
                    x = getRoomIndex(u, 2, v);
                    roomDefinitions[x] = new RoomDefinition(x);
                }
            }

            this.sourceRoom = roomDefinitions[GRIDROOM_SOURCE_INDEX];

            int var8;
            int var9;
            int y;
            int fb;
            int ab;
            for(u = 0; u < 5; ++u) {
                for(v = 0; v < 5; ++v) {
                    for(int w = 0; w < 3; ++w) {
                        x = getRoomIndex(u, w, v);
                        if (roomDefinitions[x] != null) {
                            Direction[] var7 = Direction.values();
                            var8 = var7.length;

                            for(var9 = 0; var9 < var8; ++var9) {
                                Direction direction = var7[var9];
                                y = u + direction.getStepX();
                                fb = w + direction.getStepY();
                                ab = v + direction.getStepZ();
                                if (y >= 0 && y < 5 && ab >= 0 && ab < 5 && fb >= 0 && fb < 3) {
                                    int bb = getRoomIndex(y, fb, ab);
                                    if (roomDefinitions[bb] != null) {
                                        if (ab == v) {
                                            roomDefinitions[x].setConnection(direction, roomDefinitions[bb]);
                                        } else {
                                            roomDefinitions[x].setConnection(direction.getOpposite(), roomDefinitions[bb]);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            RoomDefinition roomDefinition = new RoomDefinition(1003);
            RoomDefinition roomDefinition2 = new RoomDefinition(1001);
            RoomDefinition roomDefinition3 = new RoomDefinition(1002);
            roomDefinitions[GRIDROOM_TOP_CONNECT_INDEX].setConnection(Direction.UP, roomDefinition);
            roomDefinitions[GRIDROOM_LEFTWING_CONNECT_INDEX].setConnection(Direction.SOUTH, roomDefinition2);
            roomDefinitions[GRIDROOM_RIGHTWING_CONNECT_INDEX].setConnection(Direction.SOUTH, roomDefinition3);
            roomDefinition.claimed = true;
            roomDefinition2.claimed = true;
            roomDefinition3.claimed = true;
            this.sourceRoom.isSource = true;
            this.coreRoom = roomDefinitions[getRoomIndex(randomSource.nextInt(4), 0, 2)];
            this.coreRoom.claimed = true;
            this.coreRoom.connections[Direction.EAST.get3DDataValue()].claimed = true;
            this.coreRoom.connections[Direction.NORTH.get3DDataValue()].claimed = true;
            this.coreRoom.connections[Direction.EAST.get3DDataValue()].connections[Direction.NORTH.get3DDataValue()].claimed = true;
            this.coreRoom.connections[Direction.UP.get3DDataValue()].claimed = true;
            this.coreRoom.connections[Direction.EAST.get3DDataValue()].connections[Direction.UP.get3DDataValue()].claimed = true;
            this.coreRoom.connections[Direction.NORTH.get3DDataValue()].connections[Direction.UP.get3DDataValue()].claimed = true;
            this.coreRoom.connections[Direction.EAST.get3DDataValue()].connections[Direction.NORTH.get3DDataValue()].connections[Direction.UP.get3DDataValue()].claimed = true;
            ObjectArrayList<RoomDefinition> objectArrayList = new ObjectArrayList();
            RoomDefinition[] var20 = roomDefinitions;
            var8 = roomDefinitions.length;

            for(var9 = 0; var9 < var8; ++var9) {
                RoomDefinition roomDefinition4 = var20[var9];
                if (roomDefinition4 != null) {
                    roomDefinition4.updateOpenings();
                    objectArrayList.add(roomDefinition4);
                }
            }

            roomDefinition.updateOpenings();
            Util.shuffle(objectArrayList, randomSource);
            int cb = 1;
            ObjectListIterator var22 = objectArrayList.iterator();

            label95:
            while(var22.hasNext()) {
                RoomDefinition roomDefinition5 = (RoomDefinition)var22.next();
                int db = 0;
                y = 0;

                while(true) {
                    while(true) {
                        do {
                            if (db >= 2 || y >= 5) {
                                continue label95;
                            }

                            ++y;
                            fb = randomSource.nextInt(6);
                        } while(!roomDefinition5.hasOpening[fb]);

                        ab = Direction.from3DDataValue(fb).getOpposite().get3DDataValue();
                        roomDefinition5.hasOpening[fb] = false;
                        roomDefinition5.connections[fb].hasOpening[ab] = false;
                        if (roomDefinition5.findSource(cb++) && roomDefinition5.connections[fb].findSource(cb++)) {
                            ++db;
                        } else {
                            roomDefinition5.hasOpening[fb] = true;
                            roomDefinition5.connections[fb].hasOpening[ab] = true;
                        }
                    }
                }
            }

            objectArrayList.add(roomDefinition);
            objectArrayList.add(roomDefinition2);
            objectArrayList.add(roomDefinition3);
            return objectArrayList;
        }

        public void postProcess(WorldGenLevel worldGenLevel, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource randomSource, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            int i = Math.max(worldGenLevel.getSeaLevel(), 64) - this.boundingBox.minY();
            this.generateWaterBox(worldGenLevel, boundingBox, 0, 0, 0, 58, i, 58);
            this.generateWing(false, 0, worldGenLevel, randomSource, boundingBox);
            this.generateWing(true, 33, worldGenLevel, randomSource, boundingBox);
            this.generateEntranceArchs(worldGenLevel, randomSource, boundingBox);
            this.generateEntranceWall(worldGenLevel, randomSource, boundingBox);
            this.generateRoofPiece(worldGenLevel, randomSource, boundingBox);
            this.generateLowerWall(worldGenLevel, randomSource, boundingBox);
            this.generateMiddleWall(worldGenLevel, randomSource, boundingBox);
            this.generateUpperWall(worldGenLevel, randomSource, boundingBox);

            int j;
            label72:
            for(j = 0; j < 7; ++j) {
                int k = 0;

                while(true) {
                    while(true) {
                        if (k >= 7) {
                            continue label72;
                        }

                        if (k == 0 && j == 3) {
                            k = 6;
                        }

                        int l = j * 9;
                        int m = k * 9;

                        for(int n = 0; n < 4; ++n) {
                            for(int o = 0; o < 4; ++o) {
                                this.placeBlock(worldGenLevel, BASE_LIGHT, l + n, 0, m + o, boundingBox);
                                this.fillColumnDown(worldGenLevel, BASE_LIGHT, l + n, -1, m + o, boundingBox);
                            }
                        }

                        if (j != 0 && j != 6) {
                            k += 6;
                        } else {
                            ++k;
                        }
                    }
                }
            }

            for(j = 0; j < 5; ++j) {
                this.generateWaterBox(worldGenLevel, boundingBox, -1 - j, 0 + j * 2, -1 - j, -1 - j, 23, 58 + j);
                this.generateWaterBox(worldGenLevel, boundingBox, 58 + j, 0 + j * 2, -1 - j, 58 + j, 23, 58 + j);
                this.generateWaterBox(worldGenLevel, boundingBox, 0 - j, 0 + j * 2, -1 - j, 57 + j, 23, -1 - j);
                this.generateWaterBox(worldGenLevel, boundingBox, 0 - j, 0 + j * 2, 58 + j, 57 + j, 23, 58 + j);
            }

            Iterator var15 = this.childPieces.iterator();

            while(var15.hasNext()) {
                OceanMonumentPiece oceanMonumentPiece = (OceanMonumentPiece)var15.next();
                if (oceanMonumentPiece.getBoundingBox().intersects(boundingBox)) {
                    oceanMonumentPiece.postProcess(worldGenLevel, structureManager, chunkGenerator, randomSource, boundingBox, chunkPos, blockPos);
                }
            }

        }

        private void generateWing(boolean bl, int i, WorldGenLevel worldGenLevel, RandomSource randomSource, BoundingBox boundingBox) {
            int j = true;
            if (this.chunkIntersects(boundingBox, i, 0, i + 23, 20)) {
                this.generateBox(worldGenLevel, boundingBox, i + 0, 0, 0, i + 24, 0, 20, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(worldGenLevel, boundingBox, i + 0, 1, 0, i + 24, 10, 20);

                int l;
                for(l = 0; l < 4; ++l) {
                    this.generateBox(worldGenLevel, boundingBox, i + l, l + 1, l, i + l, l + 1, 20, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, i + l + 7, l + 5, l + 7, i + l + 7, l + 5, 20, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, i + 17 - l, l + 5, l + 7, i + 17 - l, l + 5, 20, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, i + 24 - l, l + 1, l, i + 24 - l, l + 1, 20, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, i + l + 1, l + 1, l, i + 23 - l, l + 1, l, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, i + l + 8, l + 5, l + 7, i + 16 - l, l + 5, l + 7, BASE_LIGHT, BASE_LIGHT, false);
                }

                this.generateBox(worldGenLevel, boundingBox, i + 4, 4, 4, i + 6, 4, 20, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, i + 7, 4, 4, i + 17, 4, 6, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, i + 18, 4, 4, i + 20, 4, 20, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, i + 11, 8, 11, i + 13, 8, 20, BASE_GRAY, BASE_GRAY, false);
                this.placeBlock(worldGenLevel, DOT_DECO_DATA, i + 12, 9, 12, boundingBox);
                this.placeBlock(worldGenLevel, DOT_DECO_DATA, i + 12, 9, 15, boundingBox);
                this.placeBlock(worldGenLevel, DOT_DECO_DATA, i + 12, 9, 18, boundingBox);
                l = i + (bl ? 19 : 5);
                int m = i + (bl ? 5 : 19);

                int p;
                for(p = 20; p >= 5; p -= 3) {
                    this.placeBlock(worldGenLevel, DOT_DECO_DATA, l, 5, p, boundingBox);
                }

                for(p = 19; p >= 7; p -= 3) {
                    this.placeBlock(worldGenLevel, DOT_DECO_DATA, m, 5, p, boundingBox);
                }

                for(p = 0; p < 4; ++p) {
                    int q = bl ? i + 24 - (17 - p * 3) : i + 17 - p * 3;
                    this.placeBlock(worldGenLevel, DOT_DECO_DATA, q, 5, 5, boundingBox);
                }

                this.placeBlock(worldGenLevel, DOT_DECO_DATA, m, 5, 5, boundingBox);
                this.generateBox(worldGenLevel, boundingBox, i + 11, 1, 12, i + 13, 7, 12, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, i + 12, 1, 11, i + 12, 7, 13, BASE_GRAY, BASE_GRAY, false);
            }

        }

        private void generateEntranceArchs(WorldGenLevel worldGenLevel, RandomSource randomSource, BoundingBox boundingBox) {
            if (this.chunkIntersects(boundingBox, 22, 5, 35, 17)) {
                this.generateWaterBox(worldGenLevel, boundingBox, 25, 0, 0, 32, 8, 20);

                for(int i = 0; i < 4; ++i) {
                    this.generateBox(worldGenLevel, boundingBox, 24, 2, 5 + i * 4, 24, 4, 5 + i * 4, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 22, 4, 5 + i * 4, 23, 4, 5 + i * 4, BASE_LIGHT, BASE_LIGHT, false);
                    this.placeBlock(worldGenLevel, BASE_LIGHT, 25, 5, 5 + i * 4, boundingBox);
                    this.placeBlock(worldGenLevel, BASE_LIGHT, 26, 6, 5 + i * 4, boundingBox);
                    this.placeBlock(worldGenLevel, LAMP_BLOCK, 26, 5, 5 + i * 4, boundingBox);
                    this.generateBox(worldGenLevel, boundingBox, 33, 2, 5 + i * 4, 33, 4, 5 + i * 4, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 34, 4, 5 + i * 4, 35, 4, 5 + i * 4, BASE_LIGHT, BASE_LIGHT, false);
                    this.placeBlock(worldGenLevel, BASE_LIGHT, 32, 5, 5 + i * 4, boundingBox);
                    this.placeBlock(worldGenLevel, BASE_LIGHT, 31, 6, 5 + i * 4, boundingBox);
                    this.placeBlock(worldGenLevel, LAMP_BLOCK, 31, 5, 5 + i * 4, boundingBox);
                    this.generateBox(worldGenLevel, boundingBox, 27, 6, 5 + i * 4, 30, 6, 5 + i * 4, BASE_GRAY, BASE_GRAY, false);
                }
            }

        }

        private void generateEntranceWall(WorldGenLevel worldGenLevel, RandomSource randomSource, BoundingBox boundingBox) {
            if (this.chunkIntersects(boundingBox, 15, 20, 42, 21)) {
                this.generateBox(worldGenLevel, boundingBox, 15, 0, 21, 42, 0, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(worldGenLevel, boundingBox, 26, 1, 21, 31, 3, 21);
                this.generateBox(worldGenLevel, boundingBox, 21, 12, 21, 36, 12, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 17, 11, 21, 40, 11, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 16, 10, 21, 41, 10, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 15, 7, 21, 42, 9, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 16, 6, 21, 41, 6, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 17, 5, 21, 40, 5, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 21, 4, 21, 36, 4, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 22, 3, 21, 26, 3, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 31, 3, 21, 35, 3, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 23, 2, 21, 25, 2, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 32, 2, 21, 34, 2, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 28, 4, 20, 29, 4, 21, BASE_LIGHT, BASE_LIGHT, false);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 27, 3, 21, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 30, 3, 21, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 26, 2, 21, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 31, 2, 21, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 25, 1, 21, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 32, 1, 21, boundingBox);

                int k;
                for(k = 0; k < 7; ++k) {
                    this.placeBlock(worldGenLevel, BASE_BLACK, 28 - k, 6 + k, 21, boundingBox);
                    this.placeBlock(worldGenLevel, BASE_BLACK, 29 + k, 6 + k, 21, boundingBox);
                }

                for(k = 0; k < 4; ++k) {
                    this.placeBlock(worldGenLevel, BASE_BLACK, 28 - k, 9 + k, 21, boundingBox);
                    this.placeBlock(worldGenLevel, BASE_BLACK, 29 + k, 9 + k, 21, boundingBox);
                }

                this.placeBlock(worldGenLevel, BASE_BLACK, 28, 12, 21, boundingBox);
                this.placeBlock(worldGenLevel, BASE_BLACK, 29, 12, 21, boundingBox);

                for(k = 0; k < 3; ++k) {
                    this.placeBlock(worldGenLevel, BASE_BLACK, 22 - k * 2, 8, 21, boundingBox);
                    this.placeBlock(worldGenLevel, BASE_BLACK, 22 - k * 2, 9, 21, boundingBox);
                    this.placeBlock(worldGenLevel, BASE_BLACK, 35 + k * 2, 8, 21, boundingBox);
                    this.placeBlock(worldGenLevel, BASE_BLACK, 35 + k * 2, 9, 21, boundingBox);
                }

                this.generateWaterBox(worldGenLevel, boundingBox, 15, 13, 21, 42, 15, 21);
                this.generateWaterBox(worldGenLevel, boundingBox, 15, 1, 21, 15, 6, 21);
                this.generateWaterBox(worldGenLevel, boundingBox, 16, 1, 21, 16, 5, 21);
                this.generateWaterBox(worldGenLevel, boundingBox, 17, 1, 21, 20, 4, 21);
                this.generateWaterBox(worldGenLevel, boundingBox, 21, 1, 21, 21, 3, 21);
                this.generateWaterBox(worldGenLevel, boundingBox, 22, 1, 21, 22, 2, 21);
                this.generateWaterBox(worldGenLevel, boundingBox, 23, 1, 21, 24, 1, 21);
                this.generateWaterBox(worldGenLevel, boundingBox, 42, 1, 21, 42, 6, 21);
                this.generateWaterBox(worldGenLevel, boundingBox, 41, 1, 21, 41, 5, 21);
                this.generateWaterBox(worldGenLevel, boundingBox, 37, 1, 21, 40, 4, 21);
                this.generateWaterBox(worldGenLevel, boundingBox, 36, 1, 21, 36, 3, 21);
                this.generateWaterBox(worldGenLevel, boundingBox, 33, 1, 21, 34, 1, 21);
                this.generateWaterBox(worldGenLevel, boundingBox, 35, 1, 21, 35, 2, 21);
            }

        }

        private void generateRoofPiece(WorldGenLevel worldGenLevel, RandomSource randomSource, BoundingBox boundingBox) {
            if (this.chunkIntersects(boundingBox, 21, 21, 36, 36)) {
                this.generateBox(worldGenLevel, boundingBox, 21, 0, 22, 36, 0, 36, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(worldGenLevel, boundingBox, 21, 1, 22, 36, 23, 36);

                for(int i = 0; i < 4; ++i) {
                    this.generateBox(worldGenLevel, boundingBox, 21 + i, 13 + i, 21 + i, 36 - i, 13 + i, 21 + i, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 21 + i, 13 + i, 36 - i, 36 - i, 13 + i, 36 - i, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 21 + i, 13 + i, 22 + i, 21 + i, 13 + i, 35 - i, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(worldGenLevel, boundingBox, 36 - i, 13 + i, 22 + i, 36 - i, 13 + i, 35 - i, BASE_LIGHT, BASE_LIGHT, false);
                }

                this.generateBox(worldGenLevel, boundingBox, 25, 16, 25, 32, 16, 32, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 25, 17, 25, 25, 19, 25, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 32, 17, 25, 32, 19, 25, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 25, 17, 32, 25, 19, 32, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 32, 17, 32, 32, 19, 32, BASE_LIGHT, BASE_LIGHT, false);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 26, 20, 26, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 27, 21, 27, boundingBox);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 27, 20, 27, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 26, 20, 31, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 27, 21, 30, boundingBox);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 27, 20, 30, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 31, 20, 31, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 30, 21, 30, boundingBox);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 30, 20, 30, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 31, 20, 26, boundingBox);
                this.placeBlock(worldGenLevel, BASE_LIGHT, 30, 21, 27, boundingBox);
                this.placeBlock(worldGenLevel, LAMP_BLOCK, 30, 20, 27, boundingBox);
                this.generateBox(worldGenLevel, boundingBox, 28, 21, 27, 29, 21, 27, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 27, 21, 28, 27, 21, 29, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 28, 21, 30, 29, 21, 30, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 30, 21, 28, 30, 21, 29, BASE_GRAY, BASE_GRAY, false);
            }

        }

        private void generateLowerWall(WorldGenLevel worldGenLevel, RandomSource randomSource, BoundingBox boundingBox) {
            int k;
            if (this.chunkIntersects(boundingBox, 0, 21, 6, 58)) {
                this.generateBox(worldGenLevel, boundingBox, 0, 0, 21, 6, 0, 57, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(worldGenLevel, boundingBox, 0, 1, 21, 6, 7, 57);
                this.generateBox(worldGenLevel, boundingBox, 4, 4, 21, 6, 4, 53, BASE_GRAY, BASE_GRAY, false);

                for(k = 0; k < 4; ++k) {
                    this.generateBox(worldGenLevel, boundingBox, k, k + 1, 21, k, k + 1, 57 - k, BASE_LIGHT, BASE_LIGHT, false);
                }

                for(k = 23; k < 53; k += 3) {
                    this.placeBlock(worldGenLevel, DOT_DECO_DATA, 5, 5, k, boundingBox);
                }

                this.placeBlock(worldGenLevel, DOT_DECO_DATA, 5, 5, 52, boundingBox);

                for(k = 0; k < 4; ++k) {
                    this.generateBox(worldGenLevel, boundingBox, k, k + 1, 21, k, k + 1, 57 - k, BASE_LIGHT, BASE_LIGHT, false);
                }

                this.generateBox(worldGenLevel, boundingBox, 4, 1, 52, 6, 3, 52, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 5, 1, 51, 5, 3, 53, BASE_GRAY, BASE_GRAY, false);
            }

            if (this.chunkIntersects(boundingBox, 51, 21, 58, 58)) {
                this.generateBox(worldGenLevel, boundingBox, 51, 0, 21, 57, 0, 57, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(worldGenLevel, boundingBox, 51, 1, 21, 57, 7, 57);
                this.generateBox(worldGenLevel, boundingBox, 51, 4, 21, 53, 4, 53, BASE_GRAY, BASE_GRAY, false);

                for(k = 0; k < 4; ++k) {
                    this.generateBox(worldGenLevel, boundingBox, 57 - k, k + 1, 21, 57 - k, k + 1, 57 - k, BASE_LIGHT, BASE_LIGHT, false);
                }

                for(k = 23; k < 53; k += 3) {
                    this.placeBlock(worldGenLevel, DOT_DECO_DATA, 52, 5, k, boundingBox);
                }

                this.placeBlock(worldGenLevel, DOT_DECO_DATA, 52, 5, 52, boundingBox);
                this.generateBox(worldGenLevel, boundingBox, 51, 1, 52, 53, 3, 52, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 52, 1, 51, 52, 3, 53, BASE_GRAY, BASE_GRAY, false);
            }

            if (this.chunkIntersects(boundingBox, 0, 51, 57, 57)) {
                this.generateBox(worldGenLevel, boundingBox, 7, 0, 51, 50, 0, 57, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(worldGenLevel, boundingBox, 7, 1, 51, 50, 10, 57);

                for(k = 0; k < 4; ++k) {
                    this.generateBox(worldGenLevel, boundingBox, k + 1, k + 1, 57 - k, 56 - k, k + 1, 57 - k, BASE_LIGHT, BASE_LIGHT, false);
                }
            }

        }

        private void generateMiddleWall(WorldGenLevel worldGenLevel, RandomSource randomSource, BoundingBox boundingBox) {
            int n;
            if (this.chunkIntersects(boundingBox, 7, 21, 13, 50)) {
                this.generateBox(worldGenLevel, boundingBox, 7, 0, 21, 13, 0, 50, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(worldGenLevel, boundingBox, 7, 1, 21, 13, 10, 50);
                this.generateBox(worldGenLevel, boundingBox, 11, 8, 21, 13, 8, 53, BASE_GRAY, BASE_GRAY, false);

                for(n = 0; n < 4; ++n) {
                    this.generateBox(worldGenLevel, boundingBox, n + 7, n + 5, 21, n + 7, n + 5, 54, BASE_LIGHT, BASE_LIGHT, false);
                }

                for(n = 21; n <= 45; n += 3) {
                    this.placeBlock(worldGenLevel, DOT_DECO_DATA, 12, 9, n, boundingBox);
                }
            }

            if (this.chunkIntersects(boundingBox, 44, 21, 50, 54)) {
                this.generateBox(worldGenLevel, boundingBox, 44, 0, 21, 50, 0, 50, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(worldGenLevel, boundingBox, 44, 1, 21, 50, 10, 50);
                this.generateBox(worldGenLevel, boundingBox, 44, 8, 21, 46, 8, 53, BASE_GRAY, BASE_GRAY, false);

                for(n = 0; n < 4; ++n) {
                    this.generateBox(worldGenLevel, boundingBox, 50 - n, n + 5, 21, 50 - n, n + 5, 54, BASE_LIGHT, BASE_LIGHT, false);
                }

                for(n = 21; n <= 45; n += 3) {
                    this.placeBlock(worldGenLevel, DOT_DECO_DATA, 45, 9, n, boundingBox);
                }
            }

            if (this.chunkIntersects(boundingBox, 8, 44, 49, 54)) {
                this.generateBox(worldGenLevel, boundingBox, 14, 0, 44, 43, 0, 50, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(worldGenLevel, boundingBox, 14, 1, 44, 43, 10, 50);

                for(n = 12; n <= 45; n += 3) {
                    this.placeBlock(worldGenLevel, DOT_DECO_DATA, n, 9, 45, boundingBox);
                    this.placeBlock(worldGenLevel, DOT_DECO_DATA, n, 9, 52, boundingBox);
                    if (n == 12 || n == 18 || n == 24 || n == 33 || n == 39 || n == 45) {
                        this.placeBlock(worldGenLevel, DOT_DECO_DATA, n, 9, 47, boundingBox);
                        this.placeBlock(worldGenLevel, DOT_DECO_DATA, n, 9, 50, boundingBox);
                        this.placeBlock(worldGenLevel, DOT_DECO_DATA, n, 10, 45, boundingBox);
                        this.placeBlock(worldGenLevel, DOT_DECO_DATA, n, 10, 46, boundingBox);
                        this.placeBlock(worldGenLevel, DOT_DECO_DATA, n, 10, 51, boundingBox);
                        this.placeBlock(worldGenLevel, DOT_DECO_DATA, n, 10, 52, boundingBox);
                        this.placeBlock(worldGenLevel, DOT_DECO_DATA, n, 11, 47, boundingBox);
                        this.placeBlock(worldGenLevel, DOT_DECO_DATA, n, 11, 50, boundingBox);
                        this.placeBlock(worldGenLevel, DOT_DECO_DATA, n, 12, 48, boundingBox);
                        this.placeBlock(worldGenLevel, DOT_DECO_DATA, n, 12, 49, boundingBox);
                    }
                }

                for(n = 0; n < 3; ++n) {
                    this.generateBox(worldGenLevel, boundingBox, 8 + n, 5 + n, 54, 49 - n, 5 + n, 54, BASE_GRAY, BASE_GRAY, false);
                }

                this.generateBox(worldGenLevel, boundingBox, 11, 8, 54, 46, 8, 54, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, 14, 8, 44, 43, 8, 53, BASE_GRAY, BASE_GRAY, false);
            }

        }

        private void generateUpperWall(WorldGenLevel worldGenLevel, RandomSource randomSource, BoundingBox boundingBox) {
            int n;
            if (this.chunkIntersects(boundingBox, 14, 21, 20, 43)) {
                this.generateBox(worldGenLevel, boundingBox, 14, 0, 21, 20, 0, 43, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(worldGenLevel, boundingBox, 14, 1, 22, 20, 14, 43);
                this.generateBox(worldGenLevel, boundingBox, 18, 12, 22, 20, 12, 39, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 18, 12, 21, 20, 12, 21, BASE_LIGHT, BASE_LIGHT, false);

                for(n = 0; n < 4; ++n) {
                    this.generateBox(worldGenLevel, boundingBox, n + 14, n + 9, 21, n + 14, n + 9, 43 - n, BASE_LIGHT, BASE_LIGHT, false);
                }

                for(n = 23; n <= 39; n += 3) {
                    this.placeBlock(worldGenLevel, DOT_DECO_DATA, 19, 13, n, boundingBox);
                }
            }

            if (this.chunkIntersects(boundingBox, 37, 21, 43, 43)) {
                this.generateBox(worldGenLevel, boundingBox, 37, 0, 21, 43, 0, 43, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(worldGenLevel, boundingBox, 37, 1, 22, 43, 14, 43);
                this.generateBox(worldGenLevel, boundingBox, 37, 12, 22, 39, 12, 39, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, 37, 12, 21, 39, 12, 21, BASE_LIGHT, BASE_LIGHT, false);

                for(n = 0; n < 4; ++n) {
                    this.generateBox(worldGenLevel, boundingBox, 43 - n, n + 9, 21, 43 - n, n + 9, 43 - n, BASE_LIGHT, BASE_LIGHT, false);
                }

                for(n = 23; n <= 39; n += 3) {
                    this.placeBlock(worldGenLevel, DOT_DECO_DATA, 38, 13, n, boundingBox);
                }
            }

            if (this.chunkIntersects(boundingBox, 15, 37, 42, 43)) {
                this.generateBox(worldGenLevel, boundingBox, 21, 0, 37, 36, 0, 43, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(worldGenLevel, boundingBox, 21, 1, 37, 36, 14, 43);
                this.generateBox(worldGenLevel, boundingBox, 21, 12, 37, 36, 12, 39, BASE_GRAY, BASE_GRAY, false);

                for(n = 0; n < 4; ++n) {
                    this.generateBox(worldGenLevel, boundingBox, 15 + n, n + 9, 43 - n, 42 - n, n + 9, 43 - n, BASE_LIGHT, BASE_LIGHT, false);
                }

                for(n = 21; n <= 36; n += 3) {
                    this.placeBlock(worldGenLevel, DOT_DECO_DATA, n, 13, 38, boundingBox);
                }
            }

        }
    }

    protected abstract static class OceanMonumentPiece extends StructurePiece {
        protected static final BlockState BASE_GRAY;
        protected static final BlockState BASE_LIGHT;
        protected static final BlockState BASE_BLACK;
        protected static final BlockState DOT_DECO_DATA;
        protected static final BlockState LAMP_BLOCK;
        protected static final boolean DO_FILL = true;
        protected static final BlockState FILL_BLOCK;
        protected static final Set<Block> FILL_KEEP;
        protected static final int GRIDROOM_WIDTH = 8;
        protected static final int GRIDROOM_DEPTH = 8;
        protected static final int GRIDROOM_HEIGHT = 4;
        protected static final int GRID_WIDTH = 5;
        protected static final int GRID_DEPTH = 5;
        protected static final int GRID_HEIGHT = 3;
        protected static final int GRID_FLOOR_COUNT = 25;
        protected static final int GRID_SIZE = 75;
        protected static final int GRIDROOM_SOURCE_INDEX;
        protected static final int GRIDROOM_TOP_CONNECT_INDEX;
        protected static final int GRIDROOM_LEFTWING_CONNECT_INDEX;
        protected static final int GRIDROOM_RIGHTWING_CONNECT_INDEX;
        protected static final int LEFTWING_INDEX = 1001;
        protected static final int RIGHTWING_INDEX = 1002;
        protected static final int PENTHOUSE_INDEX = 1003;
        protected RoomDefinition roomDefinition;

        protected static int getRoomIndex(int i, int j, int k) {
            return j * 25 + k * 5 + i;
        }

        public OceanMonumentPiece(StructurePieceType structurePieceType, Direction direction, int i, BoundingBox boundingBox) {
            super(structurePieceType, i, boundingBox);
            this.setOrientation(direction);
        }

        protected OceanMonumentPiece(StructurePieceType structurePieceType, int i, Direction direction, RoomDefinition roomDefinition, int j, int k, int l) {
            super(structurePieceType, i, makeBoundingBox(direction, roomDefinition, j, k, l));
            this.setOrientation(direction);
            this.roomDefinition = roomDefinition;
        }

        private static BoundingBox makeBoundingBox(Direction direction, RoomDefinition roomDefinition, int i, int j, int k) {
            int l = roomDefinition.index;
            int m = l % 5;
            int n = l / 5 % 5;
            int o = l / 25;
            BoundingBox boundingBox = makeBoundingBox(0, 0, 0, direction, i * 8, j * 4, k * 8);
            switch (direction) {
                case NORTH:
                    boundingBox.move(m * 8, o * 4, -(n + k) * 8 + 1);
                    break;
                case SOUTH:
                    boundingBox.move(m * 8, o * 4, n * 8);
                    break;
                case WEST:
                    boundingBox.move(-(n + k) * 8 + 1, o * 4, m * 8);
                    break;
                case EAST:
                default:
                    boundingBox.move(n * 8, o * 4, m * 8);
            }

            return boundingBox;
        }

        public OceanMonumentPiece(StructurePieceType structurePieceType, CompoundTag compoundTag) {
            super(structurePieceType, compoundTag);
        }

        protected void addAdditionalSaveData(StructurePieceSerializationContext structurePieceSerializationContext, CompoundTag compoundTag) {
        }

        protected void generateWaterBox(WorldGenLevel worldGenLevel, BoundingBox boundingBox, int i, int j, int k, int l, int m, int n) {
            for(int o = j; o <= m; ++o) {
                for(int p = i; p <= l; ++p) {
                    for(int q = k; q <= n; ++q) {
                        BlockState blockState = this.getBlock(worldGenLevel, p, o, q, boundingBox);
                        if (!FILL_KEEP.contains(blockState.getBlock())) {
                            if (this.getWorldY(o) >= worldGenLevel.getSeaLevel() && blockState != FILL_BLOCK) {
                                this.placeBlock(worldGenLevel, Blocks.AIR.defaultBlockState(), p, o, q, boundingBox);
                            } else {
                                this.placeBlock(worldGenLevel, FILL_BLOCK, p, o, q, boundingBox);
                            }
                        }
                    }
                }
            }

        }

        protected void generateDefaultFloor(WorldGenLevel worldGenLevel, BoundingBox boundingBox, int i, int j, boolean bl) {
            if (bl) {
                this.generateBox(worldGenLevel, boundingBox, i + 0, 0, j + 0, i + 2, 0, j + 8 - 1, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, i + 5, 0, j + 0, i + 8 - 1, 0, j + 8 - 1, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, i + 3, 0, j + 0, i + 4, 0, j + 2, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, i + 3, 0, j + 5, i + 4, 0, j + 8 - 1, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(worldGenLevel, boundingBox, i + 3, 0, j + 2, i + 4, 0, j + 2, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, i + 3, 0, j + 5, i + 4, 0, j + 5, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, i + 2, 0, j + 3, i + 2, 0, j + 4, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(worldGenLevel, boundingBox, i + 5, 0, j + 3, i + 5, 0, j + 4, BASE_LIGHT, BASE_LIGHT, false);
            } else {
                this.generateBox(worldGenLevel, boundingBox, i + 0, 0, j + 0, i + 8 - 1, 0, j + 8 - 1, BASE_GRAY, BASE_GRAY, false);
            }

        }

        protected void generateBoxOnFillOnly(WorldGenLevel worldGenLevel, BoundingBox boundingBox, int i, int j, int k, int l, int m, int n, BlockState blockState) {
            for(int o = j; o <= m; ++o) {
                for(int p = i; p <= l; ++p) {
                    for(int q = k; q <= n; ++q) {
                        if (this.getBlock(worldGenLevel, p, o, q, boundingBox) == FILL_BLOCK) {
                            this.placeBlock(worldGenLevel, blockState, p, o, q, boundingBox);
                        }
                    }
                }
            }

        }

        protected boolean chunkIntersects(BoundingBox boundingBox, int i, int j, int k, int l) {
            int m = this.getWorldX(i, j);
            int n = this.getWorldZ(i, j);
            int o = this.getWorldX(k, l);
            int p = this.getWorldZ(k, l);
            return boundingBox.intersects(Math.min(m, o), Math.min(n, p), Math.max(m, o), Math.max(n, p));
        }

        protected boolean spawnElder(WorldGenLevel worldGenLevel, BoundingBox boundingBox, int i, int j, int k) {
            BlockPos blockPos = this.getWorldPos(i, j, k);
            if (boundingBox.isInside(blockPos)) {
                ElderGuardian elderGuardian = (ElderGuardian)EntityType.ELDER_GUARDIAN.create(worldGenLevel.getLevel());
                elderGuardian.heal(elderGuardian.getMaxHealth());
                elderGuardian.moveTo((double)blockPos.getX() + 0.5, (double)blockPos.getY(), (double)blockPos.getZ() + 0.5, 0.0F, 0.0F);
                elderGuardian.finalizeSpawn(worldGenLevel, worldGenLevel.getCurrentDifficultyAt(elderGuardian.blockPosition()), MobSpawnType.STRUCTURE, (SpawnGroupData)null, (CompoundTag)null);
                worldGenLevel.addFreshEntityWithPassengers(elderGuardian);
                return true;
            } else {
                return false;
            }
        }

        static {
            BASE_GRAY = Blocks.PRISMARINE.defaultBlockState();
            BASE_LIGHT = Blocks.PRISMARINE_BRICKS.defaultBlockState();
            BASE_BLACK = Blocks.DARK_PRISMARINE.defaultBlockState();
            DOT_DECO_DATA = BASE_LIGHT;
            LAMP_BLOCK = Blocks.SEA_LANTERN.defaultBlockState();
            FILL_BLOCK = Blocks.WATER.defaultBlockState();
            FILL_KEEP = ImmutableSet.builder().add((Object)Blocks.ICE).add((Object)Blocks.PACKED_ICE).add((Object)Blocks.BLUE_ICE).add((Object)FILL_BLOCK.getBlock()).build();
            GRIDROOM_SOURCE_INDEX = getRoomIndex(2, 0, 0);
            GRIDROOM_TOP_CONNECT_INDEX = getRoomIndex(2, 2, 0);
            GRIDROOM_LEFTWING_CONNECT_INDEX = getRoomIndex(0, 1, 0);
            GRIDROOM_RIGHTWING_CONNECT_INDEX = getRoomIndex(4, 1, 0);
        }
    }
}

