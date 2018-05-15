package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.monster.illager.EvokerEntity;
import net.minecraft.entity.living.mob.monster.illager.VindicatorEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Pair;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureTemplate;
import net.minecraft.world.gen.structure.template.TemplateStructurePiece;

public class MansionPieces {
    public static void register() {
        StructureRegistry.registerPiece(MansionPieces.MansionPiece.class, "WMP");
    }

    public static void generateMansion(
        StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, List<MansionPieces.MansionPiece> list, Random random
    ) {
        MansionPieces.MansionGrid mansionGrid = new MansionPieces.MansionGrid(random);
        MansionPieces.PiecePlacer piecePlacer = new MansionPieces.PiecePlacer(structureManager, random);
        piecePlacer.generate(blockPos, blockRotation, list, mansionGrid);
    }

    static class FirstFloorRooms extends MansionPieces.FloorRooms {
        private FirstFloorRooms() {
        }

        @Override
        public String get1x1(Random random) {
            return "1x1_a" + (random.nextInt(5) + 1);
        }

        @Override
        public String getSecret1x1(Random random) {
            return "1x1_as" + (random.nextInt(4) + 1);
        }

        @Override
        public String get1x2SideEntrance(Random random, boolean bl) {
            return "1x2_a" + (random.nextInt(9) + 1);
        }

        @Override
        public String get1x2FrontEntrance(Random random, boolean bl) {
            return "1x2_b" + (random.nextInt(5) + 1);
        }

        @Override
        public String getSecret1x2(Random random) {
            return "1x2_s" + (random.nextInt(2) + 1);
        }

        @Override
        public String get2x2(Random random) {
            return "2x2_a" + (random.nextInt(4) + 1);
        }

        @Override
        public String getSecret2x2(Random random) {
            return "2x2_s1";
        }
    }

    abstract static class FloorRooms {
        private FloorRooms() {
        }

        public abstract String get1x1(Random random);

        public abstract String getSecret1x1(Random random);

        public abstract String get1x2SideEntrance(Random random, boolean bl);

        public abstract String get1x2FrontEntrance(Random random, boolean bl);

        public abstract String getSecret1x2(Random random);

        public abstract String get2x2(Random random);

        public abstract String getSecret2x2(Random random);
    }

    static class MansionGrid {
        private final Random random;
        private final MansionPieces.SimpleGrid base;
        private final MansionPieces.SimpleGrid thirdFloor;
        private final MansionPieces.SimpleGrid[] floorRooms;
        private final int entranceX;
        private final int entranceY;

        public MansionGrid(Random random) {
            this.random = random;
            int i = 11;
            this.entranceX = 7;
            this.entranceY = 4;
            this.base = new MansionPieces.SimpleGrid(11, 11, 5);
            this.base.set(this.entranceX, this.entranceY, this.entranceX + 1, this.entranceY + 1, 3);
            this.base.set(this.entranceX - 1, this.entranceY, this.entranceX - 1, this.entranceY + 1, 2);
            this.base.set(this.entranceX + 2, this.entranceY - 2, this.entranceX + 3, this.entranceY + 3, 5);
            this.base.set(this.entranceX + 1, this.entranceY - 2, this.entranceX + 1, this.entranceY - 1, 1);
            this.base.set(this.entranceX + 1, this.entranceY + 2, this.entranceX + 1, this.entranceY + 3, 1);
            this.base.set(this.entranceX - 1, this.entranceY - 1, 1);
            this.base.set(this.entranceX - 1, this.entranceY + 2, 1);
            this.base.set(0, 0, 11, 1, 5);
            this.base.set(0, 9, 11, 11, 5);
            this.generateCorridor(this.base, this.entranceX, this.entranceY - 2, Direction.WEST, 6);
            this.generateCorridor(this.base, this.entranceX, this.entranceY + 3, Direction.WEST, 6);
            this.generateCorridor(this.base, this.entranceX - 2, this.entranceY - 1, Direction.WEST, 3);
            this.generateCorridor(this.base, this.entranceX - 2, this.entranceY + 2, Direction.WEST, 3);

            while (this.cleanEdges(this.base)) {
            }

            this.floorRooms = new MansionPieces.SimpleGrid[3];
            this.floorRooms[0] = new MansionPieces.SimpleGrid(11, 11, 5);
            this.floorRooms[1] = new MansionPieces.SimpleGrid(11, 11, 5);
            this.floorRooms[2] = new MansionPieces.SimpleGrid(11, 11, 5);
            this.findRooms(this.base, this.floorRooms[0]);
            this.findRooms(this.base, this.floorRooms[1]);
            this.floorRooms[0].set(this.entranceX + 1, this.entranceY, this.entranceX + 1, this.entranceY + 1, 8388608);
            this.floorRooms[1].set(this.entranceX + 1, this.entranceY, this.entranceX + 1, this.entranceY + 1, 8388608);
            this.thirdFloor = new MansionPieces.SimpleGrid(this.base.width, this.base.height, 5);
            this.setupThirdFloor();
            this.findRooms(this.thirdFloor, this.floorRooms[2]);
        }

        public static boolean isHouse(MansionPieces.SimpleGrid simpleGrid, int i, int j) {
            int k = simpleGrid.get(i, j);
            return k == 1 || k == 2 || k == 3 || k == 4;
        }

        public boolean isRoomId(MansionPieces.SimpleGrid simpleGrid, int i, int j, int k, int l) {
            return (this.floorRooms[k].get(i, j) & 65535) == l;
        }

        @Nullable
        public Direction get1x2Direction(MansionPieces.SimpleGrid simpleGrid, int i, int j, int k, int l) {
            for (Direction direction : Direction.Plane.HORIZONTAL.get()) {
                if (this.isRoomId(simpleGrid, i + direction.getOffsetX(), j + direction.getOffsetZ(), k, l)) {
                    return direction;
                }
            }

            return null;
        }

        private void generateCorridor(MansionPieces.SimpleGrid simpleGrid, int i, int j, Direction direction, int k) {
            if (k > 0) {
                simpleGrid.set(i, j, 1);
                simpleGrid.replace(i + direction.getOffsetX(), j + direction.getOffsetZ(), 0, 1);

                for (int l = 0; l < 8; l++) {
                    Direction direction2 = Direction.byIdHorizontal(this.random.nextInt(4));
                    if (direction2 != direction.getOpposite() && (direction2 != Direction.EAST || !this.random.nextBoolean())) {
                        int m = i + direction.getOffsetX();
                        int n = j + direction.getOffsetZ();
                        if (simpleGrid.get(m + direction2.getOffsetX(), n + direction2.getOffsetZ()) == 0
                            && simpleGrid.get(m + direction2.getOffsetX() * 2, n + direction2.getOffsetZ() * 2) == 0) {
                            this.generateCorridor(
                                simpleGrid,
                                i + direction.getOffsetX() + direction2.getOffsetX(),
                                j + direction.getOffsetZ() + direction2.getOffsetZ(),
                                direction2,
                                k - 1
                            );
                            break;
                        }
                    }
                }

                Direction direction3 = direction.clockwiseY();
                Direction direction4 = direction.counterClockwiseY();
                simpleGrid.replace(i + direction3.getOffsetX(), j + direction3.getOffsetZ(), 0, 2);
                simpleGrid.replace(i + direction4.getOffsetX(), j + direction4.getOffsetZ(), 0, 2);
                simpleGrid.replace(i + direction.getOffsetX() + direction3.getOffsetX(), j + direction.getOffsetZ() + direction3.getOffsetZ(), 0, 2);
                simpleGrid.replace(i + direction.getOffsetX() + direction4.getOffsetX(), j + direction.getOffsetZ() + direction4.getOffsetZ(), 0, 2);
                simpleGrid.replace(i + direction.getOffsetX() * 2, j + direction.getOffsetZ() * 2, 0, 2);
                simpleGrid.replace(i + direction3.getOffsetX() * 2, j + direction3.getOffsetZ() * 2, 0, 2);
                simpleGrid.replace(i + direction4.getOffsetX() * 2, j + direction4.getOffsetZ() * 2, 0, 2);
            }
        }

        private boolean cleanEdges(MansionPieces.SimpleGrid simpleGrid) {
            boolean bl = false;

            for (int i = 0; i < simpleGrid.height; i++) {
                for (int j = 0; j < simpleGrid.width; j++) {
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
            List<Pair<Integer, Integer>> list = Lists.newArrayList();
            MansionPieces.SimpleGrid simpleGrid = this.floorRooms[1];

            for (int i = 0; i < this.thirdFloor.height; i++) {
                for (int j = 0; j < this.thirdFloor.width; j++) {
                    int k = simpleGrid.get(j, i);
                    int l = k & 983040;
                    if (l == 131072 && (k & 2097152) == 2097152) {
                        list.add(new Pair<>(j, i));
                    }
                }
            }

            if (list.isEmpty()) {
                this.thirdFloor.set(0, 0, this.thirdFloor.width, this.thirdFloor.height, 5);
            } else {
                Pair<Integer, Integer> pair = list.get(this.random.nextInt(list.size()));
                int m = simpleGrid.get(pair.getLeft(), pair.getRight());
                simpleGrid.set(pair.getLeft(), pair.getRight(), m | 4194304);
                Direction direction = this.get1x2Direction(this.base, pair.getLeft(), pair.getRight(), 1, m & 65535);
                int n = pair.getLeft() + direction.getOffsetX();
                int o = pair.getRight() + direction.getOffsetZ();

                for (int p = 0; p < this.thirdFloor.height; p++) {
                    for (int q = 0; q < this.thirdFloor.width; q++) {
                        if (!isHouse(this.base, q, p)) {
                            this.thirdFloor.set(q, p, 5);
                        } else if (q == pair.getLeft() && p == pair.getRight()) {
                            this.thirdFloor.set(q, p, 3);
                        } else if (q == n && p == o) {
                            this.thirdFloor.set(q, p, 3);
                            this.floorRooms[2].set(q, p, 8388608);
                        }
                    }
                }

                List<Direction> list2 = Lists.newArrayList();

                for (Direction direction2 : Direction.Plane.HORIZONTAL.get()) {
                    if (this.thirdFloor.get(n + direction2.getOffsetX(), o + direction2.getOffsetZ()) == 0) {
                        list2.add(direction2);
                    }
                }

                if (list2.isEmpty()) {
                    this.thirdFloor.set(0, 0, this.thirdFloor.width, this.thirdFloor.height, 5);
                    simpleGrid.set(pair.getLeft(), pair.getRight(), m);
                } else {
                    Direction direction3 = list2.get(this.random.nextInt(list2.size()));
                    this.generateCorridor(this.thirdFloor, n + direction3.getOffsetX(), o + direction3.getOffsetZ(), direction3, 4);

                    while (this.cleanEdges(this.thirdFloor)) {
                    }
                }
            }
        }

        private void findRooms(MansionPieces.SimpleGrid simpleGrid, MansionPieces.SimpleGrid simpleGrid2) {
            List<Pair<Integer, Integer>> list = Lists.newArrayList();

            for (int i = 0; i < simpleGrid.height; i++) {
                for (int j = 0; j < simpleGrid.width; j++) {
                    if (simpleGrid.get(j, i) == 2) {
                        list.add(new Pair<>(j, i));
                    }
                }
            }

            Collections.shuffle(list, this.random);
            int k = 10;

            for (Pair<Integer, Integer> pair : list) {
                int l = pair.getLeft();
                int m = pair.getRight();
                if (simpleGrid2.get(l, m) == 0) {
                    int n = l;
                    int o = l;
                    int p = m;
                    int q = m;
                    int r = 65536;
                    if (simpleGrid2.get(l + 1, m) == 0
                        && simpleGrid2.get(l, m + 1) == 0
                        && simpleGrid2.get(l + 1, m + 1) == 0
                        && simpleGrid.get(l + 1, m) == 2
                        && simpleGrid.get(l, m + 1) == 2
                        && simpleGrid.get(l + 1, m + 1) == 2) {
                        o++;
                        q++;
                        r = 262144;
                    } else if (simpleGrid2.get(l - 1, m) == 0
                        && simpleGrid2.get(l, m + 1) == 0
                        && simpleGrid2.get(l - 1, m + 1) == 0
                        && simpleGrid.get(l - 1, m) == 2
                        && simpleGrid.get(l, m + 1) == 2
                        && simpleGrid.get(l - 1, m + 1) == 2) {
                        n--;
                        q++;
                        r = 262144;
                    } else if (simpleGrid2.get(l - 1, m) == 0
                        && simpleGrid2.get(l, m - 1) == 0
                        && simpleGrid2.get(l - 1, m - 1) == 0
                        && simpleGrid.get(l - 1, m) == 2
                        && simpleGrid.get(l, m - 1) == 2
                        && simpleGrid.get(l - 1, m - 1) == 2) {
                        n--;
                        p--;
                        r = 262144;
                    } else if (simpleGrid2.get(l + 1, m) == 0 && simpleGrid.get(l + 1, m) == 2) {
                        o++;
                        r = 131072;
                    } else if (simpleGrid2.get(l, m + 1) == 0 && simpleGrid.get(l, m + 1) == 2) {
                        q++;
                        r = 131072;
                    } else if (simpleGrid2.get(l - 1, m) == 0 && simpleGrid.get(l - 1, m) == 2) {
                        n--;
                        r = 131072;
                    } else if (simpleGrid2.get(l, m - 1) == 0 && simpleGrid.get(l, m - 1) == 2) {
                        p--;
                        r = 131072;
                    }

                    int s = this.random.nextBoolean() ? n : o;
                    int t = this.random.nextBoolean() ? p : q;
                    int u = 2097152;
                    if (!simpleGrid.neighbors(s, t, 1)) {
                        s = s == n ? o : n;
                        t = t == p ? q : p;
                        if (!simpleGrid.neighbors(s, t, 1)) {
                            t = t == p ? q : p;
                            if (!simpleGrid.neighbors(s, t, 1)) {
                                s = s == n ? o : n;
                                t = t == p ? q : p;
                                if (!simpleGrid.neighbors(s, t, 1)) {
                                    u = 0;
                                    s = n;
                                    t = p;
                                }
                            }
                        }
                    }

                    for (int v = p; v <= q; v++) {
                        for (int w = n; w <= o; w++) {
                            if (w == s && v == t) {
                                simpleGrid2.set(w, v, 1048576 | u | r | k);
                            } else {
                                simpleGrid2.set(w, v, r | k);
                            }
                        }
                    }

                    k++;
                }
            }
        }
    }

    public static class MansionPiece extends TemplateStructurePiece {
        private String name;
        private BlockRotation rotation;
        private BlockMirror mirror;

        public MansionPiece() {
        }

        public MansionPiece(StructureManager structureManager, String string, BlockPos blockPos, BlockRotation blockRotation) {
            this(structureManager, string, blockPos, blockRotation, BlockMirror.NONE);
        }

        public MansionPiece(StructureManager structureManager, String string, BlockPos blockPos, BlockRotation blockRotation, BlockMirror blockMirror) {
            super(0);
            this.name = string;
            this.pos = blockPos;
            this.rotation = blockRotation;
            this.mirror = blockMirror;
            this.load(structureManager);
        }

        private void load(StructureManager structureManager) {
            StructureTemplate structureTemplate = structureManager.getOrCreate(new Identifier("woodland_mansion/" + this.name));
            StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings()
                .setIgnoreEntities(true)
                .setRotation(this.rotation)
                .setMirror(this.mirror);
            this.setup(structureTemplate, this.pos, structurePlaceSettings);
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putString("Template", this.name);
            nbtCompound.putString("Rot", this.settings.getRotation().name());
            nbtCompound.putString("Mi", this.settings.getMirror().name());
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.name = nbtCompound.getString("Template");
            this.rotation = BlockRotation.valueOf(nbtCompound.getString("Rot"));
            this.mirror = BlockMirror.valueOf(nbtCompound.getString("Mi"));
            this.load(structureManager);
        }

        @Override
        protected void handleDataMarker(String string, BlockPos blockPos, WorldAccess worldAccess, Random random, StructureBox structureBox) {
            if (string.startsWith("Chest")) {
                BlockRotation blockRotation = this.settings.getRotation();
                BlockState blockState = Blocks.CHEST.defaultState();
                if ("ChestWest".equals(string)) {
                    blockState = blockState.set(ChestBlock.FACING, blockRotation.apply(Direction.WEST));
                } else if ("ChestEast".equals(string)) {
                    blockState = blockState.set(ChestBlock.FACING, blockRotation.apply(Direction.EAST));
                } else if ("ChestSouth".equals(string)) {
                    blockState = blockState.set(ChestBlock.FACING, blockRotation.apply(Direction.SOUTH));
                } else if ("ChestNorth".equals(string)) {
                    blockState = blockState.set(ChestBlock.FACING, blockRotation.apply(Direction.NORTH));
                }

                this.placeChestWithLoot(worldAccess, structureBox, random, blockPos, BuiltInLootTables.WOODLAND_MANSION, blockState);
            } else if ("Mage".equals(string)) {
                EvokerEntity evokerEntity = new EvokerEntity(worldAccess.getWorld());
                evokerEntity.setPersistent();
                evokerEntity.refreshPositionAndAngles(blockPos, 0.0F, 0.0F);
                worldAccess.addEntity(evokerEntity);
                worldAccess.setBlockState(blockPos, Blocks.AIR.defaultState(), 2);
            } else if ("Warrior".equals(string)) {
                VindicatorEntity vindicatorEntity = new VindicatorEntity(worldAccess.getWorld());
                vindicatorEntity.setPersistent();
                vindicatorEntity.refreshPositionAndAngles(blockPos, 0.0F, 0.0F);
                vindicatorEntity.initialize(worldAccess.getLocalDifficulty(new BlockPos(vindicatorEntity)), null, null);
                worldAccess.addEntity(vindicatorEntity);
                worldAccess.setBlockState(blockPos, Blocks.AIR.defaultState(), 2);
            }
        }
    }

    static class PiecePlacer {
        private final StructureManager manager;
        private final Random random;
        private int startX;
        private int startY;

        public PiecePlacer(StructureManager structureManager, Random random) {
            this.manager = structureManager;
            this.random = random;
        }

        public void generate(BlockPos blockPos, BlockRotation blockRotation, List<MansionPieces.MansionPiece> list, MansionPieces.MansionGrid mansionGrid) {
            MansionPieces.Placement placement = new MansionPieces.Placement();
            placement.mirror = blockPos;
            placement.rotation = blockRotation;
            placement.wallType = "wall_flat";
            MansionPieces.Placement placement2 = new MansionPieces.Placement();
            this.generateEntrance(list, placement);
            placement2.mirror = placement.mirror.up(8);
            placement2.rotation = placement.rotation;
            placement2.wallType = "wall_window";
            if (!list.isEmpty()) {
            }

            MansionPieces.SimpleGrid simpleGrid = mansionGrid.base;
            MansionPieces.SimpleGrid simpleGrid2 = mansionGrid.thirdFloor;
            this.startX = mansionGrid.entranceX + 1;
            this.startY = mansionGrid.entranceY + 1;
            int i = mansionGrid.entranceX + 1;
            int j = mansionGrid.entranceY;
            this.traverseOuterWalls(list, placement, simpleGrid, Direction.SOUTH, this.startX, this.startY, i, j);
            this.traverseOuterWalls(list, placement2, simpleGrid, Direction.SOUTH, this.startX, this.startY, i, j);
            MansionPieces.Placement placement3 = new MansionPieces.Placement();
            placement3.mirror = placement.mirror.up(19);
            placement3.rotation = placement.rotation;
            placement3.wallType = "wall_window";
            boolean bl = false;

            for (int k = 0; k < simpleGrid2.height && !bl; k++) {
                for (int l = simpleGrid2.width - 1; l >= 0 && !bl; l--) {
                    if (MansionPieces.MansionGrid.isHouse(simpleGrid2, l, k)) {
                        placement3.mirror = placement3.mirror.offset(blockRotation.apply(Direction.SOUTH), 8 + (k - this.startY) * 8);
                        placement3.mirror = placement3.mirror.offset(blockRotation.apply(Direction.EAST), (l - this.startX) * 8);
                        this.traverseWallPiece(list, placement3);
                        this.traverseOuterWalls(list, placement3, simpleGrid2, Direction.SOUTH, l, k, l, k);
                        bl = true;
                    }
                }
            }

            this.generateRoof(list, blockPos.up(16), blockRotation, simpleGrid, simpleGrid2);
            this.generateRoof(list, blockPos.up(27), blockRotation, simpleGrid2, null);
            if (!list.isEmpty()) {
            }

            MansionPieces.FloorRooms[] floorRoomss = new MansionPieces.FloorRooms[]{
                new MansionPieces.FirstFloorRooms(), new MansionPieces.SecondFloorRooms(), new MansionPieces.ThirdFloorRooms()
            };

            for (int m = 0; m < 3; m++) {
                BlockPos blockPos2 = blockPos.up(8 * m + (m == 2 ? 3 : 0));
                MansionPieces.SimpleGrid simpleGrid3 = mansionGrid.floorRooms[m];
                MansionPieces.SimpleGrid simpleGrid4 = m == 2 ? simpleGrid2 : simpleGrid;
                String string = m == 0 ? "carpet_south_1" : "carpet_south_2";
                String string2 = m == 0 ? "carpet_west_1" : "carpet_west_2";

                for (int n = 0; n < simpleGrid4.height; n++) {
                    for (int o = 0; o < simpleGrid4.width; o++) {
                        if (simpleGrid4.get(o, n) == 1) {
                            BlockPos blockPos3 = blockPos2.offset(blockRotation.apply(Direction.SOUTH), 8 + (n - this.startY) * 8);
                            blockPos3 = blockPos3.offset(blockRotation.apply(Direction.EAST), (o - this.startX) * 8);
                            list.add(new MansionPieces.MansionPiece(this.manager, "corridor_floor", blockPos3, blockRotation));
                            if (simpleGrid4.get(o, n - 1) == 1 || (simpleGrid3.get(o, n - 1) & 8388608) == 8388608) {
                                list.add(
                                    new MansionPieces.MansionPiece(
                                        this.manager, "carpet_north", blockPos3.offset(blockRotation.apply(Direction.EAST), 1).up(), blockRotation
                                    )
                                );
                            }

                            if (simpleGrid4.get(o + 1, n) == 1 || (simpleGrid3.get(o + 1, n) & 8388608) == 8388608) {
                                list.add(
                                    new MansionPieces.MansionPiece(
                                        this.manager,
                                        "carpet_east",
                                        blockPos3.offset(blockRotation.apply(Direction.SOUTH), 1).offset(blockRotation.apply(Direction.EAST), 5).up(),
                                        blockRotation
                                    )
                                );
                            }

                            if (simpleGrid4.get(o, n + 1) == 1 || (simpleGrid3.get(o, n + 1) & 8388608) == 8388608) {
                                list.add(
                                    new MansionPieces.MansionPiece(
                                        this.manager,
                                        string,
                                        blockPos3.offset(blockRotation.apply(Direction.SOUTH), 5).offset(blockRotation.apply(Direction.WEST), 1),
                                        blockRotation
                                    )
                                );
                            }

                            if (simpleGrid4.get(o - 1, n) == 1 || (simpleGrid3.get(o - 1, n) & 8388608) == 8388608) {
                                list.add(
                                    new MansionPieces.MansionPiece(
                                        this.manager,
                                        string2,
                                        blockPos3.offset(blockRotation.apply(Direction.WEST), 1).offset(blockRotation.apply(Direction.NORTH), 1),
                                        blockRotation
                                    )
                                );
                            }
                        }
                    }
                }

                String string3 = m == 0 ? "indoors_wall_1" : "indoors_wall_2";
                String string4 = m == 0 ? "indoors_door_1" : "indoors_door_2";
                List<Direction> list2 = Lists.newArrayList();

                for (int p = 0; p < simpleGrid4.height; p++) {
                    for (int q = 0; q < simpleGrid4.width; q++) {
                        boolean bl2 = m == 2 && simpleGrid4.get(q, p) == 3;
                        if (simpleGrid4.get(q, p) == 2 || bl2) {
                            int r = simpleGrid3.get(q, p);
                            int s = r & 983040;
                            int t = r & 65535;
                            bl2 = bl2 && (r & 8388608) == 8388608;
                            list2.clear();
                            if ((r & 2097152) == 2097152) {
                                for (Direction direction : Direction.Plane.HORIZONTAL.get()) {
                                    if (simpleGrid4.get(q + direction.getOffsetX(), p + direction.getOffsetZ()) == 1) {
                                        list2.add(direction);
                                    }
                                }
                            }

                            Direction direction2 = null;
                            if (!list2.isEmpty()) {
                                direction2 = list2.get(this.random.nextInt(list2.size()));
                            } else if ((r & 1048576) == 1048576) {
                                direction2 = Direction.UP;
                            }

                            BlockPos blockPos4 = blockPos2.offset(blockRotation.apply(Direction.SOUTH), 8 + (p - this.startY) * 8);
                            blockPos4 = blockPos4.offset(blockRotation.apply(Direction.EAST), -1 + (q - this.startX) * 8);
                            if (MansionPieces.MansionGrid.isHouse(simpleGrid4, q - 1, p) && !mansionGrid.isRoomId(simpleGrid4, q - 1, p, m, t)) {
                                list.add(
                                    new MansionPieces.MansionPiece(this.manager, direction2 == Direction.WEST ? string4 : string3, blockPos4, blockRotation)
                                );
                            }

                            if (simpleGrid4.get(q + 1, p) == 1 && !bl2) {
                                BlockPos blockPos5 = blockPos4.offset(blockRotation.apply(Direction.EAST), 8);
                                list.add(
                                    new MansionPieces.MansionPiece(this.manager, direction2 == Direction.EAST ? string4 : string3, blockPos5, blockRotation)
                                );
                            }

                            if (MansionPieces.MansionGrid.isHouse(simpleGrid4, q, p + 1) && !mansionGrid.isRoomId(simpleGrid4, q, p + 1, m, t)) {
                                BlockPos blockPos6 = blockPos4.offset(blockRotation.apply(Direction.SOUTH), 7);
                                blockPos6 = blockPos6.offset(blockRotation.apply(Direction.EAST), 7);
                                list.add(
                                    new MansionPieces.MansionPiece(
                                        this.manager,
                                        direction2 == Direction.SOUTH ? string4 : string3,
                                        blockPos6,
                                        blockRotation.apply(BlockRotation.CLOCKWISE_90)
                                    )
                                );
                            }

                            if (simpleGrid4.get(q, p - 1) == 1 && !bl2) {
                                BlockPos blockPos7 = blockPos4.offset(blockRotation.apply(Direction.NORTH), 1);
                                blockPos7 = blockPos7.offset(blockRotation.apply(Direction.EAST), 7);
                                list.add(
                                    new MansionPieces.MansionPiece(
                                        this.manager,
                                        direction2 == Direction.NORTH ? string4 : string3,
                                        blockPos7,
                                        blockRotation.apply(BlockRotation.CLOCKWISE_90)
                                    )
                                );
                            }

                            if (s == 65536) {
                                this.generate1x1(list, blockPos4, blockRotation, direction2, floorRoomss[m]);
                            } else if (s == 131072 && direction2 != null) {
                                Direction direction3 = mansionGrid.get1x2Direction(simpleGrid4, q, p, m, t);
                                boolean bl3 = (r & 4194304) == 4194304;
                                this.generate1x2(list, blockPos4, blockRotation, direction3, direction2, floorRoomss[m], bl3);
                            } else if (s == 262144 && direction2 != null && direction2 != Direction.UP) {
                                Direction direction4 = direction2.clockwiseY();
                                if (!mansionGrid.isRoomId(simpleGrid4, q + direction4.getOffsetX(), p + direction4.getOffsetZ(), m, t)) {
                                    direction4 = direction4.getOpposite();
                                }

                                this.generate2x2(list, blockPos4, blockRotation, direction4, direction2, floorRoomss[m]);
                            } else if (s == 262144 && direction2 == Direction.UP) {
                                this.generateSecret2x2(list, blockPos4, blockRotation, floorRoomss[m]);
                            }
                        }
                    }
                }
            }
        }

        private void traverseOuterWalls(
            List<MansionPieces.MansionPiece> list,
            MansionPieces.Placement placement,
            MansionPieces.SimpleGrid simpleGrid,
            Direction direction,
            int i,
            int j,
            int k,
            int l
        ) {
            int m = i;
            int n = j;
            Direction direction2 = direction;

            do {
                if (!MansionPieces.MansionGrid.isHouse(simpleGrid, m + direction.getOffsetX(), n + direction.getOffsetZ())) {
                    this.traverseOuterTurn(list, placement);
                    direction = direction.clockwiseY();
                    if (m != k || n != l || direction2 != direction) {
                        this.traverseWallPiece(list, placement);
                    }
                } else if (MansionPieces.MansionGrid.isHouse(simpleGrid, m + direction.getOffsetX(), n + direction.getOffsetZ())
                    && MansionPieces.MansionGrid.isHouse(
                        simpleGrid,
                        m + direction.getOffsetX() + direction.counterClockwiseY().getOffsetX(),
                        n + direction.getOffsetZ() + direction.counterClockwiseY().getOffsetZ()
                    )) {
                    this.traverseInnerTurn(list, placement);
                    m += direction.getOffsetX();
                    n += direction.getOffsetZ();
                    direction = direction.counterClockwiseY();
                } else {
                    m += direction.getOffsetX();
                    n += direction.getOffsetZ();
                    if (m != k || n != l || direction2 != direction) {
                        this.traverseWallPiece(list, placement);
                    }
                }
            } while (m != k || n != l || direction2 != direction);
        }

        private void generateRoof(
            List<MansionPieces.MansionPiece> list,
            BlockPos blockPos,
            BlockRotation blockRotation,
            MansionPieces.SimpleGrid simpleGrid,
            @Nullable MansionPieces.SimpleGrid simpleGrid2
        ) {
            for (int i = 0; i < simpleGrid.height; i++) {
                for (int j = 0; j < simpleGrid.width; j++) {
                    BlockPos blockPos2 = blockPos;
                    blockPos2 = blockPos2.offset(blockRotation.apply(Direction.SOUTH), 8 + (i - this.startY) * 8);
                    blockPos2 = blockPos2.offset(blockRotation.apply(Direction.EAST), (j - this.startX) * 8);
                    boolean bl = simpleGrid2 != null && MansionPieces.MansionGrid.isHouse(simpleGrid2, j, i);
                    if (MansionPieces.MansionGrid.isHouse(simpleGrid, j, i) && !bl) {
                        list.add(new MansionPieces.MansionPiece(this.manager, "roof", blockPos2.up(3), blockRotation));
                        if (!MansionPieces.MansionGrid.isHouse(simpleGrid, j + 1, i)) {
                            BlockPos blockPos3 = blockPos2.offset(blockRotation.apply(Direction.EAST), 6);
                            list.add(new MansionPieces.MansionPiece(this.manager, "roof_front", blockPos3, blockRotation));
                        }

                        if (!MansionPieces.MansionGrid.isHouse(simpleGrid, j - 1, i)) {
                            BlockPos blockPos4 = blockPos2.offset(blockRotation.apply(Direction.EAST), 0);
                            blockPos4 = blockPos4.offset(blockRotation.apply(Direction.SOUTH), 7);
                            list.add(new MansionPieces.MansionPiece(this.manager, "roof_front", blockPos4, blockRotation.apply(BlockRotation.CLOCKWISE_180)));
                        }

                        if (!MansionPieces.MansionGrid.isHouse(simpleGrid, j, i - 1)) {
                            BlockPos blockPos5 = blockPos2.offset(blockRotation.apply(Direction.WEST), 1);
                            list.add(
                                new MansionPieces.MansionPiece(this.manager, "roof_front", blockPos5, blockRotation.apply(BlockRotation.COUNTERCLOCKWISE_90))
                            );
                        }

                        if (!MansionPieces.MansionGrid.isHouse(simpleGrid, j, i + 1)) {
                            BlockPos blockPos6 = blockPos2.offset(blockRotation.apply(Direction.EAST), 6);
                            blockPos6 = blockPos6.offset(blockRotation.apply(Direction.SOUTH), 6);
                            list.add(new MansionPieces.MansionPiece(this.manager, "roof_front", blockPos6, blockRotation.apply(BlockRotation.CLOCKWISE_90)));
                        }
                    }
                }
            }

            if (simpleGrid2 != null) {
                for (int k = 0; k < simpleGrid.height; k++) {
                    for (int l = 0; l < simpleGrid.width; l++) {
                        BlockPos blockPos7 = blockPos;
                        blockPos7 = blockPos7.offset(blockRotation.apply(Direction.SOUTH), 8 + (k - this.startY) * 8);
                        blockPos7 = blockPos7.offset(blockRotation.apply(Direction.EAST), (l - this.startX) * 8);
                        boolean bl2 = MansionPieces.MansionGrid.isHouse(simpleGrid2, l, k);
                        if (MansionPieces.MansionGrid.isHouse(simpleGrid, l, k) && bl2) {
                            if (!MansionPieces.MansionGrid.isHouse(simpleGrid, l + 1, k)) {
                                BlockPos blockPos8 = blockPos7.offset(blockRotation.apply(Direction.EAST), 7);
                                list.add(new MansionPieces.MansionPiece(this.manager, "small_wall", blockPos8, blockRotation));
                            }

                            if (!MansionPieces.MansionGrid.isHouse(simpleGrid, l - 1, k)) {
                                BlockPos blockPos9 = blockPos7.offset(blockRotation.apply(Direction.WEST), 1);
                                blockPos9 = blockPos9.offset(blockRotation.apply(Direction.SOUTH), 6);
                                list.add(
                                    new MansionPieces.MansionPiece(this.manager, "small_wall", blockPos9, blockRotation.apply(BlockRotation.CLOCKWISE_180))
                                );
                            }

                            if (!MansionPieces.MansionGrid.isHouse(simpleGrid, l, k - 1)) {
                                BlockPos blockPos10 = blockPos7.offset(blockRotation.apply(Direction.WEST), 0);
                                blockPos10 = blockPos10.offset(blockRotation.apply(Direction.NORTH), 1);
                                list.add(
                                    new MansionPieces.MansionPiece(
                                        this.manager, "small_wall", blockPos10, blockRotation.apply(BlockRotation.COUNTERCLOCKWISE_90)
                                    )
                                );
                            }

                            if (!MansionPieces.MansionGrid.isHouse(simpleGrid, l, k + 1)) {
                                BlockPos blockPos11 = blockPos7.offset(blockRotation.apply(Direction.EAST), 6);
                                blockPos11 = blockPos11.offset(blockRotation.apply(Direction.SOUTH), 7);
                                list.add(
                                    new MansionPieces.MansionPiece(this.manager, "small_wall", blockPos11, blockRotation.apply(BlockRotation.CLOCKWISE_90))
                                );
                            }

                            if (!MansionPieces.MansionGrid.isHouse(simpleGrid, l + 1, k)) {
                                if (!MansionPieces.MansionGrid.isHouse(simpleGrid, l, k - 1)) {
                                    BlockPos blockPos12 = blockPos7.offset(blockRotation.apply(Direction.EAST), 7);
                                    blockPos12 = blockPos12.offset(blockRotation.apply(Direction.NORTH), 2);
                                    list.add(new MansionPieces.MansionPiece(this.manager, "small_wall_corner", blockPos12, blockRotation));
                                }

                                if (!MansionPieces.MansionGrid.isHouse(simpleGrid, l, k + 1)) {
                                    BlockPos blockPos13 = blockPos7.offset(blockRotation.apply(Direction.EAST), 8);
                                    blockPos13 = blockPos13.offset(blockRotation.apply(Direction.SOUTH), 7);
                                    list.add(
                                        new MansionPieces.MansionPiece(
                                            this.manager, "small_wall_corner", blockPos13, blockRotation.apply(BlockRotation.CLOCKWISE_90)
                                        )
                                    );
                                }
                            }

                            if (!MansionPieces.MansionGrid.isHouse(simpleGrid, l - 1, k)) {
                                if (!MansionPieces.MansionGrid.isHouse(simpleGrid, l, k - 1)) {
                                    BlockPos blockPos14 = blockPos7.offset(blockRotation.apply(Direction.WEST), 2);
                                    blockPos14 = blockPos14.offset(blockRotation.apply(Direction.NORTH), 1);
                                    list.add(
                                        new MansionPieces.MansionPiece(
                                            this.manager, "small_wall_corner", blockPos14, blockRotation.apply(BlockRotation.COUNTERCLOCKWISE_90)
                                        )
                                    );
                                }

                                if (!MansionPieces.MansionGrid.isHouse(simpleGrid, l, k + 1)) {
                                    BlockPos blockPos15 = blockPos7.offset(blockRotation.apply(Direction.WEST), 1);
                                    blockPos15 = blockPos15.offset(blockRotation.apply(Direction.SOUTH), 8);
                                    list.add(
                                        new MansionPieces.MansionPiece(
                                            this.manager, "small_wall_corner", blockPos15, blockRotation.apply(BlockRotation.CLOCKWISE_180)
                                        )
                                    );
                                }
                            }
                        }
                    }
                }
            }

            for (int m = 0; m < simpleGrid.height; m++) {
                for (int n = 0; n < simpleGrid.width; n++) {
                    BlockPos blockPos16 = blockPos;
                    blockPos16 = blockPos16.offset(blockRotation.apply(Direction.SOUTH), 8 + (m - this.startY) * 8);
                    blockPos16 = blockPos16.offset(blockRotation.apply(Direction.EAST), (n - this.startX) * 8);
                    boolean bl3 = simpleGrid2 != null && MansionPieces.MansionGrid.isHouse(simpleGrid2, n, m);
                    if (MansionPieces.MansionGrid.isHouse(simpleGrid, n, m) && !bl3) {
                        if (!MansionPieces.MansionGrid.isHouse(simpleGrid, n + 1, m)) {
                            BlockPos blockPos17 = blockPos16.offset(blockRotation.apply(Direction.EAST), 6);
                            if (!MansionPieces.MansionGrid.isHouse(simpleGrid, n, m + 1)) {
                                BlockPos blockPos18 = blockPos17.offset(blockRotation.apply(Direction.SOUTH), 6);
                                list.add(new MansionPieces.MansionPiece(this.manager, "roof_corner", blockPos18, blockRotation));
                            } else if (MansionPieces.MansionGrid.isHouse(simpleGrid, n + 1, m + 1)) {
                                BlockPos blockPos19 = blockPos17.offset(blockRotation.apply(Direction.SOUTH), 5);
                                list.add(new MansionPieces.MansionPiece(this.manager, "roof_inner_corner", blockPos19, blockRotation));
                            }

                            if (!MansionPieces.MansionGrid.isHouse(simpleGrid, n, m - 1)) {
                                BlockPos blockPos20 = blockPos17;
                                list.add(
                                    new MansionPieces.MansionPiece(
                                        this.manager, "roof_corner", blockPos20, blockRotation.apply(BlockRotation.COUNTERCLOCKWISE_90)
                                    )
                                );
                            } else if (MansionPieces.MansionGrid.isHouse(simpleGrid, n + 1, m - 1)) {
                                BlockPos blockPos21 = blockPos16.offset(blockRotation.apply(Direction.EAST), 9);
                                blockPos21 = blockPos21.offset(blockRotation.apply(Direction.NORTH), 2);
                                list.add(
                                    new MansionPieces.MansionPiece(
                                        this.manager, "roof_inner_corner", blockPos21, blockRotation.apply(BlockRotation.CLOCKWISE_90)
                                    )
                                );
                            }
                        }

                        if (!MansionPieces.MansionGrid.isHouse(simpleGrid, n - 1, m)) {
                            BlockPos blockPos22 = blockPos16.offset(blockRotation.apply(Direction.EAST), 0);
                            blockPos22 = blockPos22.offset(blockRotation.apply(Direction.SOUTH), 0);
                            if (!MansionPieces.MansionGrid.isHouse(simpleGrid, n, m + 1)) {
                                BlockPos blockPos23 = blockPos22.offset(blockRotation.apply(Direction.SOUTH), 6);
                                list.add(
                                    new MansionPieces.MansionPiece(this.manager, "roof_corner", blockPos23, blockRotation.apply(BlockRotation.CLOCKWISE_90))
                                );
                            } else if (MansionPieces.MansionGrid.isHouse(simpleGrid, n - 1, m + 1)) {
                                BlockPos blockPos24 = blockPos22.offset(blockRotation.apply(Direction.SOUTH), 8);
                                blockPos24 = blockPos24.offset(blockRotation.apply(Direction.WEST), 3);
                                list.add(
                                    new MansionPieces.MansionPiece(
                                        this.manager, "roof_inner_corner", blockPos24, blockRotation.apply(BlockRotation.COUNTERCLOCKWISE_90)
                                    )
                                );
                            }

                            if (!MansionPieces.MansionGrid.isHouse(simpleGrid, n, m - 1)) {
                                BlockPos blockPos25 = blockPos22;
                                list.add(
                                    new MansionPieces.MansionPiece(this.manager, "roof_corner", blockPos25, blockRotation.apply(BlockRotation.CLOCKWISE_180))
                                );
                            } else if (MansionPieces.MansionGrid.isHouse(simpleGrid, n - 1, m - 1)) {
                                BlockPos blockPos26 = blockPos22.offset(blockRotation.apply(Direction.SOUTH), 1);
                                list.add(
                                    new MansionPieces.MansionPiece(
                                        this.manager, "roof_inner_corner", blockPos26, blockRotation.apply(BlockRotation.CLOCKWISE_180)
                                    )
                                );
                            }
                        }
                    }
                }
            }
        }

        private void generateEntrance(List<MansionPieces.MansionPiece> list, MansionPieces.Placement placement) {
            Direction direction = placement.rotation.apply(Direction.WEST);
            list.add(new MansionPieces.MansionPiece(this.manager, "entrance", placement.mirror.offset(direction, 9), placement.rotation));
            placement.mirror = placement.mirror.offset(placement.rotation.apply(Direction.SOUTH), 16);
        }

        private void traverseWallPiece(List<MansionPieces.MansionPiece> list, MansionPieces.Placement placement) {
            list.add(
                new MansionPieces.MansionPiece(
                    this.manager, placement.wallType, placement.mirror.offset(placement.rotation.apply(Direction.EAST), 7), placement.rotation
                )
            );
            placement.mirror = placement.mirror.offset(placement.rotation.apply(Direction.SOUTH), 8);
        }

        private void traverseOuterTurn(List<MansionPieces.MansionPiece> list, MansionPieces.Placement placement) {
            placement.mirror = placement.mirror.offset(placement.rotation.apply(Direction.SOUTH), -1);
            list.add(new MansionPieces.MansionPiece(this.manager, "wall_corner", placement.mirror, placement.rotation));
            placement.mirror = placement.mirror.offset(placement.rotation.apply(Direction.SOUTH), -7);
            placement.mirror = placement.mirror.offset(placement.rotation.apply(Direction.WEST), -6);
            placement.rotation = placement.rotation.apply(BlockRotation.CLOCKWISE_90);
        }

        private void traverseInnerTurn(List<MansionPieces.MansionPiece> list, MansionPieces.Placement placement) {
            placement.mirror = placement.mirror.offset(placement.rotation.apply(Direction.SOUTH), 6);
            placement.mirror = placement.mirror.offset(placement.rotation.apply(Direction.EAST), 8);
            placement.rotation = placement.rotation.apply(BlockRotation.COUNTERCLOCKWISE_90);
        }

        private void generate1x1(
            List<MansionPieces.MansionPiece> list, BlockPos blockPos, BlockRotation blockRotation, Direction direction, MansionPieces.FloorRooms floorRooms
        ) {
            BlockRotation blockRotation2 = BlockRotation.NONE;
            String string = floorRooms.get1x1(this.random);
            if (direction != Direction.EAST) {
                if (direction == Direction.NORTH) {
                    blockRotation2 = blockRotation2.apply(BlockRotation.COUNTERCLOCKWISE_90);
                } else if (direction == Direction.WEST) {
                    blockRotation2 = blockRotation2.apply(BlockRotation.CLOCKWISE_180);
                } else if (direction == Direction.SOUTH) {
                    blockRotation2 = blockRotation2.apply(BlockRotation.CLOCKWISE_90);
                } else {
                    string = floorRooms.getSecret1x1(this.random);
                }
            }

            BlockPos blockPos2 = StructureTemplate.getZeroPositionWithTransform(new BlockPos(1, 0, 0), BlockMirror.NONE, blockRotation2, 7, 7);
            blockRotation2 = blockRotation2.apply(blockRotation);
            blockPos2 = blockPos2.rotate(blockRotation);
            BlockPos blockPos3 = blockPos.add(blockPos2.getX(), 0, blockPos2.getZ());
            list.add(new MansionPieces.MansionPiece(this.manager, string, blockPos3, blockRotation2));
        }

        private void generate1x2(
            List<MansionPieces.MansionPiece> list,
            BlockPos blockPos,
            BlockRotation blockRotation,
            Direction direction,
            Direction direction2,
            MansionPieces.FloorRooms floorRooms,
            boolean bl
        ) {
            if (direction2 == Direction.EAST && direction == Direction.SOUTH) {
                BlockPos blockPos2 = blockPos.offset(blockRotation.apply(Direction.EAST), 1);
                list.add(new MansionPieces.MansionPiece(this.manager, floorRooms.get1x2SideEntrance(this.random, bl), blockPos2, blockRotation));
            } else if (direction2 == Direction.EAST && direction == Direction.NORTH) {
                BlockPos blockPos3 = blockPos.offset(blockRotation.apply(Direction.EAST), 1);
                blockPos3 = blockPos3.offset(blockRotation.apply(Direction.SOUTH), 6);
                list.add(
                    new MansionPieces.MansionPiece(
                        this.manager, floorRooms.get1x2SideEntrance(this.random, bl), blockPos3, blockRotation, BlockMirror.LEFT_RIGHT
                    )
                );
            } else if (direction2 == Direction.WEST && direction == Direction.NORTH) {
                BlockPos blockPos4 = blockPos.offset(blockRotation.apply(Direction.EAST), 7);
                blockPos4 = blockPos4.offset(blockRotation.apply(Direction.SOUTH), 6);
                list.add(
                    new MansionPieces.MansionPiece(
                        this.manager, floorRooms.get1x2SideEntrance(this.random, bl), blockPos4, blockRotation.apply(BlockRotation.CLOCKWISE_180)
                    )
                );
            } else if (direction2 == Direction.WEST && direction == Direction.SOUTH) {
                BlockPos blockPos5 = blockPos.offset(blockRotation.apply(Direction.EAST), 7);
                list.add(
                    new MansionPieces.MansionPiece(
                        this.manager, floorRooms.get1x2SideEntrance(this.random, bl), blockPos5, blockRotation, BlockMirror.FRONT_BACK
                    )
                );
            } else if (direction2 == Direction.SOUTH && direction == Direction.EAST) {
                BlockPos blockPos6 = blockPos.offset(blockRotation.apply(Direction.EAST), 1);
                list.add(
                    new MansionPieces.MansionPiece(
                        this.manager,
                        floorRooms.get1x2SideEntrance(this.random, bl),
                        blockPos6,
                        blockRotation.apply(BlockRotation.CLOCKWISE_90),
                        BlockMirror.LEFT_RIGHT
                    )
                );
            } else if (direction2 == Direction.SOUTH && direction == Direction.WEST) {
                BlockPos blockPos7 = blockPos.offset(blockRotation.apply(Direction.EAST), 7);
                list.add(
                    new MansionPieces.MansionPiece(
                        this.manager, floorRooms.get1x2SideEntrance(this.random, bl), blockPos7, blockRotation.apply(BlockRotation.CLOCKWISE_90)
                    )
                );
            } else if (direction2 == Direction.NORTH && direction == Direction.WEST) {
                BlockPos blockPos8 = blockPos.offset(blockRotation.apply(Direction.EAST), 7);
                blockPos8 = blockPos8.offset(blockRotation.apply(Direction.SOUTH), 6);
                list.add(
                    new MansionPieces.MansionPiece(
                        this.manager,
                        floorRooms.get1x2SideEntrance(this.random, bl),
                        blockPos8,
                        blockRotation.apply(BlockRotation.CLOCKWISE_90),
                        BlockMirror.FRONT_BACK
                    )
                );
            } else if (direction2 == Direction.NORTH && direction == Direction.EAST) {
                BlockPos blockPos9 = blockPos.offset(blockRotation.apply(Direction.EAST), 1);
                blockPos9 = blockPos9.offset(blockRotation.apply(Direction.SOUTH), 6);
                list.add(
                    new MansionPieces.MansionPiece(
                        this.manager, floorRooms.get1x2SideEntrance(this.random, bl), blockPos9, blockRotation.apply(BlockRotation.COUNTERCLOCKWISE_90)
                    )
                );
            } else if (direction2 == Direction.SOUTH && direction == Direction.NORTH) {
                BlockPos blockPos10 = blockPos.offset(blockRotation.apply(Direction.EAST), 1);
                blockPos10 = blockPos10.offset(blockRotation.apply(Direction.NORTH), 8);
                list.add(new MansionPieces.MansionPiece(this.manager, floorRooms.get1x2FrontEntrance(this.random, bl), blockPos10, blockRotation));
            } else if (direction2 == Direction.NORTH && direction == Direction.SOUTH) {
                BlockPos blockPos11 = blockPos.offset(blockRotation.apply(Direction.EAST), 7);
                blockPos11 = blockPos11.offset(blockRotation.apply(Direction.SOUTH), 14);
                list.add(
                    new MansionPieces.MansionPiece(
                        this.manager, floorRooms.get1x2FrontEntrance(this.random, bl), blockPos11, blockRotation.apply(BlockRotation.CLOCKWISE_180)
                    )
                );
            } else if (direction2 == Direction.WEST && direction == Direction.EAST) {
                BlockPos blockPos12 = blockPos.offset(blockRotation.apply(Direction.EAST), 15);
                list.add(
                    new MansionPieces.MansionPiece(
                        this.manager, floorRooms.get1x2FrontEntrance(this.random, bl), blockPos12, blockRotation.apply(BlockRotation.CLOCKWISE_90)
                    )
                );
            } else if (direction2 == Direction.EAST && direction == Direction.WEST) {
                BlockPos blockPos13 = blockPos.offset(blockRotation.apply(Direction.WEST), 7);
                blockPos13 = blockPos13.offset(blockRotation.apply(Direction.SOUTH), 6);
                list.add(
                    new MansionPieces.MansionPiece(
                        this.manager, floorRooms.get1x2FrontEntrance(this.random, bl), blockPos13, blockRotation.apply(BlockRotation.COUNTERCLOCKWISE_90)
                    )
                );
            } else if (direction2 == Direction.UP && direction == Direction.EAST) {
                BlockPos blockPos14 = blockPos.offset(blockRotation.apply(Direction.EAST), 15);
                list.add(
                    new MansionPieces.MansionPiece(
                        this.manager, floorRooms.getSecret1x2(this.random), blockPos14, blockRotation.apply(BlockRotation.CLOCKWISE_90)
                    )
                );
            } else if (direction2 == Direction.UP && direction == Direction.SOUTH) {
                BlockPos blockPos15 = blockPos.offset(blockRotation.apply(Direction.EAST), 1);
                blockPos15 = blockPos15.offset(blockRotation.apply(Direction.NORTH), 0);
                list.add(new MansionPieces.MansionPiece(this.manager, floorRooms.getSecret1x2(this.random), blockPos15, blockRotation));
            }
        }

        private void generate2x2(
            List<MansionPieces.MansionPiece> list,
            BlockPos blockPos,
            BlockRotation blockRotation,
            Direction direction,
            Direction direction2,
            MansionPieces.FloorRooms floorRooms
        ) {
            int i = 0;
            int j = 0;
            BlockRotation blockRotation2 = blockRotation;
            BlockMirror blockMirror = BlockMirror.NONE;
            if (direction2 == Direction.EAST && direction == Direction.SOUTH) {
                i = -7;
            } else if (direction2 == Direction.EAST && direction == Direction.NORTH) {
                i = -7;
                j = 6;
                blockMirror = BlockMirror.LEFT_RIGHT;
            } else if (direction2 == Direction.NORTH && direction == Direction.EAST) {
                i = 1;
                j = 14;
                blockRotation2 = blockRotation.apply(BlockRotation.COUNTERCLOCKWISE_90);
            } else if (direction2 == Direction.NORTH && direction == Direction.WEST) {
                i = 7;
                j = 14;
                blockRotation2 = blockRotation.apply(BlockRotation.COUNTERCLOCKWISE_90);
                blockMirror = BlockMirror.LEFT_RIGHT;
            } else if (direction2 == Direction.SOUTH && direction == Direction.WEST) {
                i = 7;
                j = -8;
                blockRotation2 = blockRotation.apply(BlockRotation.CLOCKWISE_90);
            } else if (direction2 == Direction.SOUTH && direction == Direction.EAST) {
                i = 1;
                j = -8;
                blockRotation2 = blockRotation.apply(BlockRotation.CLOCKWISE_90);
                blockMirror = BlockMirror.LEFT_RIGHT;
            } else if (direction2 == Direction.WEST && direction == Direction.NORTH) {
                i = 15;
                j = 6;
                blockRotation2 = blockRotation.apply(BlockRotation.CLOCKWISE_180);
            } else if (direction2 == Direction.WEST && direction == Direction.SOUTH) {
                i = 15;
                blockMirror = BlockMirror.FRONT_BACK;
            }

            BlockPos blockPos2 = blockPos.offset(blockRotation.apply(Direction.EAST), i);
            blockPos2 = blockPos2.offset(blockRotation.apply(Direction.SOUTH), j);
            list.add(new MansionPieces.MansionPiece(this.manager, floorRooms.get2x2(this.random), blockPos2, blockRotation2, blockMirror));
        }

        private void generateSecret2x2(
            List<MansionPieces.MansionPiece> list, BlockPos blockPos, BlockRotation blockRotation, MansionPieces.FloorRooms floorRooms
        ) {
            BlockPos blockPos2 = blockPos.offset(blockRotation.apply(Direction.EAST), 1);
            list.add(new MansionPieces.MansionPiece(this.manager, floorRooms.getSecret2x2(this.random), blockPos2, blockRotation, BlockMirror.NONE));
        }
    }

    static class Placement {
        public BlockRotation rotation;
        public BlockPos mirror;
        public String wallType;

        private Placement() {
        }
    }

    static class SecondFloorRooms extends MansionPieces.FloorRooms {
        private SecondFloorRooms() {
        }

        @Override
        public String get1x1(Random random) {
            return "1x1_b" + (random.nextInt(4) + 1);
        }

        @Override
        public String getSecret1x1(Random random) {
            return "1x1_as" + (random.nextInt(4) + 1);
        }

        @Override
        public String get1x2SideEntrance(Random random, boolean bl) {
            return bl ? "1x2_c_stairs" : "1x2_c" + (random.nextInt(4) + 1);
        }

        @Override
        public String get1x2FrontEntrance(Random random, boolean bl) {
            return bl ? "1x2_d_stairs" : "1x2_d" + (random.nextInt(5) + 1);
        }

        @Override
        public String getSecret1x2(Random random) {
            return "1x2_se" + (random.nextInt(1) + 1);
        }

        @Override
        public String get2x2(Random random) {
            return "2x2_b" + (random.nextInt(5) + 1);
        }

        @Override
        public String getSecret2x2(Random random) {
            return "2x2_s1";
        }
    }

    static class SimpleGrid {
        private final int[][] grid;
        private final int width;
        private final int height;
        private final int outsideValue;

        public SimpleGrid(int i, int j, int k) {
            this.width = i;
            this.height = j;
            this.outsideValue = k;
            this.grid = new int[i][j];
        }

        public void set(int i, int j, int k) {
            if (i >= 0 && i < this.width && j >= 0 && j < this.height) {
                this.grid[i][j] = k;
            }
        }

        public void set(int i, int j, int k, int l, int m) {
            for (int n = j; n <= l; n++) {
                for (int o = i; o <= k; o++) {
                    this.set(o, n, m);
                }
            }
        }

        public int get(int i, int j) {
            return i >= 0 && i < this.width && j >= 0 && j < this.height ? this.grid[i][j] : this.outsideValue;
        }

        public void replace(int i, int j, int k, int l) {
            if (this.get(i, j) == k) {
                this.set(i, j, l);
            }
        }

        public boolean neighbors(int i, int j, int k) {
            return this.get(i - 1, j) == k || this.get(i + 1, j) == k || this.get(i, j + 1) == k || this.get(i, j - 1) == k;
        }
    }

    static class ThirdFloorRooms extends MansionPieces.SecondFloorRooms {
        private ThirdFloorRooms() {
        }
    }
}

