package net.minecraft.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.class_3471$class_3474;
import net.minecraft.class_3471$class_3478;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnType;
import net.minecraft.entity.mob.IllagerEntity;
import net.minecraft.loot.LootTables;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.structure.processor.BlockIgnoreStructureProcessor;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IWorld;

public class WoodlandMansionGenerator {
    public static void addPieces(StructureManager manager, BlockPos pos, BlockRotation rotation, List<WoodlandMansionGenerator.Piece> pieces, Random random) {
        class_3471$class_3474 lvt5 = new class_3471$class_3474(random);
        WoodlandMansionGenerator.LayoutGenerator layoutGenerator = new WoodlandMansionGenerator.LayoutGenerator(manager, random);
        layoutGenerator.generate(pos, rotation, pieces, lvt5);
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
        public String getMediumFunctionalRoom(Random random, boolean staircase) {
            return "1x2_a" + (random.nextInt(9) + 1);
        }

        @Override
        public String getMediumGenericRoom(Random random, boolean staircase) {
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

        public LayoutGenerator(StructureManager manager, Random random) {
            this.manager = manager;
            this.random = random;
        }

        public void generate(BlockPos pos, BlockRotation rotation, List<WoodlandMansionGenerator.Piece> pieces, class_3471$class_3474 lvt4) {
            WoodlandMansionGenerator.GenerationPiece generationPiece = new WoodlandMansionGenerator.GenerationPiece();
            generationPiece.position = pos;
            generationPiece.rotation = rotation;
            generationPiece.template = "wall_flat";
            WoodlandMansionGenerator.GenerationPiece generationPiece2 = new WoodlandMansionGenerator.GenerationPiece();
            this.addEntrance(pieces, generationPiece);
            generationPiece2.position = generationPiece.position.up(8);
            generationPiece2.rotation = generationPiece.rotation;
            generationPiece2.template = "wall_window";
            if (!pieces.isEmpty()) {
            }

            class_3471$class_3478 lvt7 = class_3471$class_3474.method_15043(lvt4);
            class_3471$class_3478 lvt8 = class_3471$class_3474.method_15041(lvt4);
            this.field_15446 = class_3471$class_3474.method_15049(lvt4) + 1;
            this.field_15445 = class_3471$class_3474.method_15038(lvt4) + 1;
            int i = class_3471$class_3474.method_15049(lvt4) + 1;
            int j = class_3471$class_3474.method_15038(lvt4);
            this.addRoof(pieces, generationPiece, lvt7, Direction.SOUTH, this.field_15446, this.field_15445, i, j);
            this.addRoof(pieces, generationPiece2, lvt7, Direction.SOUTH, this.field_15446, this.field_15445, i, j);
            WoodlandMansionGenerator.GenerationPiece generationPiece3 = new WoodlandMansionGenerator.GenerationPiece();
            generationPiece3.position = generationPiece.position.up(19);
            generationPiece3.rotation = generationPiece.rotation;
            generationPiece3.template = "wall_window";
            boolean bl = false;

            for (int k = 0; k < class_3471$class_3478.method_15064(lvt8) && !bl; k++) {
                for (int l = class_3471$class_3478.method_15063(lvt8) - 1; l >= 0 && !bl; l--) {
                    if (class_3471$class_3474.method_15047(lvt8, l, k)) {
                        generationPiece3.position = generationPiece3.position.offset(rotation.rotate(Direction.SOUTH), 8 + (k - this.field_15445) * 8);
                        generationPiece3.position = generationPiece3.position.offset(rotation.rotate(Direction.EAST), (l - this.field_15446) * 8);
                        this.method_15052(pieces, generationPiece3);
                        this.addRoof(pieces, generationPiece3, lvt8, Direction.SOUTH, l, k, l, k);
                        bl = true;
                    }
                }
            }

            this.method_15055(pieces, pos.up(16), rotation, lvt7, lvt8);
            this.method_15055(pieces, pos.up(27), rotation, lvt8, null);
            if (!pieces.isEmpty()) {
            }

            WoodlandMansionGenerator.RoomPool[] roomPools = new WoodlandMansionGenerator.RoomPool[]{
                new WoodlandMansionGenerator.FirstFloorRoomPool(),
                new WoodlandMansionGenerator.SecondFloorRoomPool(),
                new WoodlandMansionGenerator.ThirdFloorRoomPool()
            };

            for (int m = 0; m < 3; m++) {
                BlockPos blockPos = pos.up(8 * m + (m == 2 ? 3 : 0));
                class_3471$class_3478 lvt16 = class_3471$class_3474.method_15044(lvt4)[m];
                class_3471$class_3478 lvt17 = m == 2 ? lvt8 : lvt7;
                String string = m == 0 ? "carpet_south_1" : "carpet_south_2";
                String string2 = m == 0 ? "carpet_west_1" : "carpet_west_2";

                for (int n = 0; n < class_3471$class_3478.method_15064(lvt17); n++) {
                    for (int o = 0; o < class_3471$class_3478.method_15063(lvt17); o++) {
                        if (lvt17.method_15066(o, n) == 1) {
                            BlockPos blockPos2 = blockPos.offset(rotation.rotate(Direction.SOUTH), 8 + (n - this.field_15445) * 8);
                            blockPos2 = blockPos2.offset(rotation.rotate(Direction.EAST), (o - this.field_15446) * 8);
                            pieces.add(new WoodlandMansionGenerator.Piece(this.manager, "corridor_floor", blockPos2, rotation));
                            if (lvt17.method_15066(o, n - 1) == 1 || (lvt16.method_15066(o, n - 1) & 8388608) == 8388608) {
                                pieces.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager, "carpet_north", blockPos2.offset(rotation.rotate(Direction.EAST), 1).up(), rotation
                                    )
                                );
                            }

                            if (lvt17.method_15066(o + 1, n) == 1 || (lvt16.method_15066(o + 1, n) & 8388608) == 8388608) {
                                pieces.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager,
                                        "carpet_east",
                                        blockPos2.offset(rotation.rotate(Direction.SOUTH), 1).offset(rotation.rotate(Direction.EAST), 5).up(),
                                        rotation
                                    )
                                );
                            }

                            if (lvt17.method_15066(o, n + 1) == 1 || (lvt16.method_15066(o, n + 1) & 8388608) == 8388608) {
                                pieces.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager,
                                        string,
                                        blockPos2.offset(rotation.rotate(Direction.SOUTH), 5).offset(rotation.rotate(Direction.WEST), 1),
                                        rotation
                                    )
                                );
                            }

                            if (lvt17.method_15066(o - 1, n) == 1 || (lvt16.method_15066(o - 1, n) & 8388608) == 8388608) {
                                pieces.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager,
                                        string2,
                                        blockPos2.offset(rotation.rotate(Direction.WEST), 1).offset(rotation.rotate(Direction.NORTH), 1),
                                        rotation
                                    )
                                );
                            }
                        }
                    }
                }

                String string3 = m == 0 ? "indoors_wall_1" : "indoors_wall_2";
                String string4 = m == 0 ? "indoors_door_1" : "indoors_door_2";
                List<Direction> list = Lists.newArrayList();

                for (int p = 0; p < class_3471$class_3478.method_15064(lvt17); p++) {
                    for (int q = 0; q < class_3471$class_3478.method_15063(lvt17); q++) {
                        boolean bl2 = m == 2 && lvt17.method_15066(q, p) == 3;
                        if (lvt17.method_15066(q, p) == 2 || bl2) {
                            int r = lvt16.method_15066(q, p);
                            int s = r & 983040;
                            int t = r & 65535;
                            bl2 = bl2 && (r & 8388608) == 8388608;
                            list.clear();
                            if ((r & 2097152) == 2097152) {
                                for (Direction direction : Direction.Type.HORIZONTAL) {
                                    if (lvt17.method_15066(q + direction.getOffsetX(), p + direction.getOffsetZ()) == 1) {
                                        list.add(direction);
                                    }
                                }
                            }

                            Direction direction2 = null;
                            if (!list.isEmpty()) {
                                direction2 = list.get(this.random.nextInt(list.size()));
                            } else if ((r & 1048576) == 1048576) {
                                direction2 = Direction.UP;
                            }

                            BlockPos blockPos3 = blockPos.offset(rotation.rotate(Direction.SOUTH), 8 + (p - this.field_15445) * 8);
                            blockPos3 = blockPos3.offset(rotation.rotate(Direction.EAST), -1 + (q - this.field_15446) * 8);
                            if (class_3471$class_3474.method_15047(lvt17, q - 1, p) && !lvt4.method_15039(lvt17, q - 1, p, m, t)) {
                                pieces.add(
                                    new WoodlandMansionGenerator.Piece(this.manager, direction2 == Direction.WEST ? string4 : string3, blockPos3, rotation)
                                );
                            }

                            if (lvt17.method_15066(q + 1, p) == 1 && !bl2) {
                                BlockPos blockPos4 = blockPos3.offset(rotation.rotate(Direction.EAST), 8);
                                pieces.add(
                                    new WoodlandMansionGenerator.Piece(this.manager, direction2 == Direction.EAST ? string4 : string3, blockPos4, rotation)
                                );
                            }

                            if (class_3471$class_3474.method_15047(lvt17, q, p + 1) && !lvt4.method_15039(lvt17, q, p + 1, m, t)) {
                                BlockPos blockPos5 = blockPos3.offset(rotation.rotate(Direction.SOUTH), 7);
                                blockPos5 = blockPos5.offset(rotation.rotate(Direction.EAST), 7);
                                pieces.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager, direction2 == Direction.SOUTH ? string4 : string3, blockPos5, rotation.rotate(BlockRotation.CLOCKWISE_90)
                                    )
                                );
                            }

                            if (lvt17.method_15066(q, p - 1) == 1 && !bl2) {
                                BlockPos blockPos6 = blockPos3.offset(rotation.rotate(Direction.NORTH), 1);
                                blockPos6 = blockPos6.offset(rotation.rotate(Direction.EAST), 7);
                                pieces.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager, direction2 == Direction.NORTH ? string4 : string3, blockPos6, rotation.rotate(BlockRotation.CLOCKWISE_90)
                                    )
                                );
                            }

                            if (s == 65536) {
                                this.addSmallRoom(pieces, blockPos3, rotation, direction2, roomPools[m]);
                            } else if (s == 131072 && direction2 != null) {
                                Direction direction3 = lvt4.method_15040(lvt17, q, p, m, t);
                                boolean bl3 = (r & 4194304) == 4194304;
                                this.addMediumRoom(pieces, blockPos3, rotation, direction3, direction2, roomPools[m], bl3);
                            } else if (s == 262144 && direction2 != null && direction2 != Direction.UP) {
                                Direction direction4 = direction2.rotateYClockwise();
                                if (!lvt4.method_15039(lvt17, q + direction4.getOffsetX(), p + direction4.getOffsetZ(), m, t)) {
                                    direction4 = direction4.getOpposite();
                                }

                                this.addBigRoom(pieces, blockPos3, rotation, direction4, direction2, roomPools[m]);
                            } else if (s == 262144 && direction2 == Direction.UP) {
                                this.addBigSecretRoom(pieces, blockPos3, rotation, roomPools[m]);
                            }
                        }
                    }
                }
            }
        }

        private void addRoof(
            List<WoodlandMansionGenerator.Piece> list,
            WoodlandMansionGenerator.GenerationPiece generationPiece,
            class_3471$class_3478 lvt3,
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
                if (!class_3471$class_3474.method_15047(lvt3, m + direction.getOffsetX(), n + direction.getOffsetZ())) {
                    this.method_15058(list, generationPiece);
                    direction = direction.rotateYClockwise();
                    if (m != k || n != l || direction2 != direction) {
                        this.method_15052(list, generationPiece);
                    }
                } else if (class_3471$class_3474.method_15047(lvt3, m + direction.getOffsetX(), n + direction.getOffsetZ())
                    && class_3471$class_3474.method_15047(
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
            class_3471$class_3478 lvt4,
            @Nullable class_3471$class_3478 lvt5
        ) {
            for (int i = 0; i < class_3471$class_3478.method_15064(lvt4); i++) {
                for (int j = 0; j < class_3471$class_3478.method_15063(lvt4); j++) {
                    BlockPos blockPos2 = blockPos;
                    blockPos2 = blockPos2.offset(blockRotation.rotate(Direction.SOUTH), 8 + (i - this.field_15445) * 8);
                    blockPos2 = blockPos2.offset(blockRotation.rotate(Direction.EAST), (j - this.field_15446) * 8);
                    boolean bl = lvt5 != null && class_3471$class_3474.method_15047(lvt5, j, i);
                    if (class_3471$class_3474.method_15047(lvt4, j, i) && !bl) {
                        list.add(new WoodlandMansionGenerator.Piece(this.manager, "roof", blockPos2.up(3), blockRotation));
                        if (!class_3471$class_3474.method_15047(lvt4, j + 1, i)) {
                            BlockPos blockPos3 = blockPos2.offset(blockRotation.rotate(Direction.EAST), 6);
                            list.add(new WoodlandMansionGenerator.Piece(this.manager, "roof_front", blockPos3, blockRotation));
                        }

                        if (!class_3471$class_3474.method_15047(lvt4, j - 1, i)) {
                            BlockPos blockPos4 = blockPos2.offset(blockRotation.rotate(Direction.EAST), 0);
                            blockPos4 = blockPos4.offset(blockRotation.rotate(Direction.SOUTH), 7);
                            list.add(
                                new WoodlandMansionGenerator.Piece(this.manager, "roof_front", blockPos4, blockRotation.rotate(BlockRotation.CLOCKWISE_180))
                            );
                        }

                        if (!class_3471$class_3474.method_15047(lvt4, j, i - 1)) {
                            BlockPos blockPos5 = blockPos2.offset(blockRotation.rotate(Direction.WEST), 1);
                            list.add(
                                new WoodlandMansionGenerator.Piece(
                                    this.manager, "roof_front", blockPos5, blockRotation.rotate(BlockRotation.COUNTERCLOCKWISE_90)
                                )
                            );
                        }

                        if (!class_3471$class_3474.method_15047(lvt4, j, i + 1)) {
                            BlockPos blockPos6 = blockPos2.offset(blockRotation.rotate(Direction.EAST), 6);
                            blockPos6 = blockPos6.offset(blockRotation.rotate(Direction.SOUTH), 6);
                            list.add(
                                new WoodlandMansionGenerator.Piece(this.manager, "roof_front", blockPos6, blockRotation.rotate(BlockRotation.CLOCKWISE_90))
                            );
                        }
                    }
                }
            }

            if (lvt5 != null) {
                for (int k = 0; k < class_3471$class_3478.method_15064(lvt4); k++) {
                    for (int l = 0; l < class_3471$class_3478.method_15063(lvt4); l++) {
                        BlockPos blockPos7 = blockPos;
                        blockPos7 = blockPos7.offset(blockRotation.rotate(Direction.SOUTH), 8 + (k - this.field_15445) * 8);
                        blockPos7 = blockPos7.offset(blockRotation.rotate(Direction.EAST), (l - this.field_15446) * 8);
                        boolean bl2 = class_3471$class_3474.method_15047(lvt5, l, k);
                        if (class_3471$class_3474.method_15047(lvt4, l, k) && bl2) {
                            if (!class_3471$class_3474.method_15047(lvt4, l + 1, k)) {
                                BlockPos blockPos8 = blockPos7.offset(blockRotation.rotate(Direction.EAST), 7);
                                list.add(new WoodlandMansionGenerator.Piece(this.manager, "small_wall", blockPos8, blockRotation));
                            }

                            if (!class_3471$class_3474.method_15047(lvt4, l - 1, k)) {
                                BlockPos blockPos9 = blockPos7.offset(blockRotation.rotate(Direction.WEST), 1);
                                blockPos9 = blockPos9.offset(blockRotation.rotate(Direction.SOUTH), 6);
                                list.add(
                                    new WoodlandMansionGenerator.Piece(this.manager, "small_wall", blockPos9, blockRotation.rotate(BlockRotation.CLOCKWISE_180))
                                );
                            }

                            if (!class_3471$class_3474.method_15047(lvt4, l, k - 1)) {
                                BlockPos blockPos10 = blockPos7.offset(blockRotation.rotate(Direction.WEST), 0);
                                blockPos10 = blockPos10.offset(blockRotation.rotate(Direction.NORTH), 1);
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager, "small_wall", blockPos10, blockRotation.rotate(BlockRotation.COUNTERCLOCKWISE_90)
                                    )
                                );
                            }

                            if (!class_3471$class_3474.method_15047(lvt4, l, k + 1)) {
                                BlockPos blockPos11 = blockPos7.offset(blockRotation.rotate(Direction.EAST), 6);
                                blockPos11 = blockPos11.offset(blockRotation.rotate(Direction.SOUTH), 7);
                                list.add(
                                    new WoodlandMansionGenerator.Piece(this.manager, "small_wall", blockPos11, blockRotation.rotate(BlockRotation.CLOCKWISE_90))
                                );
                            }

                            if (!class_3471$class_3474.method_15047(lvt4, l + 1, k)) {
                                if (!class_3471$class_3474.method_15047(lvt4, l, k - 1)) {
                                    BlockPos blockPos12 = blockPos7.offset(blockRotation.rotate(Direction.EAST), 7);
                                    blockPos12 = blockPos12.offset(blockRotation.rotate(Direction.NORTH), 2);
                                    list.add(new WoodlandMansionGenerator.Piece(this.manager, "small_wall_corner", blockPos12, blockRotation));
                                }

                                if (!class_3471$class_3474.method_15047(lvt4, l, k + 1)) {
                                    BlockPos blockPos13 = blockPos7.offset(blockRotation.rotate(Direction.EAST), 8);
                                    blockPos13 = blockPos13.offset(blockRotation.rotate(Direction.SOUTH), 7);
                                    list.add(
                                        new WoodlandMansionGenerator.Piece(
                                            this.manager, "small_wall_corner", blockPos13, blockRotation.rotate(BlockRotation.CLOCKWISE_90)
                                        )
                                    );
                                }
                            }

                            if (!class_3471$class_3474.method_15047(lvt4, l - 1, k)) {
                                if (!class_3471$class_3474.method_15047(lvt4, l, k - 1)) {
                                    BlockPos blockPos14 = blockPos7.offset(blockRotation.rotate(Direction.WEST), 2);
                                    blockPos14 = blockPos14.offset(blockRotation.rotate(Direction.NORTH), 1);
                                    list.add(
                                        new WoodlandMansionGenerator.Piece(
                                            this.manager, "small_wall_corner", blockPos14, blockRotation.rotate(BlockRotation.COUNTERCLOCKWISE_90)
                                        )
                                    );
                                }

                                if (!class_3471$class_3474.method_15047(lvt4, l, k + 1)) {
                                    BlockPos blockPos15 = blockPos7.offset(blockRotation.rotate(Direction.WEST), 1);
                                    blockPos15 = blockPos15.offset(blockRotation.rotate(Direction.SOUTH), 8);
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

            for (int m = 0; m < class_3471$class_3478.method_15064(lvt4); m++) {
                for (int n = 0; n < class_3471$class_3478.method_15063(lvt4); n++) {
                    BlockPos blockPos16 = blockPos;
                    blockPos16 = blockPos16.offset(blockRotation.rotate(Direction.SOUTH), 8 + (m - this.field_15445) * 8);
                    blockPos16 = blockPos16.offset(blockRotation.rotate(Direction.EAST), (n - this.field_15446) * 8);
                    boolean bl3 = lvt5 != null && class_3471$class_3474.method_15047(lvt5, n, m);
                    if (class_3471$class_3474.method_15047(lvt4, n, m) && !bl3) {
                        if (!class_3471$class_3474.method_15047(lvt4, n + 1, m)) {
                            BlockPos blockPos17 = blockPos16.offset(blockRotation.rotate(Direction.EAST), 6);
                            if (!class_3471$class_3474.method_15047(lvt4, n, m + 1)) {
                                BlockPos blockPos18 = blockPos17.offset(blockRotation.rotate(Direction.SOUTH), 6);
                                list.add(new WoodlandMansionGenerator.Piece(this.manager, "roof_corner", blockPos18, blockRotation));
                            } else if (class_3471$class_3474.method_15047(lvt4, n + 1, m + 1)) {
                                BlockPos blockPos19 = blockPos17.offset(blockRotation.rotate(Direction.SOUTH), 5);
                                list.add(new WoodlandMansionGenerator.Piece(this.manager, "roof_inner_corner", blockPos19, blockRotation));
                            }

                            if (!class_3471$class_3474.method_15047(lvt4, n, m - 1)) {
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager, "roof_corner", blockPos17, blockRotation.rotate(BlockRotation.COUNTERCLOCKWISE_90)
                                    )
                                );
                            } else if (class_3471$class_3474.method_15047(lvt4, n + 1, m - 1)) {
                                BlockPos blockPos20 = blockPos16.offset(blockRotation.rotate(Direction.EAST), 9);
                                blockPos20 = blockPos20.offset(blockRotation.rotate(Direction.NORTH), 2);
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager, "roof_inner_corner", blockPos20, blockRotation.rotate(BlockRotation.CLOCKWISE_90)
                                    )
                                );
                            }
                        }

                        if (!class_3471$class_3474.method_15047(lvt4, n - 1, m)) {
                            BlockPos blockPos21 = blockPos16.offset(blockRotation.rotate(Direction.EAST), 0);
                            blockPos21 = blockPos21.offset(blockRotation.rotate(Direction.SOUTH), 0);
                            if (!class_3471$class_3474.method_15047(lvt4, n, m + 1)) {
                                BlockPos blockPos22 = blockPos21.offset(blockRotation.rotate(Direction.SOUTH), 6);
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager, "roof_corner", blockPos22, blockRotation.rotate(BlockRotation.CLOCKWISE_90)
                                    )
                                );
                            } else if (class_3471$class_3474.method_15047(lvt4, n - 1, m + 1)) {
                                BlockPos blockPos23 = blockPos21.offset(blockRotation.rotate(Direction.SOUTH), 8);
                                blockPos23 = blockPos23.offset(blockRotation.rotate(Direction.WEST), 3);
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager, "roof_inner_corner", blockPos23, blockRotation.rotate(BlockRotation.COUNTERCLOCKWISE_90)
                                    )
                                );
                            }

                            if (!class_3471$class_3474.method_15047(lvt4, n, m - 1)) {
                                list.add(
                                    new WoodlandMansionGenerator.Piece(
                                        this.manager, "roof_corner", blockPos21, blockRotation.rotate(BlockRotation.CLOCKWISE_180)
                                    )
                                );
                            } else if (class_3471$class_3474.method_15047(lvt4, n - 1, m - 1)) {
                                BlockPos blockPos24 = blockPos21.offset(blockRotation.rotate(Direction.SOUTH), 1);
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
            list.add(new WoodlandMansionGenerator.Piece(this.manager, "entrance", generationPiece.position.offset(direction, 9), generationPiece.rotation));
            generationPiece.position = generationPiece.position.offset(generationPiece.rotation.rotate(Direction.SOUTH), 16);
        }

        private void method_15052(List<WoodlandMansionGenerator.Piece> list, WoodlandMansionGenerator.GenerationPiece generationPiece) {
            list.add(
                new WoodlandMansionGenerator.Piece(
                    this.manager,
                    generationPiece.template,
                    generationPiece.position.offset(generationPiece.rotation.rotate(Direction.EAST), 7),
                    generationPiece.rotation
                )
            );
            generationPiece.position = generationPiece.position.offset(generationPiece.rotation.rotate(Direction.SOUTH), 8);
        }

        private void method_15058(List<WoodlandMansionGenerator.Piece> list, WoodlandMansionGenerator.GenerationPiece generationPiece) {
            generationPiece.position = generationPiece.position.offset(generationPiece.rotation.rotate(Direction.SOUTH), -1);
            list.add(new WoodlandMansionGenerator.Piece(this.manager, "wall_corner", generationPiece.position, generationPiece.rotation));
            generationPiece.position = generationPiece.position.offset(generationPiece.rotation.rotate(Direction.SOUTH), -7);
            generationPiece.position = generationPiece.position.offset(generationPiece.rotation.rotate(Direction.WEST), -6);
            generationPiece.rotation = generationPiece.rotation.rotate(BlockRotation.CLOCKWISE_90);
        }

        private void method_15060(List<WoodlandMansionGenerator.Piece> list, WoodlandMansionGenerator.GenerationPiece generationPiece) {
            generationPiece.position = generationPiece.position.offset(generationPiece.rotation.rotate(Direction.SOUTH), 6);
            generationPiece.position = generationPiece.position.offset(generationPiece.rotation.rotate(Direction.EAST), 8);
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
            boolean staircase
        ) {
            if (direction2 == Direction.EAST && direction == Direction.SOUTH) {
                BlockPos blockPos2 = blockPos.offset(blockRotation.rotate(Direction.EAST), 1);
                list.add(new WoodlandMansionGenerator.Piece(this.manager, roomPool.getMediumFunctionalRoom(this.random, staircase), blockPos2, blockRotation));
            } else if (direction2 == Direction.EAST && direction == Direction.NORTH) {
                BlockPos blockPos3 = blockPos.offset(blockRotation.rotate(Direction.EAST), 1);
                blockPos3 = blockPos3.offset(blockRotation.rotate(Direction.SOUTH), 6);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager, roomPool.getMediumFunctionalRoom(this.random, staircase), blockPos3, blockRotation, BlockMirror.LEFT_RIGHT
                    )
                );
            } else if (direction2 == Direction.WEST && direction == Direction.NORTH) {
                BlockPos blockPos4 = blockPos.offset(blockRotation.rotate(Direction.EAST), 7);
                blockPos4 = blockPos4.offset(blockRotation.rotate(Direction.SOUTH), 6);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager, roomPool.getMediumFunctionalRoom(this.random, staircase), blockPos4, blockRotation.rotate(BlockRotation.CLOCKWISE_180)
                    )
                );
            } else if (direction2 == Direction.WEST && direction == Direction.SOUTH) {
                BlockPos blockPos5 = blockPos.offset(blockRotation.rotate(Direction.EAST), 7);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager, roomPool.getMediumFunctionalRoom(this.random, staircase), blockPos5, blockRotation, BlockMirror.FRONT_BACK
                    )
                );
            } else if (direction2 == Direction.SOUTH && direction == Direction.EAST) {
                BlockPos blockPos6 = blockPos.offset(blockRotation.rotate(Direction.EAST), 1);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager,
                        roomPool.getMediumFunctionalRoom(this.random, staircase),
                        blockPos6,
                        blockRotation.rotate(BlockRotation.CLOCKWISE_90),
                        BlockMirror.LEFT_RIGHT
                    )
                );
            } else if (direction2 == Direction.SOUTH && direction == Direction.WEST) {
                BlockPos blockPos7 = blockPos.offset(blockRotation.rotate(Direction.EAST), 7);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager, roomPool.getMediumFunctionalRoom(this.random, staircase), blockPos7, blockRotation.rotate(BlockRotation.CLOCKWISE_90)
                    )
                );
            } else if (direction2 == Direction.NORTH && direction == Direction.WEST) {
                BlockPos blockPos8 = blockPos.offset(blockRotation.rotate(Direction.EAST), 7);
                blockPos8 = blockPos8.offset(blockRotation.rotate(Direction.SOUTH), 6);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager,
                        roomPool.getMediumFunctionalRoom(this.random, staircase),
                        blockPos8,
                        blockRotation.rotate(BlockRotation.CLOCKWISE_90),
                        BlockMirror.FRONT_BACK
                    )
                );
            } else if (direction2 == Direction.NORTH && direction == Direction.EAST) {
                BlockPos blockPos9 = blockPos.offset(blockRotation.rotate(Direction.EAST), 1);
                blockPos9 = blockPos9.offset(blockRotation.rotate(Direction.SOUTH), 6);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager,
                        roomPool.getMediumFunctionalRoom(this.random, staircase),
                        blockPos9,
                        blockRotation.rotate(BlockRotation.COUNTERCLOCKWISE_90)
                    )
                );
            } else if (direction2 == Direction.SOUTH && direction == Direction.NORTH) {
                BlockPos blockPos10 = blockPos.offset(blockRotation.rotate(Direction.EAST), 1);
                blockPos10 = blockPos10.offset(blockRotation.rotate(Direction.NORTH), 8);
                list.add(new WoodlandMansionGenerator.Piece(this.manager, roomPool.getMediumGenericRoom(this.random, staircase), blockPos10, blockRotation));
            } else if (direction2 == Direction.NORTH && direction == Direction.SOUTH) {
                BlockPos blockPos11 = blockPos.offset(blockRotation.rotate(Direction.EAST), 7);
                blockPos11 = blockPos11.offset(blockRotation.rotate(Direction.SOUTH), 14);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager, roomPool.getMediumGenericRoom(this.random, staircase), blockPos11, blockRotation.rotate(BlockRotation.CLOCKWISE_180)
                    )
                );
            } else if (direction2 == Direction.WEST && direction == Direction.EAST) {
                BlockPos blockPos12 = blockPos.offset(blockRotation.rotate(Direction.EAST), 15);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager, roomPool.getMediumGenericRoom(this.random, staircase), blockPos12, blockRotation.rotate(BlockRotation.CLOCKWISE_90)
                    )
                );
            } else if (direction2 == Direction.EAST && direction == Direction.WEST) {
                BlockPos blockPos13 = blockPos.offset(blockRotation.rotate(Direction.WEST), 7);
                blockPos13 = blockPos13.offset(blockRotation.rotate(Direction.SOUTH), 6);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager,
                        roomPool.getMediumGenericRoom(this.random, staircase),
                        blockPos13,
                        blockRotation.rotate(BlockRotation.COUNTERCLOCKWISE_90)
                    )
                );
            } else if (direction2 == Direction.UP && direction == Direction.EAST) {
                BlockPos blockPos14 = blockPos.offset(blockRotation.rotate(Direction.EAST), 15);
                list.add(
                    new WoodlandMansionGenerator.Piece(
                        this.manager, roomPool.getMediumSecretRoom(this.random), blockPos14, blockRotation.rotate(BlockRotation.CLOCKWISE_90)
                    )
                );
            } else if (direction2 == Direction.UP && direction == Direction.SOUTH) {
                BlockPos blockPos15 = blockPos.offset(blockRotation.rotate(Direction.EAST), 1);
                blockPos15 = blockPos15.offset(blockRotation.rotate(Direction.NORTH), 0);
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

            BlockPos blockPos2 = blockPos.offset(blockRotation.rotate(Direction.EAST), i);
            blockPos2 = blockPos2.offset(blockRotation.rotate(Direction.SOUTH), j);
            list.add(new WoodlandMansionGenerator.Piece(this.manager, roomPool.getBigRoom(this.random), blockPos2, blockRotation2, blockMirror));
        }

        private void addBigSecretRoom(
            List<WoodlandMansionGenerator.Piece> list, BlockPos blockPos, BlockRotation blockRotation, WoodlandMansionGenerator.RoomPool roomPool
        ) {
            BlockPos blockPos2 = blockPos.offset(blockRotation.rotate(Direction.EAST), 1);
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
            super(StructurePieceType.WOODLAND_MANSION, 0);
            this.template = string;
            this.pos = blockPos;
            this.rotation = blockRotation;
            this.mirror = blockMirror;
            this.method_15068(structureManager);
        }

        public Piece(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.WOODLAND_MANSION, compoundTag);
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
        protected void toNbt(CompoundTag tag) {
            super.toNbt(tag);
            tag.putString("Template", this.template);
            tag.putString("Rot", this.placementData.getRotation().name());
            tag.putString("Mi", this.placementData.getMirror().name());
        }

        @Override
        protected void handleMetadata(String metadata, BlockPos pos, IWorld world, Random random, BlockBox boundingBox) {
            if (metadata.startsWith("Chest")) {
                BlockRotation blockRotation = this.placementData.getRotation();
                BlockState blockState = Blocks.CHEST.getDefaultState();
                if ("ChestWest".equals(metadata)) {
                    blockState = blockState.with(ChestBlock.FACING, blockRotation.rotate(Direction.WEST));
                } else if ("ChestEast".equals(metadata)) {
                    blockState = blockState.with(ChestBlock.FACING, blockRotation.rotate(Direction.EAST));
                } else if ("ChestSouth".equals(metadata)) {
                    blockState = blockState.with(ChestBlock.FACING, blockRotation.rotate(Direction.SOUTH));
                } else if ("ChestNorth".equals(metadata)) {
                    blockState = blockState.with(ChestBlock.FACING, blockRotation.rotate(Direction.NORTH));
                }

                this.addChest(world, boundingBox, random, pos, LootTables.WOODLAND_MANSION_CHEST, blockState);
            } else {
                IllagerEntity illagerEntity;
                switch (metadata) {
                    case "Mage":
                        illagerEntity = EntityType.EVOKER.create(world.getWorld());
                        break;
                    case "Warrior":
                        illagerEntity = EntityType.VINDICATOR.create(world.getWorld());
                        break;
                    default:
                        return;
                }

                illagerEntity.setPersistent();
                illagerEntity.refreshPositionAndAngles(pos, 0.0F, 0.0F);
                illagerEntity.initialize(world, world.getLocalDifficulty(new BlockPos(illagerEntity)), SpawnType.STRUCTURE, null, null);
                world.spawnEntity(illagerEntity);
                world.setBlockState(pos, Blocks.AIR.getDefaultState(), 2);
            }
        }
    }

    abstract static class RoomPool {
        private RoomPool() {
        }

        public abstract String getSmallRoom(Random random);

        public abstract String getSmallSecretRoom(Random random);

        public abstract String getMediumFunctionalRoom(Random random, boolean staircase);

        public abstract String getMediumGenericRoom(Random random, boolean staircase);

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
        public String getMediumFunctionalRoom(Random random, boolean staircase) {
            return staircase ? "1x2_c_stairs" : "1x2_c" + (random.nextInt(4) + 1);
        }

        @Override
        public String getMediumGenericRoom(Random random, boolean staircase) {
            return staircase ? "1x2_d_stairs" : "1x2_d" + (random.nextInt(5) + 1);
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
}

