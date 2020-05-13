package net.minecraft.world.level.levelgen.structure;

import com.google.common.collect.Lists;
import java.util.Iterator;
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
import net.minecraft.world.level.LevelAccessor;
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
    private static MineShaftPiece createRandomShaftPiece(List<StructurePiece> list, Random random, int i, int j, int k, @Nullable Direction direction, int l, MineshaftFeature.Type type) {
        int m = random.nextInt(100);
        BoundingBox boundingBox2;
        if (m >= 80) {
            boundingBox2 = MineShaftPieces.MineShaftCrossing.findCrossing(list, random, i, j, k, direction);
            if (boundingBox2 != null) {
                return new MineShaftCrossing(l, boundingBox2, direction, type);
            }
        } else if (m >= 70) {
            boundingBox2 = MineShaftPieces.MineShaftStairs.findStairs(list, random, i, j, k, direction);
            if (boundingBox2 != null) {
                return new MineShaftStairs(l, boundingBox2, direction, type);
            }
        } else {
            boundingBox2 = MineShaftPieces.MineShaftCorridor.findCorridorSize(list, random, i, j, k, direction);
            if (boundingBox2 != null) {
                return new MineShaftCorridor(l, random, boundingBox2, direction, type);
            }
        }

        return null;
    }

    private static MineShaftPiece generateAndAddPiece(StructurePiece structurePiece, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
        if (l > 8) {
            return null;
        } else if (Math.abs(i - structurePiece.getBoundingBox().x0) <= 80 && Math.abs(k - structurePiece.getBoundingBox().z0) <= 80) {
            MineshaftFeature.Type type = ((MineShaftPiece)structurePiece).type;
            MineShaftPiece mineShaftPiece = createRandomShaftPiece(list, random, i, j, k, direction, l + 1, type);
            if (mineShaftPiece != null) {
                list.add(mineShaftPiece);
                mineShaftPiece.addChildren(structurePiece, list, random);
            }

            return mineShaftPiece;
        } else {
            return null;
        }
    }

    public static class MineShaftStairs extends MineShaftPiece {
        public MineShaftStairs(int i, BoundingBox boundingBox, Direction direction, MineshaftFeature.Type type) {
            super(StructurePieceType.MINE_SHAFT_STAIRS, i, type);
            this.setOrientation(direction);
            this.boundingBox = boundingBox;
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

        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            int i = this.getGenDepth();
            Direction direction = this.getOrientation();
            if (direction != null) {
                switch (direction) {
                    case NORTH:
                    default:
                        MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0, this.boundingBox.y0, this.boundingBox.z0 - 1, Direction.NORTH, i);
                        break;
                    case SOUTH:
                        MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0, this.boundingBox.y0, this.boundingBox.z1 + 1, Direction.SOUTH, i);
                        break;
                    case WEST:
                        MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 - 1, this.boundingBox.y0, this.boundingBox.z0, Direction.WEST, i);
                        break;
                    case EAST:
                        MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x1 + 1, this.boundingBox.y0, this.boundingBox.z0, Direction.EAST, i);
                }
            }

        }

        public boolean postProcess(WorldGenLevel worldGenLevel, StructureFeatureManager structureFeatureManager, ChunkGenerator chunkGenerator, Random random, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            if (this.edgesLiquid(worldGenLevel, boundingBox)) {
                return false;
            } else {
                this.generateBox(worldGenLevel, boundingBox, 0, 5, 0, 2, 7, 1, CAVE_AIR, CAVE_AIR, false);
                this.generateBox(worldGenLevel, boundingBox, 0, 0, 7, 2, 2, 8, CAVE_AIR, CAVE_AIR, false);

                for(int i = 0; i < 5; ++i) {
                    this.generateBox(worldGenLevel, boundingBox, 0, 5 - i - (i < 4 ? 1 : 0), 2 + i, 2, 7 - i, 2 + i, CAVE_AIR, CAVE_AIR, false);
                }

                return true;
            }
        }
    }

    public static class MineShaftCrossing extends MineShaftPiece {
        private final Direction direction;
        private final boolean isTwoFloored;

        public MineShaftCrossing(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.MINE_SHAFT_CROSSING, compoundTag);
            this.isTwoFloored = compoundTag.getBoolean("tf");
            this.direction = Direction.from2DDataValue(compoundTag.getInt("D"));
        }

        protected void addAdditionalSaveData(CompoundTag compoundTag) {
            super.addAdditionalSaveData(compoundTag);
            compoundTag.putBoolean("tf", this.isTwoFloored);
            compoundTag.putInt("D", this.direction.get2DDataValue());
        }

        public MineShaftCrossing(int i, BoundingBox boundingBox, @Nullable Direction direction, MineshaftFeature.Type type) {
            super(StructurePieceType.MINE_SHAFT_CROSSING, i, type);
            this.direction = direction;
            this.boundingBox = boundingBox;
            this.isTwoFloored = boundingBox.getYSpan() > 3;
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

        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            int i = this.getGenDepth();
            switch (this.direction) {
                case NORTH:
                default:
                    MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 + 1, this.boundingBox.y0, this.boundingBox.z0 - 1, Direction.NORTH, i);
                    MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 - 1, this.boundingBox.y0, this.boundingBox.z0 + 1, Direction.WEST, i);
                    MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x1 + 1, this.boundingBox.y0, this.boundingBox.z0 + 1, Direction.EAST, i);
                    break;
                case SOUTH:
                    MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 + 1, this.boundingBox.y0, this.boundingBox.z1 + 1, Direction.SOUTH, i);
                    MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 - 1, this.boundingBox.y0, this.boundingBox.z0 + 1, Direction.WEST, i);
                    MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x1 + 1, this.boundingBox.y0, this.boundingBox.z0 + 1, Direction.EAST, i);
                    break;
                case WEST:
                    MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 + 1, this.boundingBox.y0, this.boundingBox.z0 - 1, Direction.NORTH, i);
                    MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 + 1, this.boundingBox.y0, this.boundingBox.z1 + 1, Direction.SOUTH, i);
                    MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 - 1, this.boundingBox.y0, this.boundingBox.z0 + 1, Direction.WEST, i);
                    break;
                case EAST:
                    MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 + 1, this.boundingBox.y0, this.boundingBox.z0 - 1, Direction.NORTH, i);
                    MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 + 1, this.boundingBox.y0, this.boundingBox.z1 + 1, Direction.SOUTH, i);
                    MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x1 + 1, this.boundingBox.y0, this.boundingBox.z0 + 1, Direction.EAST, i);
            }

            if (this.isTwoFloored) {
                if (random.nextBoolean()) {
                    MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 + 1, this.boundingBox.y0 + 3 + 1, this.boundingBox.z0 - 1, Direction.NORTH, i);
                }

                if (random.nextBoolean()) {
                    MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 - 1, this.boundingBox.y0 + 3 + 1, this.boundingBox.z0 + 1, Direction.WEST, i);
                }

                if (random.nextBoolean()) {
                    MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x1 + 1, this.boundingBox.y0 + 3 + 1, this.boundingBox.z0 + 1, Direction.EAST, i);
                }

                if (random.nextBoolean()) {
                    MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 + 1, this.boundingBox.y0 + 3 + 1, this.boundingBox.z1 + 1, Direction.SOUTH, i);
                }
            }

        }

        public boolean postProcess(WorldGenLevel worldGenLevel, StructureFeatureManager structureFeatureManager, ChunkGenerator chunkGenerator, Random random, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            if (this.edgesLiquid(worldGenLevel, boundingBox)) {
                return false;
            } else {
                BlockState blockState = this.getPlanksBlock();
                if (this.isTwoFloored) {
                    this.generateBox(worldGenLevel, boundingBox, this.boundingBox.x0 + 1, this.boundingBox.y0, this.boundingBox.z0, this.boundingBox.x1 - 1, this.boundingBox.y0 + 3 - 1, this.boundingBox.z1, CAVE_AIR, CAVE_AIR, false);
                    this.generateBox(worldGenLevel, boundingBox, this.boundingBox.x0, this.boundingBox.y0, this.boundingBox.z0 + 1, this.boundingBox.x1, this.boundingBox.y0 + 3 - 1, this.boundingBox.z1 - 1, CAVE_AIR, CAVE_AIR, false);
                    this.generateBox(worldGenLevel, boundingBox, this.boundingBox.x0 + 1, this.boundingBox.y1 - 2, this.boundingBox.z0, this.boundingBox.x1 - 1, this.boundingBox.y1, this.boundingBox.z1, CAVE_AIR, CAVE_AIR, false);
                    this.generateBox(worldGenLevel, boundingBox, this.boundingBox.x0, this.boundingBox.y1 - 2, this.boundingBox.z0 + 1, this.boundingBox.x1, this.boundingBox.y1, this.boundingBox.z1 - 1, CAVE_AIR, CAVE_AIR, false);
                    this.generateBox(worldGenLevel, boundingBox, this.boundingBox.x0 + 1, this.boundingBox.y0 + 3, this.boundingBox.z0 + 1, this.boundingBox.x1 - 1, this.boundingBox.y0 + 3, this.boundingBox.z1 - 1, CAVE_AIR, CAVE_AIR, false);
                } else {
                    this.generateBox(worldGenLevel, boundingBox, this.boundingBox.x0 + 1, this.boundingBox.y0, this.boundingBox.z0, this.boundingBox.x1 - 1, this.boundingBox.y1, this.boundingBox.z1, CAVE_AIR, CAVE_AIR, false);
                    this.generateBox(worldGenLevel, boundingBox, this.boundingBox.x0, this.boundingBox.y0, this.boundingBox.z0 + 1, this.boundingBox.x1, this.boundingBox.y1, this.boundingBox.z1 - 1, CAVE_AIR, CAVE_AIR, false);
                }

                this.placeSupportPillar(worldGenLevel, boundingBox, this.boundingBox.x0 + 1, this.boundingBox.y0, this.boundingBox.z0 + 1, this.boundingBox.y1);
                this.placeSupportPillar(worldGenLevel, boundingBox, this.boundingBox.x0 + 1, this.boundingBox.y0, this.boundingBox.z1 - 1, this.boundingBox.y1);
                this.placeSupportPillar(worldGenLevel, boundingBox, this.boundingBox.x1 - 1, this.boundingBox.y0, this.boundingBox.z0 + 1, this.boundingBox.y1);
                this.placeSupportPillar(worldGenLevel, boundingBox, this.boundingBox.x1 - 1, this.boundingBox.y0, this.boundingBox.z1 - 1, this.boundingBox.y1);

                for(int i = this.boundingBox.x0; i <= this.boundingBox.x1; ++i) {
                    for(int j = this.boundingBox.z0; j <= this.boundingBox.z1; ++j) {
                        if (this.getBlock(worldGenLevel, i, this.boundingBox.y0 - 1, j, boundingBox).isAir() && this.isInterior(worldGenLevel, i, this.boundingBox.y0 - 1, j, boundingBox)) {
                            this.placeBlock(worldGenLevel, blockState, i, this.boundingBox.y0 - 1, j, boundingBox);
                        }
                    }
                }

                return true;
            }
        }

        private void placeSupportPillar(LevelAccessor levelAccessor, BoundingBox boundingBox, int i, int j, int k, int l) {
            if (!this.getBlock(levelAccessor, i, l + 1, k, boundingBox).isAir()) {
                this.generateBox(levelAccessor, boundingBox, i, j, k, i, l, k, this.getPlanksBlock(), CAVE_AIR, false);
            }

        }
    }

    public static class MineShaftCorridor extends MineShaftPiece {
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

        protected void addAdditionalSaveData(CompoundTag compoundTag) {
            super.addAdditionalSaveData(compoundTag);
            compoundTag.putBoolean("hr", this.hasRails);
            compoundTag.putBoolean("sc", this.spiderCorridor);
            compoundTag.putBoolean("hps", this.hasPlacedSpider);
            compoundTag.putInt("Num", this.numSections);
        }

        public MineShaftCorridor(int i, Random random, BoundingBox boundingBox, Direction direction, MineshaftFeature.Type type) {
            super(StructurePieceType.MINE_SHAFT_CORRIDOR, i, type);
            this.setOrientation(direction);
            this.boundingBox = boundingBox;
            this.hasRails = random.nextInt(3) == 0;
            this.spiderCorridor = !this.hasRails && random.nextInt(23) == 0;
            if (this.getOrientation().getAxis() == Direction.Axis.Z) {
                this.numSections = boundingBox.getZSpan() / 5;
            } else {
                this.numSections = boundingBox.getXSpan() / 5;
            }

        }

        public static BoundingBox findCorridorSize(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction) {
            BoundingBox boundingBox = new BoundingBox(i, j, k, i, j + 3 - 1, k);

            int l;
            for(l = random.nextInt(3) + 2; l > 0; --l) {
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

        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            int i = this.getGenDepth();
            int j = random.nextInt(4);
            Direction direction = this.getOrientation();
            if (direction != null) {
                switch (direction) {
                    case NORTH:
                    default:
                        if (j <= 1) {
                            MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0, this.boundingBox.y0 - 1 + random.nextInt(3), this.boundingBox.z0 - 1, direction, i);
                        } else if (j == 2) {
                            MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 - 1, this.boundingBox.y0 - 1 + random.nextInt(3), this.boundingBox.z0, Direction.WEST, i);
                        } else {
                            MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x1 + 1, this.boundingBox.y0 - 1 + random.nextInt(3), this.boundingBox.z0, Direction.EAST, i);
                        }
                        break;
                    case SOUTH:
                        if (j <= 1) {
                            MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0, this.boundingBox.y0 - 1 + random.nextInt(3), this.boundingBox.z1 + 1, direction, i);
                        } else if (j == 2) {
                            MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 - 1, this.boundingBox.y0 - 1 + random.nextInt(3), this.boundingBox.z1 - 3, Direction.WEST, i);
                        } else {
                            MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x1 + 1, this.boundingBox.y0 - 1 + random.nextInt(3), this.boundingBox.z1 - 3, Direction.EAST, i);
                        }
                        break;
                    case WEST:
                        if (j <= 1) {
                            MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 - 1, this.boundingBox.y0 - 1 + random.nextInt(3), this.boundingBox.z0, direction, i);
                        } else if (j == 2) {
                            MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0, this.boundingBox.y0 - 1 + random.nextInt(3), this.boundingBox.z0 - 1, Direction.NORTH, i);
                        } else {
                            MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0, this.boundingBox.y0 - 1 + random.nextInt(3), this.boundingBox.z1 + 1, Direction.SOUTH, i);
                        }
                        break;
                    case EAST:
                        if (j <= 1) {
                            MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x1 + 1, this.boundingBox.y0 - 1 + random.nextInt(3), this.boundingBox.z0, direction, i);
                        } else if (j == 2) {
                            MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x1 - 3, this.boundingBox.y0 - 1 + random.nextInt(3), this.boundingBox.z0 - 1, Direction.NORTH, i);
                        } else {
                            MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x1 - 3, this.boundingBox.y0 - 1 + random.nextInt(3), this.boundingBox.z1 + 1, Direction.SOUTH, i);
                        }
                }
            }

            if (i < 8) {
                int k;
                int l;
                if (direction != Direction.NORTH && direction != Direction.SOUTH) {
                    for(k = this.boundingBox.x0 + 3; k + 3 <= this.boundingBox.x1; k += 5) {
                        l = random.nextInt(5);
                        if (l == 0) {
                            MineShaftPieces.generateAndAddPiece(structurePiece, list, random, k, this.boundingBox.y0, this.boundingBox.z0 - 1, Direction.NORTH, i + 1);
                        } else if (l == 1) {
                            MineShaftPieces.generateAndAddPiece(structurePiece, list, random, k, this.boundingBox.y0, this.boundingBox.z1 + 1, Direction.SOUTH, i + 1);
                        }
                    }
                } else {
                    for(k = this.boundingBox.z0 + 3; k + 3 <= this.boundingBox.z1; k += 5) {
                        l = random.nextInt(5);
                        if (l == 0) {
                            MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 - 1, this.boundingBox.y0, k, Direction.WEST, i + 1);
                        } else if (l == 1) {
                            MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x1 + 1, this.boundingBox.y0, k, Direction.EAST, i + 1);
                        }
                    }
                }
            }

        }

        protected boolean createChest(LevelAccessor levelAccessor, BoundingBox boundingBox, Random random, int i, int j, int k, ResourceLocation resourceLocation) {
            BlockPos blockPos = new BlockPos(this.getWorldX(i, k), this.getWorldY(j), this.getWorldZ(i, k));
            if (boundingBox.isInside(blockPos) && levelAccessor.getBlockState(blockPos).isAir() && !levelAccessor.getBlockState(blockPos.below()).isAir()) {
                BlockState blockState = (BlockState)Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, random.nextBoolean() ? RailShape.NORTH_SOUTH : RailShape.EAST_WEST);
                this.placeBlock(levelAccessor, blockState, i, j, k, boundingBox);
                MinecartChest minecartChest = new MinecartChest(levelAccessor.getLevel(), (double)((float)blockPos.getX() + 0.5F), (double)((float)blockPos.getY() + 0.5F), (double)((float)blockPos.getZ() + 0.5F));
                minecartChest.setLootTable(resourceLocation, random.nextLong());
                levelAccessor.addFreshEntity(minecartChest);
                return true;
            } else {
                return false;
            }
        }

        public boolean postProcess(WorldGenLevel worldGenLevel, StructureFeatureManager structureFeatureManager, ChunkGenerator chunkGenerator, Random random, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            if (this.edgesLiquid(worldGenLevel, boundingBox)) {
                return false;
            } else {
                int i = false;
                int j = true;
                int k = false;
                int l = true;
                int m = this.numSections * 5 - 1;
                BlockState blockState = this.getPlanksBlock();
                this.generateBox(worldGenLevel, boundingBox, 0, 0, 0, 2, 1, m, CAVE_AIR, CAVE_AIR, false);
                this.generateMaybeBox(worldGenLevel, boundingBox, random, 0.8F, 0, 2, 0, 2, 2, m, CAVE_AIR, CAVE_AIR, false, false);
                if (this.spiderCorridor) {
                    this.generateMaybeBox(worldGenLevel, boundingBox, random, 0.6F, 0, 0, 0, 2, 1, m, Blocks.COBWEB.defaultBlockState(), CAVE_AIR, false, true);
                }

                int t;
                int x;
                for(t = 0; t < this.numSections; ++t) {
                    x = 2 + t * 5;
                    this.placeSupport(worldGenLevel, boundingBox, 0, 0, x, 2, 2, random);
                    this.placeCobWeb(worldGenLevel, boundingBox, random, 0.1F, 0, 2, x - 1);
                    this.placeCobWeb(worldGenLevel, boundingBox, random, 0.1F, 2, 2, x - 1);
                    this.placeCobWeb(worldGenLevel, boundingBox, random, 0.1F, 0, 2, x + 1);
                    this.placeCobWeb(worldGenLevel, boundingBox, random, 0.1F, 2, 2, x + 1);
                    this.placeCobWeb(worldGenLevel, boundingBox, random, 0.05F, 0, 2, x - 2);
                    this.placeCobWeb(worldGenLevel, boundingBox, random, 0.05F, 2, 2, x - 2);
                    this.placeCobWeb(worldGenLevel, boundingBox, random, 0.05F, 0, 2, x + 2);
                    this.placeCobWeb(worldGenLevel, boundingBox, random, 0.05F, 2, 2, x + 2);
                    if (random.nextInt(100) == 0) {
                        this.createChest(worldGenLevel, boundingBox, random, 2, 0, x - 1, BuiltInLootTables.ABANDONED_MINESHAFT);
                    }

                    if (random.nextInt(100) == 0) {
                        this.createChest(worldGenLevel, boundingBox, random, 0, 0, x + 1, BuiltInLootTables.ABANDONED_MINESHAFT);
                    }

                    if (this.spiderCorridor && !this.hasPlacedSpider) {
                        int p = this.getWorldY(0);
                        int q = x - 1 + random.nextInt(3);
                        int r = this.getWorldX(1, q);
                        int s = this.getWorldZ(1, q);
                        BlockPos blockPos2 = new BlockPos(r, p, s);
                        if (boundingBox.isInside(blockPos2) && this.isInterior(worldGenLevel, 1, 0, q, boundingBox)) {
                            this.hasPlacedSpider = true;
                            worldGenLevel.setBlock(blockPos2, Blocks.SPAWNER.defaultBlockState(), 2);
                            BlockEntity blockEntity = worldGenLevel.getBlockEntity(blockPos2);
                            if (blockEntity instanceof SpawnerBlockEntity) {
                                ((SpawnerBlockEntity)blockEntity).getSpawner().setEntityId(EntityType.CAVE_SPIDER);
                            }
                        }
                    }
                }

                for(t = 0; t <= 2; ++t) {
                    for(x = 0; x <= m; ++x) {
                        int v = true;
                        BlockState blockState2 = this.getBlock(worldGenLevel, t, -1, x, boundingBox);
                        if (blockState2.isAir() && this.isInterior(worldGenLevel, t, -1, x, boundingBox)) {
                            int w = true;
                            this.placeBlock(worldGenLevel, blockState, t, -1, x, boundingBox);
                        }
                    }
                }

                if (this.hasRails) {
                    BlockState blockState3 = (BlockState)Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.NORTH_SOUTH);

                    for(x = 0; x <= m; ++x) {
                        BlockState blockState4 = this.getBlock(worldGenLevel, 1, -1, x, boundingBox);
                        if (!blockState4.isAir() && blockState4.isSolidRender(worldGenLevel, new BlockPos(this.getWorldX(1, x), this.getWorldY(-1), this.getWorldZ(1, x)))) {
                            float f = this.isInterior(worldGenLevel, 1, 0, x, boundingBox) ? 0.7F : 0.9F;
                            this.maybeGenerateBlock(worldGenLevel, boundingBox, random, f, 1, 0, x, blockState3);
                        }
                    }
                }

                return true;
            }
        }

        private void placeSupport(LevelAccessor levelAccessor, BoundingBox boundingBox, int i, int j, int k, int l, int m, Random random) {
            if (this.isSupportingBox(levelAccessor, boundingBox, i, m, l, k)) {
                BlockState blockState = this.getPlanksBlock();
                BlockState blockState2 = this.getFenceBlock();
                this.generateBox(levelAccessor, boundingBox, i, j, k, i, l - 1, k, (BlockState)blockState2.setValue(FenceBlock.WEST, true), CAVE_AIR, false);
                this.generateBox(levelAccessor, boundingBox, m, j, k, m, l - 1, k, (BlockState)blockState2.setValue(FenceBlock.EAST, true), CAVE_AIR, false);
                if (random.nextInt(4) == 0) {
                    this.generateBox(levelAccessor, boundingBox, i, l, k, i, l, k, blockState, CAVE_AIR, false);
                    this.generateBox(levelAccessor, boundingBox, m, l, k, m, l, k, blockState, CAVE_AIR, false);
                } else {
                    this.generateBox(levelAccessor, boundingBox, i, l, k, m, l, k, blockState, CAVE_AIR, false);
                    this.maybeGenerateBlock(levelAccessor, boundingBox, random, 0.05F, i + 1, l, k - 1, (BlockState)Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.NORTH));
                    this.maybeGenerateBlock(levelAccessor, boundingBox, random, 0.05F, i + 1, l, k + 1, (BlockState)Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.SOUTH));
                }

            }
        }

        private void placeCobWeb(LevelAccessor levelAccessor, BoundingBox boundingBox, Random random, float f, int i, int j, int k) {
            if (this.isInterior(levelAccessor, i, j, k, boundingBox)) {
                this.maybeGenerateBlock(levelAccessor, boundingBox, random, f, i, j, k, Blocks.COBWEB.defaultBlockState());
            }

        }
    }

    public static class MineShaftRoom extends MineShaftPiece {
        private final List<BoundingBox> childEntranceBoxes = Lists.newLinkedList();

        public MineShaftRoom(int i, Random random, int j, int k, MineshaftFeature.Type type) {
            super(StructurePieceType.MINE_SHAFT_ROOM, i, type);
            this.type = type;
            this.boundingBox = new BoundingBox(j, 50, k, j + 7 + random.nextInt(6), 54 + random.nextInt(6), k + 7 + random.nextInt(6));
        }

        public MineShaftRoom(StructureManager structureManager, CompoundTag compoundTag) {
            super(StructurePieceType.MINE_SHAFT_ROOM, compoundTag);
            ListTag listTag = compoundTag.getList("Entrances", 11);

            for(int i = 0; i < listTag.size(); ++i) {
                this.childEntranceBoxes.add(new BoundingBox(listTag.getIntArray(i)));
            }

        }

        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            int i = this.getGenDepth();
            int j = this.boundingBox.getYSpan() - 3 - 1;
            if (j <= 0) {
                j = 1;
            }

            int k;
            MineShaftPiece structurePiece2;
            BoundingBox boundingBox4;
            for(k = 0; k < this.boundingBox.getXSpan(); k += 4) {
                k += random.nextInt(this.boundingBox.getXSpan());
                if (k + 3 > this.boundingBox.getXSpan()) {
                    break;
                }

                structurePiece2 = MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 + k, this.boundingBox.y0 + random.nextInt(j) + 1, this.boundingBox.z0 - 1, Direction.NORTH, i);
                if (structurePiece2 != null) {
                    boundingBox4 = structurePiece2.getBoundingBox();
                    this.childEntranceBoxes.add(new BoundingBox(boundingBox4.x0, boundingBox4.y0, this.boundingBox.z0, boundingBox4.x1, boundingBox4.y1, this.boundingBox.z0 + 1));
                }
            }

            for(k = 0; k < this.boundingBox.getXSpan(); k += 4) {
                k += random.nextInt(this.boundingBox.getXSpan());
                if (k + 3 > this.boundingBox.getXSpan()) {
                    break;
                }

                structurePiece2 = MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 + k, this.boundingBox.y0 + random.nextInt(j) + 1, this.boundingBox.z1 + 1, Direction.SOUTH, i);
                if (structurePiece2 != null) {
                    boundingBox4 = structurePiece2.getBoundingBox();
                    this.childEntranceBoxes.add(new BoundingBox(boundingBox4.x0, boundingBox4.y0, this.boundingBox.z1 - 1, boundingBox4.x1, boundingBox4.y1, this.boundingBox.z1));
                }
            }

            for(k = 0; k < this.boundingBox.getZSpan(); k += 4) {
                k += random.nextInt(this.boundingBox.getZSpan());
                if (k + 3 > this.boundingBox.getZSpan()) {
                    break;
                }

                structurePiece2 = MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x0 - 1, this.boundingBox.y0 + random.nextInt(j) + 1, this.boundingBox.z0 + k, Direction.WEST, i);
                if (structurePiece2 != null) {
                    boundingBox4 = structurePiece2.getBoundingBox();
                    this.childEntranceBoxes.add(new BoundingBox(this.boundingBox.x0, boundingBox4.y0, boundingBox4.z0, this.boundingBox.x0 + 1, boundingBox4.y1, boundingBox4.z1));
                }
            }

            for(k = 0; k < this.boundingBox.getZSpan(); k += 4) {
                k += random.nextInt(this.boundingBox.getZSpan());
                if (k + 3 > this.boundingBox.getZSpan()) {
                    break;
                }

                structurePiece2 = MineShaftPieces.generateAndAddPiece(structurePiece, list, random, this.boundingBox.x1 + 1, this.boundingBox.y0 + random.nextInt(j) + 1, this.boundingBox.z0 + k, Direction.EAST, i);
                if (structurePiece2 != null) {
                    boundingBox4 = structurePiece2.getBoundingBox();
                    this.childEntranceBoxes.add(new BoundingBox(this.boundingBox.x1 - 1, boundingBox4.y0, boundingBox4.z0, this.boundingBox.x1, boundingBox4.y1, boundingBox4.z1));
                }
            }

        }

        public boolean postProcess(WorldGenLevel worldGenLevel, StructureFeatureManager structureFeatureManager, ChunkGenerator chunkGenerator, Random random, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            if (this.edgesLiquid(worldGenLevel, boundingBox)) {
                return false;
            } else {
                this.generateBox(worldGenLevel, boundingBox, this.boundingBox.x0, this.boundingBox.y0, this.boundingBox.z0, this.boundingBox.x1, this.boundingBox.y0, this.boundingBox.z1, Blocks.DIRT.defaultBlockState(), CAVE_AIR, true);
                this.generateBox(worldGenLevel, boundingBox, this.boundingBox.x0, this.boundingBox.y0 + 1, this.boundingBox.z0, this.boundingBox.x1, Math.min(this.boundingBox.y0 + 3, this.boundingBox.y1), this.boundingBox.z1, CAVE_AIR, CAVE_AIR, false);
                Iterator var8 = this.childEntranceBoxes.iterator();

                while(var8.hasNext()) {
                    BoundingBox boundingBox2 = (BoundingBox)var8.next();
                    this.generateBox(worldGenLevel, boundingBox, boundingBox2.x0, boundingBox2.y1 - 2, boundingBox2.z0, boundingBox2.x1, boundingBox2.y1, boundingBox2.z1, CAVE_AIR, CAVE_AIR, false);
                }

                this.generateUpperHalfSphere(worldGenLevel, boundingBox, this.boundingBox.x0, this.boundingBox.y0 + 4, this.boundingBox.z0, this.boundingBox.x1, this.boundingBox.y1, this.boundingBox.z1, CAVE_AIR, false);
                return true;
            }
        }

        public void move(int i, int j, int k) {
            super.move(i, j, k);
            Iterator var4 = this.childEntranceBoxes.iterator();

            while(var4.hasNext()) {
                BoundingBox boundingBox = (BoundingBox)var4.next();
                boundingBox.move(i, j, k);
            }

        }

        protected void addAdditionalSaveData(CompoundTag compoundTag) {
            super.addAdditionalSaveData(compoundTag);
            ListTag listTag = new ListTag();
            Iterator var3 = this.childEntranceBoxes.iterator();

            while(var3.hasNext()) {
                BoundingBox boundingBox = (BoundingBox)var3.next();
                listTag.add(boundingBox.createTag());
            }

            compoundTag.put("Entrances", listTag);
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

        protected boolean isSupportingBox(BlockGetter blockGetter, BoundingBox boundingBox, int i, int j, int k, int l) {
            for(int m = i; m <= j; ++m) {
                if (this.getBlock(blockGetter, m, k + 1, l, boundingBox).isAir()) {
                    return false;
                }
            }

            return true;
        }
    }
}

