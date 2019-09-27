package net.minecraft.structure;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnType;
import net.minecraft.entity.mob.IllagerEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.structure.processor.BlockIgnoreStructureProcessor;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.Pair;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IWorld;
import net.minecraft.world.loot.LootTables;

public class WoodlandMansionGenerator {
    public static void addPieces(
        StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, List<WoodlandMansionGenerator.Piece> list, Random random
    ) {
        WoodlandMansionGenerator.class_3474 lvt5 = new WoodlandMansionGenerator.class_3474(random);
        WoodlandMansionGenerator.LayoutGenerator layoutGenerator = new WoodlandMansionGenerator.LayoutGenerator(structureManager, random);
        layoutGenerator.generate(blockPos, blockRotation, list, lvt5);
    }

    static class FirstFloorRoomPool extends WoodlandMansionGenerator.RoomPool {
        private FirstFloorRoomPool() {
        }

        @Override
        public String getSmallRoom(Random random) {
            return "1x1_a" + (random.nextInt(5) + 1);
        }

        @Override
        public String getSmallSecretRoom(Random random) {
            return "1x1_as" + (random.nextInt(4) + 1);
        }

        @Override
        public String getMediumFunctionalRoom(Random random, boolean bl) {
            return "1x2_a" + (random.nextInt(9) + 1);
        }

        @Override
        public String getMediumGenericRoom(Random random, boolean bl) {
            return "1x2_b" + (random.nextInt(5) + 1);
        }

        @Override
        public String getMediumSecretRoom(Random random) {
            return "1x2_s" + (random.nextInt(2) + 1);
        }

        @Override
        public String getBigRoom(Random random) {
            return "2x2_a" + (random.nextInt(4) + 1);
        }

        @Override
        public String getBigSecretRoom(Random random) {
            return "2x2_s1";
        }
    }

    static class GenerationPiece {
        public BlockRotation rotation;
        public BlockPos position;
        public String template;

        private GenerationPiece() {
        }
    }

    static class LayoutGenerator {
        private final StructureManager manager;
        private final Random random;
        private int field_15446;
        private int field_15445;

        public LayoutGenerator(StructureManager structureManager, Random random) {
            this.manager = structureManager;
            this.random = random;
        }

        public void generate(
            BlockPos blockPos, BlockRotation blockRotation, List<WoodlandMansionGenerator.Piece> list, WoodlandMansionGenerator.class_3474 lvt4
        ) {
            WoodlandMansionGenerator.GenerationPiece generationPiece = new WoodlandMansionGenerator.GenerationPiece();
            generationPiece.position = blockPos;
            generationPiece.rotation = blockRotation;
            generationPiece.template = "wall_flat";
            WoodlandMansionGenerator.GenerationPiece generationPiece2 = new WoodlandMansionGenerator.GenerationPiece();
            this.addEntrance(list, generationPiece);
            generationPiece2.position = generationPiece.position.up(8);
            generationPiece2.rotation = generationPiece.rotation;
            generationPiece2.template = "wall_window";
            if (!list.isEmpty()) {
            }

            WoodlandMansionGenerator.class_3478 lvt7 = lvt4.field_15440;
            WoodlandMansionGenerator.class_3478 lvt8 = lvt4.field_15439;
            this.field_15446 = lvt4.field_15442 + 1;
            this.field_15445 = lvt4.field_15441 + 1;
            int i = lvt4.field_15442 + 1;
            int j = lvt4.field_15441;
            this.addRoof(list, generationPiece, lvt7, Direction.SOUTH, this.field_15446, this.field_15445, i, j);
            this.addRoof(list, generationPiece2, lvt7, Direction.SOUTH, this.field_15446, this.field_15445, i, j);
            WoodlandMansionGenerator.GenerationPiece generationPiece3 = new WoodlandMansionGenerator.GenerationPiece();
            generationPiece3.position = generationPiece.position.up(19);
            generationPiece3.rotation = generationPiece.rotation;
            generationPiece3.template = "wall_window";
            boolean bl = false;

            for (int k = 0; k < lvt8.field_15453 && !bl; k++) {
                for (int l = lvt8.field_15454 - 1; l >= 0 && !bl; l--) {
                    if (WoodlandMansionGenerator.class_3474.method_15047(lvt8, l, k)) {
                        generationPiece3.position = generationPiece3.position
                            .method_10079(blockRotation.rotate(Direction.SOUTH), 8 + (k - this.field_15445) * 8);
                        generationPiece3.position = generationPiece3.position.method_10079(blockRotation.rotate(Direction.EAST), (l - this.field_15446) * 8);
                        this.method_15052(list, generationPiece3);
                        this.addRoof(list, generationPiece3, lvt8, Direction.SOUTH, l, k, l, k);
                        bl = true;
                    }
                }
            }

            this.method_15055(list, blockPos.up(16), blockRotation, lvt7, lvt8);
            this.method_15055(list, blockPos.up(27), blockRotation, lvt8, null);
            if (!list.isEmpty()) {
            }

            WoodlandMansionGenerator.RoomPool[] roomPools = new WoodlandMansionGenerator.RoomPool[]{
                new WoodlandMansionGenerator.FirstFloorRoomPool(),
                new WoodlandMansionGenerator.SecondFloorRoomPool(),
                new WoodlandMansionGenerator.ThirdFloorRoomPool()
            };

            for (int m = 0; m < 3; m++) {
                BlockPos blockPos2 = blockPos.up(8 * m + (m == 2 ? 3 : 0));
                WoodlandMansionGenerator.class_3478 lvt16 = lvt4.field_15443[m];
                WoodlandMansionGenerator.class_3478 lvt17 = m == 2 ? lvt8 : lvt7;
                String string = m == 0 ? "carpet_south_1" : "carpet_south_2";
                String string2 = m == 0 ? "carpet_west_1" : "carpet_west_2";

                for (int n = 0; n < lvt17.field_15453; n++) {
                    for (int o = 0; o < lvt17.field_15454; o++) {
                        if (lvt17.method_15066(o, n) == 1) {
                            BlockPos blockPos3 = blockPos2.method_10079(blockRotation.rotate(Direction.SOUTH), 8 + (n - this.field_15445) * 8);
                            blockPos3 = blockPos3.method_10079(blockRotation.rotate(Direction.EAST), (o - this.field_15446) * 8);
                            list.add(new WoodlandMansionGenerator.Piece(this.manager, "corridor_floor", blockPos3, blockRotation));
                            if (lvt17.method_15066(o, n - 1) == 1 || (lvt16.method_15066(o, n - 1) & 8388608) == 8388608) {
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager, "carpet_north", blockPos3.method_10079(blockRotation.rotate(Direction.EAST), 1).up(), blockRotation
                                    )
                                );
                            }

                            if (lvt17.method_15066(o + 1, n) == 1 || (lvt16.method_15066(o + 1, n) & 8388608) == 8388608) {
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager,
                                        "carpet_east",
                                        blockPos3.method_10079(blockRotation.rotate(Direction.SOUTH), 1)
                                            .method_10079(blockRotation.rotate(Direction.EAST), 5)
                                            .up(),
                                        blockRotation
                                    )
                                );
                            }

                            if (lvt17.method_15066(o, n + 1) == 1 || (lvt16.method_15066(o, n + 1) & 8388608) == 8388608) {
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager,
                                        string,
                                        blockPos3.method_10079(blockRotation.rotate(Direction.SOUTH), 5).method_10079(blockRotation.rotate(Direction.WEST), 1),
                                        blockRotation
                                    )
                                );
                            }

                            if (lvt17.method_15066(o - 1, n) == 1 || (lvt16.method_15066(o - 1, n) & 8388608) == 8388608) {
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager,
                                        string2,
                                        blockPos3.method_10079(blockRotation.rotate(Direction.WEST), 1).method_10079(blockRotation.rotate(Direction.NORTH), 1),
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

                for (int p = 0; p < lvt17.field_15453; p++) {
                    for (int q = 0; q < lvt17.field_15454; q++) {
                        boolean bl2 = m == 2 && lvt17.method_15066(q, p) == 3;
                        if (lvt17.method_15066(q, p) == 2 || bl2) {
                            int r = lvt16.method_15066(q, p);
                            int s = r & 983040;
                            int t = r & 65535;
                            bl2 = bl2 && (r & 8388608) == 8388608;
                            list2.clear();
                            if ((r & 2097152) == 2097152) {
                                for (Direction direction : Direction.Type.HORIZONTAL) {
                                    if (lvt17.method_15066(q + direction.getOffsetX(), p + direction.getOffsetZ()) == 1) {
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

                            BlockPos blockPos4 = blockPos2.method_10079(blockRotation.rotate(Direction.SOUTH), 8 + (p - this.field_15445) * 8);
                            blockPos4 = blockPos4.method_10079(blockRotation.rotate(Direction.EAST), -1 + (q - this.field_15446) * 8);
                            if (WoodlandMansionGenerator.class_3474.method_15047(lvt17, q - 1, p) && !lvt4.method_15039(lvt17, q - 1, p, m, t)) {
                                list.add(
                                    new WoodlandMansionGenerator.Piece(this.manager, direction2 == Direction.WEST ? string4 : string3, blockPos4, blockRotation)
                                );
                            }

                            if (lvt17.method_15066(q + 1, p) == 1 && !bl2) {
                                BlockPos blockPos5 = blockPos4.method_10079(blockRotation.rotate(Direction.EAST), 8);
                                list.add(
                                    new WoodlandMansionGenerator.Piece(this.manager, direction2 == Direction.EAST ? string4 : string3, blockPos5, blockRotation)
                                );
                            }

                            if (WoodlandMansionGenerator.class_3474.method_15047(lvt17, q, p + 1) && !lvt4.method_15039(lvt17, q, p + 1, m, t)) {
                                BlockPos blockPos6 = blockPos4.method_10079(blockRotation.rotate(Direction.SOUTH), 7);
                                blockPos6 = blockPos6.method_10079(blockRotation.rotate(Direction.EAST), 7);
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager,
                                        direction2 == Direction.SOUTH ? string4 : string3,
                                        blockPos6,
                                        blockRotation.rotate(BlockRotation.CLOCKWISE_90)
                                    )
                                );
                            }

                            if (lvt17.method_15066(q, p - 1) == 1 && !bl2) {
                                BlockPos blockPos7 = blockPos4.method_10079(blockRotation.rotate(Direction.NORTH), 1);
                                blockPos7 = blockPos7.method_10079(blockRotation.rotate(Direction.EAST), 7);
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager,
                                        direction2 == Direction.NORTH ? string4 : string3,
                                        blockPos7,
                                        blockRotation.rotate(BlockRotation.CLOCKWISE_90)
                                    )
                                );
                            }

                            if (s == 65536) {
                                this.addSmallRoom(list, blockPos4, blockRotation, direction2, roomPools[m]);
                            } else if (s == 131072 && direction2 != null) {
                                Direction direction3 = lvt4.method_15040(lvt17, q, p, m, t);
                                boolean bl3 = (r & 4194304) == 4194304;
                                this.addMediumRoom(list, blockPos4, blockRotation, direction3, direction2, roomPools[m], bl3);
                            } else if (s == 262144 && direction2 != null && direction2 != Direction.UP) {
                                Direction direction4 = direction2.rotateYClockwise();
                                if (!lvt4.method_15039(lvt17, q + direction4.getOffsetX(), p + direction4.getOffsetZ(), m, t)) {
                                    direction4 = direction4.getOpposite();
                                }

                                this.addBigRoom(list, blockPos4, blockRotation, direction4, direction2, roomPools[m]);
                            } else if (s == 262144 && direction2 == Direction.UP) {
                                this.addBigSecretRoom(list, blockPos4, blockRotation, roomPools[m]);
                            }
                        }
                    }
                }
            }
        }

        private void addRoof(
            List<WoodlandMansionGenerator.Piece> list,
            WoodlandMansionGenerator.GenerationPiece generationPiece,
            WoodlandMansionGenerator.class_3478 lvt3,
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
                if (!WoodlandMansionGenerator.class_3474.method_15047(lvt3, m + direction.getOffsetX(), n + direction.getOffsetZ())) {
                    this.method_15058(list, generationPiece);
                    direction = direction.rotateYClockwise();
                    if (m != k || n != l || direction2 != direction) {
                        this.method_15052(list, generationPiece);
                    }
                } else if (WoodlandMansionGenerator.class_3474.method_15047(lvt3, m + direction.getOffsetX(), n + direction.getOffsetZ())
                    && WoodlandMansionGenerator.class_3474.method_15047(
                        lvt3,
                        m + direction.getOffsetX() + direction.rotateYCounterclockwise().getOffsetX(),
                        n + direction.getOffsetZ() + direction.rotateYCounterclockwise().getOffsetZ()
                    )) {
                    this.method_15060(list, generationPiece);
                    m += direction.getOffsetX();
                    n += direction.getOffsetZ();
                    direction = direction.rotateYCounterclockwise();
                } else {
                    m += direction.getOffsetX();
                    n += direction.getOffsetZ();
                    if (m != k || n != l || direction2 != direction) {
                        this.method_15052(list, generationPiece);
                    }
                }
            } while (m != k || n != l || direction2 != direction);
        }

        private void method_15055(
            List<WoodlandMansionGenerator.Piece> list,
            BlockPos blockPos,
            BlockRotation blockRotation,
            WoodlandMansionGenerator.class_3478 lvt4,
            @Nullable WoodlandMansionGenerator.class_3478 lvt5
        ) {
            for (int i = 0; i < lvt4.field_15453; i++) {
                for (int j = 0; j < lvt4.field_15454; j++) {
                    BlockPos blockPos2 = blockPos;
                    blockPos2 = blockPos2.method_10079(blockRotation.rotate(Direction.SOUTH), 8 + (i - this.field_15445) * 8);
                    blockPos2 = blockPos2.method_10079(blockRotation.rotate(Direction.EAST), (j - this.field_15446) * 8);
                    boolean bl = lvt5 != null && WoodlandMansionGenerator.class_3474.method_15047(lvt5, j, i);
                    if (WoodlandMansionGenerator.class_3474.method_15047(lvt4, j, i) && !bl) {
                        list.add(new WoodlandMansionGenerator.Piece(this.manager, "roof", blockPos2.up(3), blockRotation));
                        if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, j + 1, i)) {
                            BlockPos blockPos3 = blockPos2.method_10079(blockRotation.rotate(Direction.EAST), 6);
                            list.add(new WoodlandMansionGenerator.Piece(this.manager, "roof_front", blockPos3, blockRotation));
                        }

                        if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, j - 1, i)) {
                            BlockPos blockPos4 = blockPos2.method_10079(blockRotation.rotate(Direction.EAST), 0);
                            blockPos4 = blockPos4.method_10079(blockRotation.rotate(Direction.SOUTH), 7);
                            list.add(
                                new WoodlandMansionGenerator.Piece(this.manager, "roof_front", blockPos4, blockRotation.rotate(BlockRotation.CLOCKWISE_180))
                            );
                        }

                        if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, j, i - 1)) {
                            BlockPos blockPos5 = blockPos2.method_10079(blockRotation.rotate(Direction.WEST), 1);
                            list.add(
                                new WoodlandMansionGenerator.Piece(
                                    this.manager, "roof_front", blockPos5, blockRotation.rotate(BlockRotation.COUNTERCLOCKWISE_90)
                                )
                            );
                        }

                        if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, j, i + 1)) {
                            BlockPos blockPos6 = blockPos2.method_10079(blockRotation.rotate(Direction.EAST), 6);
                            blockPos6 = blockPos6.method_10079(blockRotation.rotate(Direction.SOUTH), 6);
                            list.add(
                                new WoodlandMansionGenerator.Piece(this.manager, "roof_front", blockPos6, blockRotation.rotate(BlockRotation.CLOCKWISE_90))
                            );
                        }
                    }
                }
            }

            if (lvt5 != null) {
                for (int k = 0; k < lvt4.field_15453; k++) {
                    for (int l = 0; l < lvt4.field_15454; l++) {
                        BlockPos blockPos7 = blockPos;
                        blockPos7 = blockPos7.method_10079(blockRotation.rotate(Direction.SOUTH), 8 + (k - this.field_15445) * 8);
                        blockPos7 = blockPos7.method_10079(blockRotation.rotate(Direction.EAST), (l - this.field_15446) * 8);
                        boolean bl2 = WoodlandMansionGenerator.class_3474.method_15047(lvt5, l, k);
                        if (WoodlandMansionGenerator.class_3474.method_15047(lvt4, l, k) && bl2) {
                            if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, l + 1, k)) {
                                BlockPos blockPos8 = blockPos7.method_10079(blockRotation.rotate(Direction.EAST), 7);
                                list.add(new WoodlandMansionGenerator.Piece(this.manager, "small_wall", blockPos8, blockRotation));
                            }

                            if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, l - 1, k)) {
                                BlockPos blockPos9 = blockPos7.method_10079(blockRotation.rotate(Direction.WEST), 1);
                                blockPos9 = blockPos9.method_10079(blockRotation.rotate(Direction.SOUTH), 6);
                                list.add(
                                    new WoodlandMansionGenerator.Piece(this.manager, "small_wall", blockPos9, blockRotation.rotate(BlockRotation.CLOCKWISE_180))
                                );
                            }

                            if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, l, k - 1)) {
                                BlockPos blockPos10 = blockPos7.method_10079(blockRotation.rotate(Direction.WEST), 0);
                                blockPos10 = blockPos10.method_10079(blockRotation.rotate(Direction.NORTH), 1);
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager, "small_wall", blockPos10, blockRotation.rotate(BlockRotation.COUNTERCLOCKWISE_90)
                                    )
                                );
                            }

                            if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, l, k + 1)) {
                                BlockPos blockPos11 = blockPos7.method_10079(blockRotation.rotate(Direction.EAST), 6);
                                blockPos11 = blockPos11.method_10079(blockRotation.rotate(Direction.SOUTH), 7);
                                list.add(
                                    new WoodlandMansionGenerator.Piece(this.manager, "small_wall", blockPos11, blockRotation.rotate(BlockRotation.CLOCKWISE_90))
                                );
                            }

                            if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, l + 1, k)) {
                                if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, l, k - 1)) {
                                    BlockPos blockPos12 = blockPos7.method_10079(blockRotation.rotate(Direction.EAST), 7);
                                    blockPos12 = blockPos12.method_10079(blockRotation.rotate(Direction.NORTH), 2);
                                    list.add(new WoodlandMansionGenerator.Piece(this.manager, "small_wall_corner", blockPos12, blockRotation));
                                }

                                if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, l, k + 1)) {
                                    BlockPos blockPos13 = blockPos7.method_10079(blockRotation.rotate(Direction.EAST), 8);
                                    blockPos13 = blockPos13.method_10079(blockRotation.rotate(Direction.SOUTH), 7);
                                    list.add(
                                        new WoodlandMansionGenerator.Piece(
                                            this.manager, "small_wall_corner", blockPos13, blockRotation.rotate(BlockRotation.CLOCKWISE_90)
                                        )
                                    );
                                }
                            }

                            if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, l - 1, k)) {
                                if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, l, k - 1)) {
                                    BlockPos blockPos14 = blockPos7.method_10079(blockRotation.rotate(Direction.WEST), 2);
                                    blockPos14 = blockPos14.method_10079(blockRotation.rotate(Direction.NORTH), 1);
                                    list.add(
                                        new WoodlandMansionGenerator.Piece(
                                            this.manager, "small_wall_corner", blockPos14, blockRotation.rotate(BlockRotation.COUNTERCLOCKWISE_90)
                                        )
                                    );
                                }

                                if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, l, k + 1)) {
                                    BlockPos blockPos15 = blockPos7.method_10079(blockRotation.rotate(Direction.WEST), 1);
                                    blockPos15 = blockPos15.method_10079(blockRotation.rotate(Direction.SOUTH), 8);
                                    list.add(
                                        new WoodlandMansionGenerator.Piece(
                                            this.manager, "small_wall_corner", blockPos15, blockRotation.rotate(BlockRotation.CLOCKWISE_180)
                                        )
                                    );
                                }
                            }
                        }
                    }
                }
            }

            for (int m = 0; m < lvt4.field_15453; m++) {
                for (int n = 0; n < lvt4.field_15454; n++) {
                    BlockPos blockPos16 = blockPos;
                    blockPos16 = blockPos16.method_10079(blockRotation.rotate(Direction.SOUTH), 8 + (m - this.field_15445) * 8);
                    blockPos16 = blockPos16.method_10079(blockRotation.rotate(Direction.EAST), (n - this.field_15446) * 8);
                    boolean bl3 = lvt5 != null && WoodlandMansionGenerator.class_3474.method_15047(lvt5, n, m);
                    if (WoodlandMansionGenerator.class_3474.method_15047(lvt4, n, m) && !bl3) {
                        if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, n + 1, m)) {
                            BlockPos blockPos17 = blockPos16.method_10079(blockRotation.rotate(Direction.EAST), 6);
                            if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, n, m + 1)) {
                                BlockPos blockPos18 = blockPos17.method_10079(blockRotation.rotate(Direction.SOUTH), 6);
                                list.add(new WoodlandMansionGenerator.Piece(this.manager, "roof_corner", blockPos18, blockRotation));
                            } else if (WoodlandMansionGenerator.class_3474.method_15047(lvt4, n + 1, m + 1)) {
                                BlockPos blockPos19 = blockPos17.method_10079(blockRotation.rotate(Direction.SOUTH), 5);
                                list.add(new WoodlandMansionGenerator.Piece(this.manager, "roof_inner_corner", blockPos19, blockRotation));
                            }

                            if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, n, m - 1)) {
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager, "roof_corner", blockPos17, blockRotation.rotate(BlockRotation.COUNTERCLOCKWISE_90)
                                    )
                                );
                            } else if (WoodlandMansionGenerator.class_3474.method_15047(lvt4, n + 1, m - 1)) {
                                BlockPos blockPos20 = blockPos16.method_10079(blockRotation.rotate(Direction.EAST), 9);
                                blockPos20 = blockPos20.method_10079(blockRotation.rotate(Direction.NORTH), 2);
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager, "roof_inner_corner", blockPos20, blockRotation.rotate(BlockRotation.CLOCKWISE_90)
                                    )
                                );
                            }
                        }

                        if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, n - 1, m)) {
                            BlockPos blockPos21 = blockPos16.method_10079(blockRotation.rotate(Direction.EAST), 0);
                            blockPos21 = blockPos21.method_10079(blockRotation.rotate(Direction.SOUTH), 0);
                            if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, n, m + 1)) {
                                BlockPos blockPos22 = blockPos21.method_10079(blockRotation.rotate(Direction.SOUTH), 6);
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager, "roof_corner", blockPos22, blockRotation.rotate(BlockRotation.CLOCKWISE_90)
                                    )
                                );
                            } else if (WoodlandMansionGenerator.class_3474.method_15047(lvt4, n - 1, m + 1)) {
                                BlockPos blockPos23 = blockPos21.method_10079(blockRotation.rotate(Direction.SOUTH), 8);
                                blockPos23 = blockPos23.method_10079(blockRotation.rotate(Direction.WEST), 3);
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager, "roof_inner_corner", blockPos23, blockRotation.rotate(BlockRotation.COUNTERCLOCKWISE_90)
                                    )
                                );
                            }

                            if (!WoodlandMansionGenerator.class_3474.method_15047(lvt4, n, m - 1)) {
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager, "roof_corner", blockPos21, blockRotation.rotate(BlockRotation.CLOCKWISE_180)
                                    )
                                );
                            } else if (WoodlandMansionGenerator.class_3474.method_15047(lvt4, n - 1, m - 1)) {
                                BlockPos blockPos24 = blockPos21.method_10079(blockRotation.rotate(Direction.SOUTH), 1);
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager, "roof_inner_corner", blockPos24, blockRotation.rotate(BlockRotation.CLOCKWISE_180)
                                    )
                                );
                            }
                        }
                    }
                }
            }
        }

        private void addEntrance(List<WoodlandMansionGenerator.Piece> list, WoodlandMansionGenerator.GenerationPiece generationPiece) {
            Direction direction = generationPiece.rotation.rotate(Direction.WEST);
            list.add(
                new WoodlandMansionGenerator.Piece(this.manager, "entrance", generationPiece.position.method_10079(direction, 9), generationPiece.rotation)
            );
            generationPiece.position = generationPiece.position.method_10079(generationPiece.rotation.rotate(Direction.SOUTH), 16);
        }

        private void method_15052(List<WoodlandMansionGenerator.Piece> list, WoodlandMansionGenerator.GenerationPiece generationPiece) {
            list.add(
                new WoodlandMansionGenerator.Piece(
                    this.manager,
                    generationPiece.template,
                    generationPiece.position.method_10079(generationPiece.rotation.rotate(Direction.EAST), 7),
                    generationPiece.rotation
                )
            );
            generationPiece.position = generationPiece.position.method_10079(generationPiece.rotation.rotate(Direction.SOUTH), 8);
        }

        private void method_15058(List<WoodlandMansionGenerator.Piece> list, WoodlandMansionGenerator.GenerationPiece generationPiece) {
            generationPiece.position = generationPiece.position.method_10079(generationPiece.rotation.rotate(Direction.SOUTH), -1);
            list.add(new WoodlandMansionGenerator.Piece(this.manager, "wall_corner", generationPiece.position, generationPiece.rotation));
            generationPiece.position = generationPiece.position.method_10079(generationPiece.rotation.rotate(Direction.SOUTH), -7);
            generationPiece.position = generationPiece.position.method_10079(generationPiece.rotation.rotate(Direction.WEST), -6);
            generationPiece.rotation = generationPiece.rotation.rotate(BlockRotation.CLOCKWISE_90);
        }

        private void method_15060(List<WoodlandMansionGenerator.Piece> list, WoodlandMansionGenerator.GenerationPiece generationPiece) {
            generationPiece.position = generationPiece.position.method_10079(generationPiece.rotation.rotate(Direction.SOUTH), 6);
            generationPiece.position = generationPiece.position.method_10079(generationPiece.rotation.rotate(Direction.EAST), 8);
            generationPiece.rotation = generationPiece.rotation.rotate(BlockRotation.COUNTERCLOCKWISE_90);
        }

        private void addSmallRoom(
            List<WoodlandMansionGenerator.Piece> list,
            BlockPos blockPos,
            BlockRotation blockRotation,
            Direction direction,
            WoodlandMansionGenerator.RoomPool roomPool
        ) {
            BlockRotation blockRotation2 = BlockRotation.NONE;
            String string = roomPool.getSmallRoom(this.random);
            if (direction != Direction.EAST) {
                if (direction == Direction.NORTH) {
                    blockRotation2 = blockRotation2.rotate(BlockRotation.COUNTERCLOCKWISE_90);
                } else if (direction == Direction.WEST) {
                    blockRotation2 = blockRotation2.rotate(BlockRotation.CLOCKWISE_180);
                } else if (direction == Direction.SOUTH) {
                    blockRotation2 = blockRotation2.rotate(BlockRotation.CLOCKWISE_90);
                } else {
                    string = roomPool.getSmallSecretRoom(this.random);
                }
            }

            BlockPos blockPos2 = Structure.method_15162(new BlockPos(1, 0, 0), BlockMirror.NONE, blockRotation2, 7, 7);
            blockRotation2 = blockRotation2.rotate(blockRotation);
            blockPos2 = blockPos2.rotate(blockRotation);
            BlockPos blockPos3 = blockPos.add(blockPos2.getX(), 0, blockPos2.getZ());
            list.add(new WoodlandMansionGenerator.Piece(this.manager, string, blockPos3, blockRotation2));
        }

        private void addMediumRoom(
            List<WoodlandMansionGenerator.Piece> list,
            BlockPos blockPos,
            BlockRotation blockRotation,
            Direction direction,
            Direction direction2,
            WoodlandMansionGenerator.RoomPool roomPool,
            boolean bl
        ) {
            if (direction2 == Direction.EAST && direction == Direction.SOUTH) {
                BlockPos blockPos2 = blockPos.method_10079(blockRotation.rotate(Direction.EAST), 1);
                list.add(new WoodlandMansionGenerator.Piece(this.manager, roomPool.getMediumFunctionalRoom(this.random, bl), blockPos2, blockRotation));
            } else if (direction2 == Direction.EAST && direction == Direction.NORTH) {
                BlockPos blockPos3 = blockPos.method_10079(blockRotation.rotate(Direction.EAST), 1);
                blockPos3 = blockPos3.method_10079(blockRotation.rotate(Direction.SOUTH), 6);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager, roomPool.getMediumFunctionalRoom(this.random, bl), blockPos3, blockRotation, BlockMirror.LEFT_RIGHT
                    )
                );
            } else if (direction2 == Direction.WEST && direction == Direction.NORTH) {
                BlockPos blockPos4 = blockPos.method_10079(blockRotation.rotate(Direction.EAST), 7);
                blockPos4 = blockPos4.method_10079(blockRotation.rotate(Direction.SOUTH), 6);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager, roomPool.getMediumFunctionalRoom(this.random, bl), blockPos4, blockRotation.rotate(BlockRotation.CLOCKWISE_180)
                    )
                );
            } else if (direction2 == Direction.WEST && direction == Direction.SOUTH) {
                BlockPos blockPos5 = blockPos.method_10079(blockRotation.rotate(Direction.EAST), 7);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager, roomPool.getMediumFunctionalRoom(this.random, bl), blockPos5, blockRotation, BlockMirror.FRONT_BACK
                    )
                );
            } else if (direction2 == Direction.SOUTH && direction == Direction.EAST) {
                BlockPos blockPos6 = blockPos.method_10079(blockRotation.rotate(Direction.EAST), 1);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager,
                        roomPool.getMediumFunctionalRoom(this.random, bl),
                        blockPos6,
                        blockRotation.rotate(BlockRotation.CLOCKWISE_90),
                        BlockMirror.LEFT_RIGHT
                    )
                );
            } else if (direction2 == Direction.SOUTH && direction == Direction.WEST) {
                BlockPos blockPos7 = blockPos.method_10079(blockRotation.rotate(Direction.EAST), 7);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager, roomPool.getMediumFunctionalRoom(this.random, bl), blockPos7, blockRotation.rotate(BlockRotation.CLOCKWISE_90)
                    )
                );
            } else if (direction2 == Direction.NORTH && direction == Direction.WEST) {
                BlockPos blockPos8 = blockPos.method_10079(blockRotation.rotate(Direction.EAST), 7);
                blockPos8 = blockPos8.method_10079(blockRotation.rotate(Direction.SOUTH), 6);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager,
                        roomPool.getMediumFunctionalRoom(this.random, bl),
                        blockPos8,
                        blockRotation.rotate(BlockRotation.CLOCKWISE_90),
                        BlockMirror.FRONT_BACK
                    )
                );
            } else if (direction2 == Direction.NORTH && direction == Direction.EAST) {
                BlockPos blockPos9 = blockPos.method_10079(blockRotation.rotate(Direction.EAST), 1);
                blockPos9 = blockPos9.method_10079(blockRotation.rotate(Direction.SOUTH), 6);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager, roomPool.getMediumFunctionalRoom(this.random, bl), blockPos9, blockRotation.rotate(BlockRotation.COUNTERCLOCKWISE_90)
                    )
                );
            } else if (direction2 == Direction.SOUTH && direction == Direction.NORTH) {
                BlockPos blockPos10 = blockPos.method_10079(blockRotation.rotate(Direction.EAST), 1);
                blockPos10 = blockPos10.method_10079(blockRotation.rotate(Direction.NORTH), 8);
                list.add(new WoodlandMansionGenerator.Piece(this.manager, roomPool.getMediumGenericRoom(this.random, bl), blockPos10, blockRotation));
            } else if (direction2 == Direction.NORTH && direction == Direction.SOUTH) {
                BlockPos blockPos11 = blockPos.method_10079(blockRotation.rotate(Direction.EAST), 7);
                blockPos11 = blockPos11.method_10079(blockRotation.rotate(Direction.SOUTH), 14);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager, roomPool.getMediumGenericRoom(this.random, bl), blockPos11, blockRotation.rotate(BlockRotation.CLOCKWISE_180)
                    )
                );
            } else if (direction2 == Direction.WEST && direction == Direction.EAST) {
                BlockPos blockPos12 = blockPos.method_10079(blockRotation.rotate(Direction.EAST), 15);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager, roomPool.getMediumGenericRoom(this.random, bl), blockPos12, blockRotation.rotate(BlockRotation.CLOCKWISE_90)
                    )
                );
            } else if (direction2 == Direction.EAST && direction == Direction.WEST) {
                BlockPos blockPos13 = blockPos.method_10079(blockRotation.rotate(Direction.WEST), 7);
                blockPos13 = blockPos13.method_10079(blockRotation.rotate(Direction.SOUTH), 6);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager, roomPool.getMediumGenericRoom(this.random, bl), blockPos13, blockRotation.rotate(BlockRotation.COUNTERCLOCKWISE_90)
                    )
                );
            } else if (direction2 == Direction.UP && direction == Direction.EAST) {
                BlockPos blockPos14 = blockPos.method_10079(blockRotation.rotate(Direction.EAST), 15);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager, roomPool.getMediumSecretRoom(this.random), blockPos14, blockRotation.rotate(BlockRotation.CLOCKWISE_90)
                    )
                );
            } else if (direction2 == Direction.UP && direction == Direction.SOUTH) {
                BlockPos blockPos15 = blockPos.method_10079(blockRotation.rotate(Direction.EAST), 1);
                blockPos15 = blockPos15.method_10079(blockRotation.rotate(Direction.NORTH), 0);
                list.add(new WoodlandMansionGenerator.Piece(this.manager, roomPool.getMediumSecretRoom(this.random), blockPos15, blockRotation));
            }
        }

        private void addBigRoom(
            List<WoodlandMansionGenerator.Piece> list,
            BlockPos blockPos,
            BlockRotation blockRotation,
            Direction direction,
            Direction direction2,
            WoodlandMansionGenerator.RoomPool roomPool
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
                blockRotation2 = blockRotation.rotate(BlockRotation.COUNTERCLOCKWISE_90);
            } else if (direction2 == Direction.NORTH && direction == Direction.WEST) {
                i = 7;
                j = 14;
                blockRotation2 = blockRotation.rotate(BlockRotation.COUNTERCLOCKWISE_90);
                blockMirror = BlockMirror.LEFT_RIGHT;
            } else if (direction2 == Direction.SOUTH && direction == Direction.WEST) {
                i = 7;
                j = -8;
                blockRotation2 = blockRotation.rotate(BlockRotation.CLOCKWISE_90);
            } else if (direction2 == Direction.SOUTH && direction == Direction.EAST) {
                i = 1;
                j = -8;
                blockRotation2 = blockRotation.rotate(BlockRotation.CLOCKWISE_90);
                blockMirror = BlockMirror.LEFT_RIGHT;
            } else if (direction2 == Direction.WEST && direction == Direction.NORTH) {
                i = 15;
                j = 6;
                blockRotation2 = blockRotation.rotate(BlockRotation.CLOCKWISE_180);
            } else if (direction2 == Direction.WEST && direction == Direction.SOUTH) {
                i = 15;
                blockMirror = BlockMirror.FRONT_BACK;
            }

            BlockPos blockPos2 = blockPos.method_10079(blockRotation.rotate(Direction.EAST), i);
            blockPos2 = blockPos2.method_10079(blockRotation.rotate(Direction.SOUTH), j);
            list.add(new WoodlandMansionGenerator.Piece(this.manager, roomPool.getBigRoom(this.random), blockPos2, blockRotation2, blockMirror));
        }

        private void addBigSecretRoom(
            List<WoodlandMansionGenerator.Piece> list, BlockPos blockPos, BlockRotation blockRotation, WoodlandMansionGenerator.RoomPool roomPool
        ) {
            BlockPos blockPos2 = blockPos.method_10079(blockRotation.rotate(Direction.EAST), 1);
            list.add(new WoodlandMansionGenerator.Piece(this.manager, roomPool.getBigSecretRoom(this.random), blockPos2, blockRotation, BlockMirror.NONE));
        }
    }

    public static class Piece extends SimpleStructurePiece {
        private final String template;
        private final BlockRotation rotation;
        private final BlockMirror mirror;

        public Piece(StructureManager structureManager, String string, BlockPos blockPos, BlockRotation blockRotation) {
            this(structureManager, string, blockPos, blockRotation, BlockMirror.NONE);
        }

        public Piece(StructureManager structureManager, String string, BlockPos blockPos, BlockRotation blockRotation, BlockMirror blockMirror) {
            super(StructurePieceType.WMP, 0);
            this.template = string;
            this.pos = blockPos;
            this.rotation = blockRotation;
            this.mirror = blockMirror;
            this.method_15068(structureManager);
        }

        public Piece(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.WMP, compoundTag);
            this.template = compoundTag.getString("Template");
            this.rotation = BlockRotation.valueOf(compoundTag.getString("Rot"));
            this.mirror = BlockMirror.valueOf(compoundTag.getString("Mi"));
            this.method_15068(structureManager);
        }

        private void method_15068(StructureManager structureManager) {
            Structure structure = structureManager.getStructureOrBlank(new Identifier("woodland_mansion/" + this.template));
            StructurePlacementData structurePlacementData = new StructurePlacementData()
                .setIgnoreEntities(true)
                .setRotation(this.rotation)
                .setMirrored(this.mirror)
                .addProcessor(BlockIgnoreStructureProcessor.IGNORE_STRUCTURE_BLOCKS);
            this.setStructureData(structure, this.pos, structurePlacementData);
        }

        @Override
        protected void toNbt(CompoundTag compoundTag) {
            super.toNbt(compoundTag);
            compoundTag.putString("Template", this.template);
            compoundTag.putString("Rot", this.placementData.getRotation().name());
            compoundTag.putString("Mi", this.placementData.getMirror().name());
        }

        @Override
        protected void handleMetadata(String string, BlockPos blockPos, IWorld iWorld, Random random, BlockBox blockBox) {
            if (string.startsWith("Chest")) {
                BlockRotation blockRotation = this.placementData.getRotation();
                BlockState blockState = Blocks.CHEST.getDefaultState();
                if ("ChestWest".equals(string)) {
                    blockState = blockState.with(ChestBlock.FACING, blockRotation.rotate(Direction.WEST));
                } else if ("ChestEast".equals(string)) {
                    blockState = blockState.with(ChestBlock.FACING, blockRotation.rotate(Direction.EAST));
                } else if ("ChestSouth".equals(string)) {
                    blockState = blockState.with(ChestBlock.FACING, blockRotation.rotate(Direction.SOUTH));
                } else if ("ChestNorth".equals(string)) {
                    blockState = blockState.with(ChestBlock.FACING, blockRotation.rotate(Direction.NORTH));
                }

                this.addChest(iWorld, blockBox, random, blockPos, LootTables.WOODLAND_MANSION_CHEST, blockState);
            } else {
                IllagerEntity illagerEntity;
                switch (string) {
                    case "Mage":
                        illagerEntity = EntityType.EVOKER.create(iWorld.getWorld());
                        break;
                    case "Warrior":
                        illagerEntity = EntityType.VINDICATOR.create(iWorld.getWorld());
                        break;
                    default:
                        return;
                }

                illagerEntity.setPersistent();
                illagerEntity.setPositionAndAngles(blockPos, 0.0F, 0.0F);
                illagerEntity.initialize(iWorld, iWorld.getLocalDifficulty(new BlockPos(illagerEntity)), SpawnType.STRUCTURE, null, null);
                iWorld.spawnEntity(illagerEntity);
                iWorld.setBlockState(blockPos, Blocks.AIR.getDefaultState(), 2);
            }
        }
    }

    abstract static class RoomPool {
        private RoomPool() {
        }

        public abstract String getSmallRoom(Random random);

        public abstract String getSmallSecretRoom(Random random);

        public abstract String getMediumFunctionalRoom(Random random, boolean bl);

        public abstract String getMediumGenericRoom(Random random, boolean bl);

        public abstract String getMediumSecretRoom(Random random);

        public abstract String getBigRoom(Random random);

        public abstract String getBigSecretRoom(Random random);
    }

    static class SecondFloorRoomPool extends WoodlandMansionGenerator.RoomPool {
        private SecondFloorRoomPool() {
        }

        @Override
        public String getSmallRoom(Random random) {
            return "1x1_b" + (random.nextInt(4) + 1);
        }

        @Override
        public String getSmallSecretRoom(Random random) {
            return "1x1_as" + (random.nextInt(4) + 1);
        }

        @Override
        public String getMediumFunctionalRoom(Random random, boolean bl) {
            return bl ? "1x2_c_stairs" : "1x2_c" + (random.nextInt(4) + 1);
        }

        @Override
        public String getMediumGenericRoom(Random random, boolean bl) {
            return bl ? "1x2_d_stairs" : "1x2_d" + (random.nextInt(5) + 1);
        }

        @Override
        public String getMediumSecretRoom(Random random) {
            return "1x2_se" + (random.nextInt(1) + 1);
        }

        @Override
        public String getBigRoom(Random random) {
            return "2x2_b" + (random.nextInt(5) + 1);
        }

        @Override
        public String getBigSecretRoom(Random random) {
            return "2x2_s1";
        }
    }

    static class ThirdFloorRoomPool extends WoodlandMansionGenerator.SecondFloorRoomPool {
        private ThirdFloorRoomPool() {
        }
    }

    static class class_3474 {
        private final Random field_15438;
        private final WoodlandMansionGenerator.class_3478 field_15440;
        private final WoodlandMansionGenerator.class_3478 field_15439;
        private final WoodlandMansionGenerator.class_3478[] field_15443;
        private final int field_15442;
        private final int field_15441;

        public class_3474(Random random) {
            this.field_15438 = random;
            int i = 11;
            this.field_15442 = 7;
            this.field_15441 = 4;
            this.field_15440 = new WoodlandMansionGenerator.class_3478(11, 11, 5);
            this.field_15440.method_15062(this.field_15442, this.field_15441, this.field_15442 + 1, this.field_15441 + 1, 3);
            this.field_15440.method_15062(this.field_15442 - 1, this.field_15441, this.field_15442 - 1, this.field_15441 + 1, 2);
            this.field_15440.method_15062(this.field_15442 + 2, this.field_15441 - 2, this.field_15442 + 3, this.field_15441 + 3, 5);
            this.field_15440.method_15062(this.field_15442 + 1, this.field_15441 - 2, this.field_15442 + 1, this.field_15441 - 1, 1);
            this.field_15440.method_15062(this.field_15442 + 1, this.field_15441 + 2, this.field_15442 + 1, this.field_15441 + 3, 1);
            this.field_15440.method_15065(this.field_15442 - 1, this.field_15441 - 1, 1);
            this.field_15440.method_15065(this.field_15442 - 1, this.field_15441 + 2, 1);
            this.field_15440.method_15062(0, 0, 11, 1, 5);
            this.field_15440.method_15062(0, 9, 11, 11, 5);
            this.method_15045(this.field_15440, this.field_15442, this.field_15441 - 2, Direction.WEST, 6);
            this.method_15045(this.field_15440, this.field_15442, this.field_15441 + 3, Direction.WEST, 6);
            this.method_15045(this.field_15440, this.field_15442 - 2, this.field_15441 - 1, Direction.WEST, 3);
            this.method_15045(this.field_15440, this.field_15442 - 2, this.field_15441 + 2, Direction.WEST, 3);

            while (this.method_15046(this.field_15440)) {
            }

            this.field_15443 = new WoodlandMansionGenerator.class_3478[3];
            this.field_15443[0] = new WoodlandMansionGenerator.class_3478(11, 11, 5);
            this.field_15443[1] = new WoodlandMansionGenerator.class_3478(11, 11, 5);
            this.field_15443[2] = new WoodlandMansionGenerator.class_3478(11, 11, 5);
            this.method_15042(this.field_15440, this.field_15443[0]);
            this.method_15042(this.field_15440, this.field_15443[1]);
            this.field_15443[0].method_15062(this.field_15442 + 1, this.field_15441, this.field_15442 + 1, this.field_15441 + 1, 8388608);
            this.field_15443[1].method_15062(this.field_15442 + 1, this.field_15441, this.field_15442 + 1, this.field_15441 + 1, 8388608);
            this.field_15439 = new WoodlandMansionGenerator.class_3478(this.field_15440.field_15454, this.field_15440.field_15453, 5);
            this.method_15048();
            this.method_15042(this.field_15439, this.field_15443[2]);
        }

        public static boolean method_15047(WoodlandMansionGenerator.class_3478 lvt0, int i, int j) {
            int k = lvt0.method_15066(i, j);
            return k == 1 || k == 2 || k == 3 || k == 4;
        }

        public boolean method_15039(WoodlandMansionGenerator.class_3478 lvt1, int i, int j, int k, int l) {
            return (this.field_15443[k].method_15066(i, j) & 65535) == l;
        }

        @Nullable
        public Direction method_15040(WoodlandMansionGenerator.class_3478 lvt1, int i, int j, int k, int l) {
            for (Direction direction : Direction.Type.HORIZONTAL) {
                if (this.method_15039(lvt1, i + direction.getOffsetX(), j + direction.getOffsetZ(), k, l)) {
                    return direction;
                }
            }

            return null;
        }

        private void method_15045(WoodlandMansionGenerator.class_3478 lvt1, int i, int j, Direction direction, int k) {
            if (k > 0) {
                lvt1.method_15065(i, j, 1);
                lvt1.method_15061(i + direction.getOffsetX(), j + direction.getOffsetZ(), 0, 1);

                for (int l = 0; l < 8; l++) {
                    Direction direction2 = Direction.fromHorizontal(this.field_15438.nextInt(4));
                    if (direction2 != direction.getOpposite() && (direction2 != Direction.EAST || !this.field_15438.nextBoolean())) {
                        int m = i + direction.getOffsetX();
                        int n = j + direction.getOffsetZ();
                        if (lvt1.method_15066(m + direction2.getOffsetX(), n + direction2.getOffsetZ()) == 0
                            && lvt1.method_15066(m + direction2.getOffsetX() * 2, n + direction2.getOffsetZ() * 2) == 0) {
                            this.method_15045(
                                lvt1,
                                i + direction.getOffsetX() + direction2.getOffsetX(),
                                j + direction.getOffsetZ() + direction2.getOffsetZ(),
                                direction2,
                                k - 1
                            );
                            break;
                        }
                    }
                }

                Direction direction3 = direction.rotateYClockwise();
                Direction direction4 = direction.rotateYCounterclockwise();
                lvt1.method_15061(i + direction3.getOffsetX(), j + direction3.getOffsetZ(), 0, 2);
                lvt1.method_15061(i + direction4.getOffsetX(), j + direction4.getOffsetZ(), 0, 2);
                lvt1.method_15061(i + direction.getOffsetX() + direction3.getOffsetX(), j + direction.getOffsetZ() + direction3.getOffsetZ(), 0, 2);
                lvt1.method_15061(i + direction.getOffsetX() + direction4.getOffsetX(), j + direction.getOffsetZ() + direction4.getOffsetZ(), 0, 2);
                lvt1.method_15061(i + direction.getOffsetX() * 2, j + direction.getOffsetZ() * 2, 0, 2);
                lvt1.method_15061(i + direction3.getOffsetX() * 2, j + direction3.getOffsetZ() * 2, 0, 2);
                lvt1.method_15061(i + direction4.getOffsetX() * 2, j + direction4.getOffsetZ() * 2, 0, 2);
            }
        }

        private boolean method_15046(WoodlandMansionGenerator.class_3478 lvt1) {
            boolean bl = false;

            for (int i = 0; i < lvt1.field_15453; i++) {
                for (int j = 0; j < lvt1.field_15454; j++) {
                    if (lvt1.method_15066(j, i) == 0) {
                        int k = 0;
                        k += method_15047(lvt1, j + 1, i) ? 1 : 0;
                        k += method_15047(lvt1, j - 1, i) ? 1 : 0;
                        k += method_15047(lvt1, j, i + 1) ? 1 : 0;
                        k += method_15047(lvt1, j, i - 1) ? 1 : 0;
                        if (k >= 3) {
                            lvt1.method_15065(j, i, 2);
                            bl = true;
                        } else if (k == 2) {
                            int l = 0;
                            l += method_15047(lvt1, j + 1, i + 1) ? 1 : 0;
                            l += method_15047(lvt1, j - 1, i + 1) ? 1 : 0;
                            l += method_15047(lvt1, j + 1, i - 1) ? 1 : 0;
                            l += method_15047(lvt1, j - 1, i - 1) ? 1 : 0;
                            if (l <= 1) {
                                lvt1.method_15065(j, i, 2);
                                bl = true;
                            }
                        }
                    }
                }
            }

            return bl;
        }

        private void method_15048() {
            List<Pair<Integer, Integer>> list = Lists.newArrayList();
            WoodlandMansionGenerator.class_3478 lvt2 = this.field_15443[1];

            for (int i = 0; i < this.field_15439.field_15453; i++) {
                for (int j = 0; j < this.field_15439.field_15454; j++) {
                    int k = lvt2.method_15066(j, i);
                    int l = k & 983040;
                    if (l == 131072 && (k & 2097152) == 2097152) {
                        list.add(new Pair<>(j, i));
                    }
                }
            }

            if (list.isEmpty()) {
                this.field_15439.method_15062(0, 0, this.field_15439.field_15454, this.field_15439.field_15453, 5);
            } else {
                Pair<Integer, Integer> pair = list.get(this.field_15438.nextInt(list.size()));
                int m = lvt2.method_15066(pair.getLeft(), pair.getRight());
                lvt2.method_15065(pair.getLeft(), pair.getRight(), m | 4194304);
                Direction direction = this.method_15040(this.field_15440, pair.getLeft(), pair.getRight(), 1, m & 65535);
                int n = pair.getLeft() + direction.getOffsetX();
                int o = pair.getRight() + direction.getOffsetZ();

                for (int p = 0; p < this.field_15439.field_15453; p++) {
                    for (int q = 0; q < this.field_15439.field_15454; q++) {
                        if (!method_15047(this.field_15440, q, p)) {
                            this.field_15439.method_15065(q, p, 5);
                        } else if (q == pair.getLeft() && p == pair.getRight()) {
                            this.field_15439.method_15065(q, p, 3);
                        } else if (q == n && p == o) {
                            this.field_15439.method_15065(q, p, 3);
                            this.field_15443[2].method_15065(q, p, 8388608);
                        }
                    }
                }

                List<Direction> list2 = Lists.newArrayList();

                for (Direction direction2 : Direction.Type.HORIZONTAL) {
                    if (this.field_15439.method_15066(n + direction2.getOffsetX(), o + direction2.getOffsetZ()) == 0) {
                        list2.add(direction2);
                    }
                }

                if (list2.isEmpty()) {
                    this.field_15439.method_15062(0, 0, this.field_15439.field_15454, this.field_15439.field_15453, 5);
                    lvt2.method_15065(pair.getLeft(), pair.getRight(), m);
                } else {
                    Direction direction3 = list2.get(this.field_15438.nextInt(list2.size()));
                    this.method_15045(this.field_15439, n + direction3.getOffsetX(), o + direction3.getOffsetZ(), direction3, 4);

                    while (this.method_15046(this.field_15439)) {
                    }
                }
            }
        }

        private void method_15042(WoodlandMansionGenerator.class_3478 lvt1, WoodlandMansionGenerator.class_3478 lvt2) {
            List<Pair<Integer, Integer>> list = Lists.newArrayList();

            for (int i = 0; i < lvt1.field_15453; i++) {
                for (int j = 0; j < lvt1.field_15454; j++) {
                    if (lvt1.method_15066(j, i) == 2) {
                        list.add(new Pair<>(j, i));
                    }
                }
            }

            Collections.shuffle(list, this.field_15438);
            int k = 10;

            for (Pair<Integer, Integer> pair : list) {
                int l = pair.getLeft();
                int m = pair.getRight();
                if (lvt2.method_15066(l, m) == 0) {
                    int n = l;
                    int o = l;
                    int p = m;
                    int q = m;
                    int r = 65536;
                    if (lvt2.method_15066(l + 1, m) == 0
                        && lvt2.method_15066(l, m + 1) == 0
                        && lvt2.method_15066(l + 1, m + 1) == 0
                        && lvt1.method_15066(l + 1, m) == 2
                        && lvt1.method_15066(l, m + 1) == 2
                        && lvt1.method_15066(l + 1, m + 1) == 2) {
                        o++;
                        q++;
                        r = 262144;
                    } else if (lvt2.method_15066(l - 1, m) == 0
                        && lvt2.method_15066(l, m + 1) == 0
                        && lvt2.method_15066(l - 1, m + 1) == 0
                        && lvt1.method_15066(l - 1, m) == 2
                        && lvt1.method_15066(l, m + 1) == 2
                        && lvt1.method_15066(l - 1, m + 1) == 2) {
                        n--;
                        q++;
                        r = 262144;
                    } else if (lvt2.method_15066(l - 1, m) == 0
                        && lvt2.method_15066(l, m - 1) == 0
                        && lvt2.method_15066(l - 1, m - 1) == 0
                        && lvt1.method_15066(l - 1, m) == 2
                        && lvt1.method_15066(l, m - 1) == 2
                        && lvt1.method_15066(l - 1, m - 1) == 2) {
                        n--;
                        p--;
                        r = 262144;
                    } else if (lvt2.method_15066(l + 1, m) == 0 && lvt1.method_15066(l + 1, m) == 2) {
                        o++;
                        r = 131072;
                    } else if (lvt2.method_15066(l, m + 1) == 0 && lvt1.method_15066(l, m + 1) == 2) {
                        q++;
                        r = 131072;
                    } else if (lvt2.method_15066(l - 1, m) == 0 && lvt1.method_15066(l - 1, m) == 2) {
                        n--;
                        r = 131072;
                    } else if (lvt2.method_15066(l, m - 1) == 0 && lvt1.method_15066(l, m - 1) == 2) {
                        p--;
                        r = 131072;
                    }

                    int s = this.field_15438.nextBoolean() ? n : o;
                    int t = this.field_15438.nextBoolean() ? p : q;
                    int u = 2097152;
                    if (!lvt1.method_15067(s, t, 1)) {
                        s = s == n ? o : n;
                        t = t == p ? q : p;
                        if (!lvt1.method_15067(s, t, 1)) {
                            t = t == p ? q : p;
                            if (!lvt1.method_15067(s, t, 1)) {
                                s = s == n ? o : n;
                                t = t == p ? q : p;
                                if (!lvt1.method_15067(s, t, 1)) {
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
                                lvt2.method_15065(w, v, 1048576 | u | r | k);
                            } else {
                                lvt2.method_15065(w, v, r | k);
                            }
                        }
                    }

                    k++;
                }
            }
        }
    }

    static class class_3478 {
        private final int[][] field_15451;
        private final int field_15454;
        private final int field_15453;
        private final int field_15452;

        public class_3478(int i, int j, int k) {
            this.field_15454 = i;
            this.field_15453 = j;
            this.field_15452 = k;
            this.field_15451 = new int[i][j];
        }

        public void method_15065(int i, int j, int k) {
            if (i >= 0 && i < this.field_15454 && j >= 0 && j < this.field_15453) {
                this.field_15451[i][j] = k;
            }
        }

        public void method_15062(int i, int j, int k, int l, int m) {
            for (int n = j; n <= l; n++) {
                for (int o = i; o <= k; o++) {
                    this.method_15065(o, n, m);
                }
            }
        }

        public int method_15066(int i, int j) {
            return i >= 0 && i < this.field_15454 && j >= 0 && j < this.field_15453 ? this.field_15451[i][j] : this.field_15452;
        }

        public void method_15061(int i, int j, int k, int l) {
            if (this.method_15066(i, j) == k) {
                this.method_15065(i, j, l);
            }
        }

        public boolean method_15067(int i, int j, int k) {
            return this.method_15066(i - 1, j) == k || this.method_15066(i + 1, j) == k || this.method_15066(i, j + 1) == k || this.method_15066(i, j - 1) == k;
        }
    }
}

