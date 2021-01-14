package net.minecraft.world.level.levelgen.structure;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;

public class OceanMonumentPieces {
    static class FitDoubleXRoom implements OceanMonumentPieces.MonumentRoomFitter {
        private FitDoubleXRoom() {
        }

        @Override
        public boolean fits(OceanMonumentPieces.RoomDefinition definition) {
            return definition.hasOpening[Direction.EAST.get3DDataValue()] && !definition.connections[Direction.EAST.get3DDataValue()].claimed;
        }

        @Override
        public OceanMonumentPieces.OceanMonumentPiece create(Direction direction, OceanMonumentPieces.RoomDefinition definition, Random random) {
            definition.claimed = true;
            definition.connections[Direction.EAST.get3DDataValue()].claimed = true;
            return new OceanMonumentPieces.OceanMonumentDoubleXRoom(direction, definition);
        }
    }

    static class FitDoubleXYRoom implements OceanMonumentPieces.MonumentRoomFitter {
        private FitDoubleXYRoom() {
        }

        @Override
        public boolean fits(OceanMonumentPieces.RoomDefinition definition) {
            if (definition.hasOpening[Direction.EAST.get3DDataValue()]
                && !definition.connections[Direction.EAST.get3DDataValue()].claimed
                && definition.hasOpening[Direction.UP.get3DDataValue()]
                && !definition.connections[Direction.UP.get3DDataValue()].claimed) {
                OceanMonumentPieces.RoomDefinition roomDefinition = definition.connections[Direction.EAST.get3DDataValue()];
                return roomDefinition.hasOpening[Direction.UP.get3DDataValue()] && !roomDefinition.connections[Direction.UP.get3DDataValue()].claimed;
            } else {
                return false;
            }
        }

        @Override
        public OceanMonumentPieces.OceanMonumentPiece create(Direction direction, OceanMonumentPieces.RoomDefinition definition, Random random) {
            definition.claimed = true;
            definition.connections[Direction.EAST.get3DDataValue()].claimed = true;
            definition.connections[Direction.UP.get3DDataValue()].claimed = true;
            definition.connections[Direction.EAST.get3DDataValue()].connections[Direction.UP.get3DDataValue()].claimed = true;
            return new OceanMonumentPieces.OceanMonumentDoubleXYRoom(direction, definition);
        }
    }

    static class FitDoubleYRoom implements OceanMonumentPieces.MonumentRoomFitter {
        private FitDoubleYRoom() {
        }

        @Override
        public boolean fits(OceanMonumentPieces.RoomDefinition definition) {
            return definition.hasOpening[Direction.UP.get3DDataValue()] && !definition.connections[Direction.UP.get3DDataValue()].claimed;
        }

        @Override
        public OceanMonumentPieces.OceanMonumentPiece create(Direction direction, OceanMonumentPieces.RoomDefinition definition, Random random) {
            definition.claimed = true;
            definition.connections[Direction.UP.get3DDataValue()].claimed = true;
            return new OceanMonumentPieces.OceanMonumentDoubleYRoom(direction, definition);
        }
    }

    static class FitDoubleYZRoom implements OceanMonumentPieces.MonumentRoomFitter {
        private FitDoubleYZRoom() {
        }

        @Override
        public boolean fits(OceanMonumentPieces.RoomDefinition definition) {
            if (definition.hasOpening[Direction.NORTH.get3DDataValue()]
                && !definition.connections[Direction.NORTH.get3DDataValue()].claimed
                && definition.hasOpening[Direction.UP.get3DDataValue()]
                && !definition.connections[Direction.UP.get3DDataValue()].claimed) {
                OceanMonumentPieces.RoomDefinition roomDefinition = definition.connections[Direction.NORTH.get3DDataValue()];
                return roomDefinition.hasOpening[Direction.UP.get3DDataValue()] && !roomDefinition.connections[Direction.UP.get3DDataValue()].claimed;
            } else {
                return false;
            }
        }

        @Override
        public OceanMonumentPieces.OceanMonumentPiece create(Direction direction, OceanMonumentPieces.RoomDefinition definition, Random random) {
            definition.claimed = true;
            definition.connections[Direction.NORTH.get3DDataValue()].claimed = true;
            definition.connections[Direction.UP.get3DDataValue()].claimed = true;
            definition.connections[Direction.NORTH.get3DDataValue()].connections[Direction.UP.get3DDataValue()].claimed = true;
            return new OceanMonumentPieces.OceanMonumentDoubleYZRoom(direction, definition);
        }
    }

    static class FitDoubleZRoom implements OceanMonumentPieces.MonumentRoomFitter {
        private FitDoubleZRoom() {
        }

        @Override
        public boolean fits(OceanMonumentPieces.RoomDefinition definition) {
            return definition.hasOpening[Direction.NORTH.get3DDataValue()] && !definition.connections[Direction.NORTH.get3DDataValue()].claimed;
        }

        @Override
        public OceanMonumentPieces.OceanMonumentPiece create(Direction direction, OceanMonumentPieces.RoomDefinition definition, Random random) {
            OceanMonumentPieces.RoomDefinition roomDefinition = definition;
            if (!definition.hasOpening[Direction.NORTH.get3DDataValue()] || definition.connections[Direction.NORTH.get3DDataValue()].claimed) {
                roomDefinition = definition.connections[Direction.SOUTH.get3DDataValue()];
            }

            roomDefinition.claimed = true;
            roomDefinition.connections[Direction.NORTH.get3DDataValue()].claimed = true;
            return new OceanMonumentPieces.OceanMonumentDoubleZRoom(direction, roomDefinition);
        }
    }

    static class FitSimpleRoom implements OceanMonumentPieces.MonumentRoomFitter {
        private FitSimpleRoom() {
        }

        @Override
        public boolean fits(OceanMonumentPieces.RoomDefinition definition) {
            return true;
        }

        @Override
        public OceanMonumentPieces.OceanMonumentPiece create(Direction direction, OceanMonumentPieces.RoomDefinition definition, Random random) {
            definition.claimed = true;
            return new OceanMonumentPieces.OceanMonumentSimpleRoom(direction, definition, random);
        }
    }

    static class FitSimpleTopRoom implements OceanMonumentPieces.MonumentRoomFitter {
        private FitSimpleTopRoom() {
        }

        @Override
        public boolean fits(OceanMonumentPieces.RoomDefinition definition) {
            return !definition.hasOpening[Direction.WEST.get3DDataValue()]
                && !definition.hasOpening[Direction.EAST.get3DDataValue()]
                && !definition.hasOpening[Direction.NORTH.get3DDataValue()]
                && !definition.hasOpening[Direction.SOUTH.get3DDataValue()]
                && !definition.hasOpening[Direction.UP.get3DDataValue()];
        }

        @Override
        public OceanMonumentPieces.OceanMonumentPiece create(Direction direction, OceanMonumentPieces.RoomDefinition definition, Random random) {
            definition.claimed = true;
            return new OceanMonumentPieces.OceanMonumentSimpleTopRoom(direction, definition);
        }
    }

    public static class MonumentBuilding extends OceanMonumentPieces.OceanMonumentPiece {
        private OceanMonumentPieces.RoomDefinition sourceRoom;
        private OceanMonumentPieces.RoomDefinition coreRoom;
        private final List<OceanMonumentPieces.OceanMonumentPiece> childPieces = Lists.newArrayList();

        public MonumentBuilding(Random random, int x, int z, Direction orientation) {
            super(StructurePieceType.OCEAN_MONUMENT_BUILDING, 0);
            this.setOrientation(orientation);
            Direction direction = this.getOrientation();
            if (direction.getAxis() == Direction.Axis.Z) {
                this.boundingBox = new BoundingBox(x, 39, z, x + 58 - 1, 61, z + 58 - 1);
            } else {
                this.boundingBox = new BoundingBox(x, 39, z, x + 58 - 1, 61, z + 58 - 1);
            }

            List<OceanMonumentPieces.RoomDefinition> list = this.generateRoomGraph(random);
            this.sourceRoom.claimed = true;
            this.childPieces.add(new OceanMonumentPieces.OceanMonumentEntryRoom(direction, this.sourceRoom));
            this.childPieces.add(new OceanMonumentPieces.OceanMonumentCoreRoom(direction, this.coreRoom));
            List<OceanMonumentPieces.MonumentRoomFitter> list2 = Lists.newArrayList();
            list2.add(new OceanMonumentPieces.FitDoubleXYRoom());
            list2.add(new OceanMonumentPieces.FitDoubleYZRoom());
            list2.add(new OceanMonumentPieces.FitDoubleZRoom());
            list2.add(new OceanMonumentPieces.FitDoubleXRoom());
            list2.add(new OceanMonumentPieces.FitDoubleYRoom());
            list2.add(new OceanMonumentPieces.FitSimpleTopRoom());
            list2.add(new OceanMonumentPieces.FitSimpleRoom());

            for (OceanMonumentPieces.RoomDefinition roomDefinition : list) {
                if (!roomDefinition.claimed && !roomDefinition.isSpecial()) {
                    for (OceanMonumentPieces.MonumentRoomFitter monumentRoomFitter : list2) {
                        if (monumentRoomFitter.fits(roomDefinition)) {
                            this.childPieces.add(monumentRoomFitter.create(direction, roomDefinition, random));
                            break;
                        }
                    }
                }
            }

            int i = this.boundingBox.y0;
            int j = this.getWorldX(9, 22);
            int k = this.getWorldZ(9, 22);

            for (OceanMonumentPieces.OceanMonumentPiece oceanMonumentPiece : this.childPieces) {
                oceanMonumentPiece.getBoundingBox().move(j, i, k);
            }

            BoundingBox boundingBox = BoundingBox.createProper(
                this.getWorldX(1, 1), this.getWorldY(1), this.getWorldZ(1, 1), this.getWorldX(23, 21), this.getWorldY(8), this.getWorldZ(23, 21)
            );
            BoundingBox boundingBox2 = BoundingBox.createProper(
                this.getWorldX(34, 1), this.getWorldY(1), this.getWorldZ(34, 1), this.getWorldX(56, 21), this.getWorldY(8), this.getWorldZ(56, 21)
            );
            BoundingBox boundingBox3 = BoundingBox.createProper(
                this.getWorldX(22, 22), this.getWorldY(13), this.getWorldZ(22, 22), this.getWorldX(35, 35), this.getWorldY(17), this.getWorldZ(35, 35)
            );
            int l = random.nextInt();
            this.childPieces.add(new OceanMonumentPieces.OceanMonumentWingRoom(direction, boundingBox, l++));
            this.childPieces.add(new OceanMonumentPieces.OceanMonumentWingRoom(direction, boundingBox2, l++));
            this.childPieces.add(new OceanMonumentPieces.OceanMonumentPenthouse(direction, boundingBox3));
        }

        public MonumentBuilding(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_BUILDING, compoundTag);
        }

        private List<OceanMonumentPieces.RoomDefinition> generateRoomGraph(Random random) {
            OceanMonumentPieces.RoomDefinition[] roomDefinitions = new OceanMonumentPieces.RoomDefinition[75];

            for (int i = 0; i < 5; i++) {
                for (int j = 0; j < 4; j++) {
                    int k = 0;
                    int l = getRoomIndex(i, 0, j);
                    roomDefinitions[l] = new OceanMonumentPieces.RoomDefinition(l);
                }
            }

            for (int m = 0; m < 5; m++) {
                for (int n = 0; n < 4; n++) {
                    int o = 1;
                    int p = getRoomIndex(m, 1, n);
                    roomDefinitions[p] = new OceanMonumentPieces.RoomDefinition(p);
                }
            }

            for (int q = 1; q < 4; q++) {
                for (int r = 0; r < 2; r++) {
                    int s = 2;
                    int t = getRoomIndex(q, 2, r);
                    roomDefinitions[t] = new OceanMonumentPieces.RoomDefinition(t);
                }
            }

            this.sourceRoom = roomDefinitions[GRIDROOM_SOURCE_INDEX];

            for (int u = 0; u < 5; u++) {
                for (int v = 0; v < 5; v++) {
                    for (int w = 0; w < 3; w++) {
                        int x = getRoomIndex(u, w, v);
                        if (roomDefinitions[x] != null) {
                            for (Direction direction : Direction.values()) {
                                int y = u + direction.getStepX();
                                int z = w + direction.getStepY();
                                int ab = v + direction.getStepZ();
                                if (y >= 0 && y < 5 && ab >= 0 && ab < 5 && z >= 0 && z < 3) {
                                    int bb = getRoomIndex(y, z, ab);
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

            OceanMonumentPieces.RoomDefinition roomDefinition = new OceanMonumentPieces.RoomDefinition(1003);
            OceanMonumentPieces.RoomDefinition roomDefinition2 = new OceanMonumentPieces.RoomDefinition(1001);
            OceanMonumentPieces.RoomDefinition roomDefinition3 = new OceanMonumentPieces.RoomDefinition(1002);
            roomDefinitions[GRIDROOM_TOP_CONNECT_INDEX].setConnection(Direction.UP, roomDefinition);
            roomDefinitions[GRIDROOM_LEFTWING_CONNECT_INDEX].setConnection(Direction.SOUTH, roomDefinition2);
            roomDefinitions[GRIDROOM_RIGHTWING_CONNECT_INDEX].setConnection(Direction.SOUTH, roomDefinition3);
            roomDefinition.claimed = true;
            roomDefinition2.claimed = true;
            roomDefinition3.claimed = true;
            this.sourceRoom.isSource = true;
            this.coreRoom = roomDefinitions[getRoomIndex(random.nextInt(4), 0, 2)];
            this.coreRoom.claimed = true;
            this.coreRoom.connections[Direction.EAST.get3DDataValue()].claimed = true;
            this.coreRoom.connections[Direction.NORTH.get3DDataValue()].claimed = true;
            this.coreRoom.connections[Direction.EAST.get3DDataValue()].connections[Direction.NORTH.get3DDataValue()].claimed = true;
            this.coreRoom.connections[Direction.UP.get3DDataValue()].claimed = true;
            this.coreRoom.connections[Direction.EAST.get3DDataValue()].connections[Direction.UP.get3DDataValue()].claimed = true;
            this.coreRoom.connections[Direction.NORTH.get3DDataValue()].connections[Direction.UP.get3DDataValue()].claimed = true;
            this.coreRoom.connections[Direction.EAST.get3DDataValue()].connections[Direction.NORTH.get3DDataValue()].connections[Direction.UP.get3DDataValue()].claimed = true;
            List<OceanMonumentPieces.RoomDefinition> list = Lists.newArrayList();

            for (OceanMonumentPieces.RoomDefinition roomDefinition4 : roomDefinitions) {
                if (roomDefinition4 != null) {
                    roomDefinition4.updateOpenings();
                    list.add(roomDefinition4);
                }
            }

            roomDefinition.updateOpenings();
            Collections.shuffle(list, random);
            int cb = 1;

            for (OceanMonumentPieces.RoomDefinition roomDefinition5 : list) {
                int db = 0;
                int eb = 0;

                while (db < 2 && eb < 5) {
                    eb++;
                    int fb = random.nextInt(6);
                    if (roomDefinition5.hasOpening[fb]) {
                        int gb = Direction.from3DDataValue(fb).getOpposite().get3DDataValue();
                        roomDefinition5.hasOpening[fb] = false;
                        roomDefinition5.connections[fb].hasOpening[gb] = false;
                        if (roomDefinition5.findSource(cb++) && roomDefinition5.connections[fb].findSource(cb++)) {
                            db++;
                        } else {
                            roomDefinition5.hasOpening[fb] = true;
                            roomDefinition5.connections[fb].hasOpening[gb] = true;
                        }
                    }
                }
            }

            list.add(roomDefinition);
            list.add(roomDefinition2);
            list.add(roomDefinition3);
            return list;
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
            int i = Math.max(level.getSeaLevel(), 64) - this.boundingBox.y0;
            this.generateWaterBox(level, box, 0, 0, 0, 58, i, 58);
            this.generateWing(false, 0, level, random, box);
            this.generateWing(true, 33, level, random, box);
            this.generateEntranceArchs(level, random, box);
            this.generateEntranceWall(level, random, box);
            this.generateRoofPiece(level, random, box);
            this.generateLowerWall(level, random, box);
            this.generateMiddleWall(level, random, box);
            this.generateUpperWall(level, random, box);

            for (int j = 0; j < 7; j++) {
                int k = 0;

                while (k < 7) {
                    if (k == 0 && j == 3) {
                        k = 6;
                    }

                    int l = j * 9;
                    int m = k * 9;

                    for (int n = 0; n < 4; n++) {
                        for (int o = 0; o < 4; o++) {
                            this.placeBlock(level, BASE_LIGHT, l + n, 0, m + o, box);
                            this.fillColumnDown(level, BASE_LIGHT, l + n, -1, m + o, box);
                        }
                    }

                    if (j != 0 && j != 6) {
                        k += 6;
                    } else {
                        k++;
                    }
                }
            }

            for (int p = 0; p < 5; p++) {
                this.generateWaterBox(level, box, -1 - p, 0 + p * 2, -1 - p, -1 - p, 23, 58 + p);
                this.generateWaterBox(level, box, 58 + p, 0 + p * 2, -1 - p, 58 + p, 23, 58 + p);
                this.generateWaterBox(level, box, 0 - p, 0 + p * 2, -1 - p, 57 + p, 23, -1 - p);
                this.generateWaterBox(level, box, 0 - p, 0 + p * 2, 58 + p, 57 + p, 23, 58 + p);
            }

            for (OceanMonumentPieces.OceanMonumentPiece oceanMonumentPiece : this.childPieces) {
                if (oceanMonumentPiece.getBoundingBox().intersects(box)) {
                    oceanMonumentPiece.postProcess(level, structureManager, chunkGenerator, random, box, chunkPos, pos);
                }
            }

            return true;
        }

        private void generateWing(boolean bl, int i, WorldGenLevel level, Random random, BoundingBox box) {
            int j = 24;
            if (this.chunkIntersects(box, i, 0, i + 23, 20)) {
                this.generateBox(level, box, i + 0, 0, 0, i + 24, 0, 20, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(level, box, i + 0, 1, 0, i + 24, 10, 20);

                for (int k = 0; k < 4; k++) {
                    this.generateBox(level, box, i + k, k + 1, k, i + k, k + 1, 20, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, i + k + 7, k + 5, k + 7, i + k + 7, k + 5, 20, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, i + 17 - k, k + 5, k + 7, i + 17 - k, k + 5, 20, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, i + 24 - k, k + 1, k, i + 24 - k, k + 1, 20, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, i + k + 1, k + 1, k, i + 23 - k, k + 1, k, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, i + k + 8, k + 5, k + 7, i + 16 - k, k + 5, k + 7, BASE_LIGHT, BASE_LIGHT, false);
                }

                this.generateBox(level, box, i + 4, 4, 4, i + 6, 4, 20, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, i + 7, 4, 4, i + 17, 4, 6, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, i + 18, 4, 4, i + 20, 4, 20, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, i + 11, 8, 11, i + 13, 8, 20, BASE_GRAY, BASE_GRAY, false);
                this.placeBlock(level, DOT_DECO_DATA, i + 12, 9, 12, box);
                this.placeBlock(level, DOT_DECO_DATA, i + 12, 9, 15, box);
                this.placeBlock(level, DOT_DECO_DATA, i + 12, 9, 18, box);
                int l = i + (bl ? 19 : 5);
                int m = i + (bl ? 5 : 19);

                for (int n = 20; n >= 5; n -= 3) {
                    this.placeBlock(level, DOT_DECO_DATA, l, 5, n, box);
                }

                for (int o = 19; o >= 7; o -= 3) {
                    this.placeBlock(level, DOT_DECO_DATA, m, 5, o, box);
                }

                for (int p = 0; p < 4; p++) {
                    int q = bl ? i + 24 - (17 - p * 3) : i + 17 - p * 3;
                    this.placeBlock(level, DOT_DECO_DATA, q, 5, 5, box);
                }

                this.placeBlock(level, DOT_DECO_DATA, m, 5, 5, box);
                this.generateBox(level, box, i + 11, 1, 12, i + 13, 7, 12, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, i + 12, 1, 11, i + 12, 7, 13, BASE_GRAY, BASE_GRAY, false);
            }
        }

        private void generateEntranceArchs(WorldGenLevel level, Random random, BoundingBox box) {
            if (this.chunkIntersects(box, 22, 5, 35, 17)) {
                this.generateWaterBox(level, box, 25, 0, 0, 32, 8, 20);

                for (int i = 0; i < 4; i++) {
                    this.generateBox(level, box, 24, 2, 5 + i * 4, 24, 4, 5 + i * 4, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 22, 4, 5 + i * 4, 23, 4, 5 + i * 4, BASE_LIGHT, BASE_LIGHT, false);
                    this.placeBlock(level, BASE_LIGHT, 25, 5, 5 + i * 4, box);
                    this.placeBlock(level, BASE_LIGHT, 26, 6, 5 + i * 4, box);
                    this.placeBlock(level, LAMP_BLOCK, 26, 5, 5 + i * 4, box);
                    this.generateBox(level, box, 33, 2, 5 + i * 4, 33, 4, 5 + i * 4, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 34, 4, 5 + i * 4, 35, 4, 5 + i * 4, BASE_LIGHT, BASE_LIGHT, false);
                    this.placeBlock(level, BASE_LIGHT, 32, 5, 5 + i * 4, box);
                    this.placeBlock(level, BASE_LIGHT, 31, 6, 5 + i * 4, box);
                    this.placeBlock(level, LAMP_BLOCK, 31, 5, 5 + i * 4, box);
                    this.generateBox(level, box, 27, 6, 5 + i * 4, 30, 6, 5 + i * 4, BASE_GRAY, BASE_GRAY, false);
                }
            }
        }

        private void generateEntranceWall(WorldGenLevel level, Random random, BoundingBox box) {
            if (this.chunkIntersects(box, 15, 20, 42, 21)) {
                this.generateBox(level, box, 15, 0, 21, 42, 0, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(level, box, 26, 1, 21, 31, 3, 21);
                this.generateBox(level, box, 21, 12, 21, 36, 12, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 17, 11, 21, 40, 11, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 16, 10, 21, 41, 10, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 15, 7, 21, 42, 9, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 16, 6, 21, 41, 6, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 17, 5, 21, 40, 5, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 21, 4, 21, 36, 4, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 22, 3, 21, 26, 3, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 31, 3, 21, 35, 3, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 23, 2, 21, 25, 2, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 32, 2, 21, 34, 2, 21, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 28, 4, 20, 29, 4, 21, BASE_LIGHT, BASE_LIGHT, false);
                this.placeBlock(level, BASE_LIGHT, 27, 3, 21, box);
                this.placeBlock(level, BASE_LIGHT, 30, 3, 21, box);
                this.placeBlock(level, BASE_LIGHT, 26, 2, 21, box);
                this.placeBlock(level, BASE_LIGHT, 31, 2, 21, box);
                this.placeBlock(level, BASE_LIGHT, 25, 1, 21, box);
                this.placeBlock(level, BASE_LIGHT, 32, 1, 21, box);

                for (int i = 0; i < 7; i++) {
                    this.placeBlock(level, BASE_BLACK, 28 - i, 6 + i, 21, box);
                    this.placeBlock(level, BASE_BLACK, 29 + i, 6 + i, 21, box);
                }

                for (int j = 0; j < 4; j++) {
                    this.placeBlock(level, BASE_BLACK, 28 - j, 9 + j, 21, box);
                    this.placeBlock(level, BASE_BLACK, 29 + j, 9 + j, 21, box);
                }

                this.placeBlock(level, BASE_BLACK, 28, 12, 21, box);
                this.placeBlock(level, BASE_BLACK, 29, 12, 21, box);

                for (int k = 0; k < 3; k++) {
                    this.placeBlock(level, BASE_BLACK, 22 - k * 2, 8, 21, box);
                    this.placeBlock(level, BASE_BLACK, 22 - k * 2, 9, 21, box);
                    this.placeBlock(level, BASE_BLACK, 35 + k * 2, 8, 21, box);
                    this.placeBlock(level, BASE_BLACK, 35 + k * 2, 9, 21, box);
                }

                this.generateWaterBox(level, box, 15, 13, 21, 42, 15, 21);
                this.generateWaterBox(level, box, 15, 1, 21, 15, 6, 21);
                this.generateWaterBox(level, box, 16, 1, 21, 16, 5, 21);
                this.generateWaterBox(level, box, 17, 1, 21, 20, 4, 21);
                this.generateWaterBox(level, box, 21, 1, 21, 21, 3, 21);
                this.generateWaterBox(level, box, 22, 1, 21, 22, 2, 21);
                this.generateWaterBox(level, box, 23, 1, 21, 24, 1, 21);
                this.generateWaterBox(level, box, 42, 1, 21, 42, 6, 21);
                this.generateWaterBox(level, box, 41, 1, 21, 41, 5, 21);
                this.generateWaterBox(level, box, 37, 1, 21, 40, 4, 21);
                this.generateWaterBox(level, box, 36, 1, 21, 36, 3, 21);
                this.generateWaterBox(level, box, 33, 1, 21, 34, 1, 21);
                this.generateWaterBox(level, box, 35, 1, 21, 35, 2, 21);
            }
        }

        private void generateRoofPiece(WorldGenLevel level, Random random, BoundingBox box) {
            if (this.chunkIntersects(box, 21, 21, 36, 36)) {
                this.generateBox(level, box, 21, 0, 22, 36, 0, 36, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(level, box, 21, 1, 22, 36, 23, 36);

                for (int i = 0; i < 4; i++) {
                    this.generateBox(level, box, 21 + i, 13 + i, 21 + i, 36 - i, 13 + i, 21 + i, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 21 + i, 13 + i, 36 - i, 36 - i, 13 + i, 36 - i, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 21 + i, 13 + i, 22 + i, 21 + i, 13 + i, 35 - i, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 36 - i, 13 + i, 22 + i, 36 - i, 13 + i, 35 - i, BASE_LIGHT, BASE_LIGHT, false);
                }

                this.generateBox(level, box, 25, 16, 25, 32, 16, 32, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 25, 17, 25, 25, 19, 25, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 32, 17, 25, 32, 19, 25, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 25, 17, 32, 25, 19, 32, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 32, 17, 32, 32, 19, 32, BASE_LIGHT, BASE_LIGHT, false);
                this.placeBlock(level, BASE_LIGHT, 26, 20, 26, box);
                this.placeBlock(level, BASE_LIGHT, 27, 21, 27, box);
                this.placeBlock(level, LAMP_BLOCK, 27, 20, 27, box);
                this.placeBlock(level, BASE_LIGHT, 26, 20, 31, box);
                this.placeBlock(level, BASE_LIGHT, 27, 21, 30, box);
                this.placeBlock(level, LAMP_BLOCK, 27, 20, 30, box);
                this.placeBlock(level, BASE_LIGHT, 31, 20, 31, box);
                this.placeBlock(level, BASE_LIGHT, 30, 21, 30, box);
                this.placeBlock(level, LAMP_BLOCK, 30, 20, 30, box);
                this.placeBlock(level, BASE_LIGHT, 31, 20, 26, box);
                this.placeBlock(level, BASE_LIGHT, 30, 21, 27, box);
                this.placeBlock(level, LAMP_BLOCK, 30, 20, 27, box);
                this.generateBox(level, box, 28, 21, 27, 29, 21, 27, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 27, 21, 28, 27, 21, 29, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 28, 21, 30, 29, 21, 30, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 30, 21, 28, 30, 21, 29, BASE_GRAY, BASE_GRAY, false);
            }
        }

        private void generateLowerWall(WorldGenLevel level, Random random, BoundingBox box) {
            if (this.chunkIntersects(box, 0, 21, 6, 58)) {
                this.generateBox(level, box, 0, 0, 21, 6, 0, 57, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(level, box, 0, 1, 21, 6, 7, 57);
                this.generateBox(level, box, 4, 4, 21, 6, 4, 53, BASE_GRAY, BASE_GRAY, false);

                for (int i = 0; i < 4; i++) {
                    this.generateBox(level, box, i, i + 1, 21, i, i + 1, 57 - i, BASE_LIGHT, BASE_LIGHT, false);
                }

                for (int j = 23; j < 53; j += 3) {
                    this.placeBlock(level, DOT_DECO_DATA, 5, 5, j, box);
                }

                this.placeBlock(level, DOT_DECO_DATA, 5, 5, 52, box);

                for (int k = 0; k < 4; k++) {
                    this.generateBox(level, box, k, k + 1, 21, k, k + 1, 57 - k, BASE_LIGHT, BASE_LIGHT, false);
                }

                this.generateBox(level, box, 4, 1, 52, 6, 3, 52, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 5, 1, 51, 5, 3, 53, BASE_GRAY, BASE_GRAY, false);
            }

            if (this.chunkIntersects(box, 51, 21, 58, 58)) {
                this.generateBox(level, box, 51, 0, 21, 57, 0, 57, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(level, box, 51, 1, 21, 57, 7, 57);
                this.generateBox(level, box, 51, 4, 21, 53, 4, 53, BASE_GRAY, BASE_GRAY, false);

                for (int l = 0; l < 4; l++) {
                    this.generateBox(level, box, 57 - l, l + 1, 21, 57 - l, l + 1, 57 - l, BASE_LIGHT, BASE_LIGHT, false);
                }

                for (int m = 23; m < 53; m += 3) {
                    this.placeBlock(level, DOT_DECO_DATA, 52, 5, m, box);
                }

                this.placeBlock(level, DOT_DECO_DATA, 52, 5, 52, box);
                this.generateBox(level, box, 51, 1, 52, 53, 3, 52, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 52, 1, 51, 52, 3, 53, BASE_GRAY, BASE_GRAY, false);
            }

            if (this.chunkIntersects(box, 0, 51, 57, 57)) {
                this.generateBox(level, box, 7, 0, 51, 50, 0, 57, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(level, box, 7, 1, 51, 50, 10, 57);

                for (int n = 0; n < 4; n++) {
                    this.generateBox(level, box, n + 1, n + 1, 57 - n, 56 - n, n + 1, 57 - n, BASE_LIGHT, BASE_LIGHT, false);
                }
            }
        }

        private void generateMiddleWall(WorldGenLevel level, Random random, BoundingBox box) {
            if (this.chunkIntersects(box, 7, 21, 13, 50)) {
                this.generateBox(level, box, 7, 0, 21, 13, 0, 50, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(level, box, 7, 1, 21, 13, 10, 50);
                this.generateBox(level, box, 11, 8, 21, 13, 8, 53, BASE_GRAY, BASE_GRAY, false);

                for (int i = 0; i < 4; i++) {
                    this.generateBox(level, box, i + 7, i + 5, 21, i + 7, i + 5, 54, BASE_LIGHT, BASE_LIGHT, false);
                }

                for (int j = 21; j <= 45; j += 3) {
                    this.placeBlock(level, DOT_DECO_DATA, 12, 9, j, box);
                }
            }

            if (this.chunkIntersects(box, 44, 21, 50, 54)) {
                this.generateBox(level, box, 44, 0, 21, 50, 0, 50, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(level, box, 44, 1, 21, 50, 10, 50);
                this.generateBox(level, box, 44, 8, 21, 46, 8, 53, BASE_GRAY, BASE_GRAY, false);

                for (int k = 0; k < 4; k++) {
                    this.generateBox(level, box, 50 - k, k + 5, 21, 50 - k, k + 5, 54, BASE_LIGHT, BASE_LIGHT, false);
                }

                for (int l = 21; l <= 45; l += 3) {
                    this.placeBlock(level, DOT_DECO_DATA, 45, 9, l, box);
                }
            }

            if (this.chunkIntersects(box, 8, 44, 49, 54)) {
                this.generateBox(level, box, 14, 0, 44, 43, 0, 50, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(level, box, 14, 1, 44, 43, 10, 50);

                for (int m = 12; m <= 45; m += 3) {
                    this.placeBlock(level, DOT_DECO_DATA, m, 9, 45, box);
                    this.placeBlock(level, DOT_DECO_DATA, m, 9, 52, box);
                    if (m == 12 || m == 18 || m == 24 || m == 33 || m == 39 || m == 45) {
                        this.placeBlock(level, DOT_DECO_DATA, m, 9, 47, box);
                        this.placeBlock(level, DOT_DECO_DATA, m, 9, 50, box);
                        this.placeBlock(level, DOT_DECO_DATA, m, 10, 45, box);
                        this.placeBlock(level, DOT_DECO_DATA, m, 10, 46, box);
                        this.placeBlock(level, DOT_DECO_DATA, m, 10, 51, box);
                        this.placeBlock(level, DOT_DECO_DATA, m, 10, 52, box);
                        this.placeBlock(level, DOT_DECO_DATA, m, 11, 47, box);
                        this.placeBlock(level, DOT_DECO_DATA, m, 11, 50, box);
                        this.placeBlock(level, DOT_DECO_DATA, m, 12, 48, box);
                        this.placeBlock(level, DOT_DECO_DATA, m, 12, 49, box);
                    }
                }

                for (int n = 0; n < 3; n++) {
                    this.generateBox(level, box, 8 + n, 5 + n, 54, 49 - n, 5 + n, 54, BASE_GRAY, BASE_GRAY, false);
                }

                this.generateBox(level, box, 11, 8, 54, 46, 8, 54, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 14, 8, 44, 43, 8, 53, BASE_GRAY, BASE_GRAY, false);
            }
        }

        private void generateUpperWall(WorldGenLevel level, Random random, BoundingBox box) {
            if (this.chunkIntersects(box, 14, 21, 20, 43)) {
                this.generateBox(level, box, 14, 0, 21, 20, 0, 43, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(level, box, 14, 1, 22, 20, 14, 43);
                this.generateBox(level, box, 18, 12, 22, 20, 12, 39, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 18, 12, 21, 20, 12, 21, BASE_LIGHT, BASE_LIGHT, false);

                for (int i = 0; i < 4; i++) {
                    this.generateBox(level, box, i + 14, i + 9, 21, i + 14, i + 9, 43 - i, BASE_LIGHT, BASE_LIGHT, false);
                }

                for (int j = 23; j <= 39; j += 3) {
                    this.placeBlock(level, DOT_DECO_DATA, 19, 13, j, box);
                }
            }

            if (this.chunkIntersects(box, 37, 21, 43, 43)) {
                this.generateBox(level, box, 37, 0, 21, 43, 0, 43, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(level, box, 37, 1, 22, 43, 14, 43);
                this.generateBox(level, box, 37, 12, 22, 39, 12, 39, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 37, 12, 21, 39, 12, 21, BASE_LIGHT, BASE_LIGHT, false);

                for (int k = 0; k < 4; k++) {
                    this.generateBox(level, box, 43 - k, k + 9, 21, 43 - k, k + 9, 43 - k, BASE_LIGHT, BASE_LIGHT, false);
                }

                for (int l = 23; l <= 39; l += 3) {
                    this.placeBlock(level, DOT_DECO_DATA, 38, 13, l, box);
                }
            }

            if (this.chunkIntersects(box, 15, 37, 42, 43)) {
                this.generateBox(level, box, 21, 0, 37, 36, 0, 43, BASE_GRAY, BASE_GRAY, false);
                this.generateWaterBox(level, box, 21, 1, 37, 36, 14, 43);
                this.generateBox(level, box, 21, 12, 37, 36, 12, 39, BASE_GRAY, BASE_GRAY, false);

                for (int m = 0; m < 4; m++) {
                    this.generateBox(level, box, 15 + m, m + 9, 43 - m, 42 - m, m + 9, 43 - m, BASE_LIGHT, BASE_LIGHT, false);
                }

                for (int n = 21; n <= 36; n += 3) {
                    this.placeBlock(level, DOT_DECO_DATA, n, 13, 38, box);
                }
            }
        }
    }

    interface MonumentRoomFitter {
        boolean fits(OceanMonumentPieces.RoomDefinition definition);

        OceanMonumentPieces.OceanMonumentPiece create(Direction direction, OceanMonumentPieces.RoomDefinition definition, Random random);
    }

    public static class OceanMonumentCoreRoom extends OceanMonumentPieces.OceanMonumentPiece {
        public OceanMonumentCoreRoom(Direction direction, OceanMonumentPieces.RoomDefinition definition) {
            super(StructurePieceType.OCEAN_MONUMENT_CORE_ROOM, 1, direction, definition, 2, 2, 2);
        }

        public OceanMonumentCoreRoom(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_CORE_ROOM, compoundTag);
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
            this.generateBoxOnFillOnly(level, box, 1, 8, 0, 14, 8, 14, BASE_GRAY);
            int i = 7;
            BlockState blockState = BASE_LIGHT;
            this.generateBox(level, box, 0, 7, 0, 0, 7, 15, blockState, blockState, false);
            this.generateBox(level, box, 15, 7, 0, 15, 7, 15, blockState, blockState, false);
            this.generateBox(level, box, 1, 7, 0, 15, 7, 0, blockState, blockState, false);
            this.generateBox(level, box, 1, 7, 15, 14, 7, 15, blockState, blockState, false);

            for (int j = 1; j <= 6; j++) {
                blockState = BASE_LIGHT;
                if (j == 2 || j == 6) {
                    blockState = BASE_GRAY;
                }

                for (int k = 0; k <= 15; k += 15) {
                    this.generateBox(level, box, k, j, 0, k, j, 1, blockState, blockState, false);
                    this.generateBox(level, box, k, j, 6, k, j, 9, blockState, blockState, false);
                    this.generateBox(level, box, k, j, 14, k, j, 15, blockState, blockState, false);
                }

                this.generateBox(level, box, 1, j, 0, 1, j, 0, blockState, blockState, false);
                this.generateBox(level, box, 6, j, 0, 9, j, 0, blockState, blockState, false);
                this.generateBox(level, box, 14, j, 0, 14, j, 0, blockState, blockState, false);
                this.generateBox(level, box, 1, j, 15, 14, j, 15, blockState, blockState, false);
            }

            this.generateBox(level, box, 6, 3, 6, 9, 6, 9, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(level, box, 7, 4, 7, 8, 5, 8, Blocks.GOLD_BLOCK.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState(), false);

            for (int l = 3; l <= 6; l += 3) {
                for (int m = 6; m <= 9; m += 3) {
                    this.placeBlock(level, LAMP_BLOCK, m, l, 6, box);
                    this.placeBlock(level, LAMP_BLOCK, m, l, 9, box);
                }
            }

            this.generateBox(level, box, 5, 1, 6, 5, 2, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 5, 1, 9, 5, 2, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 10, 1, 6, 10, 2, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 10, 1, 9, 10, 2, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 6, 1, 5, 6, 2, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 9, 1, 5, 9, 2, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 6, 1, 10, 6, 2, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 9, 1, 10, 9, 2, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 5, 2, 5, 5, 6, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 5, 2, 10, 5, 6, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 10, 2, 5, 10, 6, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 10, 2, 10, 10, 6, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 5, 7, 1, 5, 7, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 10, 7, 1, 10, 7, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 5, 7, 9, 5, 7, 14, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 10, 7, 9, 10, 7, 14, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 7, 5, 6, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 7, 10, 6, 7, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 9, 7, 5, 14, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 9, 7, 10, 14, 7, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 2, 1, 2, 2, 1, 3, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 3, 1, 2, 3, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 13, 1, 2, 13, 1, 3, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 12, 1, 2, 12, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 2, 1, 12, 2, 1, 13, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 3, 1, 13, 3, 1, 13, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 13, 1, 12, 13, 1, 13, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 12, 1, 13, 12, 1, 13, BASE_LIGHT, BASE_LIGHT, false);
            return true;
        }
    }

    public static class OceanMonumentDoubleXRoom extends OceanMonumentPieces.OceanMonumentPiece {
        public OceanMonumentDoubleXRoom(Direction direction, OceanMonumentPieces.RoomDefinition definition) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_X_ROOM, 1, direction, definition, 2, 1, 1);
        }

        public OceanMonumentDoubleXRoom(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_X_ROOM, compoundTag);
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
            OceanMonumentPieces.RoomDefinition roomDefinition = this.roomDefinition.connections[Direction.EAST.get3DDataValue()];
            OceanMonumentPieces.RoomDefinition roomDefinition2 = this.roomDefinition;
            if (this.roomDefinition.index / 25 > 0) {
                this.generateDefaultFloor(level, box, 8, 0, roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]);
                this.generateDefaultFloor(level, box, 0, 0, roomDefinition2.hasOpening[Direction.DOWN.get3DDataValue()]);
            }

            if (roomDefinition2.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(level, box, 1, 4, 1, 7, 4, 6, BASE_GRAY);
            }

            if (roomDefinition.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(level, box, 8, 4, 1, 14, 4, 6, BASE_GRAY);
            }

            this.generateBox(level, box, 0, 3, 0, 0, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 15, 3, 0, 15, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 3, 0, 15, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 3, 7, 14, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 0, 2, 0, 0, 2, 7, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(level, box, 15, 2, 0, 15, 2, 7, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(level, box, 1, 2, 0, 15, 2, 0, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(level, box, 1, 2, 7, 14, 2, 7, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(level, box, 0, 1, 0, 0, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 15, 1, 0, 15, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 1, 0, 15, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 1, 7, 14, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 5, 1, 0, 10, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 6, 2, 0, 9, 2, 3, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(level, box, 5, 3, 0, 10, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.placeBlock(level, LAMP_BLOCK, 6, 2, 3, box);
            this.placeBlock(level, LAMP_BLOCK, 9, 2, 3, box);
            if (roomDefinition2.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 3, 1, 0, 4, 2, 0);
            }

            if (roomDefinition2.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 3, 1, 7, 4, 2, 7);
            }

            if (roomDefinition2.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 0, 1, 3, 0, 2, 4);
            }

            if (roomDefinition.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 11, 1, 0, 12, 2, 0);
            }

            if (roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 11, 1, 7, 12, 2, 7);
            }

            if (roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 15, 1, 3, 15, 2, 4);
            }

            return true;
        }
    }

    public static class OceanMonumentDoubleXYRoom extends OceanMonumentPieces.OceanMonumentPiece {
        public OceanMonumentDoubleXYRoom(Direction direction, OceanMonumentPieces.RoomDefinition definition) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_XY_ROOM, 1, direction, definition, 2, 2, 1);
        }

        public OceanMonumentDoubleXYRoom(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_XY_ROOM, compoundTag);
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
            OceanMonumentPieces.RoomDefinition roomDefinition = this.roomDefinition.connections[Direction.EAST.get3DDataValue()];
            OceanMonumentPieces.RoomDefinition roomDefinition2 = this.roomDefinition;
            OceanMonumentPieces.RoomDefinition roomDefinition3 = roomDefinition2.connections[Direction.UP.get3DDataValue()];
            OceanMonumentPieces.RoomDefinition roomDefinition4 = roomDefinition.connections[Direction.UP.get3DDataValue()];
            if (this.roomDefinition.index / 25 > 0) {
                this.generateDefaultFloor(level, box, 8, 0, roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]);
                this.generateDefaultFloor(level, box, 0, 0, roomDefinition2.hasOpening[Direction.DOWN.get3DDataValue()]);
            }

            if (roomDefinition3.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(level, box, 1, 8, 1, 7, 8, 6, BASE_GRAY);
            }

            if (roomDefinition4.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(level, box, 8, 8, 1, 14, 8, 6, BASE_GRAY);
            }

            for (int i = 1; i <= 7; i++) {
                BlockState blockState = BASE_LIGHT;
                if (i == 2 || i == 6) {
                    blockState = BASE_GRAY;
                }

                this.generateBox(level, box, 0, i, 0, 0, i, 7, blockState, blockState, false);
                this.generateBox(level, box, 15, i, 0, 15, i, 7, blockState, blockState, false);
                this.generateBox(level, box, 1, i, 0, 15, i, 0, blockState, blockState, false);
                this.generateBox(level, box, 1, i, 7, 14, i, 7, blockState, blockState, false);
            }

            this.generateBox(level, box, 2, 1, 3, 2, 7, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 3, 1, 2, 4, 7, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 3, 1, 5, 4, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 13, 1, 3, 13, 7, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 11, 1, 2, 12, 7, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 11, 1, 5, 12, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 5, 1, 3, 5, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 10, 1, 3, 10, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 5, 7, 2, 10, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 5, 5, 2, 5, 7, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 10, 5, 2, 10, 7, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 5, 5, 5, 5, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 10, 5, 5, 10, 7, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.placeBlock(level, BASE_LIGHT, 6, 6, 2, box);
            this.placeBlock(level, BASE_LIGHT, 9, 6, 2, box);
            this.placeBlock(level, BASE_LIGHT, 6, 6, 5, box);
            this.placeBlock(level, BASE_LIGHT, 9, 6, 5, box);
            this.generateBox(level, box, 5, 4, 3, 6, 4, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 9, 4, 3, 10, 4, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.placeBlock(level, LAMP_BLOCK, 5, 4, 2, box);
            this.placeBlock(level, LAMP_BLOCK, 5, 4, 5, box);
            this.placeBlock(level, LAMP_BLOCK, 10, 4, 2, box);
            this.placeBlock(level, LAMP_BLOCK, 10, 4, 5, box);
            if (roomDefinition2.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 3, 1, 0, 4, 2, 0);
            }

            if (roomDefinition2.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 3, 1, 7, 4, 2, 7);
            }

            if (roomDefinition2.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 0, 1, 3, 0, 2, 4);
            }

            if (roomDefinition.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 11, 1, 0, 12, 2, 0);
            }

            if (roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 11, 1, 7, 12, 2, 7);
            }

            if (roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 15, 1, 3, 15, 2, 4);
            }

            if (roomDefinition3.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 3, 5, 0, 4, 6, 0);
            }

            if (roomDefinition3.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 3, 5, 7, 4, 6, 7);
            }

            if (roomDefinition3.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 0, 5, 3, 0, 6, 4);
            }

            if (roomDefinition4.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 11, 5, 0, 12, 6, 0);
            }

            if (roomDefinition4.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 11, 5, 7, 12, 6, 7);
            }

            if (roomDefinition4.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 15, 5, 3, 15, 6, 4);
            }

            return true;
        }
    }

    public static class OceanMonumentDoubleYRoom extends OceanMonumentPieces.OceanMonumentPiece {
        public OceanMonumentDoubleYRoom(Direction direction, OceanMonumentPieces.RoomDefinition definition) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_Y_ROOM, 1, direction, definition, 1, 2, 1);
        }

        public OceanMonumentDoubleYRoom(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_Y_ROOM, compoundTag);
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
            if (this.roomDefinition.index / 25 > 0) {
                this.generateDefaultFloor(level, box, 0, 0, this.roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]);
            }

            OceanMonumentPieces.RoomDefinition roomDefinition = this.roomDefinition.connections[Direction.UP.get3DDataValue()];
            if (roomDefinition.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(level, box, 1, 8, 1, 6, 8, 6, BASE_GRAY);
            }

            this.generateBox(level, box, 0, 4, 0, 0, 4, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 7, 4, 0, 7, 4, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 4, 0, 6, 4, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 4, 7, 6, 4, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 2, 4, 1, 2, 4, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 4, 2, 1, 4, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 5, 4, 1, 5, 4, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 6, 4, 2, 6, 4, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 2, 4, 5, 2, 4, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 4, 5, 1, 4, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 5, 4, 5, 5, 4, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 6, 4, 5, 6, 4, 5, BASE_LIGHT, BASE_LIGHT, false);
            OceanMonumentPieces.RoomDefinition roomDefinition2 = this.roomDefinition;

            for (int i = 1; i <= 5; i += 4) {
                int j = 0;
                if (roomDefinition2.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                    this.generateBox(level, box, 2, i, j, 2, i + 2, j, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 5, i, j, 5, i + 2, j, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 3, i + 2, j, 4, i + 2, j, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.generateBox(level, box, 0, i, j, 7, i + 2, j, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 0, i + 1, j, 7, i + 1, j, BASE_GRAY, BASE_GRAY, false);
                }

                int var13 = 7;
                if (roomDefinition2.hasOpening[Direction.NORTH.get3DDataValue()]) {
                    this.generateBox(level, box, 2, i, var13, 2, i + 2, var13, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 5, i, var13, 5, i + 2, var13, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 3, i + 2, var13, 4, i + 2, var13, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.generateBox(level, box, 0, i, var13, 7, i + 2, var13, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 0, i + 1, var13, 7, i + 1, var13, BASE_GRAY, BASE_GRAY, false);
                }

                int k = 0;
                if (roomDefinition2.hasOpening[Direction.WEST.get3DDataValue()]) {
                    this.generateBox(level, box, k, i, 2, k, i + 2, 2, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, k, i, 5, k, i + 2, 5, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, k, i + 2, 3, k, i + 2, 4, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.generateBox(level, box, k, i, 0, k, i + 2, 7, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, k, i + 1, 0, k, i + 1, 7, BASE_GRAY, BASE_GRAY, false);
                }

                int var14 = 7;
                if (roomDefinition2.hasOpening[Direction.EAST.get3DDataValue()]) {
                    this.generateBox(level, box, var14, i, 2, var14, i + 2, 2, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, var14, i, 5, var14, i + 2, 5, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, var14, i + 2, 3, var14, i + 2, 4, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.generateBox(level, box, var14, i, 0, var14, i + 2, 7, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, var14, i + 1, 0, var14, i + 1, 7, BASE_GRAY, BASE_GRAY, false);
                }

                roomDefinition2 = roomDefinition;
            }

            return true;
        }
    }

    public static class OceanMonumentDoubleYZRoom extends OceanMonumentPieces.OceanMonumentPiece {
        public OceanMonumentDoubleYZRoom(Direction direction, OceanMonumentPieces.RoomDefinition definition) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_YZ_ROOM, 1, direction, definition, 1, 2, 2);
        }

        public OceanMonumentDoubleYZRoom(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_YZ_ROOM, compoundTag);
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
            OceanMonumentPieces.RoomDefinition roomDefinition = this.roomDefinition.connections[Direction.NORTH.get3DDataValue()];
            OceanMonumentPieces.RoomDefinition roomDefinition2 = this.roomDefinition;
            OceanMonumentPieces.RoomDefinition roomDefinition3 = roomDefinition.connections[Direction.UP.get3DDataValue()];
            OceanMonumentPieces.RoomDefinition roomDefinition4 = roomDefinition2.connections[Direction.UP.get3DDataValue()];
            if (this.roomDefinition.index / 25 > 0) {
                this.generateDefaultFloor(level, box, 0, 8, roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]);
                this.generateDefaultFloor(level, box, 0, 0, roomDefinition2.hasOpening[Direction.DOWN.get3DDataValue()]);
            }

            if (roomDefinition4.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(level, box, 1, 8, 1, 6, 8, 7, BASE_GRAY);
            }

            if (roomDefinition3.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(level, box, 1, 8, 8, 6, 8, 14, BASE_GRAY);
            }

            for (int i = 1; i <= 7; i++) {
                BlockState blockState = BASE_LIGHT;
                if (i == 2 || i == 6) {
                    blockState = BASE_GRAY;
                }

                this.generateBox(level, box, 0, i, 0, 0, i, 15, blockState, blockState, false);
                this.generateBox(level, box, 7, i, 0, 7, i, 15, blockState, blockState, false);
                this.generateBox(level, box, 1, i, 0, 6, i, 0, blockState, blockState, false);
                this.generateBox(level, box, 1, i, 15, 6, i, 15, blockState, blockState, false);
            }

            for (int j = 1; j <= 7; j++) {
                BlockState blockState2 = BASE_BLACK;
                if (j == 2 || j == 6) {
                    blockState2 = LAMP_BLOCK;
                }

                this.generateBox(level, box, 3, j, 7, 4, j, 8, blockState2, blockState2, false);
            }

            if (roomDefinition2.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 3, 1, 0, 4, 2, 0);
            }

            if (roomDefinition2.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 7, 1, 3, 7, 2, 4);
            }

            if (roomDefinition2.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 0, 1, 3, 0, 2, 4);
            }

            if (roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 3, 1, 15, 4, 2, 15);
            }

            if (roomDefinition.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 0, 1, 11, 0, 2, 12);
            }

            if (roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 7, 1, 11, 7, 2, 12);
            }

            if (roomDefinition4.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 3, 5, 0, 4, 6, 0);
            }

            if (roomDefinition4.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 7, 5, 3, 7, 6, 4);
                this.generateBox(level, box, 5, 4, 2, 6, 4, 5, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 6, 1, 2, 6, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 6, 1, 5, 6, 3, 5, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (roomDefinition4.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 0, 5, 3, 0, 6, 4);
                this.generateBox(level, box, 1, 4, 2, 2, 4, 5, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 1, 1, 2, 1, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 1, 1, 5, 1, 3, 5, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (roomDefinition3.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 3, 5, 15, 4, 6, 15);
            }

            if (roomDefinition3.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 0, 5, 11, 0, 6, 12);
                this.generateBox(level, box, 1, 4, 10, 2, 4, 13, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 1, 1, 10, 1, 3, 10, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 1, 1, 13, 1, 3, 13, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (roomDefinition3.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 7, 5, 11, 7, 6, 12);
                this.generateBox(level, box, 5, 4, 10, 6, 4, 13, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 6, 1, 10, 6, 3, 10, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 6, 1, 13, 6, 3, 13, BASE_LIGHT, BASE_LIGHT, false);
            }

            return true;
        }
    }

    public static class OceanMonumentDoubleZRoom extends OceanMonumentPieces.OceanMonumentPiece {
        public OceanMonumentDoubleZRoom(Direction direction, OceanMonumentPieces.RoomDefinition definition) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_Z_ROOM, 1, direction, definition, 1, 1, 2);
        }

        public OceanMonumentDoubleZRoom(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_DOUBLE_Z_ROOM, compoundTag);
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
            OceanMonumentPieces.RoomDefinition roomDefinition = this.roomDefinition.connections[Direction.NORTH.get3DDataValue()];
            OceanMonumentPieces.RoomDefinition roomDefinition2 = this.roomDefinition;
            if (this.roomDefinition.index / 25 > 0) {
                this.generateDefaultFloor(level, box, 0, 8, roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]);
                this.generateDefaultFloor(level, box, 0, 0, roomDefinition2.hasOpening[Direction.DOWN.get3DDataValue()]);
            }

            if (roomDefinition2.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(level, box, 1, 4, 1, 6, 4, 7, BASE_GRAY);
            }

            if (roomDefinition.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(level, box, 1, 4, 8, 6, 4, 14, BASE_GRAY);
            }

            this.generateBox(level, box, 0, 3, 0, 0, 3, 15, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 7, 3, 0, 7, 3, 15, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 3, 0, 7, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 3, 15, 6, 3, 15, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 0, 2, 0, 0, 2, 15, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(level, box, 7, 2, 0, 7, 2, 15, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(level, box, 1, 2, 0, 7, 2, 0, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(level, box, 1, 2, 15, 6, 2, 15, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(level, box, 0, 1, 0, 0, 1, 15, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 7, 1, 0, 7, 1, 15, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 1, 0, 7, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 1, 15, 6, 1, 15, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 1, 1, 1, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 6, 1, 1, 6, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 3, 1, 1, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 6, 3, 1, 6, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 1, 13, 1, 1, 14, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 6, 1, 13, 6, 1, 14, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 3, 13, 1, 3, 14, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 6, 3, 13, 6, 3, 14, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 2, 1, 6, 2, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 5, 1, 6, 5, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 2, 1, 9, 2, 3, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 5, 1, 9, 5, 3, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 3, 2, 6, 4, 2, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 3, 2, 9, 4, 2, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 2, 2, 7, 2, 2, 8, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 5, 2, 7, 5, 2, 8, BASE_LIGHT, BASE_LIGHT, false);
            this.placeBlock(level, LAMP_BLOCK, 2, 2, 5, box);
            this.placeBlock(level, LAMP_BLOCK, 5, 2, 5, box);
            this.placeBlock(level, LAMP_BLOCK, 2, 2, 10, box);
            this.placeBlock(level, LAMP_BLOCK, 5, 2, 10, box);
            this.placeBlock(level, BASE_LIGHT, 2, 3, 5, box);
            this.placeBlock(level, BASE_LIGHT, 5, 3, 5, box);
            this.placeBlock(level, BASE_LIGHT, 2, 3, 10, box);
            this.placeBlock(level, BASE_LIGHT, 5, 3, 10, box);
            if (roomDefinition2.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 3, 1, 0, 4, 2, 0);
            }

            if (roomDefinition2.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 7, 1, 3, 7, 2, 4);
            }

            if (roomDefinition2.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 0, 1, 3, 0, 2, 4);
            }

            if (roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 3, 1, 15, 4, 2, 15);
            }

            if (roomDefinition.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 0, 1, 11, 0, 2, 12);
            }

            if (roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 7, 1, 11, 7, 2, 12);
            }

            return true;
        }
    }

    public static class OceanMonumentEntryRoom extends OceanMonumentPieces.OceanMonumentPiece {
        public OceanMonumentEntryRoom(Direction direction, OceanMonumentPieces.RoomDefinition definition) {
            super(StructurePieceType.OCEAN_MONUMENT_ENTRY_ROOM, 1, direction, definition, 1, 1, 1);
        }

        public OceanMonumentEntryRoom(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_ENTRY_ROOM, compoundTag);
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
            this.generateBox(level, box, 0, 3, 0, 2, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 5, 3, 0, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 0, 2, 0, 1, 2, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 6, 2, 0, 7, 2, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 0, 1, 0, 0, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 7, 1, 0, 7, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 0, 1, 7, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 1, 0, 2, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 5, 1, 0, 6, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            if (this.roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 3, 1, 7, 4, 2, 7);
            }

            if (this.roomDefinition.hasOpening[Direction.WEST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 0, 1, 3, 1, 2, 4);
            }

            if (this.roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
                this.generateWaterBox(level, box, 6, 1, 3, 7, 2, 4);
            }

            return true;
        }
    }

    public static class OceanMonumentPenthouse extends OceanMonumentPieces.OceanMonumentPiece {
        public OceanMonumentPenthouse(Direction direction, BoundingBox box) {
            super(StructurePieceType.OCEAN_MONUMENT_PENTHOUSE, direction, box);
        }

        public OceanMonumentPenthouse(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_PENTHOUSE, compoundTag);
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
            this.generateBox(level, box, 2, -1, 2, 11, -1, 11, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 0, -1, 0, 1, -1, 11, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(level, box, 12, -1, 0, 13, -1, 11, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(level, box, 2, -1, 0, 11, -1, 1, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(level, box, 2, -1, 12, 11, -1, 13, BASE_GRAY, BASE_GRAY, false);
            this.generateBox(level, box, 0, 0, 0, 0, 0, 13, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 13, 0, 0, 13, 0, 13, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 0, 0, 12, 0, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 0, 13, 12, 0, 13, BASE_LIGHT, BASE_LIGHT, false);

            for (int i = 2; i <= 11; i += 3) {
                this.placeBlock(level, LAMP_BLOCK, 0, 0, i, box);
                this.placeBlock(level, LAMP_BLOCK, 13, 0, i, box);
                this.placeBlock(level, LAMP_BLOCK, i, 0, 0, box);
            }

            this.generateBox(level, box, 2, 0, 3, 4, 0, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 9, 0, 3, 11, 0, 9, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 4, 0, 9, 9, 0, 11, BASE_LIGHT, BASE_LIGHT, false);
            this.placeBlock(level, BASE_LIGHT, 5, 0, 8, box);
            this.placeBlock(level, BASE_LIGHT, 8, 0, 8, box);
            this.placeBlock(level, BASE_LIGHT, 10, 0, 10, box);
            this.placeBlock(level, BASE_LIGHT, 3, 0, 10, box);
            this.generateBox(level, box, 3, 0, 3, 3, 0, 7, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(level, box, 10, 0, 3, 10, 0, 7, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(level, box, 6, 0, 10, 7, 0, 10, BASE_BLACK, BASE_BLACK, false);
            int j = 3;

            for (int k = 0; k < 2; k++) {
                for (int l = 2; l <= 8; l += 3) {
                    this.generateBox(level, box, j, 0, l, j, 2, l, BASE_LIGHT, BASE_LIGHT, false);
                }

                j = 10;
            }

            this.generateBox(level, box, 5, 0, 10, 5, 2, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 8, 0, 10, 8, 2, 10, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 6, -1, 7, 7, -1, 8, BASE_BLACK, BASE_BLACK, false);
            this.generateWaterBox(level, box, 6, -1, 3, 7, -1, 4);
            this.spawnElder(level, box, 6, 1, 6);
            return true;
        }
    }

    public abstract static class OceanMonumentPiece extends StructurePiece {
        protected static final BlockState BASE_GRAY = Blocks.PRISMARINE.defaultBlockState();
        protected static final BlockState BASE_LIGHT = Blocks.PRISMARINE_BRICKS.defaultBlockState();
        protected static final BlockState BASE_BLACK = Blocks.DARK_PRISMARINE.defaultBlockState();
        protected static final BlockState DOT_DECO_DATA = BASE_LIGHT;
        protected static final BlockState LAMP_BLOCK = Blocks.SEA_LANTERN.defaultBlockState();
        protected static final BlockState FILL_BLOCK = Blocks.WATER.defaultBlockState();
        protected static final Set<Block> FILL_KEEP = ImmutableSet.<Block>builder()
            .add(Blocks.ICE)
            .add(Blocks.PACKED_ICE)
            .add(Blocks.BLUE_ICE)
            .add(FILL_BLOCK.getBlock())
            .build();
        protected static final int GRIDROOM_SOURCE_INDEX = getRoomIndex(2, 0, 0);
        protected static final int GRIDROOM_TOP_CONNECT_INDEX = getRoomIndex(2, 2, 0);
        protected static final int GRIDROOM_LEFTWING_CONNECT_INDEX = getRoomIndex(0, 1, 0);
        protected static final int GRIDROOM_RIGHTWING_CONNECT_INDEX = getRoomIndex(4, 1, 0);
        protected OceanMonumentPieces.RoomDefinition roomDefinition;

        protected static final int getRoomIndex(int i, int j, int k) {
            return j * 25 + k * 5 + i;
        }

        public OceanMonumentPiece(StructurePieceType structurePieceType, int i) {
            super(structurePieceType, i);
        }

        public OceanMonumentPiece(StructurePieceType structurePieceType, Direction direction, BoundingBox boundingBox) {
            super(structurePieceType, 1);
            this.setOrientation(direction);
            this.boundingBox = boundingBox;
        }

        protected OceanMonumentPiece(
            StructurePieceType type, int genDepth, Direction orientation, OceanMonumentPieces.RoomDefinition definition, int x, int y, int z
        ) {
            super(type, genDepth);
            this.setOrientation(orientation);
            this.roomDefinition = definition;
            int i = definition.index;
            int j = i % 5;
            int k = i / 5 % 5;
            int l = i / 25;
            if (orientation != Direction.NORTH && orientation != Direction.SOUTH) {
                this.boundingBox = new BoundingBox(0, 0, 0, z * 8 - 1, y * 4 - 1, x * 8 - 1);
            } else {
                this.boundingBox = new BoundingBox(0, 0, 0, x * 8 - 1, y * 4 - 1, z * 8 - 1);
            }

            switch (orientation) {
                case NORTH:
                    this.boundingBox.move(j * 8, l * 4, -(k + z) * 8 + 1);
                    break;
                case SOUTH:
                    this.boundingBox.move(j * 8, l * 4, k * 8);
                    break;
                case WEST:
                    this.boundingBox.move(-(k + z) * 8 + 1, l * 4, j * 8);
                    break;
                default:
                    this.boundingBox.move(k * 8, l * 4, j * 8);
            }
        }

        public OceanMonumentPiece(StructurePieceType structurePieceType, CompoundTag compoundTag) {
            super(structurePieceType, compoundTag);
        }

        @Override
        protected void addAdditionalSaveData(CompoundTag compoundTag) {
        }

        protected void generateWaterBox(WorldGenLevel level, BoundingBox boundingBox, int x1, int y1, int z1, int x2, int y2, int z2) {
            for (int i = y1; i <= y2; i++) {
                for (int j = x1; j <= x2; j++) {
                    for (int k = z1; k <= z2; k++) {
                        BlockState blockState = this.getBlock(level, j, i, k, boundingBox);
                        if (!FILL_KEEP.contains(blockState.getBlock())) {
                            if (this.getWorldY(i) >= level.getSeaLevel() && blockState != FILL_BLOCK) {
                                this.placeBlock(level, Blocks.AIR.defaultBlockState(), j, i, k, boundingBox);
                            } else {
                                this.placeBlock(level, FILL_BLOCK, j, i, k, boundingBox);
                            }
                        }
                    }
                }
            }
        }

        protected void generateDefaultFloor(WorldGenLevel level, BoundingBox box, int x, int z, boolean hasOpeningDownwards) {
            if (hasOpeningDownwards) {
                this.generateBox(level, box, x + 0, 0, z + 0, x + 2, 0, z + 8 - 1, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, x + 5, 0, z + 0, x + 8 - 1, 0, z + 8 - 1, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, x + 3, 0, z + 0, x + 4, 0, z + 2, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, x + 3, 0, z + 5, x + 4, 0, z + 8 - 1, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, x + 3, 0, z + 2, x + 4, 0, z + 2, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, x + 3, 0, z + 5, x + 4, 0, z + 5, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, x + 2, 0, z + 3, x + 2, 0, z + 4, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, x + 5, 0, z + 3, x + 5, 0, z + 4, BASE_LIGHT, BASE_LIGHT, false);
            } else {
                this.generateBox(level, box, x + 0, 0, z + 0, x + 8 - 1, 0, z + 8 - 1, BASE_GRAY, BASE_GRAY, false);
            }
        }

        protected void generateBoxOnFillOnly(WorldGenLevel level, BoundingBox box, int minX, int minY, int minZ, int maxX, int maxY, int maxZ, BlockState state) {
            for (int i = minY; i <= maxY; i++) {
                for (int j = minX; j <= maxX; j++) {
                    for (int k = minZ; k <= maxZ; k++) {
                        if (this.getBlock(level, j, i, k, box) == FILL_BLOCK) {
                            this.placeBlock(level, state, j, i, k, box);
                        }
                    }
                }
            }
        }

        protected boolean chunkIntersects(BoundingBox box, int minX, int minZ, int maxX, int maxZ) {
            int i = this.getWorldX(minX, minZ);
            int j = this.getWorldZ(minX, minZ);
            int k = this.getWorldX(maxX, maxZ);
            int l = this.getWorldZ(maxX, maxZ);
            return box.intersects(Math.min(i, k), Math.min(j, l), Math.max(i, k), Math.max(j, l));
        }

        protected boolean spawnElder(WorldGenLevel level, BoundingBox box, int x, int y, int z) {
            int i = this.getWorldX(x, z);
            int j = this.getWorldY(y);
            int k = this.getWorldZ(x, z);
            if (box.isInside(new BlockPos(i, j, k))) {
                ElderGuardian elderGuardian = EntityType.ELDER_GUARDIAN.create(level.getLevel());
                elderGuardian.heal(elderGuardian.getMaxHealth());
                elderGuardian.moveTo(i + 0.5, j, k + 0.5, 0.0F, 0.0F);
                elderGuardian.finalizeSpawn(level, level.getCurrentDifficultyAt(elderGuardian.blockPosition()), MobSpawnType.STRUCTURE, null, null);
                level.addFreshEntityWithPassengers(elderGuardian);
                return true;
            } else {
                return false;
            }
        }
    }

    public static class OceanMonumentSimpleRoom extends OceanMonumentPieces.OceanMonumentPiece {
        private int mainDesign;

        public OceanMonumentSimpleRoom(Direction direction, OceanMonumentPieces.RoomDefinition definition, Random random) {
            super(StructurePieceType.OCEAN_MONUMENT_SIMPLE_ROOM, 1, direction, definition, 1, 1, 1);
            this.mainDesign = random.nextInt(3);
        }

        public OceanMonumentSimpleRoom(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_SIMPLE_ROOM, compoundTag);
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
            if (this.roomDefinition.index / 25 > 0) {
                this.generateDefaultFloor(level, box, 0, 0, this.roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]);
            }

            if (this.roomDefinition.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(level, box, 1, 4, 1, 6, 4, 6, BASE_GRAY);
            }

            boolean bl = this.mainDesign != 0
                && random.nextBoolean()
                && !this.roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]
                && !this.roomDefinition.hasOpening[Direction.UP.get3DDataValue()]
                && this.roomDefinition.countOpenings() > 1;
            if (this.mainDesign == 0) {
                this.generateBox(level, box, 0, 1, 0, 2, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 0, 3, 0, 2, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 0, 2, 0, 0, 2, 2, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 1, 2, 0, 2, 2, 0, BASE_GRAY, BASE_GRAY, false);
                this.placeBlock(level, LAMP_BLOCK, 1, 2, 1, box);
                this.generateBox(level, box, 5, 1, 0, 7, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 5, 3, 0, 7, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 7, 2, 0, 7, 2, 2, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 5, 2, 0, 6, 2, 0, BASE_GRAY, BASE_GRAY, false);
                this.placeBlock(level, LAMP_BLOCK, 6, 2, 1, box);
                this.generateBox(level, box, 0, 1, 5, 2, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 0, 3, 5, 2, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 0, 2, 5, 0, 2, 7, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 1, 2, 7, 2, 2, 7, BASE_GRAY, BASE_GRAY, false);
                this.placeBlock(level, LAMP_BLOCK, 1, 2, 6, box);
                this.generateBox(level, box, 5, 1, 5, 7, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 5, 3, 5, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 7, 2, 5, 7, 2, 7, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 5, 2, 7, 6, 2, 7, BASE_GRAY, BASE_GRAY, false);
                this.placeBlock(level, LAMP_BLOCK, 6, 2, 6, box);
                if (this.roomDefinition.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                    this.generateBox(level, box, 3, 3, 0, 4, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.generateBox(level, box, 3, 3, 0, 4, 3, 1, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 3, 2, 0, 4, 2, 0, BASE_GRAY, BASE_GRAY, false);
                    this.generateBox(level, box, 3, 1, 0, 4, 1, 1, BASE_LIGHT, BASE_LIGHT, false);
                }

                if (this.roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
                    this.generateBox(level, box, 3, 3, 7, 4, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.generateBox(level, box, 3, 3, 6, 4, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 3, 2, 7, 4, 2, 7, BASE_GRAY, BASE_GRAY, false);
                    this.generateBox(level, box, 3, 1, 6, 4, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                }

                if (this.roomDefinition.hasOpening[Direction.WEST.get3DDataValue()]) {
                    this.generateBox(level, box, 0, 3, 3, 0, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.generateBox(level, box, 0, 3, 3, 1, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 0, 2, 3, 0, 2, 4, BASE_GRAY, BASE_GRAY, false);
                    this.generateBox(level, box, 0, 1, 3, 1, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
                }

                if (this.roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
                    this.generateBox(level, box, 7, 3, 3, 7, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
                } else {
                    this.generateBox(level, box, 6, 3, 3, 7, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 7, 2, 3, 7, 2, 4, BASE_GRAY, BASE_GRAY, false);
                    this.generateBox(level, box, 6, 1, 3, 7, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
                }
            } else if (this.mainDesign == 1) {
                this.generateBox(level, box, 2, 1, 2, 2, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 2, 1, 5, 2, 3, 5, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 5, 1, 5, 5, 3, 5, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 5, 1, 2, 5, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
                this.placeBlock(level, LAMP_BLOCK, 2, 2, 2, box);
                this.placeBlock(level, LAMP_BLOCK, 2, 2, 5, box);
                this.placeBlock(level, LAMP_BLOCK, 5, 2, 5, box);
                this.placeBlock(level, LAMP_BLOCK, 5, 2, 2, box);
                this.generateBox(level, box, 0, 1, 0, 1, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 0, 1, 1, 0, 3, 1, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 0, 1, 7, 1, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 0, 1, 6, 0, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 6, 1, 7, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 7, 1, 6, 7, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 6, 1, 0, 7, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 7, 1, 1, 7, 3, 1, BASE_LIGHT, BASE_LIGHT, false);
                this.placeBlock(level, BASE_GRAY, 1, 2, 0, box);
                this.placeBlock(level, BASE_GRAY, 0, 2, 1, box);
                this.placeBlock(level, BASE_GRAY, 1, 2, 7, box);
                this.placeBlock(level, BASE_GRAY, 0, 2, 6, box);
                this.placeBlock(level, BASE_GRAY, 6, 2, 7, box);
                this.placeBlock(level, BASE_GRAY, 7, 2, 6, box);
                this.placeBlock(level, BASE_GRAY, 6, 2, 0, box);
                this.placeBlock(level, BASE_GRAY, 7, 2, 1, box);
                if (!this.roomDefinition.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                    this.generateBox(level, box, 1, 3, 0, 6, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 1, 2, 0, 6, 2, 0, BASE_GRAY, BASE_GRAY, false);
                    this.generateBox(level, box, 1, 1, 0, 6, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
                }

                if (!this.roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
                    this.generateBox(level, box, 1, 3, 7, 6, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 1, 2, 7, 6, 2, 7, BASE_GRAY, BASE_GRAY, false);
                    this.generateBox(level, box, 1, 1, 7, 6, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                }

                if (!this.roomDefinition.hasOpening[Direction.WEST.get3DDataValue()]) {
                    this.generateBox(level, box, 0, 3, 1, 0, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 0, 2, 1, 0, 2, 6, BASE_GRAY, BASE_GRAY, false);
                    this.generateBox(level, box, 0, 1, 1, 0, 1, 6, BASE_LIGHT, BASE_LIGHT, false);
                }

                if (!this.roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
                    this.generateBox(level, box, 7, 3, 1, 7, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, 7, 2, 1, 7, 2, 6, BASE_GRAY, BASE_GRAY, false);
                    this.generateBox(level, box, 7, 1, 1, 7, 1, 6, BASE_LIGHT, BASE_LIGHT, false);
                }
            } else if (this.mainDesign == 2) {
                this.generateBox(level, box, 0, 1, 0, 0, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 7, 1, 0, 7, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 1, 1, 0, 6, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 1, 1, 7, 6, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 0, 2, 0, 0, 2, 7, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(level, box, 7, 2, 0, 7, 2, 7, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(level, box, 1, 2, 0, 6, 2, 0, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(level, box, 1, 2, 7, 6, 2, 7, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(level, box, 0, 3, 0, 0, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 7, 3, 0, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 1, 3, 0, 6, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 1, 3, 7, 6, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 0, 1, 3, 0, 2, 4, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(level, box, 7, 1, 3, 7, 2, 4, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(level, box, 3, 1, 0, 4, 2, 0, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(level, box, 3, 1, 7, 4, 2, 7, BASE_BLACK, BASE_BLACK, false);
                if (this.roomDefinition.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                    this.generateWaterBox(level, box, 3, 1, 0, 4, 2, 0);
                }

                if (this.roomDefinition.hasOpening[Direction.NORTH.get3DDataValue()]) {
                    this.generateWaterBox(level, box, 3, 1, 7, 4, 2, 7);
                }

                if (this.roomDefinition.hasOpening[Direction.WEST.get3DDataValue()]) {
                    this.generateWaterBox(level, box, 0, 1, 3, 0, 2, 4);
                }

                if (this.roomDefinition.hasOpening[Direction.EAST.get3DDataValue()]) {
                    this.generateWaterBox(level, box, 7, 1, 3, 7, 2, 4);
                }
            }

            if (bl) {
                this.generateBox(level, box, 3, 1, 3, 4, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 3, 2, 3, 4, 2, 4, BASE_GRAY, BASE_GRAY, false);
                this.generateBox(level, box, 3, 3, 3, 4, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
            }

            return true;
        }
    }

    public static class OceanMonumentSimpleTopRoom extends OceanMonumentPieces.OceanMonumentPiece {
        public OceanMonumentSimpleTopRoom(Direction direction, OceanMonumentPieces.RoomDefinition definition) {
            super(StructurePieceType.OCEAN_MONUMENT_SIMPLE_TOP_ROOM, 1, direction, definition, 1, 1, 1);
        }

        public OceanMonumentSimpleTopRoom(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_SIMPLE_TOP_ROOM, compoundTag);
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
            if (this.roomDefinition.index / 25 > 0) {
                this.generateDefaultFloor(level, box, 0, 0, this.roomDefinition.hasOpening[Direction.DOWN.get3DDataValue()]);
            }

            if (this.roomDefinition.connections[Direction.UP.get3DDataValue()] == null) {
                this.generateBoxOnFillOnly(level, box, 1, 4, 1, 6, 4, 6, BASE_GRAY);
            }

            for (int i = 1; i <= 6; i++) {
                for (int j = 1; j <= 6; j++) {
                    if (random.nextInt(3) != 0) {
                        int k = 2 + (random.nextInt(4) == 0 ? 0 : 1);
                        BlockState blockState = Blocks.WET_SPONGE.defaultBlockState();
                        this.generateBox(level, box, i, k, j, i, 3, j, blockState, blockState, false);
                    }
                }
            }

            this.generateBox(level, box, 0, 1, 0, 0, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 7, 1, 0, 7, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 1, 0, 6, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 1, 7, 6, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 0, 2, 0, 0, 2, 7, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(level, box, 7, 2, 0, 7, 2, 7, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(level, box, 1, 2, 0, 6, 2, 0, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(level, box, 1, 2, 7, 6, 2, 7, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(level, box, 0, 3, 0, 0, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 7, 3, 0, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 3, 0, 6, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 1, 3, 7, 6, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.generateBox(level, box, 0, 1, 3, 0, 2, 4, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(level, box, 7, 1, 3, 7, 2, 4, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(level, box, 3, 1, 0, 4, 2, 0, BASE_BLACK, BASE_BLACK, false);
            this.generateBox(level, box, 3, 1, 7, 4, 2, 7, BASE_BLACK, BASE_BLACK, false);
            if (this.roomDefinition.hasOpening[Direction.SOUTH.get3DDataValue()]) {
                this.generateWaterBox(level, box, 3, 1, 0, 4, 2, 0);
            }

            return true;
        }
    }

    public static class OceanMonumentWingRoom extends OceanMonumentPieces.OceanMonumentPiece {
        private int mainDesign;

        public OceanMonumentWingRoom(Direction direction, BoundingBox box, int i) {
            super(StructurePieceType.OCEAN_MONUMENT_WING_ROOM, direction, box);
            this.mainDesign = i & 1;
        }

        public OceanMonumentWingRoom(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.OCEAN_MONUMENT_WING_ROOM, compoundTag);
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
            if (this.mainDesign == 0) {
                for (int i = 0; i < 4; i++) {
                    this.generateBox(level, box, 10 - i, 3 - i, 20 - i, 12 + i, 3 - i, 20, BASE_LIGHT, BASE_LIGHT, false);
                }

                this.generateBox(level, box, 7, 0, 6, 15, 0, 16, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 6, 0, 6, 6, 3, 20, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 16, 0, 6, 16, 3, 20, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 7, 1, 7, 7, 1, 20, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 15, 1, 7, 15, 1, 20, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 7, 1, 6, 9, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 13, 1, 6, 15, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 8, 1, 7, 9, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 13, 1, 7, 14, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 9, 0, 5, 13, 0, 5, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 10, 0, 7, 12, 0, 7, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(level, box, 8, 0, 10, 8, 0, 12, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(level, box, 14, 0, 10, 14, 0, 12, BASE_BLACK, BASE_BLACK, false);

                for (int j = 18; j >= 7; j -= 3) {
                    this.placeBlock(level, LAMP_BLOCK, 6, 3, j, box);
                    this.placeBlock(level, LAMP_BLOCK, 16, 3, j, box);
                }

                this.placeBlock(level, LAMP_BLOCK, 10, 0, 10, box);
                this.placeBlock(level, LAMP_BLOCK, 12, 0, 10, box);
                this.placeBlock(level, LAMP_BLOCK, 10, 0, 12, box);
                this.placeBlock(level, LAMP_BLOCK, 12, 0, 12, box);
                this.placeBlock(level, LAMP_BLOCK, 8, 3, 6, box);
                this.placeBlock(level, LAMP_BLOCK, 14, 3, 6, box);
                this.placeBlock(level, BASE_LIGHT, 4, 2, 4, box);
                this.placeBlock(level, LAMP_BLOCK, 4, 1, 4, box);
                this.placeBlock(level, BASE_LIGHT, 4, 0, 4, box);
                this.placeBlock(level, BASE_LIGHT, 18, 2, 4, box);
                this.placeBlock(level, LAMP_BLOCK, 18, 1, 4, box);
                this.placeBlock(level, BASE_LIGHT, 18, 0, 4, box);
                this.placeBlock(level, BASE_LIGHT, 4, 2, 18, box);
                this.placeBlock(level, LAMP_BLOCK, 4, 1, 18, box);
                this.placeBlock(level, BASE_LIGHT, 4, 0, 18, box);
                this.placeBlock(level, BASE_LIGHT, 18, 2, 18, box);
                this.placeBlock(level, LAMP_BLOCK, 18, 1, 18, box);
                this.placeBlock(level, BASE_LIGHT, 18, 0, 18, box);
                this.placeBlock(level, BASE_LIGHT, 9, 7, 20, box);
                this.placeBlock(level, BASE_LIGHT, 13, 7, 20, box);
                this.generateBox(level, box, 6, 0, 21, 7, 4, 21, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 15, 0, 21, 16, 4, 21, BASE_LIGHT, BASE_LIGHT, false);
                this.spawnElder(level, box, 11, 2, 16);
            } else if (this.mainDesign == 1) {
                this.generateBox(level, box, 9, 3, 18, 13, 3, 20, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 9, 0, 18, 9, 2, 18, BASE_LIGHT, BASE_LIGHT, false);
                this.generateBox(level, box, 13, 0, 18, 13, 2, 18, BASE_LIGHT, BASE_LIGHT, false);
                int k = 9;
                int l = 20;
                int m = 5;

                for (int n = 0; n < 2; n++) {
                    this.placeBlock(level, BASE_LIGHT, k, 6, 20, box);
                    this.placeBlock(level, LAMP_BLOCK, k, 5, 20, box);
                    this.placeBlock(level, BASE_LIGHT, k, 4, 20, box);
                    k = 13;
                }

                this.generateBox(level, box, 7, 3, 7, 15, 3, 14, BASE_LIGHT, BASE_LIGHT, false);
                int var14 = 10;

                for (int o = 0; o < 2; o++) {
                    this.generateBox(level, box, var14, 0, 10, var14, 6, 10, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, var14, 0, 12, var14, 6, 12, BASE_LIGHT, BASE_LIGHT, false);
                    this.placeBlock(level, LAMP_BLOCK, var14, 0, 10, box);
                    this.placeBlock(level, LAMP_BLOCK, var14, 0, 12, box);
                    this.placeBlock(level, LAMP_BLOCK, var14, 4, 10, box);
                    this.placeBlock(level, LAMP_BLOCK, var14, 4, 12, box);
                    var14 = 12;
                }

                var14 = 8;

                for (int p = 0; p < 2; p++) {
                    this.generateBox(level, box, var14, 0, 7, var14, 2, 7, BASE_LIGHT, BASE_LIGHT, false);
                    this.generateBox(level, box, var14, 0, 14, var14, 2, 14, BASE_LIGHT, BASE_LIGHT, false);
                    var14 = 14;
                }

                this.generateBox(level, box, 8, 3, 8, 8, 3, 13, BASE_BLACK, BASE_BLACK, false);
                this.generateBox(level, box, 14, 3, 8, 14, 3, 13, BASE_BLACK, BASE_BLACK, false);
                this.spawnElder(level, box, 11, 5, 13);
            }

            return true;
        }
    }

    static class RoomDefinition {
        private final int index;
        private final OceanMonumentPieces.RoomDefinition[] connections = new OceanMonumentPieces.RoomDefinition[6];
        private final boolean[] hasOpening = new boolean[6];
        private boolean claimed;
        private boolean isSource;
        private int scanIndex;

        public RoomDefinition(int index) {
            this.index = index;
        }

        public void setConnection(Direction direction, OceanMonumentPieces.RoomDefinition definition) {
            this.connections[direction.get3DDataValue()] = definition;
            definition.connections[direction.getOpposite().get3DDataValue()] = this;
        }

        public void updateOpenings() {
            for (int i = 0; i < 6; i++) {
                this.hasOpening[i] = this.connections[i] != null;
            }
        }

        public boolean findSource(int index) {
            if (this.isSource) {
                return true;
            }

            this.scanIndex = index;

            for (int i = 0; i < 6; i++) {
                if (this.connections[i] != null && this.hasOpening[i] && this.connections[i].scanIndex != index && this.connections[i].findSource(index)) {
                    return true;
                }
            }

            return false;
        }

        public boolean isSpecial() {
            return this.index >= 75;
        }

        public int countOpenings() {
            int i = 0;

            for (int j = 0; j < 6; j++) {
                if (this.hasOpening[j]) {
                    i++;
                }
            }

            return i;
        }
    }
}

