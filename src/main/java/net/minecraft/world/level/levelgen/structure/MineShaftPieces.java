package net.minecraft.world.level.levelgen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.MineshaftFeature;
import net.minecraft.world.level.levelgen.feature.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class MineShaftPieces {
    private static MineShaftPieces.MineShaftPiece createRandomShaftPiece(
        List<StructurePiece> list, Random random, int i, int j, int k, @Nullable Direction direction, int l, MineshaftFeature.Type type
    ) {
        int m = random.nextInt(100);
        if (m >= 80) {
            BoundingBox boundingBox = MineShaftPieces.MineShaftCrossing.findCrossing(list, random, i, j, k, direction);
            if (boundingBox != null) {
                return new MineShaftPieces.MineShaftCrossing(l, boundingBox, direction, type);
            }
        } else if (m >= 70) {
            BoundingBox boundingBox2 = MineShaftPieces.MineShaftStairs.findStairs(list, random, i, j, k, direction);
            if (boundingBox2 != null) {
                return new MineShaftPieces.MineShaftStairs(l, boundingBox2, direction, type);
            }
        } else {
            BoundingBox boundingBox3 = MineShaftPieces.MineShaftCorridor.findCorridorSize(list, random, i, j, k, direction);
            if (boundingBox3 != null) {
                return new MineShaftPieces.MineShaftCorridor(l, random, boundingBox3, direction, type);
            }
        }

        return null;
    }

    private static MineShaftPieces.MineShaftPiece generateAndAddPiece(
        StructurePiece structurePiece, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l
    ) {
        if (l > 8) {
            return null;
        }

        if (Math.abs(i - structurePiece.getBoundingBox().x0) <= 80 && Math.abs(k - structurePiece.getBoundingBox().z0) <= 80) {
            MineshaftFeature.Type type = ((MineShaftPieces.MineShaftPiece)structurePiece).type;
            MineShaftPieces.MineShaftPiece mineShaftPiece = createRandomShaftPiece(list, random, i, j, k, direction, l + 1, type);
            if (mineShaftPiece != null) {
                list.add(mineShaftPiece);
                mineShaftPiece.addChildren(structurePiece, list, random);
            }

            return mineShaftPiece;
        } else {
            return null;
        }
    }

    public static class MineShaftCorridor extends MineShaftPieces.MineShaftPiece {
        private final boolean hasRails;
        private final boolean spiderCorridor;
        private boolean hasPlacedSpider;
        private final int numSections;

        public MineShaftCorridor(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.MINE_SHAFT_CORRIDOR, compoundTag);
            this.hasRails = compoundTag.getBoolean("hr");
            this.spiderCorridor = compoundTag.getBoolean("sc");
            this.hasPlacedSpider = compoundTag.getBoolean("hps");
            this.numSections = compoundTag.getInt("Num");
        }

        @Override
        protected void addAdditionalSaveData(CompoundTag compoundTag) {
            super.addAdditionalSaveData(compoundTag);
            compoundTag.putBoolean("hr", this.hasRails);
            compoundTag.putBoolean("sc", this.spiderCorridor);
            compoundTag.putBoolean("hps", this.hasPlacedSpider);
            compoundTag.putInt("Num", this.numSections);
        }

        public MineShaftCorridor(int genDepth, Random random, BoundingBox box, Direction direction, MineshaftFeature.Type type) {
            super(StructurePieceType.MINE_SHAFT_CORRIDOR, genDepth, type);
            this.setOrientation(direction);
            this.boundingBox = box;
            this.hasRails = random.nextInt(3) == 0;
            this.spiderCorridor = !this.hasRails && random.nextInt(23) == 0;
            if (this.getOrientation().getAxis() == Direction.Axis.Z) {
                this.numSections = box.getZSpan() / 5;
            } else {
                this.numSections = box.getXSpan() / 5;
            }
        }

        public static BoundingBox findCorridorSize(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction) {
            BoundingBox boundingBox = new BoundingBox(i, j, k, i, j + 3 - 1, k);

            int l;
            for (l = random.nextInt(3) + 2; l > 0; l--) {
                int m = l * 5;
                switch (direction) {
                    case NORTH:
                    default:
                        boundingBox.x1 = i + 3 - 1;
                        boundingBox.z0 = k - (m - 1);
                        break;
                    case SOUTH:
                        boundingBox.x1 = i + 3 - 1;
                        boundingBox.z1 = k + m - 1;
                        break;
                    case WEST:
                        boundingBox.x0 = i - (m - 1);
                        boundingBox.z1 = k + 3 - 1;
                        break;
                    case EAST:
                        boundingBox.x1 = i + m - 1;
                        boundingBox.z1 = k + 3 - 1;
                }

                if (StructurePiece.findCollisionPiece(list, boundingBox) == null) {
                    break;
                }
            }

            return l > 0 ? boundingBox : null;
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            int i = this.getGenDepth();
            int j = random.nextInt(4);
            Direction direction = this.getOrientation();
            if (direction != null) {
                switch (direction) {
                    case NORTH:
                    default:
                        if (j <= 1) {
                            MineShaftPieces.generateAndAddPiece(
                                structurePiece,
                                list,
                                random,
                                this.boundingBox.x0,
                                this.boundingBox.y0 - 1 + random.nextInt(3),
                                this.boundingBox.z0 - 1,
                                direction,
                                i
                            );
                        } else if (j == 2) {
                            MineShaftPieces.generateAndAddPiece(
                                structurePiece,
                                list,
                                random,
                                this.boundingBox.x0 - 1,
                                this.boundingBox.y0 - 1 + random.nextInt(3),
                                this.boundingBox.z0,
                                Direction.WEST,
                                i
                            );
                        } else {
                            MineShaftPieces.generateAndAddPiece(
                                structurePiece,
                                list,
                                random,
                                this.boundingBox.x1 + 1,
                                this.boundingBox.y0 - 1 + random.nextInt(3),
                                this.boundingBox.z0,
                                Direction.EAST,
                                i
                            );
                        }
                        break;
                    case SOUTH:
                        if (j <= 1) {
                            MineShaftPieces.generateAndAddPiece(
                                structurePiece,
                                list,
                                random,
                                this.boundingBox.x0,
                                this.boundingBox.y0 - 1 + random.nextInt(3),
                                this.boundingBox.z1 + 1,
                                direction,
                                i
                            );
                        } else if (j == 2) {
                            MineShaftPieces.generateAndAddPiece(
                                structurePiece,
                                list,
                                random,
                                this.boundingBox.x0 - 1,
                                this.boundingBox.y0 - 1 + random.nextInt(3),
                                this.boundingBox.z1 - 3,
                                Direction.WEST,
                                i
                            );
                        } else {
                            MineShaftPieces.generateAndAddPiece(
                                structurePiece,
                                list,
                                random,
                                this.boundingBox.x1 + 1,
                                this.boundingBox.y0 - 1 + random.nextInt(3),
                                this.boundingBox.z1 - 3,
                                Direction.EAST,
                                i
                            );
                        }
                        break;
                    case WEST:
                        if (j <= 1) {
                            MineShaftPieces.generateAndAddPiece(
                                structurePiece,
                                list,
                                random,
                                this.boundingBox.x0 - 1,
                                this.boundingBox.y0 - 1 + random.nextInt(3),
                                this.boundingBox.z0,
                                direction,
                                i
                            );
                        } else if (j == 2) {
                            MineShaftPieces.generateAndAddPiece(
                                structurePiece,
                                list,
                                random,
                                this.boundingBox.x0,
                                this.boundingBox.y0 - 1 + random.nextInt(3),
                                this.boundingBox.z0 - 1,
                                Direction.NORTH,
                                i
                            );
                        } else {
                            MineShaftPieces.generateAndAddPiece(
                                structurePiece,
                                list,
                                random,
                                this.boundingBox.x0,
                                this.boundingBox.y0 - 1 + random.nextInt(3),
                                this.boundingBox.z1 + 1,
                                Direction.SOUTH,
                                i
                            );
                        }
                        break;
                    case EAST:
                        if (j <= 1) {
                            MineShaftPieces.generateAndAddPiece(
                                structurePiece,
                                list,
                                random,
                                this.boundingBox.x1 + 1,
                                this.boundingBox.y0 - 1 + random.nextInt(3),
                                this.boundingBox.z0,
                                direction,
                                i
                            );
                        } else if (j == 2) {
                            MineShaftPieces.generateAndAddPiece(
                                structurePiece,
                                list,
                                random,
                                this.boundingBox.x1 - 3,
                                this.boundingBox.y0 - 1 + random.nextInt(3),
                                this.boundingBox.z0 - 1,
                                Direction.NORTH,
                                i
                            );
                        } else {
                            MineShaftPieces.generateAndAddPiece(
                                structurePiece,
                                list,
                                random,
                                this.boundingBox.x1 - 3,
                                this.boundingBox.y0 - 1 + random.nextInt(3),
                                this.boundingBox.z1 + 1,
                                Direction.SOUTH,
                                i
                            );
                        }
                }
            }

            if (i < 8) {
                if (direction != Direction.NORTH && direction != Direction.SOUTH) {
                    for (int m = this.boundingBox.x0 + 3; m + 3 <= this.boundingBox.x1; m += 5) {
                        int n = random.nextInt(5);
                        if (n == 0) {
                            MineShaftPieces.generateAndAddPiece(
                                structurePiece, list, random, m, this.boundingBox.y0, this.boundingBox.z0 - 1, Direction.NORTH, i + 1
                            );
                        } else if (n == 1) {
                            MineShaftPieces.generateAndAddPiece(
                                structurePiece, list, random, m, this.boundingBox.y0, this.boundingBox.z1 + 1, Direction.SOUTH, i + 1
                            );
                        }
                    }
                } else {
                    for (int k = this.boundingBox.z0 + 3; k + 3 <= this.boundingBox.z1; k += 5) {
                        int l = random.nextInt(5);
                        if (l == 0) {
                            MineShaftPieces.generateAndAddPiece(
                                structurePiece, list, random, this.boundingBox.x0 - 1, this.boundingBox.y0, k, Direction.WEST, i + 1
                            );
                        } else if (l == 1) {
                            MineShaftPieces.generateAndAddPiece(
                                structurePiece, list, random, this.boundingBox.x1 + 1, this.boundingBox.y0, k, Direction.EAST, i + 1
                            );
                        }
                    }
                }
            }
        }

        /**
         * Adds chest to the structure and sets its contents
         */
        @Override
        protected boolean createChest(WorldGenLevel level, BoundingBox structurebb, Random random, int x, int y, int z, ResourceLocation loot) {
            BlockPos blockPos = new BlockPos(this.getWorldX(x, z), this.getWorldY(y), this.getWorldZ(x, z));
            if (structurebb.isInside(blockPos) && level.getBlockState(blockPos).isAir() && !level.getBlockState(blockPos.below()).isAir()) {
                BlockState blockState = Blocks.RAIL
                    .defaultBlockState()
                    .setValue(RailBlock.SHAPE, random.nextBoolean() ? RailShape.NORTH_SOUTH : RailShape.EAST_WEST);
                this.placeBlock(level, blockState, x, y, z, structurebb);
                MinecartChest minecartChest = new MinecartChest(level.getLevel(), blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5);
                minecartChest.setLootTable(loot, random.nextLong());
                level.addFreshEntity(minecartChest);
                return true;
            } else {
                return false;
            }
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
            if (this.edgesLiquid(level, box)) {
                return false;
            }

            int i = 0;
            int j = 2;
            int k = 0;
            int l = 2;
            int m = this.numSections * 5 - 1;
            BlockState blockState = this.getPlanksBlock();
            this.generateBox(level, box, 0, 0, 0, 2, 1, m, CAVE_AIR, CAVE_AIR, false);
            this.generateMaybeBox(level, box, random, 0.8F, 0, 2, 0, 2, 2, m, CAVE_AIR, CAVE_AIR, false, false);
            if (this.spiderCorridor) {
                this.generateMaybeBox(level, box, random, 0.6F, 0, 0, 0, 2, 1, m, Blocks.COBWEB.defaultBlockState(), CAVE_AIR, false, true);
            }

            for (int n = 0; n < this.numSections; n++) {
                int o = 2 + n * 5;
                this.placeSupport(level, box, 0, 0, o, 2, 2, random);
                this.placeCobWeb(level, box, random, 0.1F, 0, 2, o - 1);
                this.placeCobWeb(level, box, random, 0.1F, 2, 2, o - 1);
                this.placeCobWeb(level, box, random, 0.1F, 0, 2, o + 1);
                this.placeCobWeb(level, box, random, 0.1F, 2, 2, o + 1);
                this.placeCobWeb(level, box, random, 0.05F, 0, 2, o - 2);
                this.placeCobWeb(level, box, random, 0.05F, 2, 2, o - 2);
                this.placeCobWeb(level, box, random, 0.05F, 0, 2, o + 2);
                this.placeCobWeb(level, box, random, 0.05F, 2, 2, o + 2);
                if (random.nextInt(100) == 0) {
                    this.createChest(level, box, random, 2, 0, o - 1, BuiltInLootTables.ABANDONED_MINESHAFT);
                }

                if (random.nextInt(100) == 0) {
                    this.createChest(level, box, random, 0, 0, o + 1, BuiltInLootTables.ABANDONED_MINESHAFT);
                }

                if (this.spiderCorridor && !this.hasPlacedSpider) {
                    int p = this.getWorldY(0);
                    int q = o - 1 + random.nextInt(3);
                    int r = this.getWorldX(1, q);
                    int s = this.getWorldZ(1, q);
                    BlockPos blockPos = new BlockPos(r, p, s);
                    if (box.isInside(blockPos) && this.isInterior(level, 1, 0, q, box)) {
                        this.hasPlacedSpider = true;
                        level.setBlock(blockPos, Blocks.SPAWNER.defaultBlockState(), 2);
                        BlockEntity blockEntity = level.getBlockEntity(blockPos);
                        if (blockEntity instanceof SpawnerBlockEntity) {
                            ((SpawnerBlockEntity)blockEntity).getSpawner().setEntityId(EntityType.CAVE_SPIDER);
                        }
                    }
                }
            }

            for (int t = 0; t <= 2; t++) {
                for (int u = 0; u <= m; u++) {
                    int v = -1;
                    BlockState blockState2 = this.getBlock(level, t, -1, u, box);
                    if (blockState2.isAir() && this.isInterior(level, t, -1, u, box)) {
                        int w = -1;
                        this.placeBlock(level, blockState, t, -1, u, box);
                    }
                }
            }

            if (this.hasRails) {
                BlockState blockState3 = Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.NORTH_SOUTH);

                for (int x = 0; x <= m; x++) {
                    BlockState blockState4 = this.getBlock(level, 1, -1, x, box);
                    if (!blockState4.isAir() && blockState4.isSolidRender(level, new BlockPos(this.getWorldX(1, x), this.getWorldY(-1), this.getWorldZ(1, x)))) {
                        float f = this.isInterior(level, 1, 0, x, box) ? 0.7F : 0.9F;
                        this.maybeGenerateBlock(level, box, random, f, 1, 0, x, blockState3);
                    }
                }
            }

            return true;
        }

        private void placeSupport(WorldGenLevel level, BoundingBox box, int minX, int minY, int z, int maxY, int maxX, Random random) {
            if (this.isSupportingBox(level, box, minX, maxX, maxY, z)) {
                BlockState blockState = this.getPlanksBlock();
                BlockState blockState2 = this.getFenceBlock();
                this.generateBox(level, box, minX, minY, z, minX, maxY - 1, z, blockState2.setValue(FenceBlock.WEST, true), CAVE_AIR, false);
                this.generateBox(level, box, maxX, minY, z, maxX, maxY - 1, z, blockState2.setValue(FenceBlock.EAST, true), CAVE_AIR, false);
                if (random.nextInt(4) == 0) {
                    this.generateBox(level, box, minX, maxY, z, minX, maxY, z, blockState, CAVE_AIR, false);
                    this.generateBox(level, box, maxX, maxY, z, maxX, maxY, z, blockState, CAVE_AIR, false);
                } else {
                    this.generateBox(level, box, minX, maxY, z, maxX, maxY, z, blockState, CAVE_AIR, false);
                    this.maybeGenerateBlock(
                        level,
                        box,
                        random,
                        0.05F,
                        minX + 1,
                        maxY,
                        z - 1,
                        Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.NORTH)
                    );
                    this.maybeGenerateBlock(
                        level,
                        box,
                        random,
                        0.05F,
                        minX + 1,
                        maxY,
                        z + 1,
                        Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.SOUTH)
                    );
                }
            }
        }

        private void placeCobWeb(WorldGenLevel worldGenLevel, BoundingBox boundingBox, Random random, float f, int i, int j, int k) {
            if (this.isInterior(worldGenLevel, i, j, k, boundingBox)) {
                this.maybeGenerateBlock(worldGenLevel, boundingBox, random, f, i, j, k, Blocks.COBWEB.defaultBlockState());
            }
        }
    }

    public static class MineShaftCrossing extends MineShaftPieces.MineShaftPiece {
        private final Direction direction;
        private final boolean isTwoFloored;

        public MineShaftCrossing(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.MINE_SHAFT_CROSSING, compoundTag);
            this.isTwoFloored = compoundTag.getBoolean("tf");
            this.direction = Direction.from2DDataValue(compoundTag.getInt("D"));
        }

        @Override
        protected void addAdditionalSaveData(CompoundTag compoundTag) {
            super.addAdditionalSaveData(compoundTag);
            compoundTag.putBoolean("tf", this.isTwoFloored);
            compoundTag.putInt("D", this.direction.get2DDataValue());
        }

        public MineShaftCrossing(int genDepth, BoundingBox box, @Nullable Direction direction, MineshaftFeature.Type type) {
            super(StructurePieceType.MINE_SHAFT_CROSSING, genDepth, type);
            this.direction = direction;
            this.boundingBox = box;
            this.isTwoFloored = box.getYSpan() > 3;
        }

        public static BoundingBox findCrossing(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction) {
            BoundingBox boundingBox = new BoundingBox(i, j, k, i, j + 3 - 1, k);
            if (random.nextInt(4) == 0) {
                boundingBox.y1 += 4;
            }

            switch (direction) {
                case NORTH:
                default:
                    boundingBox.x0 = i - 1;
                    boundingBox.x1 = i + 3;
                    boundingBox.z0 = k - 4;
                    break;
                case SOUTH:
                    boundingBox.x0 = i - 1;
                    boundingBox.x1 = i + 3;
                    boundingBox.z1 = k + 3 + 1;
                    break;
                case WEST:
                    boundingBox.x0 = i - 4;
                    boundingBox.z0 = k - 1;
                    boundingBox.z1 = k + 3;
                    break;
                case EAST:
                    boundingBox.x1 = i + 3 + 1;
                    boundingBox.z0 = k - 1;
                    boundingBox.z1 = k + 3;
            }

            return StructurePiece.findCollisionPiece(list, boundingBox) != null ? null : boundingBox;
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            int i = this.getGenDepth();
            switch (this.direction) {
                case NORTH:
                default:
                    MineShaftPieces.generateAndAddPiece(
                        structurePiece, list, random, this.boundingBox.x0 + 1, this.boundingBox.y0, this.boundingBox.z0 - 1, Direction.NORTH, i
                    );
                    MineShaftPieces.generateAndAddPiece(
                        structurePiece, list, random, this.boundingBox.x0 - 1, this.boundingBox.y0, this.boundingBox.z0 + 1, Direction.WEST, i
                    );
                    MineShaftPieces.generateAndAddPiece(
                        structurePiece, list, random, this.boundingBox.x1 + 1, this.boundingBox.y0, this.boundingBox.z0 + 1, Direction.EAST, i
                    );
                    break;
                case SOUTH:
                    MineShaftPieces.generateAndAddPiece(
                        structurePiece, list, random, this.boundingBox.x0 + 1, this.boundingBox.y0, this.boundingBox.z1 + 1, Direction.SOUTH, i
                    );
                    MineShaftPieces.generateAndAddPiece(
                        structurePiece, list, random, this.boundingBox.x0 - 1, this.boundingBox.y0, this.boundingBox.z0 + 1, Direction.WEST, i
                    );
                    MineShaftPieces.generateAndAddPiece(
                        structurePiece, list, random, this.boundingBox.x1 + 1, this.boundingBox.y0, this.boundingBox.z0 + 1, Direction.EAST, i
                    );
                    break;
                case WEST:
                    MineShaftPieces.generateAndAddPiece(
                        structurePiece, list, random, this.boundingBox.x0 + 1, this.boundingBox.y0, this.boundingBox.z0 - 1, Direction.NORTH, i
                    );
                    MineShaftPieces.generateAndAddPiece(
                        structurePiece, list, random, this.boundingBox.x0 + 1, this.boundingBox.y0, this.boundingBox.z1 + 1, Direction.SOUTH, i
                    );
                    MineShaftPieces.generateAndAddPiece(
                        structurePiece, list, random, this.boundingBox.x0 - 1, this.boundingBox.y0, this.boundingBox.z0 + 1, Direction.WEST, i
                    );
                    break;
                case EAST:
                    MineShaftPieces.generateAndAddPiece(
                        structurePiece, list, random, this.boundingBox.x0 + 1, this.boundingBox.y0, this.boundingBox.z0 - 1, Direction.NORTH, i
                    );
                    MineShaftPieces.generateAndAddPiece(
                        structurePiece, list, random, this.boundingBox.x0 + 1, this.boundingBox.y0, this.boundingBox.z1 + 1, Direction.SOUTH, i
                    );
                    MineShaftPieces.generateAndAddPiece(
                        structurePiece, list, random, this.boundingBox.x1 + 1, this.boundingBox.y0, this.boundingBox.z0 + 1, Direction.EAST, i
                    );
            }

            if (this.isTwoFloored) {
                if (random.nextBoolean()) {
                    MineShaftPieces.generateAndAddPiece(
                        structurePiece, list, random, this.boundingBox.x0 + 1, this.boundingBox.y0 + 3 + 1, this.boundingBox.z0 - 1, Direction.NORTH, i
                    );
                }

                if (random.nextBoolean()) {
                    MineShaftPieces.generateAndAddPiece(
                        structurePiece, list, random, this.boundingBox.x0 - 1, this.boundingBox.y0 + 3 + 1, this.boundingBox.z0 + 1, Direction.WEST, i
                    );
                }

                if (random.nextBoolean()) {
                    MineShaftPieces.generateAndAddPiece(
                        structurePiece, list, random, this.boundingBox.x1 + 1, this.boundingBox.y0 + 3 + 1, this.boundingBox.z0 + 1, Direction.EAST, i
                    );
                }

                if (random.nextBoolean()) {
                    MineShaftPieces.generateAndAddPiece(
                        structurePiece, list, random, this.boundingBox.x0 + 1, this.boundingBox.y0 + 3 + 1, this.boundingBox.z1 + 1, Direction.SOUTH, i
                    );
                }
            }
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
            if (this.edgesLiquid(level, box)) {
                return false;
            }

            BlockState blockState = this.getPlanksBlock();
            if (this.isTwoFloored) {
                this.generateBox(
                    level,
                    box,
                    this.boundingBox.x0 + 1,
                    this.boundingBox.y0,
                    this.boundingBox.z0,
                    this.boundingBox.x1 - 1,
                    this.boundingBox.y0 + 3 - 1,
                    this.boundingBox.z1,
                    CAVE_AIR,
                    CAVE_AIR,
                    false
                );
                this.generateBox(
                    level,
                    box,
                    this.boundingBox.x0,
                    this.boundingBox.y0,
                    this.boundingBox.z0 + 1,
                    this.boundingBox.x1,
                    this.boundingBox.y0 + 3 - 1,
                    this.boundingBox.z1 - 1,
                    CAVE_AIR,
                    CAVE_AIR,
                    false
                );
                this.generateBox(
                    level,
                    box,
                    this.boundingBox.x0 + 1,
                    this.boundingBox.y1 - 2,
                    this.boundingBox.z0,
                    this.boundingBox.x1 - 1,
                    this.boundingBox.y1,
                    this.boundingBox.z1,
                    CAVE_AIR,
                    CAVE_AIR,
                    false
                );
                this.generateBox(
                    level,
                    box,
                    this.boundingBox.x0,
                    this.boundingBox.y1 - 2,
                    this.boundingBox.z0 + 1,
                    this.boundingBox.x1,
                    this.boundingBox.y1,
                    this.boundingBox.z1 - 1,
                    CAVE_AIR,
                    CAVE_AIR,
                    false
                );
                this.generateBox(
                    level,
                    box,
                    this.boundingBox.x0 + 1,
                    this.boundingBox.y0 + 3,
                    this.boundingBox.z0 + 1,
                    this.boundingBox.x1 - 1,
                    this.boundingBox.y0 + 3,
                    this.boundingBox.z1 - 1,
                    CAVE_AIR,
                    CAVE_AIR,
                    false
                );
            } else {
                this.generateBox(
                    level,
                    box,
                    this.boundingBox.x0 + 1,
                    this.boundingBox.y0,
                    this.boundingBox.z0,
                    this.boundingBox.x1 - 1,
                    this.boundingBox.y1,
                    this.boundingBox.z1,
                    CAVE_AIR,
                    CAVE_AIR,
                    false
                );
                this.generateBox(
                    level,
                    box,
                    this.boundingBox.x0,
                    this.boundingBox.y0,
                    this.boundingBox.z0 + 1,
                    this.boundingBox.x1,
                    this.boundingBox.y1,
                    this.boundingBox.z1 - 1,
                    CAVE_AIR,
                    CAVE_AIR,
                    false
                );
            }

            this.placeSupportPillar(level, box, this.boundingBox.x0 + 1, this.boundingBox.y0, this.boundingBox.z0 + 1, this.boundingBox.y1);
            this.placeSupportPillar(level, box, this.boundingBox.x0 + 1, this.boundingBox.y0, this.boundingBox.z1 - 1, this.boundingBox.y1);
            this.placeSupportPillar(level, box, this.boundingBox.x1 - 1, this.boundingBox.y0, this.boundingBox.z0 + 1, this.boundingBox.y1);
            this.placeSupportPillar(level, box, this.boundingBox.x1 - 1, this.boundingBox.y0, this.boundingBox.z1 - 1, this.boundingBox.y1);

            for (int i = this.boundingBox.x0; i <= this.boundingBox.x1; i++) {
                for (int j = this.boundingBox.z0; j <= this.boundingBox.z1; j++) {
                    if (this.getBlock(level, i, this.boundingBox.y0 - 1, j, box).isAir() && this.isInterior(level, i, this.boundingBox.y0 - 1, j, box)) {
                        this.placeBlock(level, blockState, i, this.boundingBox.y0 - 1, j, box);
                    }
                }
            }

            return true;
        }

        private void placeSupportPillar(WorldGenLevel level, BoundingBox box, int x, int y, int z, int maxY) {
            if (!this.getBlock(level, x, maxY + 1, z, box).isAir()) {
                this.generateBox(level, box, x, y, z, x, maxY, z, this.getPlanksBlock(), CAVE_AIR, false);
            }
        }
    }

    abstract static class MineShaftPiece extends StructurePiece {
        protected MineshaftFeature.Type type;

        public MineShaftPiece(StructurePieceType structurePieceType, int i, MineshaftFeature.Type type) {
            super(structurePieceType, i);
            this.type = type;
        }

        public MineShaftPiece(StructurePieceType structurePieceType, CompoundTag compoundTag) {
            super(structurePieceType, compoundTag);
            this.type = MineshaftFeature.Type.byId(compoundTag.getInt("MST"));
        }

        @Override
        protected void addAdditionalSaveData(CompoundTag compoundTag) {
            compoundTag.putInt("MST", this.type.ordinal());
        }

        protected BlockState getPlanksBlock() {
            switch (this.type) {
                case NORMAL:
                default:
                    return Blocks.OAK_PLANKS.defaultBlockState();
                case MESA:
                    return Blocks.DARK_OAK_PLANKS.defaultBlockState();
            }
        }

        protected BlockState getFenceBlock() {
            switch (this.type) {
                case NORMAL:
                default:
                    return Blocks.OAK_FENCE.defaultBlockState();
                case MESA:
                    return Blocks.DARK_OAK_FENCE.defaultBlockState();
            }
        }

        protected boolean isSupportingBox(BlockGetter level, BoundingBox bounds, int xStart, int xEnd, int y, int z) {
            for (int i = xStart; i <= xEnd; i++) {
                if (this.getBlock(level, i, y + 1, z, bounds).isAir()) {
                    return false;
                }
            }

            return true;
        }
    }

    public static class MineShaftRoom extends MineShaftPieces.MineShaftPiece {
        private final List<BoundingBox> childEntranceBoxes = Lists.newLinkedList();

        public MineShaftRoom(int genDepth, Random random, int x, int z, MineshaftFeature.Type type) {
            super(StructurePieceType.MINE_SHAFT_ROOM, genDepth, type);
            this.type = type;
            this.boundingBox = new BoundingBox(x, 50, z, x + 7 + random.nextInt(6), 54 + random.nextInt(6), z + 7 + random.nextInt(6));
        }

        public MineShaftRoom(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.MINE_SHAFT_ROOM, compoundTag);
            ListTag listTag = compoundTag.getList("Entrances", 11);

            for (int i = 0; i < listTag.size(); i++) {
                this.childEntranceBoxes.add(new BoundingBox(listTag.getIntArray(i)));
            }
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            int i = this.getGenDepth();
            int j = this.boundingBox.getYSpan() - 3 - 1;
            if (j <= 0) {
                j = 1;
            }

            int k = 0;

            while (k < this.boundingBox.getXSpan()) {
                k += random.nextInt(this.boundingBox.getXSpan());
                if (k + 3 > this.boundingBox.getXSpan()) {
                    break;
                }

                MineShaftPieces.MineShaftPiece mineShaftPiece = MineShaftPieces.generateAndAddPiece(
                    structurePiece,
                    list,
                    random,
                    this.boundingBox.x0 + k,
                    this.boundingBox.y0 + random.nextInt(j) + 1,
                    this.boundingBox.z0 - 1,
                    Direction.NORTH,
                    i
                );
                if (mineShaftPiece != null) {
                    BoundingBox boundingBox = mineShaftPiece.getBoundingBox();
                    this.childEntranceBoxes
                        .add(new BoundingBox(boundingBox.x0, boundingBox.y0, this.boundingBox.z0, boundingBox.x1, boundingBox.y1, this.boundingBox.z0 + 1));
                }

                k += 4;
            }

            k = 0;

            while (k < this.boundingBox.getXSpan()) {
                k += random.nextInt(this.boundingBox.getXSpan());
                if (k + 3 > this.boundingBox.getXSpan()) {
                    break;
                }

                MineShaftPieces.MineShaftPiece mineShaftPiece2 = MineShaftPieces.generateAndAddPiece(
                    structurePiece,
                    list,
                    random,
                    this.boundingBox.x0 + k,
                    this.boundingBox.y0 + random.nextInt(j) + 1,
                    this.boundingBox.z1 + 1,
                    Direction.SOUTH,
                    i
                );
                if (mineShaftPiece2 != null) {
                    BoundingBox boundingBox2 = mineShaftPiece2.getBoundingBox();
                    this.childEntranceBoxes
                        .add(new BoundingBox(boundingBox2.x0, boundingBox2.y0, this.boundingBox.z1 - 1, boundingBox2.x1, boundingBox2.y1, this.boundingBox.z1));
                }

                k += 4;
            }

            k = 0;

            while (k < this.boundingBox.getZSpan()) {
                k += random.nextInt(this.boundingBox.getZSpan());
                if (k + 3 > this.boundingBox.getZSpan()) {
                    break;
                }

                MineShaftPieces.MineShaftPiece mineShaftPiece3 = MineShaftPieces.generateAndAddPiece(
                    structurePiece,
                    list,
                    random,
                    this.boundingBox.x0 - 1,
                    this.boundingBox.y0 + random.nextInt(j) + 1,
                    this.boundingBox.z0 + k,
                    Direction.WEST,
                    i
                );
                if (mineShaftPiece3 != null) {
                    BoundingBox boundingBox3 = mineShaftPiece3.getBoundingBox();
                    this.childEntranceBoxes
                        .add(new BoundingBox(this.boundingBox.x0, boundingBox3.y0, boundingBox3.z0, this.boundingBox.x0 + 1, boundingBox3.y1, boundingBox3.z1));
                }

                k += 4;
            }

            k = 0;

            while (k < this.boundingBox.getZSpan()) {
                k += random.nextInt(this.boundingBox.getZSpan());
                if (k + 3 > this.boundingBox.getZSpan()) {
                    break;
                }

                StructurePiece structurePiece2 = MineShaftPieces.generateAndAddPiece(
                    structurePiece,
                    list,
                    random,
                    this.boundingBox.x1 + 1,
                    this.boundingBox.y0 + random.nextInt(j) + 1,
                    this.boundingBox.z0 + k,
                    Direction.EAST,
                    i
                );
                if (structurePiece2 != null) {
                    BoundingBox boundingBox4 = structurePiece2.getBoundingBox();
                    this.childEntranceBoxes
                        .add(new BoundingBox(this.boundingBox.x1 - 1, boundingBox4.y0, boundingBox4.z0, this.boundingBox.x1, boundingBox4.y1, boundingBox4.z1));
                }

                k += 4;
            }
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
            if (this.edgesLiquid(level, box)) {
                return false;
            }

            this.generateBox(
                level,
                box,
                this.boundingBox.x0,
                this.boundingBox.y0,
                this.boundingBox.z0,
                this.boundingBox.x1,
                this.boundingBox.y0,
                this.boundingBox.z1,
                Blocks.DIRT.defaultBlockState(),
                CAVE_AIR,
                true
            );
            this.generateBox(
                level,
                box,
                this.boundingBox.x0,
                this.boundingBox.y0 + 1,
                this.boundingBox.z0,
                this.boundingBox.x1,
                Math.min(this.boundingBox.y0 + 3, this.boundingBox.y1),
                this.boundingBox.z1,
                CAVE_AIR,
                CAVE_AIR,
                false
            );

            for (BoundingBox boundingBox : this.childEntranceBoxes) {
                this.generateBox(
                    level, box, boundingBox.x0, boundingBox.y1 - 2, boundingBox.z0, boundingBox.x1, boundingBox.y1, boundingBox.z1, CAVE_AIR, CAVE_AIR, false
                );
            }

            this.generateUpperHalfSphere(
                level,
                box,
                this.boundingBox.x0,
                this.boundingBox.y0 + 4,
                this.boundingBox.z0,
                this.boundingBox.x1,
                this.boundingBox.y1,
                this.boundingBox.z1,
                CAVE_AIR,
                false
            );
            return true;
        }

        @Override
        public void move(int x, int y, int z) {
            super.move(x, y, z);

            for (BoundingBox boundingBox : this.childEntranceBoxes) {
                boundingBox.move(x, y, z);
            }
        }

        @Override
        protected void addAdditionalSaveData(CompoundTag compoundTag) {
            super.addAdditionalSaveData(compoundTag);
            ListTag listTag = new ListTag();

            for (BoundingBox boundingBox : this.childEntranceBoxes) {
                listTag.add(boundingBox.createTag());
            }

            compoundTag.put("Entrances", listTag);
        }
    }

    public static class MineShaftStairs extends MineShaftPieces.MineShaftPiece {
        public MineShaftStairs(int genDepth, BoundingBox box, Direction direction, MineshaftFeature.Type type) {
            super(StructurePieceType.MINE_SHAFT_STAIRS, genDepth, type);
            this.setOrientation(direction);
            this.boundingBox = box;
        }

        public MineShaftStairs(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.MINE_SHAFT_STAIRS, compoundTag);
        }

        public static BoundingBox findStairs(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction) {
            BoundingBox boundingBox = new BoundingBox(i, j - 5, k, i, j + 3 - 1, k);
            switch (direction) {
                case NORTH:
                default:
                    boundingBox.x1 = i + 3 - 1;
                    boundingBox.z0 = k - 8;
                    break;
                case SOUTH:
                    boundingBox.x1 = i + 3 - 1;
                    boundingBox.z1 = k + 8;
                    break;
                case WEST:
                    boundingBox.x0 = i - 8;
                    boundingBox.z1 = k + 3 - 1;
                    break;
                case EAST:
                    boundingBox.x1 = i + 8;
                    boundingBox.z1 = k + 3 - 1;
            }

            return StructurePiece.findCollisionPiece(list, boundingBox) != null ? null : boundingBox;
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            int i = this.getGenDepth();
            Direction direction = this.getOrientation();
            if (direction != null) {
                switch (direction) {
                    case NORTH:
                    default:
                        MineShaftPieces.generateAndAddPiece(
                            structurePiece, list, random, this.boundingBox.x0, this.boundingBox.y0, this.boundingBox.z0 - 1, Direction.NORTH, i
                        );
                        break;
                    case SOUTH:
                        MineShaftPieces.generateAndAddPiece(
                            structurePiece, list, random, this.boundingBox.x0, this.boundingBox.y0, this.boundingBox.z1 + 1, Direction.SOUTH, i
                        );
                        break;
                    case WEST:
                        MineShaftPieces.generateAndAddPiece(
                            structurePiece, list, random, this.boundingBox.x0 - 1, this.boundingBox.y0, this.boundingBox.z0, Direction.WEST, i
                        );
                        break;
                    case EAST:
                        MineShaftPieces.generateAndAddPiece(
                            structurePiece, list, random, this.boundingBox.x1 + 1, this.boundingBox.y0, this.boundingBox.z0, Direction.EAST, i
                        );
                }
            }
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
            if (this.edgesLiquid(level, box)) {
                return false;
            }

            this.generateBox(level, box, 0, 5, 0, 2, 7, 1, CAVE_AIR, CAVE_AIR, false);
            this.generateBox(level, box, 0, 0, 7, 2, 2, 8, CAVE_AIR, CAVE_AIR, false);

            for (int i = 0; i < 5; i++) {
                this.generateBox(level, box, 0, 5 - i - (i < 4 ? 1 : 0), 2 + i, 2, 7 - i, 2 + i, CAVE_AIR, CAVE_AIR, false);
            }

            return true;
        }
    }
}

