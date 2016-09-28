package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.PlanksBlock;
import net.minecraft.block.RailBlock;
import net.minecraft.block.TorchBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entities;
import net.minecraft.entity.living.mob.monster.CaveSpiderEntity;
import net.minecraft.entity.vehicle.ChestMinecartEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.structure.template.StructureManager;

public class MineshaftPieces {
    public static void register() {
        StructureRegistry.registerPiece(MineshaftPieces.Corridor.class, "MSCorridor");
        StructureRegistry.registerPiece(MineshaftPieces.Crossing.class, "MSCrossing");
        StructureRegistry.registerPiece(MineshaftPieces.Room.class, "MSRoom");
        StructureRegistry.registerPiece(MineshaftPieces.Stairs.class, "MSStairs");
    }

    private static MineshaftPieces.MineshaftPiece createPiece(
        List<StructurePiece> list, Random random, int i, int j, int k, @Nullable Direction direction, int l, MineshaftStructure.Variant variant
    ) {
        int m = random.nextInt(100);
        if (m >= 80) {
            StructureBox structureBox = MineshaftPieces.Crossing.findSize(list, random, i, j, k, direction);
            if (structureBox != null) {
                return new MineshaftPieces.Crossing(l, random, structureBox, direction, variant);
            }
        } else if (m >= 70) {
            StructureBox structureBox2 = MineshaftPieces.Stairs.findSize(list, random, i, j, k, direction);
            if (structureBox2 != null) {
                return new MineshaftPieces.Stairs(l, random, structureBox2, direction, variant);
            }
        } else {
            StructureBox structureBox3 = MineshaftPieces.Corridor.findSize(list, random, i, j, k, direction);
            if (structureBox3 != null) {
                return new MineshaftPieces.Corridor(l, random, structureBox3, direction, variant);
            }
        }

        return null;
    }

    private static MineshaftPieces.MineshaftPiece generateNextPiece(
        StructurePiece structurePiece, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l
    ) {
        if (l > 8) {
            return null;
        }

        if (Math.abs(i - structurePiece.getBounds().minX) <= 80 && Math.abs(k - structurePiece.getBounds().minZ) <= 80) {
            MineshaftStructure.Variant variant = ((MineshaftPieces.MineshaftPiece)structurePiece).variant;
            MineshaftPieces.MineshaftPiece mineshaftPiece = createPiece(list, random, i, j, k, direction, l + 1, variant);
            if (mineshaftPiece != null) {
                list.add(mineshaftPiece);
                mineshaftPiece.addChildren(structurePiece, list, random);
            }

            return mineshaftPiece;
        } else {
            return null;
        }
    }

    public static class Corridor extends MineshaftPieces.MineshaftPiece {
        private boolean hasRails;
        private boolean hasCobwebs;
        private boolean hasSpiderSpawner;
        private int sections;

        public Corridor() {
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putBoolean("hr", this.hasRails);
            nbtCompound.putBoolean("sc", this.hasCobwebs);
            nbtCompound.putBoolean("hps", this.hasSpiderSpawner);
            nbtCompound.putInt("Num", this.sections);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.hasRails = nbtCompound.getBoolean("hr");
            this.hasCobwebs = nbtCompound.getBoolean("sc");
            this.hasSpiderSpawner = nbtCompound.getBoolean("hps");
            this.sections = nbtCompound.getInt("Num");
        }

        public Corridor(int i, Random random, StructureBox structureBox, Direction direction, MineshaftStructure.Variant variant) {
            super(i, variant);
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
                    default:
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
                    default:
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
        protected boolean placeChestWithLoot(World world, StructureBox structureBox, Random random, int i, int j, int k, Identifier identifier) {
            BlockPos blockPos = new BlockPos(this.transformX(i, k), this.transformY(j), this.transformZ(i, k));
            if (structureBox.contains(blockPos)
                && world.getBlockState(blockPos).getMaterial() == Material.AIR
                && world.getBlockState(blockPos.down()).getMaterial() != Material.AIR) {
                BlockState blockState = Blocks.RAIL
                    .defaultState()
                    .set(RailBlock.SHAPE, random.nextBoolean() ? AbstractRailBlock.Shape.NORTH_SOUTH : AbstractRailBlock.Shape.EAST_WEST);
                this.setBlockState(world, blockState, i, j, k, structureBox);
                ChestMinecartEntity chestMinecartEntity = new ChestMinecartEntity(world, blockPos.getX() + 0.5F, blockPos.getY() + 0.5F, blockPos.getZ() + 0.5F);
                chestMinecartEntity.setLoot(identifier, random.nextLong());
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
            BlockState blockState = this.getPlanks();
            this.fillWithOutline(world, structureBox, 0, 0, 0, 2, 1, m, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillRandomlyWithOutline(world, structureBox, random, 0.8F, 0, 2, 0, 2, 2, m, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false, 0);
            if (this.hasCobwebs) {
                this.fillRandomlyWithOutline(
                    world, structureBox, random, 0.6F, 0, 0, 0, 2, 1, m, Blocks.WEB.defaultState(), Blocks.AIR.defaultState(), false, 8
                );
            }

            for (int n = 0; n < this.sections; n++) {
                int o = 2 + n * 5;
                this.placeSupport(world, structureBox, 0, 0, o, 2, 2, random);
                this.placeCobweb(world, structureBox, random, 0.1F, 0, 2, o - 1);
                this.placeCobweb(world, structureBox, random, 0.1F, 2, 2, o - 1);
                this.placeCobweb(world, structureBox, random, 0.1F, 0, 2, o + 1);
                this.placeCobweb(world, structureBox, random, 0.1F, 2, 2, o + 1);
                this.placeCobweb(world, structureBox, random, 0.05F, 0, 2, o - 2);
                this.placeCobweb(world, structureBox, random, 0.05F, 2, 2, o - 2);
                this.placeCobweb(world, structureBox, random, 0.05F, 0, 2, o + 2);
                this.placeCobweb(world, structureBox, random, 0.05F, 2, 2, o + 2);
                if (random.nextInt(100) == 0) {
                    this.placeChestWithLoot(world, structureBox, random, 2, 0, o - 1, BuiltInLootTables.ABANDONED_MINESHAFT);
                }

                if (random.nextInt(100) == 0) {
                    this.placeChestWithLoot(world, structureBox, random, 0, 0, o + 1, BuiltInLootTables.ABANDONED_MINESHAFT);
                }

                if (this.hasCobwebs && !this.hasSpiderSpawner) {
                    int p = this.transformY(0);
                    int q = o - 1 + random.nextInt(3);
                    int r = this.transformX(1, q);
                    int s = this.transformZ(1, q);
                    BlockPos blockPos = new BlockPos(r, p, s);
                    if (structureBox.contains(blockPos) && this.getLight(world, 1, 0, q, structureBox) < 8) {
                        this.hasSpiderSpawner = true;
                        world.setBlockState(blockPos, Blocks.MOB_SPAWNER.defaultState(), 2);
                        BlockEntity blockEntity = world.getBlockEntity(blockPos);
                        if (blockEntity instanceof MobSpawnerBlockEntity) {
                            ((MobSpawnerBlockEntity)blockEntity).getSpawner().setEntityId(Entities.getId(CaveSpiderEntity.class));
                        }
                    }
                }
            }

            for (int t = 0; t <= 2; t++) {
                for (int u = 0; u <= m; u++) {
                    int v = -1;
                    BlockState blockState2 = this.getBlockState(world, t, -1, u, structureBox);
                    if (blockState2.getMaterial() == Material.AIR && this.getLight(world, t, -1, u, structureBox) < 8) {
                        int w = -1;
                        this.setBlockState(world, blockState, t, -1, u, structureBox);
                    }
                }
            }

            if (this.hasRails) {
                BlockState blockState3 = Blocks.RAIL.defaultState().set(RailBlock.SHAPE, AbstractRailBlock.Shape.NORTH_SOUTH);

                for (int x = 0; x <= m; x++) {
                    BlockState blockState4 = this.getBlockState(world, 1, -1, x, structureBox);
                    if (blockState4.getMaterial() != Material.AIR && blockState4.isOpaque()) {
                        float f = this.getLight(world, 1, 0, x, structureBox) > 8 ? 0.9F : 0.7F;
                        this.setBlockStateWithThreshold(world, structureBox, random, f, 1, 0, x, blockState3);
                    }
                }
            }

            return true;
        }

        private void placeSupport(World world, StructureBox structureBox, int i, int j, int k, int l, int m, Random random) {
            if (this.canPlaceSupport(world, structureBox, i, m, l, k)) {
                BlockState blockState = this.getPlanks();
                BlockState blockState2 = this.getFence();
                BlockState blockState3 = Blocks.AIR.defaultState();
                this.fillWithOutline(world, structureBox, i, j, k, i, l - 1, k, blockState2, blockState3, false);
                this.fillWithOutline(world, structureBox, m, j, k, m, l - 1, k, blockState2, blockState3, false);
                if (random.nextInt(4) == 0) {
                    this.fillWithOutline(world, structureBox, i, l, k, i, l, k, blockState, blockState3, false);
                    this.fillWithOutline(world, structureBox, m, l, k, m, l, k, blockState, blockState3, false);
                } else {
                    this.fillWithOutline(world, structureBox, i, l, k, m, l, k, blockState, blockState3, false);
                    this.setBlockStateWithThreshold(
                        world, structureBox, random, 0.05F, i + 1, l, k - 1, Blocks.TORCH.defaultState().set(TorchBlock.FACING, Direction.NORTH)
                    );
                    this.setBlockStateWithThreshold(
                        world, structureBox, random, 0.05F, i + 1, l, k + 1, Blocks.TORCH.defaultState().set(TorchBlock.FACING, Direction.SOUTH)
                    );
                }
            }
        }

        private void placeCobweb(World world, StructureBox structureBox, Random random, float f, int i, int j, int k) {
            if (this.getLight(world, i, j, k, structureBox) < 8) {
                this.setBlockStateWithThreshold(world, structureBox, random, f, i, j, k, Blocks.WEB.defaultState());
            }
        }
    }

    public static class Crossing extends MineshaftPieces.MineshaftPiece {
        private Direction direction;
        private boolean hasTwoFloors;

        public Crossing() {
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putBoolean("tf", this.hasTwoFloors);
            nbtCompound.putInt("D", this.direction.getIdHorizontal());
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.hasTwoFloors = nbtCompound.getBoolean("tf");
            this.direction = Direction.byIdHorizontal(nbtCompound.getInt("D"));
        }

        public Crossing(int i, Random random, StructureBox structureBox, @Nullable Direction direction, MineshaftStructure.Variant variant) {
            super(i, variant);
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
                default:
                    structureBox.minX = i - 1;
                    structureBox.maxX = i + 3;
                    structureBox.minZ = k - 4;
                    break;
                case SOUTH:
                    structureBox.minX = i - 1;
                    structureBox.maxX = i + 3;
                    structureBox.maxZ = k + 3 + 1;
                    break;
                case WEST:
                    structureBox.minX = i - 4;
                    structureBox.minZ = k - 1;
                    structureBox.maxZ = k + 3;
                    break;
                case EAST:
                    structureBox.maxX = i + 3 + 1;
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
                default:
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

            BlockState blockState = this.getPlanks();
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

            this.placeSupportPillar(world, structureBox, this.bounds.minX + 1, this.bounds.minY, this.bounds.minZ + 1, this.bounds.maxY);
            this.placeSupportPillar(world, structureBox, this.bounds.minX + 1, this.bounds.minY, this.bounds.maxZ - 1, this.bounds.maxY);
            this.placeSupportPillar(world, structureBox, this.bounds.maxX - 1, this.bounds.minY, this.bounds.minZ + 1, this.bounds.maxY);
            this.placeSupportPillar(world, structureBox, this.bounds.maxX - 1, this.bounds.minY, this.bounds.maxZ - 1, this.bounds.maxY);

            for (int i = this.bounds.minX; i <= this.bounds.maxX; i++) {
                for (int j = this.bounds.minZ; j <= this.bounds.maxZ; j++) {
                    if (this.getBlockState(world, i, this.bounds.minY - 1, j, structureBox).getMaterial() == Material.AIR
                        && this.getLight(world, i, this.bounds.minY - 1, j, structureBox) < 8) {
                        this.setBlockState(world, blockState, i, this.bounds.minY - 1, j, structureBox);
                    }
                }
            }

            return true;
        }

        private void placeSupportPillar(World world, StructureBox structureBox, int i, int j, int k, int l) {
            if (this.getBlockState(world, i, l + 1, k, structureBox).getMaterial() != Material.AIR) {
                this.fillWithOutline(world, structureBox, i, j, k, i, l, k, this.getPlanks(), Blocks.AIR.defaultState(), false);
            }
        }
    }

    abstract static class MineshaftPiece extends StructurePiece {
        protected MineshaftStructure.Variant variant;

        public MineshaftPiece() {
        }

        public MineshaftPiece(int i, MineshaftStructure.Variant variant) {
            super(i);
            this.variant = variant;
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            nbtCompound.putInt("MST", this.variant.ordinal());
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            this.variant = MineshaftStructure.Variant.byIndex(nbtCompound.getInt("MST"));
        }

        protected BlockState getPlanks() {
            switch (this.variant) {
                case NORMAL:
                default:
                    return Blocks.PLANKS.defaultState();
                case MESA:
                    return Blocks.PLANKS.defaultState().set(PlanksBlock.VARIANT, PlanksBlock.Variant.DARK_OAK);
            }
        }

        protected BlockState getFence() {
            switch (this.variant) {
                case NORMAL:
                default:
                    return Blocks.FENCE.defaultState();
                case MESA:
                    return Blocks.DARK_OAK_FENCE.defaultState();
            }
        }

        protected boolean canPlaceSupport(World world, StructureBox structureBox, int i, int j, int k, int l) {
            for (int m = i; m <= j; m++) {
                if (this.getBlockState(world, m, k + 1, l, structureBox).getMaterial() == Material.AIR) {
                    return false;
                }
            }

            return true;
        }
    }

    public static class Room extends MineshaftPieces.MineshaftPiece {
        private final List<StructureBox> entrances = Lists.newLinkedList();

        public Room() {
        }

        public Room(int i, Random random, int j, int k, MineshaftStructure.Variant variant) {
            super(i, variant);
            this.variant = variant;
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

                MineshaftPieces.MineshaftPiece mineshaftPiece = MineshaftPieces.generateNextPiece(
                    structurePiece, list, random, this.bounds.minX + k, this.bounds.minY + random.nextInt(j) + 1, this.bounds.minZ - 1, Direction.NORTH, i
                );
                if (mineshaftPiece != null) {
                    StructureBox structureBox = mineshaftPiece.getBounds();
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

                MineshaftPieces.MineshaftPiece mineshaftPiece2 = MineshaftPieces.generateNextPiece(
                    structurePiece, list, random, this.bounds.minX + k, this.bounds.minY + random.nextInt(j) + 1, this.bounds.maxZ + 1, Direction.SOUTH, i
                );
                if (mineshaftPiece2 != null) {
                    StructureBox structureBox2 = mineshaftPiece2.getBounds();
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

                MineshaftPieces.MineshaftPiece mineshaftPiece3 = MineshaftPieces.generateNextPiece(
                    structurePiece, list, random, this.bounds.minX - 1, this.bounds.minY + random.nextInt(j) + 1, this.bounds.minZ + k, Direction.WEST, i
                );
                if (mineshaftPiece3 != null) {
                    StructureBox structureBox3 = mineshaftPiece3.getBounds();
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

                StructurePiece structurePiece2 = MineshaftPieces.generateNextPiece(
                    structurePiece, list, random, this.bounds.maxX + 1, this.bounds.minY + random.nextInt(j) + 1, this.bounds.minZ + k, Direction.EAST, i
                );
                if (structurePiece2 != null) {
                    StructureBox structureBox4 = structurePiece2.getBounds();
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
            super.writeNbt(nbtCompound);
            NbtList nbtList = new NbtList();

            for (StructureBox structureBox : this.entrances) {
                nbtList.addElement(structureBox.toNbt());
            }

            nbtCompound.put("Entrances", nbtList);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            NbtList nbtList = nbtCompound.getList("Entrances", 11);

            for (int i = 0; i < nbtList.size(); i++) {
                this.entrances.add(new StructureBox(nbtList.getIntArray(i)));
            }
        }
    }

    public static class Stairs extends MineshaftPieces.MineshaftPiece {
        public Stairs() {
        }

        public Stairs(int i, Random random, StructureBox structureBox, Direction direction, MineshaftStructure.Variant variant) {
            super(i, variant);
            this.setFacing(direction);
            this.bounds = structureBox;
        }

        public static StructureBox findSize(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction) {
            StructureBox structureBox = new StructureBox(i, j - 5, k, i, j + 2, k);
            switch (direction) {
                case NORTH:
                default:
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
                    default:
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

