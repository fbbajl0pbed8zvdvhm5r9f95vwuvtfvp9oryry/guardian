package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.RailBlock;
import net.minecraft.block.TorchBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.vehicle.ChestMinecartEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class MineshaftPieces {
    private static final List<LootEntry> LOOT_ENTRIES = Lists.newArrayList(
        new LootEntry(Items.IRON_INGOT, 0, 1, 5, 10),
        new LootEntry(Items.GOLD_INGOT, 0, 1, 3, 5),
        new LootEntry(Items.REDSTONE, 0, 4, 9, 5),
        new LootEntry(Items.DYE, DyeColor.BLUE.getMetadata(), 4, 9, 5),
        new LootEntry(Items.DIAMOND, 0, 1, 2, 3),
        new LootEntry(Items.COAL, 0, 3, 8, 10),
        new LootEntry(Items.BREAD, 0, 1, 3, 15),
        new LootEntry(Items.IRON_PICKAXE, 0, 1, 1, 1),
        new LootEntry(Item.byBlock(Blocks.RAIL), 0, 4, 8, 1),
        new LootEntry(Items.MELON_SEEDS, 0, 2, 4, 10),
        new LootEntry(Items.PUMPKIN_SEEDS, 0, 2, 4, 10),
        new LootEntry(Items.SADDLE, 0, 1, 1, 3),
        new LootEntry(Items.IRON_HORSE_ARMOR, 0, 1, 1, 1)
    );

    public static void register() {
        StructureRegistry.registerPiece(MineshaftPieces.Corridor.class, "MSCorridor");
        StructureRegistry.registerPiece(MineshaftPieces.Crossing.class, "MSCrossing");
        StructureRegistry.registerPiece(MineshaftPieces.Room.class, "MSRoom");
        StructureRegistry.registerPiece(MineshaftPieces.Stairs.class, "MSStairs");
    }

    private static StructurePiece createPiece(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
        int m = random.nextInt(100);
        if (m >= 80) {
            StructureBox structureBox = MineshaftPieces.Crossing.findSize(list, random, i, j, k, direction);
            if (structureBox != null) {
                return new MineshaftPieces.Crossing(l, random, structureBox, direction);
            }
        } else if (m >= 70) {
            StructureBox structureBox2 = MineshaftPieces.Stairs.findSize(list, random, i, j, k, direction);
            if (structureBox2 != null) {
                return new MineshaftPieces.Stairs(l, random, structureBox2, direction);
            }
        } else {
            StructureBox structureBox3 = MineshaftPieces.Corridor.findSize(list, random, i, j, k, direction);
            if (structureBox3 != null) {
                return new MineshaftPieces.Corridor(l, random, structureBox3, direction);
            }
        }

        return null;
    }

    private static StructurePiece generateNextPiece(
        StructurePiece structurePiece, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l
    ) {
        if (l > 8) {
            return null;
        }

        if (Math.abs(i - structurePiece.getBounds().minX) <= 80 && Math.abs(k - structurePiece.getBounds().minZ) <= 80) {
            StructurePiece structurePiece2 = createPiece(list, random, i, j, k, direction, l + 1);
            if (structurePiece2 != null) {
                list.add(structurePiece2);
                structurePiece2.addChildren(structurePiece, list, random);
            }

            return structurePiece2;
        } else {
            return null;
        }
    }

    public static class Corridor extends StructurePiece {
        private boolean hasRails;
        private boolean hasCobwebs;
        private boolean hasSpiderSpawner;
        private int sections;

        public Corridor() {
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            nbtCompound.putBoolean("hr", this.hasRails);
            nbtCompound.putBoolean("sc", this.hasCobwebs);
            nbtCompound.putBoolean("hps", this.hasSpiderSpawner);
            nbtCompound.putInt("Num", this.sections);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound) {
            this.hasRails = nbtCompound.getBoolean("hr");
            this.hasCobwebs = nbtCompound.getBoolean("sc");
            this.hasSpiderSpawner = nbtCompound.getBoolean("hps");
            this.sections = nbtCompound.getInt("Num");
        }

        public Corridor(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.setFacing(direction);
            this.bounds = structureBox;
            this.hasRails = random.nextInt(3) == 0;
            this.hasCobwebs = !this.hasRails && random.nextInt(23) == 0;
            if (this.getFacing().getAxis() == Direction.Axis.Z) {
                this.sections = structureBox.getSpanZ() / 5;
            } else {
                this.sections = structureBox.getSpanX() / 5;
            }
        }

        public static StructureBox findSize(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction) {
            StructureBox structureBox = new StructureBox(i, j, k, i, j + 2, k);

            int l;
            for (l = random.nextInt(3) + 2; l > 0; l--) {
                int m = l * 5;
                switch (direction) {
                    case NORTH:
                        structureBox.maxX = i + 2;
                        structureBox.minZ = k - (m - 1);
                        break;
                    case SOUTH:
                        structureBox.maxX = i + 2;
                        structureBox.maxZ = k + (m - 1);
                        break;
                    case WEST:
                        structureBox.minX = i - (m - 1);
                        structureBox.maxZ = k + 2;
                        break;
                    case EAST:
                        structureBox.maxX = i + (m - 1);
                        structureBox.maxZ = k + 2;
                }

                if (StructurePiece.getIntersectingPiece(list, structureBox) == null) {
                    break;
                }
            }

            return l > 0 ? structureBox : null;
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            int i = this.getGenerationDepth();
            int j = random.nextInt(4);
            Direction direction = this.getFacing();
            if (direction != null) {
                switch (direction) {
                    case NORTH:
                        if (j <= 1) {
                            MineshaftPieces.generateNextPiece(
                                structurePiece, list, random, this.bounds.minX, this.bounds.minY - 1 + random.nextInt(3), this.bounds.minZ - 1, direction, i
                            );
                        } else if (j == 2) {
                            MineshaftPieces.generateNextPiece(
                                structurePiece,
                                list,
                                random,
                                this.bounds.minX - 1,
                                this.bounds.minY - 1 + random.nextInt(3),
                                this.bounds.minZ,
                                Direction.WEST,
                                i
                            );
                        } else {
                            MineshaftPieces.generateNextPiece(
                                structurePiece,
                                list,
                                random,
                                this.bounds.maxX + 1,
                                this.bounds.minY - 1 + random.nextInt(3),
                                this.bounds.minZ,
                                Direction.EAST,
                                i
                            );
                        }
                        break;
                    case SOUTH:
                        if (j <= 1) {
                            MineshaftPieces.generateNextPiece(
                                structurePiece, list, random, this.bounds.minX, this.bounds.minY - 1 + random.nextInt(3), this.bounds.maxZ + 1, direction, i
                            );
                        } else if (j == 2) {
                            MineshaftPieces.generateNextPiece(
                                structurePiece,
                                list,
                                random,
                                this.bounds.minX - 1,
                                this.bounds.minY - 1 + random.nextInt(3),
                                this.bounds.maxZ - 3,
                                Direction.WEST,
                                i
                            );
                        } else {
                            MineshaftPieces.generateNextPiece(
                                structurePiece,
                                list,
                                random,
                                this.bounds.maxX + 1,
                                this.bounds.minY - 1 + random.nextInt(3),
                                this.bounds.maxZ - 3,
                                Direction.EAST,
                                i
                            );
                        }
                        break;
                    case WEST:
                        if (j <= 1) {
                            MineshaftPieces.generateNextPiece(
                                structurePiece, list, random, this.bounds.minX - 1, this.bounds.minY - 1 + random.nextInt(3), this.bounds.minZ, direction, i
                            );
                        } else if (j == 2) {
                            MineshaftPieces.generateNextPiece(
                                structurePiece,
                                list,
                                random,
                                this.bounds.minX,
                                this.bounds.minY - 1 + random.nextInt(3),
                                this.bounds.minZ - 1,
                                Direction.NORTH,
                                i
                            );
                        } else {
                            MineshaftPieces.generateNextPiece(
                                structurePiece,
                                list,
                                random,
                                this.bounds.minX,
                                this.bounds.minY - 1 + random.nextInt(3),
                                this.bounds.maxZ + 1,
                                Direction.SOUTH,
                                i
                            );
                        }
                        break;
                    case EAST:
                        if (j <= 1) {
                            MineshaftPieces.generateNextPiece(
                                structurePiece, list, random, this.bounds.maxX + 1, this.bounds.minY - 1 + random.nextInt(3), this.bounds.minZ, direction, i
                            );
                        } else if (j == 2) {
                            MineshaftPieces.generateNextPiece(
                                structurePiece,
                                list,
                                random,
                                this.bounds.maxX - 3,
                                this.bounds.minY - 1 + random.nextInt(3),
                                this.bounds.minZ - 1,
                                Direction.NORTH,
                                i
                            );
                        } else {
                            MineshaftPieces.generateNextPiece(
                                structurePiece,
                                list,
                                random,
                                this.bounds.maxX - 3,
                                this.bounds.minY - 1 + random.nextInt(3),
                                this.bounds.maxZ + 1,
                                Direction.SOUTH,
                                i
                            );
                        }
                }
            }

            if (i < 8) {
                if (direction != Direction.NORTH && direction != Direction.SOUTH) {
                    for (int m = this.bounds.minX + 3; m + 3 <= this.bounds.maxX; m += 5) {
                        int n = random.nextInt(5);
                        if (n == 0) {
                            MineshaftPieces.generateNextPiece(structurePiece, list, random, m, this.bounds.minY, this.bounds.minZ - 1, Direction.NORTH, i + 1);
                        } else if (n == 1) {
                            MineshaftPieces.generateNextPiece(structurePiece, list, random, m, this.bounds.minY, this.bounds.maxZ + 1, Direction.SOUTH, i + 1);
                        }
                    }
                } else {
                    for (int k = this.bounds.minZ + 3; k + 3 <= this.bounds.maxZ; k += 5) {
                        int l = random.nextInt(5);
                        if (l == 0) {
                            MineshaftPieces.generateNextPiece(structurePiece, list, random, this.bounds.minX - 1, this.bounds.minY, k, Direction.WEST, i + 1);
                        } else if (l == 1) {
                            MineshaftPieces.generateNextPiece(structurePiece, list, random, this.bounds.maxX + 1, this.bounds.minY, k, Direction.EAST, i + 1);
                        }
                    }
                }
            }
        }

        @Override
        protected boolean placeChestWithLoot(World world, StructureBox structureBox, Random random, int i, int j, int k, List<LootEntry> list, int l) {
            BlockPos blockPos = new BlockPos(this.transformX(i, k), this.transformY(j), this.transformZ(i, k));
            if (structureBox.contains(blockPos) && world.getBlockState(blockPos).getBlock().getMaterial() == Material.AIR) {
                BlockState blockState = Blocks.RAIL
                    .defaultState()
                    .set(RailBlock.SHAPE, random.nextBoolean() ? AbstractRailBlock.Shape.NORTH_SOUTH : AbstractRailBlock.Shape.EAST_WEST);
                this.setBlockState(world, blockState, i, j, k, structureBox);
                ChestMinecartEntity chestMinecartEntity = new ChestMinecartEntity(world, blockPos.getX() + 0.5F, blockPos.getY() + 0.5F, blockPos.getZ() + 0.5F);
                LootEntry.addLoot(random, list, chestMinecartEntity, l);
                world.addEntity(chestMinecartEntity);
                return true;
            } else {
                return false;
            }
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.bordersOnLiquids(world, structureBox)) {
                return false;
            }

            int i = 0;
            int j = 2;
            int k = 0;
            int l = 2;
            int m = this.sections * 5 - 1;
            this.fillWithOutline(world, structureBox, 0, 0, 0, 2, 1, m, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillRandomlyWithOutline(world, structureBox, random, 0.8F, 0, 2, 0, 2, 2, m, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            if (this.hasCobwebs) {
                this.fillRandomlyWithOutline(world, structureBox, random, 0.6F, 0, 0, 0, 2, 1, m, Blocks.WEB.defaultState(), Blocks.AIR.defaultState(), false);
            }

            for (int n = 0; n < this.sections; n++) {
                int o = 2 + n * 5;
                this.fillWithOutline(world, structureBox, 0, 0, o, 0, 1, o, Blocks.FENCE.defaultState(), Blocks.AIR.defaultState(), false);
                this.fillWithOutline(world, structureBox, 2, 0, o, 2, 1, o, Blocks.FENCE.defaultState(), Blocks.AIR.defaultState(), false);
                if (random.nextInt(4) == 0) {
                    this.fillWithOutline(world, structureBox, 0, 2, o, 0, 2, o, Blocks.PLANKS.defaultState(), Blocks.AIR.defaultState(), false);
                    this.fillWithOutline(world, structureBox, 2, 2, o, 2, 2, o, Blocks.PLANKS.defaultState(), Blocks.AIR.defaultState(), false);
                } else {
                    this.fillWithOutline(world, structureBox, 0, 2, o, 2, 2, o, Blocks.PLANKS.defaultState(), Blocks.AIR.defaultState(), false);
                }

                this.setBlockStateWithThreshold(world, structureBox, random, 0.1F, 0, 2, o - 1, Blocks.WEB.defaultState());
                this.setBlockStateWithThreshold(world, structureBox, random, 0.1F, 2, 2, o - 1, Blocks.WEB.defaultState());
                this.setBlockStateWithThreshold(world, structureBox, random, 0.1F, 0, 2, o + 1, Blocks.WEB.defaultState());
                this.setBlockStateWithThreshold(world, structureBox, random, 0.1F, 2, 2, o + 1, Blocks.WEB.defaultState());
                this.setBlockStateWithThreshold(world, structureBox, random, 0.05F, 0, 2, o - 2, Blocks.WEB.defaultState());
                this.setBlockStateWithThreshold(world, structureBox, random, 0.05F, 2, 2, o - 2, Blocks.WEB.defaultState());
                this.setBlockStateWithThreshold(world, structureBox, random, 0.05F, 0, 2, o + 2, Blocks.WEB.defaultState());
                this.setBlockStateWithThreshold(world, structureBox, random, 0.05F, 2, 2, o + 2, Blocks.WEB.defaultState());
                this.setBlockStateWithThreshold(
                    world, structureBox, random, 0.05F, 1, 2, o - 1, Blocks.TORCH.defaultState().set(TorchBlock.FACING, Direction.SOUTH)
                );
                this.setBlockStateWithThreshold(
                    world, structureBox, random, 0.05F, 1, 2, o + 1, Blocks.TORCH.defaultState().set(TorchBlock.FACING, Direction.NORTH)
                );
                if (random.nextInt(100) == 0) {
                    this.placeChestWithLoot(
                        world,
                        structureBox,
                        random,
                        2,
                        0,
                        o - 1,
                        LootEntry.addAll(MineshaftPieces.LOOT_ENTRIES, Items.ENCHANTED_BOOK.createLoot(random)),
                        3 + random.nextInt(4)
                    );
                }

                if (random.nextInt(100) == 0) {
                    this.placeChestWithLoot(
                        world,
                        structureBox,
                        random,
                        0,
                        0,
                        o + 1,
                        LootEntry.addAll(MineshaftPieces.LOOT_ENTRIES, Items.ENCHANTED_BOOK.createLoot(random)),
                        3 + random.nextInt(4)
                    );
                }

                if (this.hasCobwebs && !this.hasSpiderSpawner) {
                    int p = this.transformY(0);
                    int q = o - 1 + random.nextInt(3);
                    int r = this.transformX(1, q);
                    q = this.transformZ(1, q);
                    BlockPos blockPos = new BlockPos(r, p, q);
                    if (structureBox.contains(blockPos)) {
                        this.hasSpiderSpawner = true;
                        world.setBlockState(blockPos, Blocks.MOB_SPAWNER.defaultState(), 2);
                        BlockEntity blockEntity = world.getBlockEntity(blockPos);
                        if (blockEntity instanceof MobSpawnerBlockEntity) {
                            ((MobSpawnerBlockEntity)blockEntity).getSpawner().setType("CaveSpider");
                        }
                    }
                }
            }

            for (int s = 0; s <= 2; s++) {
                for (int t = 0; t <= m; t++) {
                    int u = -1;
                    BlockState blockState = this.getBlockState(world, s, u, t, structureBox);
                    if (blockState.getBlock().getMaterial() == Material.AIR) {
                        int v = -1;
                        this.setBlockState(world, Blocks.PLANKS.defaultState(), s, v, t, structureBox);
                    }
                }
            }

            if (this.hasRails) {
                BlockState blockState2 = Blocks.RAIL.defaultState().set(RailBlock.SHAPE, AbstractRailBlock.Shape.NORTH_SOUTH);

                for (int w = 0; w <= m; w++) {
                    BlockState blockState3 = this.getBlockState(world, 1, -1, w, structureBox);
                    if (blockState3.getBlock().getMaterial() != Material.AIR && blockState3.getBlock().isOpaque()) {
                        this.setBlockStateWithThreshold(world, structureBox, random, 0.7F, 1, 0, w, blockState2);
                    }
                }
            }

            return true;
        }
    }

    public static class Crossing extends StructurePiece {
        private Direction direction;
        private boolean hasTwoFloors;

        public Crossing() {
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            nbtCompound.putBoolean("tf", this.hasTwoFloors);
            nbtCompound.putInt("D", this.direction.getIdHorizontal());
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound) {
            this.hasTwoFloors = nbtCompound.getBoolean("tf");
            this.direction = Direction.byIdHorizontal(nbtCompound.getInt("D"));
        }

        public Crossing(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.direction = direction;
            this.bounds = structureBox;
            this.hasTwoFloors = structureBox.getSpanY() > 3;
        }

        public static StructureBox findSize(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction) {
            StructureBox structureBox = new StructureBox(i, j, k, i, j + 2, k);
            if (random.nextInt(4) == 0) {
                structureBox.maxY += 4;
            }

            switch (direction) {
                case NORTH:
                    structureBox.minX = i - 1;
                    structureBox.maxX = i + 3;
                    structureBox.minZ = k - 4;
                    break;
                case SOUTH:
                    structureBox.minX = i - 1;
                    structureBox.maxX = i + 3;
                    structureBox.maxZ = k + 4;
                    break;
                case WEST:
                    structureBox.minX = i - 4;
                    structureBox.minZ = k - 1;
                    structureBox.maxZ = k + 3;
                    break;
                case EAST:
                    structureBox.maxX = i + 4;
                    structureBox.minZ = k - 1;
                    structureBox.maxZ = k + 3;
            }

            return StructurePiece.getIntersectingPiece(list, structureBox) != null ? null : structureBox;
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            int i = this.getGenerationDepth();
            switch (this.direction) {
                case NORTH:
                    MineshaftPieces.generateNextPiece(
                        structurePiece, list, random, this.bounds.minX + 1, this.bounds.minY, this.bounds.minZ - 1, Direction.NORTH, i
                    );
                    MineshaftPieces.generateNextPiece(
                        structurePiece, list, random, this.bounds.minX - 1, this.bounds.minY, this.bounds.minZ + 1, Direction.WEST, i
                    );
                    MineshaftPieces.generateNextPiece(
                        structurePiece, list, random, this.bounds.maxX + 1, this.bounds.minY, this.bounds.minZ + 1, Direction.EAST, i
                    );
                    break;
                case SOUTH:
                    MineshaftPieces.generateNextPiece(
                        structurePiece, list, random, this.bounds.minX + 1, this.bounds.minY, this.bounds.maxZ + 1, Direction.SOUTH, i
                    );
                    MineshaftPieces.generateNextPiece(
                        structurePiece, list, random, this.bounds.minX - 1, this.bounds.minY, this.bounds.minZ + 1, Direction.WEST, i
                    );
                    MineshaftPieces.generateNextPiece(
                        structurePiece, list, random, this.bounds.maxX + 1, this.bounds.minY, this.bounds.minZ + 1, Direction.EAST, i
                    );
                    break;
                case WEST:
                    MineshaftPieces.generateNextPiece(
                        structurePiece, list, random, this.bounds.minX + 1, this.bounds.minY, this.bounds.minZ - 1, Direction.NORTH, i
                    );
                    MineshaftPieces.generateNextPiece(
                        structurePiece, list, random, this.bounds.minX + 1, this.bounds.minY, this.bounds.maxZ + 1, Direction.SOUTH, i
                    );
                    MineshaftPieces.generateNextPiece(
                        structurePiece, list, random, this.bounds.minX - 1, this.bounds.minY, this.bounds.minZ + 1, Direction.WEST, i
                    );
                    break;
                case EAST:
                    MineshaftPieces.generateNextPiece(
                        structurePiece, list, random, this.bounds.minX + 1, this.bounds.minY, this.bounds.minZ - 1, Direction.NORTH, i
                    );
                    MineshaftPieces.generateNextPiece(
                        structurePiece, list, random, this.bounds.minX + 1, this.bounds.minY, this.bounds.maxZ + 1, Direction.SOUTH, i
                    );
                    MineshaftPieces.generateNextPiece(
                        structurePiece, list, random, this.bounds.maxX + 1, this.bounds.minY, this.bounds.minZ + 1, Direction.EAST, i
                    );
            }

            if (this.hasTwoFloors) {
                if (random.nextBoolean()) {
                    MineshaftPieces.generateNextPiece(
                        structurePiece, list, random, this.bounds.minX + 1, this.bounds.minY + 3 + 1, this.bounds.minZ - 1, Direction.NORTH, i
                    );
                }

                if (random.nextBoolean()) {
                    MineshaftPieces.generateNextPiece(
                        structurePiece, list, random, this.bounds.minX - 1, this.bounds.minY + 3 + 1, this.bounds.minZ + 1, Direction.WEST, i
                    );
                }

                if (random.nextBoolean()) {
                    MineshaftPieces.generateNextPiece(
                        structurePiece, list, random, this.bounds.maxX + 1, this.bounds.minY + 3 + 1, this.bounds.minZ + 1, Direction.EAST, i
                    );
                }

                if (random.nextBoolean()) {
                    MineshaftPieces.generateNextPiece(
                        structurePiece, list, random, this.bounds.minX + 1, this.bounds.minY + 3 + 1, this.bounds.maxZ + 1, Direction.SOUTH, i
                    );
                }
            }
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.bordersOnLiquids(world, structureBox)) {
                return false;
            }

            if (this.hasTwoFloors) {
                this.fillWithOutline(
                    world,
                    structureBox,
                    this.bounds.minX + 1,
                    this.bounds.minY,
                    this.bounds.minZ,
                    this.bounds.maxX - 1,
                    this.bounds.minY + 3 - 1,
                    this.bounds.maxZ,
                    Blocks.AIR.defaultState(),
                    Blocks.AIR.defaultState(),
                    false
                );
                this.fillWithOutline(
                    world,
                    structureBox,
                    this.bounds.minX,
                    this.bounds.minY,
                    this.bounds.minZ + 1,
                    this.bounds.maxX,
                    this.bounds.minY + 3 - 1,
                    this.bounds.maxZ - 1,
                    Blocks.AIR.defaultState(),
                    Blocks.AIR.defaultState(),
                    false
                );
                this.fillWithOutline(
                    world,
                    structureBox,
                    this.bounds.minX + 1,
                    this.bounds.maxY - 2,
                    this.bounds.minZ,
                    this.bounds.maxX - 1,
                    this.bounds.maxY,
                    this.bounds.maxZ,
                    Blocks.AIR.defaultState(),
                    Blocks.AIR.defaultState(),
                    false
                );
                this.fillWithOutline(
                    world,
                    structureBox,
                    this.bounds.minX,
                    this.bounds.maxY - 2,
                    this.bounds.minZ + 1,
                    this.bounds.maxX,
                    this.bounds.maxY,
                    this.bounds.maxZ - 1,
                    Blocks.AIR.defaultState(),
                    Blocks.AIR.defaultState(),
                    false
                );
                this.fillWithOutline(
                    world,
                    structureBox,
                    this.bounds.minX + 1,
                    this.bounds.minY + 3,
                    this.bounds.minZ + 1,
                    this.bounds.maxX - 1,
                    this.bounds.minY + 3,
                    this.bounds.maxZ - 1,
                    Blocks.AIR.defaultState(),
                    Blocks.AIR.defaultState(),
                    false
                );
            } else {
                this.fillWithOutline(
                    world,
                    structureBox,
                    this.bounds.minX + 1,
                    this.bounds.minY,
                    this.bounds.minZ,
                    this.bounds.maxX - 1,
                    this.bounds.maxY,
                    this.bounds.maxZ,
                    Blocks.AIR.defaultState(),
                    Blocks.AIR.defaultState(),
                    false
                );
                this.fillWithOutline(
                    world,
                    structureBox,
                    this.bounds.minX,
                    this.bounds.minY,
                    this.bounds.minZ + 1,
                    this.bounds.maxX,
                    this.bounds.maxY,
                    this.bounds.maxZ - 1,
                    Blocks.AIR.defaultState(),
                    Blocks.AIR.defaultState(),
                    false
                );
            }

            this.fillWithOutline(
                world,
                structureBox,
                this.bounds.minX + 1,
                this.bounds.minY,
                this.bounds.minZ + 1,
                this.bounds.minX + 1,
                this.bounds.maxY,
                this.bounds.minZ + 1,
                Blocks.PLANKS.defaultState(),
                Blocks.AIR.defaultState(),
                false
            );
            this.fillWithOutline(
                world,
                structureBox,
                this.bounds.minX + 1,
                this.bounds.minY,
                this.bounds.maxZ - 1,
                this.bounds.minX + 1,
                this.bounds.maxY,
                this.bounds.maxZ - 1,
                Blocks.PLANKS.defaultState(),
                Blocks.AIR.defaultState(),
                false
            );
            this.fillWithOutline(
                world,
                structureBox,
                this.bounds.maxX - 1,
                this.bounds.minY,
                this.bounds.minZ + 1,
                this.bounds.maxX - 1,
                this.bounds.maxY,
                this.bounds.minZ + 1,
                Blocks.PLANKS.defaultState(),
                Blocks.AIR.defaultState(),
                false
            );
            this.fillWithOutline(
                world,
                structureBox,
                this.bounds.maxX - 1,
                this.bounds.minY,
                this.bounds.maxZ - 1,
                this.bounds.maxX - 1,
                this.bounds.maxY,
                this.bounds.maxZ - 1,
                Blocks.PLANKS.defaultState(),
                Blocks.AIR.defaultState(),
                false
            );

            for (int i = this.bounds.minX; i <= this.bounds.maxX; i++) {
                for (int j = this.bounds.minZ; j <= this.bounds.maxZ; j++) {
                    if (this.getBlockState(world, i, this.bounds.minY - 1, j, structureBox).getBlock().getMaterial() == Material.AIR) {
                        this.setBlockState(world, Blocks.PLANKS.defaultState(), i, this.bounds.minY - 1, j, structureBox);
                    }
                }
            }

            return true;
        }
    }

    public static class Room extends StructurePiece {
        private List<StructureBox> entrances = Lists.newLinkedList();

        public Room() {
        }

        public Room(int i, Random random, int j, int k) {
            super(i);
            this.bounds = new StructureBox(j, 50, k, j + 7 + random.nextInt(6), 54 + random.nextInt(6), k + 7 + random.nextInt(6));
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            int i = this.getGenerationDepth();
            int j = this.bounds.getSpanY() - 3 - 1;
            if (j <= 0) {
                j = 1;
            }

            int k = 0;

            while (k < this.bounds.getSpanX()) {
                k += random.nextInt(this.bounds.getSpanX());
                if (k + 3 > this.bounds.getSpanX()) {
                    break;
                }

                StructurePiece structurePiece2 = MineshaftPieces.generateNextPiece(
                    structurePiece, list, random, this.bounds.minX + k, this.bounds.minY + random.nextInt(j) + 1, this.bounds.minZ - 1, Direction.NORTH, i
                );
                if (structurePiece2 != null) {
                    StructureBox structureBox = structurePiece2.getBounds();
                    this.entrances
                        .add(
                            new StructureBox(structureBox.minX, structureBox.minY, this.bounds.minZ, structureBox.maxX, structureBox.maxY, this.bounds.minZ + 1)
                        );
                }

                k += 4;
            }

            k = 0;

            while (k < this.bounds.getSpanX()) {
                k += random.nextInt(this.bounds.getSpanX());
                if (k + 3 > this.bounds.getSpanX()) {
                    break;
                }

                StructurePiece structurePiece3 = MineshaftPieces.generateNextPiece(
                    structurePiece, list, random, this.bounds.minX + k, this.bounds.minY + random.nextInt(j) + 1, this.bounds.maxZ + 1, Direction.SOUTH, i
                );
                if (structurePiece3 != null) {
                    StructureBox structureBox2 = structurePiece3.getBounds();
                    this.entrances
                        .add(
                            new StructureBox(
                                structureBox2.minX, structureBox2.minY, this.bounds.maxZ - 1, structureBox2.maxX, structureBox2.maxY, this.bounds.maxZ
                            )
                        );
                }

                k += 4;
            }

            k = 0;

            while (k < this.bounds.getSpanZ()) {
                k += random.nextInt(this.bounds.getSpanZ());
                if (k + 3 > this.bounds.getSpanZ()) {
                    break;
                }

                StructurePiece structurePiece4 = MineshaftPieces.generateNextPiece(
                    structurePiece, list, random, this.bounds.minX - 1, this.bounds.minY + random.nextInt(j) + 1, this.bounds.minZ + k, Direction.WEST, i
                );
                if (structurePiece4 != null) {
                    StructureBox structureBox3 = structurePiece4.getBounds();
                    this.entrances
                        .add(
                            new StructureBox(
                                this.bounds.minX, structureBox3.minY, structureBox3.minZ, this.bounds.minX + 1, structureBox3.maxY, structureBox3.maxZ
                            )
                        );
                }

                k += 4;
            }

            k = 0;

            while (k < this.bounds.getSpanZ()) {
                k += random.nextInt(this.bounds.getSpanZ());
                if (k + 3 > this.bounds.getSpanZ()) {
                    break;
                }

                StructurePiece structurePiece5 = MineshaftPieces.generateNextPiece(
                    structurePiece, list, random, this.bounds.maxX + 1, this.bounds.minY + random.nextInt(j) + 1, this.bounds.minZ + k, Direction.EAST, i
                );
                if (structurePiece5 != null) {
                    StructureBox structureBox4 = structurePiece5.getBounds();
                    this.entrances
                        .add(
                            new StructureBox(
                                this.bounds.maxX - 1, structureBox4.minY, structureBox4.minZ, this.bounds.maxX, structureBox4.maxY, structureBox4.maxZ
                            )
                        );
                }

                k += 4;
            }
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.bordersOnLiquids(world, structureBox)) {
                return false;
            }

            this.fillWithOutline(
                world,
                structureBox,
                this.bounds.minX,
                this.bounds.minY,
                this.bounds.minZ,
                this.bounds.maxX,
                this.bounds.minY,
                this.bounds.maxZ,
                Blocks.DIRT.defaultState(),
                Blocks.AIR.defaultState(),
                true
            );
            this.fillWithOutline(
                world,
                structureBox,
                this.bounds.minX,
                this.bounds.minY + 1,
                this.bounds.minZ,
                this.bounds.maxX,
                Math.min(this.bounds.minY + 3, this.bounds.maxY),
                this.bounds.maxZ,
                Blocks.AIR.defaultState(),
                Blocks.AIR.defaultState(),
                false
            );

            for (StructureBox structureBox2 : this.entrances) {
                this.fillWithOutline(
                    world,
                    structureBox,
                    structureBox2.minX,
                    structureBox2.maxY - 2,
                    structureBox2.minZ,
                    structureBox2.maxX,
                    structureBox2.maxY,
                    structureBox2.maxZ,
                    Blocks.AIR.defaultState(),
                    Blocks.AIR.defaultState(),
                    false
                );
            }

            this.placeUpperHemisphere(
                world,
                structureBox,
                this.bounds.minX,
                this.bounds.minY + 4,
                this.bounds.minZ,
                this.bounds.maxX,
                this.bounds.maxY,
                this.bounds.maxZ,
                Blocks.AIR.defaultState(),
                false
            );
            return true;
        }

        @Override
        public void move(int i, int j, int k) {
            super.move(i, j, k);

            for (StructureBox structureBox : this.entrances) {
                structureBox.move(i, j, k);
            }
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            NbtList nbtList = new NbtList();

            for (StructureBox structureBox : this.entrances) {
                nbtList.addElement(structureBox.toNbt());
            }

            nbtCompound.put("Entrances", nbtList);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound) {
            NbtList nbtList = nbtCompound.getList("Entrances", 11);

            for (int i = 0; i < nbtList.size(); i++) {
                this.entrances.add(new StructureBox(nbtList.getIntArray(i)));
            }
        }
    }

    public static class Stairs extends StructurePiece {
        public Stairs() {
        }

        public Stairs(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.setFacing(direction);
            this.bounds = structureBox;
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound) {
        }

        public static StructureBox findSize(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction) {
            StructureBox structureBox = new StructureBox(i, j - 5, k, i, j + 2, k);
            switch (direction) {
                case NORTH:
                    structureBox.maxX = i + 2;
                    structureBox.minZ = k - 8;
                    break;
                case SOUTH:
                    structureBox.maxX = i + 2;
                    structureBox.maxZ = k + 8;
                    break;
                case WEST:
                    structureBox.minX = i - 8;
                    structureBox.maxZ = k + 2;
                    break;
                case EAST:
                    structureBox.maxX = i + 8;
                    structureBox.maxZ = k + 2;
            }

            return StructurePiece.getIntersectingPiece(list, structureBox) != null ? null : structureBox;
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            int i = this.getGenerationDepth();
            Direction direction = this.getFacing();
            if (direction != null) {
                switch (direction) {
                    case NORTH:
                        MineshaftPieces.generateNextPiece(
                            structurePiece, list, random, this.bounds.minX, this.bounds.minY, this.bounds.minZ - 1, Direction.NORTH, i
                        );
                        break;
                    case SOUTH:
                        MineshaftPieces.generateNextPiece(
                            structurePiece, list, random, this.bounds.minX, this.bounds.minY, this.bounds.maxZ + 1, Direction.SOUTH, i
                        );
                        break;
                    case WEST:
                        MineshaftPieces.generateNextPiece(
                            structurePiece, list, random, this.bounds.minX - 1, this.bounds.minY, this.bounds.minZ, Direction.WEST, i
                        );
                        break;
                    case EAST:
                        MineshaftPieces.generateNextPiece(
                            structurePiece, list, random, this.bounds.maxX + 1, this.bounds.minY, this.bounds.minZ, Direction.EAST, i
                        );
                }
            }
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            if (this.bordersOnLiquids(world, structureBox)) {
                return false;
            }

            this.fillWithOutline(world, structureBox, 0, 5, 0, 2, 7, 1, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 7, 2, 2, 8, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);

            for (int i = 0; i < 5; i++) {
                this.fillWithOutline(
                    world, structureBox, 0, 5 - i - (i < 4 ? 1 : 0), 2 + i, 2, 7 - i, 2 + i, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false
                );
            }

            return true;
        }
    }
}

