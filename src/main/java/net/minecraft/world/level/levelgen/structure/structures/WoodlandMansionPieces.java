package net.minecraft.world.level.levelgen.structure.structures;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class WoodlandMansionPieces {
    public static void generateMansion(StructureTemplateManager structureTemplateManager, BlockPos blockPos, Rotation rotation, List<WoodlandMansionPiece> list, RandomSource randomSource) {
        MansionGrid mansionGrid = new MansionGrid(randomSource);
        MansionPiecePlacer mansionPiecePlacer = new MansionPiecePlacer(structureTemplateManager, randomSource);
        mansionPiecePlacer.createMansion(blockPos, rotation, list, mansionGrid);
    }

    public static void main(String[] strings) {
        RandomSource randomSource = RandomSource.create();
        long l = randomSource.nextLong();
        System.out.println("Seed: " + l);
        randomSource.setSeed(l);
        MansionGrid mansionGrid = new MansionGrid(randomSource);
        mansionGrid.print();
    }

    private static class MansionGrid {
        private static final int DEFAULT_SIZE = 11;
        private static final int CLEAR = 0;
        private static final int CORRIDOR = 1;
        private static final int ROOM = 2;
        private static final int START_ROOM = 3;
        private static final int TEST_ROOM = 4;
        private static final int BLOCKED = 5;
        private static final int ROOM_1x1 = 65536;
        private static final int ROOM_1x2 = 131072;
        private static final int ROOM_2x2 = 262144;
        private static final int ROOM_ORIGIN_FLAG = 1048576;
        private static final int ROOM_DOOR_FLAG = 2097152;
        private static final int ROOM_STAIRS_FLAG = 4194304;
        private static final int ROOM_CORRIDOR_FLAG = 8388608;
        private static final int ROOM_TYPE_MASK = 983040;
        private static final int ROOM_ID_MASK = 65535;
        private final RandomSource random;
        final SimpleGrid baseGrid;
        final SimpleGrid thirdFloorGrid;
        final SimpleGrid[] floorRooms;
        final int entranceX;
        final int entranceY;

        public MansionGrid(RandomSource randomSource) {
            this.random = randomSource;
            int i = true;
            this.entranceX = 7;
            this.entranceY = 4;
            this.baseGrid = new SimpleGrid(11, 11, 5);
            this.baseGrid.set(this.entranceX, this.entranceY, this.entranceX + 1, this.entranceY + 1, 3);
            this.baseGrid.set(this.entranceX - 1, this.entranceY, this.entranceX - 1, this.entranceY + 1, 2);
            this.baseGrid.set(this.entranceX + 2, this.entranceY - 2, this.entranceX + 3, this.entranceY + 3, 5);
            this.baseGrid.set(this.entranceX + 1, this.entranceY - 2, this.entranceX + 1, this.entranceY - 1, 1);
            this.baseGrid.set(this.entranceX + 1, this.entranceY + 2, this.entranceX + 1, this.entranceY + 3, 1);
            this.baseGrid.set(this.entranceX - 1, this.entranceY - 1, 1);
            this.baseGrid.set(this.entranceX - 1, this.entranceY + 2, 1);
            this.baseGrid.set(0, 0, 11, 1, 5);
            this.baseGrid.set(0, 9, 11, 11, 5);
            this.recursiveCorridor(this.baseGrid, this.entranceX, this.entranceY - 2, Direction.WEST, 6);
            this.recursiveCorridor(this.baseGrid, this.entranceX, this.entranceY + 3, Direction.WEST, 6);
            this.recursiveCorridor(this.baseGrid, this.entranceX - 2, this.entranceY - 1, Direction.WEST, 3);
            this.recursiveCorridor(this.baseGrid, this.entranceX - 2, this.entranceY + 2, Direction.WEST, 3);

            while(this.cleanEdges(this.baseGrid)) {
            }

            this.floorRooms = new SimpleGrid[3];
            this.floorRooms[0] = new SimpleGrid(11, 11, 5);
            this.floorRooms[1] = new SimpleGrid(11, 11, 5);
            this.floorRooms[2] = new SimpleGrid(11, 11, 5);
            this.identifyRooms(this.baseGrid, this.floorRooms[0]);
            this.identifyRooms(this.baseGrid, this.floorRooms[1]);
            this.floorRooms[0].set(this.entranceX + 1, this.entranceY, this.entranceX + 1, this.entranceY + 1, 8388608);
            this.floorRooms[1].set(this.entranceX + 1, this.entranceY, this.entranceX + 1, this.entranceY + 1, 8388608);
            this.thirdFloorGrid = new SimpleGrid(this.baseGrid.width, this.baseGrid.height, 5);
            this.setupThirdFloor();
            this.identifyRooms(this.thirdFloorGrid, this.floorRooms[2]);
        }

        public static boolean isHouse(SimpleGrid simpleGrid, int i, int j) {
            int k = simpleGrid.get(i, j);
            return k == 1 || k == 2 || k == 3 || k == 4;
        }

        public boolean isRoomId(SimpleGrid simpleGrid, int i, int j, int k, int l) {
            return (this.floorRooms[k].get(i, j) & '\uffff') == l;
        }

        @Nullable
        public Direction get1x2RoomDirection(SimpleGrid simpleGrid, int i, int j, int k, int l) {
            Iterator var6 = Direction.Plane.HORIZONTAL.iterator();

            Direction direction;
            do {
                if (!var6.hasNext()) {
                    return null;
                }

                direction = (Direction)var6.next();
            } while(!this.isRoomId(simpleGrid, i + direction.getStepX(), j + direction.getStepZ(), k, l));

            return direction;
        }

        private void recursiveCorridor(SimpleGrid simpleGrid, int i, int j, Direction direction, int k) {
            if (k > 0) {
                simpleGrid.set(i, j, 1);
                simpleGrid.setif(i + direction.getStepX(), j + direction.getStepZ(), 0, 1);

                Direction direction2;
                for(int l = 0; l < 8; ++l) {
                    direction2 = Direction.from2DDataValue(this.random.nextInt(4));
                    if (direction2 != direction.getOpposite() && (direction2 != Direction.EAST || !this.random.nextBoolean())) {
                        int m = i + direction.getStepX();
                        int n = j + direction.getStepZ();
                        if (simpleGrid.get(m + direction2.getStepX(), n + direction2.getStepZ()) == 0 && simpleGrid.get(m + direction2.getStepX() * 2, n + direction2.getStepZ() * 2) == 0) {
                            this.recursiveCorridor(simpleGrid, i + direction.getStepX() + direction2.getStepX(), j + direction.getStepZ() + direction2.getStepZ(), direction2, k - 1);
                            break;
                        }
                    }
                }

                Direction direction3 = direction.getClockWise();
                direction2 = direction.getCounterClockWise();
                simpleGrid.setif(i + direction3.getStepX(), j + direction3.getStepZ(), 0, 2);
                simpleGrid.setif(i + direction2.getStepX(), j + direction2.getStepZ(), 0, 2);
                simpleGrid.setif(i + direction.getStepX() + direction3.getStepX(), j + direction.getStepZ() + direction3.getStepZ(), 0, 2);
                simpleGrid.setif(i + direction.getStepX() + direction2.getStepX(), j + direction.getStepZ() + direction2.getStepZ(), 0, 2);
                simpleGrid.setif(i + direction.getStepX() * 2, j + direction.getStepZ() * 2, 0, 2);
                simpleGrid.setif(i + direction3.getStepX() * 2, j + direction3.getStepZ() * 2, 0, 2);
                simpleGrid.setif(i + direction2.getStepX() * 2, j + direction2.getStepZ() * 2, 0, 2);
            }
        }

        private boolean cleanEdges(SimpleGrid simpleGrid) {
            boolean bl = false;

            for(int i = 0; i < simpleGrid.height; ++i) {
                for(int j = 0; j < simpleGrid.width; ++j) {
                    if (simpleGrid.get(j, i) == 0) {
                        int k = 0;
                        k += isHouse(simpleGrid, j + 1, i) ? 1 : 0;
                        k += isHouse(simpleGrid, j - 1, i) ? 1 : 0;
                        k += isHouse(simpleGrid, j, i + 1) ? 1 : 0;
                        k += isHouse(simpleGrid, j, i - 1) ? 1 : 0;
                        if (k >= 3) {
                            simpleGrid.set(j, i, 2);
                            bl = true;
                        } else if (k == 2) {
                            int l = 0;
                            l += isHouse(simpleGrid, j + 1, i + 1) ? 1 : 0;
                            l += isHouse(simpleGrid, j - 1, i + 1) ? 1 : 0;
                            l += isHouse(simpleGrid, j + 1, i - 1) ? 1 : 0;
                            l += isHouse(simpleGrid, j - 1, i - 1) ? 1 : 0;
                            if (l <= 1) {
                                simpleGrid.set(j, i, 2);
                                bl = true;
                            }
                        }
                    }
                }
            }

            return bl;
        }

        private void setupThirdFloor() {
            List<Tuple<Integer, Integer>> list = Lists.newArrayList();
            SimpleGrid simpleGrid = this.floorRooms[1];

            int m;
            int n;
            for(int i = 0; i < this.thirdFloorGrid.height; ++i) {
                for(m = 0; m < this.thirdFloorGrid.width; ++m) {
                    int k = simpleGrid.get(m, i);
                    n = k & 983040;
                    if (n == 131072 && (k & 2097152) == 2097152) {
                        list.add(new Tuple(m, i));
                    }
                }
            }

            if (list.isEmpty()) {
                this.thirdFloorGrid.set(0, 0, this.thirdFloorGrid.width, this.thirdFloorGrid.height, 5);
            } else {
                Tuple<Integer, Integer> tuple = (Tuple)list.get(this.random.nextInt(list.size()));
                m = simpleGrid.get((Integer)tuple.getA(), (Integer)tuple.getB());
                simpleGrid.set((Integer)tuple.getA(), (Integer)tuple.getB(), m | 4194304);
                Direction direction = this.get1x2RoomDirection(this.baseGrid, (Integer)tuple.getA(), (Integer)tuple.getB(), 1, m & '\uffff');
                n = (Integer)tuple.getA() + direction.getStepX();
                int o = (Integer)tuple.getB() + direction.getStepZ();

                for(int p = 0; p < this.thirdFloorGrid.height; ++p) {
                    for(int q = 0; q < this.thirdFloorGrid.width; ++q) {
                        if (!isHouse(this.baseGrid, q, p)) {
                            this.thirdFloorGrid.set(q, p, 5);
                        } else if (q == (Integer)tuple.getA() && p == (Integer)tuple.getB()) {
                            this.thirdFloorGrid.set(q, p, 3);
                        } else if (q == n && p == o) {
                            this.thirdFloorGrid.set(q, p, 3);
                            this.floorRooms[2].set(q, p, 8388608);
                        }
                    }
                }

                List<Direction> list2 = Lists.newArrayList();
                Iterator var14 = Direction.Plane.HORIZONTAL.iterator();

                while(var14.hasNext()) {
                    Direction direction2 = (Direction)var14.next();
                    if (this.thirdFloorGrid.get(n + direction2.getStepX(), o + direction2.getStepZ()) == 0) {
                        list2.add(direction2);
                    }
                }

                if (list2.isEmpty()) {
                    this.thirdFloorGrid.set(0, 0, this.thirdFloorGrid.width, this.thirdFloorGrid.height, 5);
                    simpleGrid.set((Integer)tuple.getA(), (Integer)tuple.getB(), m);
                } else {
                    Direction direction3 = (Direction)list2.get(this.random.nextInt(list2.size()));
                    this.recursiveCorridor(this.thirdFloorGrid, n + direction3.getStepX(), o + direction3.getStepZ(), direction3, 4);

                    while(this.cleanEdges(this.thirdFloorGrid)) {
                    }

                }
            }
        }

        private void identifyRooms(SimpleGrid simpleGrid, SimpleGrid simpleGrid2) {
            ObjectArrayList<Tuple<Integer, Integer>> objectArrayList = new ObjectArrayList();

            int k;
            for(k = 0; k < simpleGrid.height; ++k) {
                for(int j = 0; j < simpleGrid.width; ++j) {
                    if (simpleGrid.get(j, k) == 2) {
                        objectArrayList.add(new Tuple(j, k));
                    }
                }
            }

            Util.shuffle(objectArrayList, this.random);
            k = 10;
            ObjectListIterator var19 = objectArrayList.iterator();

            while(true) {
                int l;
                int m;
                do {
                    if (!var19.hasNext()) {
                        return;
                    }

                    Tuple<Integer, Integer> tuple = (Tuple)var19.next();
                    l = (Integer)tuple.getA();
                    m = (Integer)tuple.getB();
                } while(simpleGrid2.get(l, m) != 0);

                int n = l;
                int o = l;
                int p = m;
                int q = m;
                int r = 65536;
                if (simpleGrid2.get(l + 1, m) == 0 && simpleGrid2.get(l, m + 1) == 0 && simpleGrid2.get(l + 1, m + 1) == 0 && simpleGrid.get(l + 1, m) == 2 && simpleGrid.get(l, m + 1) == 2 && simpleGrid.get(l + 1, m + 1) == 2) {
                    o = l + 1;
                    q = m + 1;
                    r = 262144;
                } else if (simpleGrid2.get(l - 1, m) == 0 && simpleGrid2.get(l, m + 1) == 0 && simpleGrid2.get(l - 1, m + 1) == 0 && simpleGrid.get(l - 1, m) == 2 && simpleGrid.get(l, m + 1) == 2 && simpleGrid.get(l - 1, m + 1) == 2) {
                    n = l - 1;
                    q = m + 1;
                    r = 262144;
                } else if (simpleGrid2.get(l - 1, m) == 0 && simpleGrid2.get(l, m - 1) == 0 && simpleGrid2.get(l - 1, m - 1) == 0 && simpleGrid.get(l - 1, m) == 2 && simpleGrid.get(l, m - 1) == 2 && simpleGrid.get(l - 1, m - 1) == 2) {
                    n = l - 1;
                    p = m - 1;
                    r = 262144;
                } else if (simpleGrid2.get(l + 1, m) == 0 && simpleGrid.get(l + 1, m) == 2) {
                    o = l + 1;
                    r = 131072;
                } else if (simpleGrid2.get(l, m + 1) == 0 && simpleGrid.get(l, m + 1) == 2) {
                    q = m + 1;
                    r = 131072;
                } else if (simpleGrid2.get(l - 1, m) == 0 && simpleGrid.get(l - 1, m) == 2) {
                    n = l - 1;
                    r = 131072;
                } else if (simpleGrid2.get(l, m - 1) == 0 && simpleGrid.get(l, m - 1) == 2) {
                    p = m - 1;
                    r = 131072;
                }

                int s = this.random.nextBoolean() ? n : o;
                int t = this.random.nextBoolean() ? p : q;
                int u = 2097152;
                if (!simpleGrid.edgesTo(s, t, 1)) {
                    s = s == n ? o : n;
                    t = t == p ? q : p;
                    if (!simpleGrid.edgesTo(s, t, 1)) {
                        t = t == p ? q : p;
                        if (!simpleGrid.edgesTo(s, t, 1)) {
                            s = s == n ? o : n;
                            t = t == p ? q : p;
                            if (!simpleGrid.edgesTo(s, t, 1)) {
                                u = 0;
                                s = n;
                                t = p;
                            }
                        }
                    }
                }

                for(int v = p; v <= q; ++v) {
                    for(int w = n; w <= o; ++w) {
                        if (w == s && v == t) {
                            simpleGrid2.set(w, v, 1048576 | u | r | k);
                        } else {
                            simpleGrid2.set(w, v, r | k);
                        }
                    }
                }

                ++k;
            }
        }

        public void print() {
            for(int i = 0; i < 2; ++i) {
                SimpleGrid simpleGrid = i == 0 ? this.baseGrid : this.thirdFloorGrid;

                for(int j = 0; j < simpleGrid.height; ++j) {
                    for(int k = 0; k < simpleGrid.width; ++k) {
                        int l = simpleGrid.get(k, j);
                        if (l == 1) {
                            System.out.print("+");
                        } else if (l == 4) {
                            System.out.print("x");
                        } else if (l == 2) {
                            System.out.print("X");
                        } else if (l == 3) {
                            System.out.print("O");
                        } else if (l == 5) {
                            System.out.print("#");
                        } else {
                            System.out.print(" ");
                        }
                    }

                    System.out.println("");
                }

                System.out.println("");
            }

        }
    }

    private static class MansionPiecePlacer {
        private final StructureTemplateManager structureTemplateManager;
        private final RandomSource random;
        private int startX;
        private int startY;

        public MansionPiecePlacer(StructureTemplateManager structureTemplateManager, RandomSource randomSource) {
            this.structureTemplateManager = structureTemplateManager;
            this.random = randomSource;
        }

        public void createMansion(BlockPos blockPos, Rotation rotation, List<WoodlandMansionPiece> list, MansionGrid mansionGrid) {
            PlacementData placementData = new PlacementData();
            placementData.position = blockPos;
            placementData.rotation = rotation;
            placementData.wallType = "wall_flat";
            PlacementData placementData2 = new PlacementData();
            this.entrance(list, placementData);
            placementData2.position = placementData.position.above(8);
            placementData2.rotation = placementData.rotation;
            placementData2.wallType = "wall_window";
            if (!list.isEmpty()) {
            }

            SimpleGrid simpleGrid = mansionGrid.baseGrid;
            SimpleGrid simpleGrid2 = mansionGrid.thirdFloorGrid;
            this.startX = mansionGrid.entranceX + 1;
            this.startY = mansionGrid.entranceY + 1;
            int i = mansionGrid.entranceX + 1;
            int j = mansionGrid.entranceY;
            this.traverseOuterWalls(list, placementData, simpleGrid, Direction.SOUTH, this.startX, this.startY, i, j);
            this.traverseOuterWalls(list, placementData2, simpleGrid, Direction.SOUTH, this.startX, this.startY, i, j);
            PlacementData placementData3 = new PlacementData();
            placementData3.position = placementData.position.above(19);
            placementData3.rotation = placementData.rotation;
            placementData3.wallType = "wall_window";
            boolean bl = false;

            int m;
            for(int k = 0; k < simpleGrid2.height && !bl; ++k) {
                for(m = simpleGrid2.width - 1; m >= 0 && !bl; --m) {
                    if (WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid2, m, k)) {
                        placementData3.position = placementData3.position.relative(rotation.rotate(Direction.SOUTH), 8 + (k - this.startY) * 8);
                        placementData3.position = placementData3.position.relative(rotation.rotate(Direction.EAST), (m - this.startX) * 8);
                        this.traverseWallPiece(list, placementData3);
                        this.traverseOuterWalls(list, placementData3, simpleGrid2, Direction.SOUTH, m, k, m, k);
                        bl = true;
                    }
                }
            }

            this.createRoof(list, blockPos.above(16), rotation, simpleGrid, simpleGrid2);
            this.createRoof(list, blockPos.above(27), rotation, simpleGrid2, (SimpleGrid)null);
            if (!list.isEmpty()) {
            }

            FloorRoomCollection[] floorRoomCollections = new FloorRoomCollection[]{new FirstFloorRoomCollection(), new SecondFloorRoomCollection(), new ThirdFloorRoomCollection()};

            for(m = 0; m < 3; ++m) {
                BlockPos blockPos2 = blockPos.above(8 * m + (m == 2 ? 3 : 0));
                SimpleGrid simpleGrid3 = mansionGrid.floorRooms[m];
                SimpleGrid simpleGrid4 = m == 2 ? simpleGrid2 : simpleGrid;
                String string = m == 0 ? "carpet_south_1" : "carpet_south_2";
                String string2 = m == 0 ? "carpet_west_1" : "carpet_west_2";

                for(int n = 0; n < simpleGrid4.height; ++n) {
                    for(int o = 0; o < simpleGrid4.width; ++o) {
                        if (simpleGrid4.get(o, n) == 1) {
                            BlockPos blockPos3 = blockPos2.relative(rotation.rotate(Direction.SOUTH), 8 + (n - this.startY) * 8);
                            blockPos3 = blockPos3.relative(rotation.rotate(Direction.EAST), (o - this.startX) * 8);
                            list.add(new WoodlandMansionPiece(this.structureTemplateManager, "corridor_floor", blockPos3, rotation));
                            if (simpleGrid4.get(o, n - 1) == 1 || (simpleGrid3.get(o, n - 1) & 8388608) == 8388608) {
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, "carpet_north", blockPos3.relative((Direction)rotation.rotate(Direction.EAST), 1).above(), rotation));
                            }

                            if (simpleGrid4.get(o + 1, n) == 1 || (simpleGrid3.get(o + 1, n) & 8388608) == 8388608) {
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, "carpet_east", blockPos3.relative((Direction)rotation.rotate(Direction.SOUTH), 1).relative((Direction)rotation.rotate(Direction.EAST), 5).above(), rotation));
                            }

                            if (simpleGrid4.get(o, n + 1) == 1 || (simpleGrid3.get(o, n + 1) & 8388608) == 8388608) {
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, string, blockPos3.relative((Direction)rotation.rotate(Direction.SOUTH), 5).relative((Direction)rotation.rotate(Direction.WEST), 1), rotation));
                            }

                            if (simpleGrid4.get(o - 1, n) == 1 || (simpleGrid3.get(o - 1, n) & 8388608) == 8388608) {
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, string2, blockPos3.relative((Direction)rotation.rotate(Direction.WEST), 1).relative((Direction)rotation.rotate(Direction.NORTH), 1), rotation));
                            }
                        }
                    }
                }

                String string3 = m == 0 ? "indoors_wall_1" : "indoors_wall_2";
                String string4 = m == 0 ? "indoors_door_1" : "indoors_door_2";
                List<Direction> list2 = Lists.newArrayList();

                for(int p = 0; p < simpleGrid4.height; ++p) {
                    for(int q = 0; q < simpleGrid4.width; ++q) {
                        boolean bl2 = m == 2 && simpleGrid4.get(q, p) == 3;
                        if (simpleGrid4.get(q, p) == 2 || bl2) {
                            int r = simpleGrid3.get(q, p);
                            int s = r & 983040;
                            int t = r & '\uffff';
                            bl2 = bl2 && (r & 8388608) == 8388608;
                            list2.clear();
                            if ((r & 2097152) == 2097152) {
                                Iterator var29 = Direction.Plane.HORIZONTAL.iterator();

                                while(var29.hasNext()) {
                                    Direction direction = (Direction)var29.next();
                                    if (simpleGrid4.get(q + direction.getStepX(), p + direction.getStepZ()) == 1) {
                                        list2.add(direction);
                                    }
                                }
                            }

                            Direction direction2 = null;
                            if (!list2.isEmpty()) {
                                direction2 = (Direction)list2.get(this.random.nextInt(list2.size()));
                            } else if ((r & 1048576) == 1048576) {
                                direction2 = Direction.UP;
                            }

                            BlockPos blockPos4 = blockPos2.relative(rotation.rotate(Direction.SOUTH), 8 + (p - this.startY) * 8);
                            blockPos4 = blockPos4.relative(rotation.rotate(Direction.EAST), -1 + (q - this.startX) * 8);
                            if (WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid4, q - 1, p) && !mansionGrid.isRoomId(simpleGrid4, q - 1, p, m, t)) {
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, direction2 == Direction.WEST ? string4 : string3, blockPos4, rotation));
                            }

                            BlockPos blockPos7;
                            if (simpleGrid4.get(q + 1, p) == 1 && !bl2) {
                                blockPos7 = blockPos4.relative((Direction)rotation.rotate(Direction.EAST), 8);
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, direction2 == Direction.EAST ? string4 : string3, blockPos7, rotation));
                            }

                            if (WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid4, q, p + 1) && !mansionGrid.isRoomId(simpleGrid4, q, p + 1, m, t)) {
                                blockPos7 = blockPos4.relative((Direction)rotation.rotate(Direction.SOUTH), 7);
                                blockPos7 = blockPos7.relative((Direction)rotation.rotate(Direction.EAST), 7);
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, direction2 == Direction.SOUTH ? string4 : string3, blockPos7, rotation.getRotated(Rotation.CLOCKWISE_90)));
                            }

                            if (simpleGrid4.get(q, p - 1) == 1 && !bl2) {
                                blockPos7 = blockPos4.relative((Direction)rotation.rotate(Direction.NORTH), 1);
                                blockPos7 = blockPos7.relative((Direction)rotation.rotate(Direction.EAST), 7);
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, direction2 == Direction.NORTH ? string4 : string3, blockPos7, rotation.getRotated(Rotation.CLOCKWISE_90)));
                            }

                            if (s == 65536) {
                                this.addRoom1x1(list, blockPos4, rotation, direction2, floorRoomCollections[m]);
                            } else {
                                Direction direction4;
                                if (s == 131072 && direction2 != null) {
                                    direction4 = mansionGrid.get1x2RoomDirection(simpleGrid4, q, p, m, t);
                                    boolean bl3 = (r & 4194304) == 4194304;
                                    this.addRoom1x2(list, blockPos4, rotation, direction4, direction2, floorRoomCollections[m], bl3);
                                } else if (s == 262144 && direction2 != null && direction2 != Direction.UP) {
                                    direction4 = direction2.getClockWise();
                                    if (!mansionGrid.isRoomId(simpleGrid4, q + direction4.getStepX(), p + direction4.getStepZ(), m, t)) {
                                        direction4 = direction4.getOpposite();
                                    }

                                    this.addRoom2x2(list, blockPos4, rotation, direction4, direction2, floorRoomCollections[m]);
                                } else if (s == 262144 && direction2 == Direction.UP) {
                                    this.addRoom2x2Secret(list, blockPos4, rotation, floorRoomCollections[m]);
                                }
                            }
                        }
                    }
                }
            }

        }

        private void traverseOuterWalls(List<WoodlandMansionPiece> list, PlacementData placementData, SimpleGrid simpleGrid, Direction direction, int i, int j, int k, int l) {
            int m = i;
            int n = j;
            Direction direction2 = direction;

            do {
                if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, m + direction.getStepX(), n + direction.getStepZ())) {
                    this.traverseTurn(list, placementData);
                    direction = direction.getClockWise();
                    if (m != k || n != l || direction2 != direction) {
                        this.traverseWallPiece(list, placementData);
                    }
                } else if (WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, m + direction.getStepX(), n + direction.getStepZ()) && WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, m + direction.getStepX() + direction.getCounterClockWise().getStepX(), n + direction.getStepZ() + direction.getCounterClockWise().getStepZ())) {
                    this.traverseInnerTurn(list, placementData);
                    m += direction.getStepX();
                    n += direction.getStepZ();
                    direction = direction.getCounterClockWise();
                } else {
                    m += direction.getStepX();
                    n += direction.getStepZ();
                    if (m != k || n != l || direction2 != direction) {
                        this.traverseWallPiece(list, placementData);
                    }
                }
            } while(m != k || n != l || direction2 != direction);

        }

        private void createRoof(List<WoodlandMansionPiece> list, BlockPos blockPos, Rotation rotation, SimpleGrid simpleGrid, @Nullable SimpleGrid simpleGrid2) {
            int k;
            int l;
            BlockPos blockPos7;
            boolean bl3;
            BlockPos blockPos15;
            for(k = 0; k < simpleGrid.height; ++k) {
                for(l = 0; l < simpleGrid.width; ++l) {
                    blockPos7 = blockPos.relative(rotation.rotate(Direction.SOUTH), 8 + (k - this.startY) * 8);
                    blockPos7 = blockPos7.relative(rotation.rotate(Direction.EAST), (l - this.startX) * 8);
                    bl3 = simpleGrid2 != null && WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid2, l, k);
                    if (WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l, k) && !bl3) {
                        list.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof", blockPos7.above(3), rotation));
                        if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l + 1, k)) {
                            blockPos15 = blockPos7.relative((Direction)rotation.rotate(Direction.EAST), 6);
                            list.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_front", blockPos15, rotation));
                        }

                        if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l - 1, k)) {
                            blockPos15 = blockPos7.relative((Direction)rotation.rotate(Direction.EAST), 0);
                            blockPos15 = blockPos15.relative((Direction)rotation.rotate(Direction.SOUTH), 7);
                            list.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_front", blockPos15, rotation.getRotated(Rotation.CLOCKWISE_180)));
                        }

                        if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l, k - 1)) {
                            blockPos15 = blockPos7.relative((Direction)rotation.rotate(Direction.WEST), 1);
                            list.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_front", blockPos15, rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
                        }

                        if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l, k + 1)) {
                            blockPos15 = blockPos7.relative((Direction)rotation.rotate(Direction.EAST), 6);
                            blockPos15 = blockPos15.relative((Direction)rotation.rotate(Direction.SOUTH), 6);
                            list.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_front", blockPos15, rotation.getRotated(Rotation.CLOCKWISE_90)));
                        }
                    }
                }
            }

            if (simpleGrid2 != null) {
                for(k = 0; k < simpleGrid.height; ++k) {
                    for(l = 0; l < simpleGrid.width; ++l) {
                        blockPos7 = blockPos.relative(rotation.rotate(Direction.SOUTH), 8 + (k - this.startY) * 8);
                        blockPos7 = blockPos7.relative(rotation.rotate(Direction.EAST), (l - this.startX) * 8);
                        bl3 = WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid2, l, k);
                        if (WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l, k) && bl3) {
                            if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l + 1, k)) {
                                blockPos15 = blockPos7.relative((Direction)rotation.rotate(Direction.EAST), 7);
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall", blockPos15, rotation));
                            }

                            if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l - 1, k)) {
                                blockPos15 = blockPos7.relative((Direction)rotation.rotate(Direction.WEST), 1);
                                blockPos15 = blockPos15.relative((Direction)rotation.rotate(Direction.SOUTH), 6);
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall", blockPos15, rotation.getRotated(Rotation.CLOCKWISE_180)));
                            }

                            if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l, k - 1)) {
                                blockPos15 = blockPos7.relative((Direction)rotation.rotate(Direction.WEST), 0);
                                blockPos15 = blockPos15.relative((Direction)rotation.rotate(Direction.NORTH), 1);
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall", blockPos15, rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
                            }

                            if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l, k + 1)) {
                                blockPos15 = blockPos7.relative((Direction)rotation.rotate(Direction.EAST), 6);
                                blockPos15 = blockPos15.relative((Direction)rotation.rotate(Direction.SOUTH), 7);
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall", blockPos15, rotation.getRotated(Rotation.CLOCKWISE_90)));
                            }

                            if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l + 1, k)) {
                                if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l, k - 1)) {
                                    blockPos15 = blockPos7.relative((Direction)rotation.rotate(Direction.EAST), 7);
                                    blockPos15 = blockPos15.relative((Direction)rotation.rotate(Direction.NORTH), 2);
                                    list.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall_corner", blockPos15, rotation));
                                }

                                if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l, k + 1)) {
                                    blockPos15 = blockPos7.relative((Direction)rotation.rotate(Direction.EAST), 8);
                                    blockPos15 = blockPos15.relative((Direction)rotation.rotate(Direction.SOUTH), 7);
                                    list.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall_corner", blockPos15, rotation.getRotated(Rotation.CLOCKWISE_90)));
                                }
                            }

                            if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l - 1, k)) {
                                if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l, k - 1)) {
                                    blockPos15 = blockPos7.relative((Direction)rotation.rotate(Direction.WEST), 2);
                                    blockPos15 = blockPos15.relative((Direction)rotation.rotate(Direction.NORTH), 1);
                                    list.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall_corner", blockPos15, rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
                                }

                                if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l, k + 1)) {
                                    blockPos15 = blockPos7.relative((Direction)rotation.rotate(Direction.WEST), 1);
                                    blockPos15 = blockPos15.relative((Direction)rotation.rotate(Direction.SOUTH), 8);
                                    list.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall_corner", blockPos15, rotation.getRotated(Rotation.CLOCKWISE_180)));
                                }
                            }
                        }
                    }
                }
            }

            for(k = 0; k < simpleGrid.height; ++k) {
                for(l = 0; l < simpleGrid.width; ++l) {
                    blockPos7 = blockPos.relative(rotation.rotate(Direction.SOUTH), 8 + (k - this.startY) * 8);
                    blockPos7 = blockPos7.relative(rotation.rotate(Direction.EAST), (l - this.startX) * 8);
                    bl3 = simpleGrid2 != null && WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid2, l, k);
                    if (WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l, k) && !bl3) {
                        BlockPos blockPos24;
                        if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l + 1, k)) {
                            blockPos15 = blockPos7.relative((Direction)rotation.rotate(Direction.EAST), 6);
                            if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l, k + 1)) {
                                blockPos24 = blockPos15.relative((Direction)rotation.rotate(Direction.SOUTH), 6);
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_corner", blockPos24, rotation));
                            } else if (WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l + 1, k + 1)) {
                                blockPos24 = blockPos15.relative((Direction)rotation.rotate(Direction.SOUTH), 5);
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_inner_corner", blockPos24, rotation));
                            }

                            if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l, k - 1)) {
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_corner", blockPos15, rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
                            } else if (WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l + 1, k - 1)) {
                                blockPos24 = blockPos7.relative((Direction)rotation.rotate(Direction.EAST), 9);
                                blockPos24 = blockPos24.relative((Direction)rotation.rotate(Direction.NORTH), 2);
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_inner_corner", blockPos24, rotation.getRotated(Rotation.CLOCKWISE_90)));
                            }
                        }

                        if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l - 1, k)) {
                            blockPos15 = blockPos7.relative((Direction)rotation.rotate(Direction.EAST), 0);
                            blockPos15 = blockPos15.relative((Direction)rotation.rotate(Direction.SOUTH), 0);
                            if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l, k + 1)) {
                                blockPos24 = blockPos15.relative((Direction)rotation.rotate(Direction.SOUTH), 6);
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_corner", blockPos24, rotation.getRotated(Rotation.CLOCKWISE_90)));
                            } else if (WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l - 1, k + 1)) {
                                blockPos24 = blockPos15.relative((Direction)rotation.rotate(Direction.SOUTH), 8);
                                blockPos24 = blockPos24.relative((Direction)rotation.rotate(Direction.WEST), 3);
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_inner_corner", blockPos24, rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
                            }

                            if (!WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l, k - 1)) {
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_corner", blockPos15, rotation.getRotated(Rotation.CLOCKWISE_180)));
                            } else if (WoodlandMansionPieces.MansionGrid.isHouse(simpleGrid, l - 1, k - 1)) {
                                blockPos24 = blockPos15.relative((Direction)rotation.rotate(Direction.SOUTH), 1);
                                list.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_inner_corner", blockPos24, rotation.getRotated(Rotation.CLOCKWISE_180)));
                            }
                        }
                    }
                }
            }

        }

        private void entrance(List<WoodlandMansionPiece> list, PlacementData placementData) {
            Direction direction = placementData.rotation.rotate(Direction.WEST);
            list.add(new WoodlandMansionPiece(this.structureTemplateManager, "entrance", placementData.position.relative((Direction)direction, 9), placementData.rotation));
            placementData.position = placementData.position.relative((Direction)placementData.rotation.rotate(Direction.SOUTH), 16);
        }

        private void traverseWallPiece(List<WoodlandMansionPiece> list, PlacementData placementData) {
            list.add(new WoodlandMansionPiece(this.structureTemplateManager, placementData.wallType, placementData.position.relative((Direction)placementData.rotation.rotate(Direction.EAST), 7), placementData.rotation));
            placementData.position = placementData.position.relative((Direction)placementData.rotation.rotate(Direction.SOUTH), 8);
        }

        private void traverseTurn(List<WoodlandMansionPiece> list, PlacementData placementData) {
            placementData.position = placementData.position.relative((Direction)placementData.rotation.rotate(Direction.SOUTH), -1);
            list.add(new WoodlandMansionPiece(this.structureTemplateManager, "wall_corner", placementData.position, placementData.rotation));
            placementData.position = placementData.position.relative((Direction)placementData.rotation.rotate(Direction.SOUTH), -7);
            placementData.position = placementData.position.relative((Direction)placementData.rotation.rotate(Direction.WEST), -6);
            placementData.rotation = placementData.rotation.getRotated(Rotation.CLOCKWISE_90);
        }

        private void traverseInnerTurn(List<WoodlandMansionPiece> list, PlacementData placementData) {
            placementData.position = placementData.position.relative((Direction)placementData.rotation.rotate(Direction.SOUTH), 6);
            placementData.position = placementData.position.relative((Direction)placementData.rotation.rotate(Direction.EAST), 8);
            placementData.rotation = placementData.rotation.getRotated(Rotation.COUNTERCLOCKWISE_90);
        }

        private void addRoom1x1(List<WoodlandMansionPiece> list, BlockPos blockPos, Rotation rotation, Direction direction, FloorRoomCollection floorRoomCollection) {
            Rotation rotation2 = Rotation.NONE;
            String string = floorRoomCollection.get1x1(this.random);
            if (direction != Direction.EAST) {
                if (direction == Direction.NORTH) {
                    rotation2 = rotation2.getRotated(Rotation.COUNTERCLOCKWISE_90);
                } else if (direction == Direction.WEST) {
                    rotation2 = rotation2.getRotated(Rotation.CLOCKWISE_180);
                } else if (direction == Direction.SOUTH) {
                    rotation2 = rotation2.getRotated(Rotation.CLOCKWISE_90);
                } else {
                    string = floorRoomCollection.get1x1Secret(this.random);
                }
            }

            BlockPos blockPos2 = StructureTemplate.getZeroPositionWithTransform(new BlockPos(1, 0, 0), Mirror.NONE, rotation2, 7, 7);
            rotation2 = rotation2.getRotated(rotation);
            blockPos2 = blockPos2.rotate(rotation);
            BlockPos blockPos3 = blockPos.offset(blockPos2.getX(), 0, blockPos2.getZ());
            list.add(new WoodlandMansionPiece(this.structureTemplateManager, string, blockPos3, rotation2));
        }

        private void addRoom1x2(List<WoodlandMansionPiece> list, BlockPos blockPos, Rotation rotation, Direction direction, Direction direction2, FloorRoomCollection floorRoomCollection, boolean bl) {
            BlockPos blockPos15;
            if (direction2 == Direction.EAST && direction == Direction.SOUTH) {
                blockPos15 = blockPos.relative((Direction)rotation.rotate(Direction.EAST), 1);
                list.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRoomCollection.get1x2SideEntrance(this.random, bl), blockPos15, rotation));
            } else if (direction2 == Direction.EAST && direction == Direction.NORTH) {
                blockPos15 = blockPos.relative((Direction)rotation.rotate(Direction.EAST), 1);
                blockPos15 = blockPos15.relative((Direction)rotation.rotate(Direction.SOUTH), 6);
                list.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRoomCollection.get1x2SideEntrance(this.random, bl), blockPos15, rotation, Mirror.LEFT_RIGHT));
            } else if (direction2 == Direction.WEST && direction == Direction.NORTH) {
                blockPos15 = blockPos.relative((Direction)rotation.rotate(Direction.EAST), 7);
                blockPos15 = blockPos15.relative((Direction)rotation.rotate(Direction.SOUTH), 6);
                list.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRoomCollection.get1x2SideEntrance(this.random, bl), blockPos15, rotation.getRotated(Rotation.CLOCKWISE_180)));
            } else if (direction2 == Direction.WEST && direction == Direction.SOUTH) {
                blockPos15 = blockPos.relative((Direction)rotation.rotate(Direction.EAST), 7);
                list.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRoomCollection.get1x2SideEntrance(this.random, bl), blockPos15, rotation, Mirror.FRONT_BACK));
            } else if (direction2 == Direction.SOUTH && direction == Direction.EAST) {
                blockPos15 = blockPos.relative((Direction)rotation.rotate(Direction.EAST), 1);
                list.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRoomCollection.get1x2SideEntrance(this.random, bl), blockPos15, rotation.getRotated(Rotation.CLOCKWISE_90), Mirror.LEFT_RIGHT));
            } else if (direction2 == Direction.SOUTH && direction == Direction.WEST) {
                blockPos15 = blockPos.relative((Direction)rotation.rotate(Direction.EAST), 7);
                list.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRoomCollection.get1x2SideEntrance(this.random, bl), blockPos15, rotation.getRotated(Rotation.CLOCKWISE_90)));
            } else if (direction2 == Direction.NORTH && direction == Direction.WEST) {
                blockPos15 = blockPos.relative((Direction)rotation.rotate(Direction.EAST), 7);
                blockPos15 = blockPos15.relative((Direction)rotation.rotate(Direction.SOUTH), 6);
                list.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRoomCollection.get1x2SideEntrance(this.random, bl), blockPos15, rotation.getRotated(Rotation.CLOCKWISE_90), Mirror.FRONT_BACK));
            } else if (direction2 == Direction.NORTH && direction == Direction.EAST) {
                blockPos15 = blockPos.relative((Direction)rotation.rotate(Direction.EAST), 1);
                blockPos15 = blockPos15.relative((Direction)rotation.rotate(Direction.SOUTH), 6);
                list.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRoomCollection.get1x2SideEntrance(this.random, bl), blockPos15, rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
            } else if (direction2 == Direction.SOUTH && direction == Direction.NORTH) {
                blockPos15 = blockPos.relative((Direction)rotation.rotate(Direction.EAST), 1);
                blockPos15 = blockPos15.relative((Direction)rotation.rotate(Direction.NORTH), 8);
                list.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRoomCollection.get1x2FrontEntrance(this.random, bl), blockPos15, rotation));
            } else if (direction2 == Direction.NORTH && direction == Direction.SOUTH) {
                blockPos15 = blockPos.relative((Direction)rotation.rotate(Direction.EAST), 7);
                blockPos15 = blockPos15.relative((Direction)rotation.rotate(Direction.SOUTH), 14);
                list.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRoomCollection.get1x2FrontEntrance(this.random, bl), blockPos15, rotation.getRotated(Rotation.CLOCKWISE_180)));
            } else if (direction2 == Direction.WEST && direction == Direction.EAST) {
                blockPos15 = blockPos.relative((Direction)rotation.rotate(Direction.EAST), 15);
                list.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRoomCollection.get1x2FrontEntrance(this.random, bl), blockPos15, rotation.getRotated(Rotation.CLOCKWISE_90)));
            } else if (direction2 == Direction.EAST && direction == Direction.WEST) {
                blockPos15 = blockPos.relative((Direction)rotation.rotate(Direction.WEST), 7);
                blockPos15 = blockPos15.relative((Direction)rotation.rotate(Direction.SOUTH), 6);
                list.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRoomCollection.get1x2FrontEntrance(this.random, bl), blockPos15, rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
            } else if (direction2 == Direction.UP && direction == Direction.EAST) {
                blockPos15 = blockPos.relative((Direction)rotation.rotate(Direction.EAST), 15);
                list.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRoomCollection.get1x2Secret(this.random), blockPos15, rotation.getRotated(Rotation.CLOCKWISE_90)));
            } else if (direction2 == Direction.UP && direction == Direction.SOUTH) {
                blockPos15 = blockPos.relative((Direction)rotation.rotate(Direction.EAST), 1);
                blockPos15 = blockPos15.relative((Direction)rotation.rotate(Direction.NORTH), 0);
                list.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRoomCollection.get1x2Secret(this.random), blockPos15, rotation));
            }

        }

        private void addRoom2x2(List<WoodlandMansionPiece> list, BlockPos blockPos, Rotation rotation, Direction direction, Direction direction2, FloorRoomCollection floorRoomCollection) {
            int i = 0;
            int j = 0;
            Rotation rotation2 = rotation;
            Mirror mirror = Mirror.NONE;
            if (direction2 == Direction.EAST && direction == Direction.SOUTH) {
                i = -7;
            } else if (direction2 == Direction.EAST && direction == Direction.NORTH) {
                i = -7;
                j = 6;
                mirror = Mirror.LEFT_RIGHT;
            } else if (direction2 == Direction.NORTH && direction == Direction.EAST) {
                i = 1;
                j = 14;
                rotation2 = rotation.getRotated(Rotation.COUNTERCLOCKWISE_90);
            } else if (direction2 == Direction.NORTH && direction == Direction.WEST) {
                i = 7;
                j = 14;
                rotation2 = rotation.getRotated(Rotation.COUNTERCLOCKWISE_90);
                mirror = Mirror.LEFT_RIGHT;
            } else if (direction2 == Direction.SOUTH && direction == Direction.WEST) {
                i = 7;
                j = -8;
                rotation2 = rotation.getRotated(Rotation.CLOCKWISE_90);
            } else if (direction2 == Direction.SOUTH && direction == Direction.EAST) {
                i = 1;
                j = -8;
                rotation2 = rotation.getRotated(Rotation.CLOCKWISE_90);
                mirror = Mirror.LEFT_RIGHT;
            } else if (direction2 == Direction.WEST && direction == Direction.NORTH) {
                i = 15;
                j = 6;
                rotation2 = rotation.getRotated(Rotation.CLOCKWISE_180);
            } else if (direction2 == Direction.WEST && direction == Direction.SOUTH) {
                i = 15;
                mirror = Mirror.FRONT_BACK;
            }

            BlockPos blockPos2 = blockPos.relative((Direction)rotation.rotate(Direction.EAST), i);
            blockPos2 = blockPos2.relative((Direction)rotation.rotate(Direction.SOUTH), j);
            list.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRoomCollection.get2x2(this.random), blockPos2, rotation2, mirror));
        }

        private void addRoom2x2Secret(List<WoodlandMansionPiece> list, BlockPos blockPos, Rotation rotation, FloorRoomCollection floorRoomCollection) {
            BlockPos blockPos2 = blockPos.relative((Direction)rotation.rotate(Direction.EAST), 1);
            list.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRoomCollection.get2x2Secret(this.random), blockPos2, rotation, Mirror.NONE));
        }
    }

    static class ThirdFloorRoomCollection extends SecondFloorRoomCollection {
    }

    static class SecondFloorRoomCollection extends FloorRoomCollection {
        public String get1x1(RandomSource randomSource) {
            int var10000 = randomSource.nextInt(4);
            return "1x1_b" + (var10000 + 1);
        }

        public String get1x1Secret(RandomSource randomSource) {
            int var10000 = randomSource.nextInt(4);
            return "1x1_as" + (var10000 + 1);
        }

        public String get1x2SideEntrance(RandomSource randomSource, boolean bl) {
            if (bl) {
                return "1x2_c_stairs";
            } else {
                int var10000 = randomSource.nextInt(4);
                return "1x2_c" + (var10000 + 1);
            }
        }

        public String get1x2FrontEntrance(RandomSource randomSource, boolean bl) {
            if (bl) {
                return "1x2_d_stairs";
            } else {
                int var10000 = randomSource.nextInt(5);
                return "1x2_d" + (var10000 + 1);
            }
        }

        public String get1x2Secret(RandomSource randomSource) {
            int var10000 = randomSource.nextInt(1);
            return "1x2_se" + (var10000 + 1);
        }

        public String get2x2(RandomSource randomSource) {
            int var10000 = randomSource.nextInt(5);
            return "2x2_b" + (var10000 + 1);
        }

        public String get2x2Secret(RandomSource randomSource) {
            return "2x2_s1";
        }
    }

    static class FirstFloorRoomCollection extends FloorRoomCollection {
        public String get1x1(RandomSource randomSource) {
            int var10000 = randomSource.nextInt(5);
            return "1x1_a" + (var10000 + 1);
        }

        public String get1x1Secret(RandomSource randomSource) {
            int var10000 = randomSource.nextInt(4);
            return "1x1_as" + (var10000 + 1);
        }

        public String get1x2SideEntrance(RandomSource randomSource, boolean bl) {
            int var10000 = randomSource.nextInt(9);
            return "1x2_a" + (var10000 + 1);
        }

        public String get1x2FrontEntrance(RandomSource randomSource, boolean bl) {
            int var10000 = randomSource.nextInt(5);
            return "1x2_b" + (var10000 + 1);
        }

        public String get1x2Secret(RandomSource randomSource) {
            int var10000 = randomSource.nextInt(2);
            return "1x2_s" + (var10000 + 1);
        }

        public String get2x2(RandomSource randomSource) {
            int var10000 = randomSource.nextInt(4);
            return "2x2_a" + (var10000 + 1);
        }

        public String get2x2Secret(RandomSource randomSource) {
            return "2x2_s1";
        }
    }

    private abstract static class FloorRoomCollection {
        FloorRoomCollection() {
        }

        public abstract String get1x1(RandomSource var1);

        public abstract String get1x1Secret(RandomSource var1);

        public abstract String get1x2SideEntrance(RandomSource var1, boolean var2);

        public abstract String get1x2FrontEntrance(RandomSource var1, boolean var2);

        public abstract String get1x2Secret(RandomSource var1);

        public abstract String get2x2(RandomSource var1);

        public abstract String get2x2Secret(RandomSource var1);
    }

    static class SimpleGrid {
        private final int[][] grid;
        final int width;
        final int height;
        private final int valueIfOutside;

        public SimpleGrid(int i, int j, int k) {
            this.width = i;
            this.height = j;
            this.valueIfOutside = k;
            this.grid = new int[i][j];
        }

        public void set(int i, int j, int k) {
            if (i >= 0 && i < this.width && j >= 0 && j < this.height) {
                this.grid[i][j] = k;
            }

        }

        public void set(int i, int j, int k, int l, int m) {
            for(int n = j; n <= l; ++n) {
                for(int o = i; o <= k; ++o) {
                    this.set(o, n, m);
                }
            }

        }

        public int get(int i, int j) {
            return i >= 0 && i < this.width && j >= 0 && j < this.height ? this.grid[i][j] : this.valueIfOutside;
        }

        public void setif(int i, int j, int k, int l) {
            if (this.get(i, j) == k) {
                this.set(i, j, l);
            }

        }

        public boolean edgesTo(int i, int j, int k) {
            return this.get(i - 1, j) == k || this.get(i + 1, j) == k || this.get(i, j + 1) == k || this.get(i, j - 1) == k;
        }
    }

    private static class PlacementData {
        public Rotation rotation;
        public BlockPos position;
        public String wallType;

        PlacementData() {
        }
    }

    public static class WoodlandMansionPiece extends TemplateStructurePiece {
        public WoodlandMansionPiece(StructureTemplateManager structureTemplateManager, String string, BlockPos blockPos, Rotation rotation) {
            this(structureTemplateManager, string, blockPos, rotation, Mirror.NONE);
        }

        public WoodlandMansionPiece(StructureTemplateManager structureTemplateManager, String string, BlockPos blockPos, Rotation rotation, Mirror mirror) {
            super(StructurePieceType.WOODLAND_MANSION_PIECE, 0, structureTemplateManager, makeLocation(string), string, makeSettings(mirror, rotation), blockPos);
        }

        public WoodlandMansionPiece(StructureTemplateManager structureTemplateManager, CompoundTag compoundTag) {
            super(StructurePieceType.WOODLAND_MANSION_PIECE, compoundTag, structureTemplateManager, (resourceLocation) -> {
                return makeSettings(Mirror.valueOf(compoundTag.getString("Mi")), Rotation.valueOf(compoundTag.getString("Rot")));
            });
        }

        protected ResourceLocation makeTemplateLocation() {
            return makeLocation(this.templateName);
        }

        private static ResourceLocation makeLocation(String string) {
            return new ResourceLocation("woodland_mansion/" + string);
        }

        private static StructurePlaceSettings makeSettings(Mirror mirror, Rotation rotation) {
            return (new StructurePlaceSettings()).setIgnoreEntities(true).setRotation(rotation).setMirror(mirror).addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
        }

        protected void addAdditionalSaveData(StructurePieceSerializationContext structurePieceSerializationContext, CompoundTag compoundTag) {
            super.addAdditionalSaveData(structurePieceSerializationContext, compoundTag);
            compoundTag.putString("Rot", this.placeSettings.getRotation().name());
            compoundTag.putString("Mi", this.placeSettings.getMirror().name());
        }

        protected void handleDataMarker(String string, BlockPos blockPos, ServerLevelAccessor serverLevelAccessor, RandomSource randomSource, BoundingBox boundingBox) {
            if (string.startsWith("Chest")) {
                Rotation rotation = this.placeSettings.getRotation();
                BlockState blockState = Blocks.CHEST.defaultBlockState();
                if ("ChestWest".equals(string)) {
                    blockState = (BlockState)blockState.setValue(ChestBlock.FACING, rotation.rotate(Direction.WEST));
                } else if ("ChestEast".equals(string)) {
                    blockState = (BlockState)blockState.setValue(ChestBlock.FACING, rotation.rotate(Direction.EAST));
                } else if ("ChestSouth".equals(string)) {
                    blockState = (BlockState)blockState.setValue(ChestBlock.FACING, rotation.rotate(Direction.SOUTH));
                } else if ("ChestNorth".equals(string)) {
                    blockState = (BlockState)blockState.setValue(ChestBlock.FACING, rotation.rotate(Direction.NORTH));
                }

                this.createChest(serverLevelAccessor, boundingBox, randomSource, blockPos, BuiltInLootTables.WOODLAND_MANSION, blockState);
            } else {
                List<Mob> list = new ArrayList();
                label60:
                switch (string) {
                    case "Mage":
                        list.add((Mob)EntityType.EVOKER.create(serverLevelAccessor.getLevel()));
                        break;
                    case "Warrior":
                        list.add((Mob)EntityType.VINDICATOR.create(serverLevelAccessor.getLevel()));
                        break;
                    case "Group of Allays":
                        int i = serverLevelAccessor.getRandom().nextInt(3) + 1;
                        int j = 0;

                        while(true) {
                            if (j >= i) {
                                break label60;
                            }

                            list.add((Mob)EntityType.ALLAY.create(serverLevelAccessor.getLevel()));
                            ++j;
                        }
                    default:
                        return;
                }

                Iterator var7 = list.iterator();

                while(var7.hasNext()) {
                    Mob mob = (Mob)var7.next();
                    if (mob != null) {
                        mob.setPersistenceRequired();
                        mob.moveTo(blockPos, 0.0F, 0.0F);
                        mob.finalizeSpawn(serverLevelAccessor, serverLevelAccessor.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.STRUCTURE, (SpawnGroupData)null, (CompoundTag)null);
                        serverLevelAccessor.addFreshEntityWithPassengers(mob);
                        serverLevelAccessor.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }

        }
    }
}

