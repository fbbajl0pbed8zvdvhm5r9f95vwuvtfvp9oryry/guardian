package net.minecraft.world.level.levelgen.structure.structures;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import org.slf4j.Logger;

public class MineshaftPieces {
    static final Logger LOGGER = LogUtils.getLogger();
    private static final int DEFAULT_SHAFT_WIDTH = 3;
    private static final int DEFAULT_SHAFT_HEIGHT = 3;
    private static final int DEFAULT_SHAFT_LENGTH = 5;
    private static final int MAX_PILLAR_HEIGHT = 20;
    private static final int MAX_CHAIN_HEIGHT = 50;
    private static final int MAX_DEPTH = 8;
    public static final int MAGIC_START_Y = 50;

    private static MineShaftPiece createRandomShaftPiece(StructurePieceAccessor structurePieceAccessor, RandomSource randomSource, int i, int j, int k, @Nullable Direction direction, int l, MineshaftStructure.Type type) {
        int m = randomSource.nextInt(100);
        BoundingBox boundingBox2;
        if (m >= 80) {
            boundingBox2 = MineshaftPieces.MineShaftCrossing.findCrossing(structurePieceAccessor, randomSource, i, j, k, direction);
            if (boundingBox2 != null) {
                return new MineShaftCrossing(l, boundingBox2, direction, type);
            }
        } else if (m >= 70) {
            boundingBox2 = MineshaftPieces.MineShaftStairs.findStairs(structurePieceAccessor, randomSource, i, j, k, direction);
            if (boundingBox2 != null) {
                return new MineShaftStairs(l, boundingBox2, direction, type);
            }
        } else {
            boundingBox2 = MineshaftPieces.MineShaftCorridor.findCorridorSize(structurePieceAccessor, randomSource, i, j, k, direction);
            if (boundingBox2 != null) {
                return new MineShaftCorridor(l, randomSource, boundingBox2, direction, type);
            }
        }

        return null;
    }

    static MineShaftPiece generateAndAddPiece(StructurePiece structurePiece, StructurePieceAccessor structurePieceAccessor, RandomSource randomSource, int i, int j, int k, Direction direction, int l) {
        if (l > 8) {
            return null;
        } else if (Math.abs(i - structurePiece.getBoundingBox().minX()) <= 80 && Math.abs(k - structurePiece.getBoundingBox().minZ()) <= 80) {
            MineshaftStructure.Type type = ((MineShaftPiece)structurePiece).type;
            MineShaftPiece mineShaftPiece = createRandomShaftPiece(structurePieceAccessor, randomSource, i, j, k, direction, l + 1, type);
            if (mineShaftPiece != null) {
                structurePieceAccessor.addPiece(mineShaftPiece);
                mineShaftPiece.addChildren(structurePiece, structurePieceAccessor, randomSource);
            }

            return mineShaftPiece;
        } else {
            return null;
        }
    }

    public static class MineShaftCrossing extends MineShaftPiece {
        private final Direction direction;
        private final boolean isTwoFloored;

        public MineShaftCrossing(CompoundTag compoundTag) {
            super(StructurePieceType.MINE_SHAFT_CROSSING, compoundTag);
            this.isTwoFloored = compoundTag.getBoolean("tf");
            this.direction = Direction.from2DDataValue(compoundTag.getInt("D"));
        }

        protected void addAdditionalSaveData(StructurePieceSerializationContext structurePieceSerializationContext, CompoundTag compoundTag) {
            super.addAdditionalSaveData(structurePieceSerializationContext, compoundTag);
            compoundTag.putBoolean("tf", this.isTwoFloored);
            compoundTag.putInt("D", this.direction.get2DDataValue());
        }

        public MineShaftCrossing(int i, BoundingBox boundingBox, @Nullable Direction direction, MineshaftStructure.Type type) {
            super(StructurePieceType.MINE_SHAFT_CROSSING, i, type, boundingBox);
            this.direction = direction;
            this.isTwoFloored = boundingBox.getYSpan() > 3;
        }

        @Nullable
        public static BoundingBox findCrossing(StructurePieceAccessor structurePieceAccessor, RandomSource randomSource, int i, int j, int k, Direction direction) {
            byte m;
            if (randomSource.nextInt(4) == 0) {
                m = 6;
            } else {
                m = 2;
            }

            BoundingBox boundingBox4;
            switch (direction) {
                case NORTH:
                default:
                    boundingBox4 = new BoundingBox(-1, 0, -4, 3, m, 0);
                    break;
                case SOUTH:
                    boundingBox4 = new BoundingBox(-1, 0, 0, 3, m, 4);
                    break;
                case WEST:
                    boundingBox4 = new BoundingBox(-4, 0, -1, 0, m, 3);
                    break;
                case EAST:
                    boundingBox4 = new BoundingBox(0, 0, -1, 4, m, 3);
            }

            boundingBox4.move(i, j, k);
            return structurePieceAccessor.findCollisionPiece(boundingBox4) != null ? null : boundingBox4;
        }

        public void addChildren(StructurePiece structurePiece, StructurePieceAccessor structurePieceAccessor, RandomSource randomSource) {
            int i = this.getGenDepth();
            switch (this.direction) {
                case NORTH:
                default:
                    MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() + 1, this.boundingBox.minY(), this.boundingBox.minZ() - 1, Direction.NORTH, i);
                    MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() - 1, this.boundingBox.minY(), this.boundingBox.minZ() + 1, Direction.WEST, i);
                    MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.maxX() + 1, this.boundingBox.minY(), this.boundingBox.minZ() + 1, Direction.EAST, i);
                    break;
                case SOUTH:
                    MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() + 1, this.boundingBox.minY(), this.boundingBox.maxZ() + 1, Direction.SOUTH, i);
                    MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() - 1, this.boundingBox.minY(), this.boundingBox.minZ() + 1, Direction.WEST, i);
                    MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.maxX() + 1, this.boundingBox.minY(), this.boundingBox.minZ() + 1, Direction.EAST, i);
                    break;
                case WEST:
                    MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() + 1, this.boundingBox.minY(), this.boundingBox.minZ() - 1, Direction.NORTH, i);
                    MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() + 1, this.boundingBox.minY(), this.boundingBox.maxZ() + 1, Direction.SOUTH, i);
                    MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() - 1, this.boundingBox.minY(), this.boundingBox.minZ() + 1, Direction.WEST, i);
                    break;
                case EAST:
                    MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() + 1, this.boundingBox.minY(), this.boundingBox.minZ() - 1, Direction.NORTH, i);
                    MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() + 1, this.boundingBox.minY(), this.boundingBox.maxZ() + 1, Direction.SOUTH, i);
                    MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.maxX() + 1, this.boundingBox.minY(), this.boundingBox.minZ() + 1, Direction.EAST, i);
            }

            if (this.isTwoFloored) {
                if (randomSource.nextBoolean()) {
                    MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() + 1, this.boundingBox.minY() + 3 + 1, this.boundingBox.minZ() - 1, Direction.NORTH, i);
                }

                if (randomSource.nextBoolean()) {
                    MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() - 1, this.boundingBox.minY() + 3 + 1, this.boundingBox.minZ() + 1, Direction.WEST, i);
                }

                if (randomSource.nextBoolean()) {
                    MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.maxX() + 1, this.boundingBox.minY() + 3 + 1, this.boundingBox.minZ() + 1, Direction.EAST, i);
                }

                if (randomSource.nextBoolean()) {
                    MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() + 1, this.boundingBox.minY() + 3 + 1, this.boundingBox.maxZ() + 1, Direction.SOUTH, i);
                }
            }

        }

        public void postProcess(WorldGenLevel worldGenLevel, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource randomSource, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            if (!this.isInInvalidLocation(worldGenLevel, boundingBox)) {
                BlockState blockState = this.type.getPlanksState();
                if (this.isTwoFloored) {
                    this.generateBox(worldGenLevel, boundingBox, this.boundingBox.minX() + 1, this.boundingBox.minY(), this.boundingBox.minZ(), this.boundingBox.maxX() - 1, this.boundingBox.minY() + 3 - 1, this.boundingBox.maxZ(), CAVE_AIR, CAVE_AIR, false);
                    this.generateBox(worldGenLevel, boundingBox, this.boundingBox.minX(), this.boundingBox.minY(), this.boundingBox.minZ() + 1, this.boundingBox.maxX(), this.boundingBox.minY() + 3 - 1, this.boundingBox.maxZ() - 1, CAVE_AIR, CAVE_AIR, false);
                    this.generateBox(worldGenLevel, boundingBox, this.boundingBox.minX() + 1, this.boundingBox.maxY() - 2, this.boundingBox.minZ(), this.boundingBox.maxX() - 1, this.boundingBox.maxY(), this.boundingBox.maxZ(), CAVE_AIR, CAVE_AIR, false);
                    this.generateBox(worldGenLevel, boundingBox, this.boundingBox.minX(), this.boundingBox.maxY() - 2, this.boundingBox.minZ() + 1, this.boundingBox.maxX(), this.boundingBox.maxY(), this.boundingBox.maxZ() - 1, CAVE_AIR, CAVE_AIR, false);
                    this.generateBox(worldGenLevel, boundingBox, this.boundingBox.minX() + 1, this.boundingBox.minY() + 3, this.boundingBox.minZ() + 1, this.boundingBox.maxX() - 1, this.boundingBox.minY() + 3, this.boundingBox.maxZ() - 1, CAVE_AIR, CAVE_AIR, false);
                } else {
                    this.generateBox(worldGenLevel, boundingBox, this.boundingBox.minX() + 1, this.boundingBox.minY(), this.boundingBox.minZ(), this.boundingBox.maxX() - 1, this.boundingBox.maxY(), this.boundingBox.maxZ(), CAVE_AIR, CAVE_AIR, false);
                    this.generateBox(worldGenLevel, boundingBox, this.boundingBox.minX(), this.boundingBox.minY(), this.boundingBox.minZ() + 1, this.boundingBox.maxX(), this.boundingBox.maxY(), this.boundingBox.maxZ() - 1, CAVE_AIR, CAVE_AIR, false);
                }

                this.placeSupportPillar(worldGenLevel, boundingBox, this.boundingBox.minX() + 1, this.boundingBox.minY(), this.boundingBox.minZ() + 1, this.boundingBox.maxY());
                this.placeSupportPillar(worldGenLevel, boundingBox, this.boundingBox.minX() + 1, this.boundingBox.minY(), this.boundingBox.maxZ() - 1, this.boundingBox.maxY());
                this.placeSupportPillar(worldGenLevel, boundingBox, this.boundingBox.maxX() - 1, this.boundingBox.minY(), this.boundingBox.minZ() + 1, this.boundingBox.maxY());
                this.placeSupportPillar(worldGenLevel, boundingBox, this.boundingBox.maxX() - 1, this.boundingBox.minY(), this.boundingBox.maxZ() - 1, this.boundingBox.maxY());
                int i = this.boundingBox.minY() - 1;

                for(int j = this.boundingBox.minX(); j <= this.boundingBox.maxX(); ++j) {
                    for(int k = this.boundingBox.minZ(); k <= this.boundingBox.maxZ(); ++k) {
                        this.setPlanksBlock(worldGenLevel, boundingBox, blockState, j, i, k);
                    }
                }

            }
        }

        private void placeSupportPillar(WorldGenLevel worldGenLevel, BoundingBox boundingBox, int i, int j, int k, int l) {
            if (!this.getBlock(worldGenLevel, i, l + 1, k, boundingBox).isAir()) {
                this.generateBox(worldGenLevel, boundingBox, i, j, k, i, l, k, this.type.getPlanksState(), CAVE_AIR, false);
            }

        }
    }

    public static class MineShaftStairs extends MineShaftPiece {
        public MineShaftStairs(int i, BoundingBox boundingBox, Direction direction, MineshaftStructure.Type type) {
            super(StructurePieceType.MINE_SHAFT_STAIRS, i, type, boundingBox);
            this.setOrientation(direction);
        }

        public MineShaftStairs(CompoundTag compoundTag) {
            super(StructurePieceType.MINE_SHAFT_STAIRS, compoundTag);
        }

        @Nullable
        public static BoundingBox findStairs(StructurePieceAccessor structurePieceAccessor, RandomSource randomSource, int i, int j, int k, Direction direction) {
            BoundingBox boundingBox4;
            switch (direction) {
                case NORTH:
                default:
                    boundingBox4 = new BoundingBox(0, -5, -8, 2, 2, 0);
                    break;
                case SOUTH:
                    boundingBox4 = new BoundingBox(0, -5, 0, 2, 2, 8);
                    break;
                case WEST:
                    boundingBox4 = new BoundingBox(-8, -5, 0, 0, 2, 2);
                    break;
                case EAST:
                    boundingBox4 = new BoundingBox(0, -5, 0, 8, 2, 2);
            }

            boundingBox4.move(i, j, k);
            return structurePieceAccessor.findCollisionPiece(boundingBox4) != null ? null : boundingBox4;
        }

        public void addChildren(StructurePiece structurePiece, StructurePieceAccessor structurePieceAccessor, RandomSource randomSource) {
            int i = this.getGenDepth();
            Direction direction = this.getOrientation();
            if (direction != null) {
                switch (direction) {
                    case NORTH:
                    default:
                        MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX(), this.boundingBox.minY(), this.boundingBox.minZ() - 1, Direction.NORTH, i);
                        break;
                    case SOUTH:
                        MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX(), this.boundingBox.minY(), this.boundingBox.maxZ() + 1, Direction.SOUTH, i);
                        break;
                    case WEST:
                        MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() - 1, this.boundingBox.minY(), this.boundingBox.minZ(), Direction.WEST, i);
                        break;
                    case EAST:
                        MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.maxX() + 1, this.boundingBox.minY(), this.boundingBox.minZ(), Direction.EAST, i);
                }
            }

        }

        public void postProcess(WorldGenLevel worldGenLevel, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource randomSource, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            if (!this.isInInvalidLocation(worldGenLevel, boundingBox)) {
                this.generateBox(worldGenLevel, boundingBox, 0, 5, 0, 2, 7, 1, CAVE_AIR, CAVE_AIR, false);
                this.generateBox(worldGenLevel, boundingBox, 0, 0, 7, 2, 2, 8, CAVE_AIR, CAVE_AIR, false);

                for(int i = 0; i < 5; ++i) {
                    this.generateBox(worldGenLevel, boundingBox, 0, 5 - i - (i < 4 ? 1 : 0), 2 + i, 2, 7 - i, 2 + i, CAVE_AIR, CAVE_AIR, false);
                }

            }
        }
    }

    public static class MineShaftCorridor extends MineShaftPiece {
        private final boolean hasRails;
        private final boolean spiderCorridor;
        private boolean hasPlacedSpider;
        private final int numSections;

        public MineShaftCorridor(CompoundTag compoundTag) {
            super(StructurePieceType.MINE_SHAFT_CORRIDOR, compoundTag);
            this.hasRails = compoundTag.getBoolean("hr");
            this.spiderCorridor = compoundTag.getBoolean("sc");
            this.hasPlacedSpider = compoundTag.getBoolean("hps");
            this.numSections = compoundTag.getInt("Num");
        }

        protected void addAdditionalSaveData(StructurePieceSerializationContext structurePieceSerializationContext, CompoundTag compoundTag) {
            super.addAdditionalSaveData(structurePieceSerializationContext, compoundTag);
            compoundTag.putBoolean("hr", this.hasRails);
            compoundTag.putBoolean("sc", this.spiderCorridor);
            compoundTag.putBoolean("hps", this.hasPlacedSpider);
            compoundTag.putInt("Num", this.numSections);
        }

        public MineShaftCorridor(int i, RandomSource randomSource, BoundingBox boundingBox, Direction direction, MineshaftStructure.Type type) {
            super(StructurePieceType.MINE_SHAFT_CORRIDOR, i, type, boundingBox);
            this.setOrientation(direction);
            this.hasRails = randomSource.nextInt(3) == 0;
            this.spiderCorridor = !this.hasRails && randomSource.nextInt(23) == 0;
            if (this.getOrientation().getAxis() == Direction.Axis.Z) {
                this.numSections = boundingBox.getZSpan() / 5;
            } else {
                this.numSections = boundingBox.getXSpan() / 5;
            }

        }

        @Nullable
        public static BoundingBox findCorridorSize(StructurePieceAccessor structurePieceAccessor, RandomSource randomSource, int i, int j, int k, Direction direction) {
            for(int l = randomSource.nextInt(3) + 2; l > 0; --l) {
                int m = l * 5;
                BoundingBox boundingBox4;
                switch (direction) {
                    case NORTH:
                    default:
                        boundingBox4 = new BoundingBox(0, 0, -(m - 1), 2, 2, 0);
                        break;
                    case SOUTH:
                        boundingBox4 = new BoundingBox(0, 0, 0, 2, 2, m - 1);
                        break;
                    case WEST:
                        boundingBox4 = new BoundingBox(-(m - 1), 0, 0, 0, 2, 2);
                        break;
                    case EAST:
                        boundingBox4 = new BoundingBox(0, 0, 0, m - 1, 2, 2);
                }

                boundingBox4.move(i, j, k);
                if (structurePieceAccessor.findCollisionPiece(boundingBox4) == null) {
                    return boundingBox4;
                }
            }

            return null;
        }

        public void addChildren(StructurePiece structurePiece, StructurePieceAccessor structurePieceAccessor, RandomSource randomSource) {
            int i = this.getGenDepth();
            int j = randomSource.nextInt(4);
            Direction direction = this.getOrientation();
            if (direction != null) {
                switch (direction) {
                    case NORTH:
                    default:
                        if (j <= 1) {
                            MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX(), this.boundingBox.minY() - 1 + randomSource.nextInt(3), this.boundingBox.minZ() - 1, direction, i);
                        } else if (j == 2) {
                            MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() - 1, this.boundingBox.minY() - 1 + randomSource.nextInt(3), this.boundingBox.minZ(), Direction.WEST, i);
                        } else {
                            MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.maxX() + 1, this.boundingBox.minY() - 1 + randomSource.nextInt(3), this.boundingBox.minZ(), Direction.EAST, i);
                        }
                        break;
                    case SOUTH:
                        if (j <= 1) {
                            MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX(), this.boundingBox.minY() - 1 + randomSource.nextInt(3), this.boundingBox.maxZ() + 1, direction, i);
                        } else if (j == 2) {
                            MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() - 1, this.boundingBox.minY() - 1 + randomSource.nextInt(3), this.boundingBox.maxZ() - 3, Direction.WEST, i);
                        } else {
                            MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.maxX() + 1, this.boundingBox.minY() - 1 + randomSource.nextInt(3), this.boundingBox.maxZ() - 3, Direction.EAST, i);
                        }
                        break;
                    case WEST:
                        if (j <= 1) {
                            MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() - 1, this.boundingBox.minY() - 1 + randomSource.nextInt(3), this.boundingBox.minZ(), direction, i);
                        } else if (j == 2) {
                            MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX(), this.boundingBox.minY() - 1 + randomSource.nextInt(3), this.boundingBox.minZ() - 1, Direction.NORTH, i);
                        } else {
                            MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX(), this.boundingBox.minY() - 1 + randomSource.nextInt(3), this.boundingBox.maxZ() + 1, Direction.SOUTH, i);
                        }
                        break;
                    case EAST:
                        if (j <= 1) {
                            MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.maxX() + 1, this.boundingBox.minY() - 1 + randomSource.nextInt(3), this.boundingBox.minZ(), direction, i);
                        } else if (j == 2) {
                            MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.maxX() - 3, this.boundingBox.minY() - 1 + randomSource.nextInt(3), this.boundingBox.minZ() - 1, Direction.NORTH, i);
                        } else {
                            MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.maxX() - 3, this.boundingBox.minY() - 1 + randomSource.nextInt(3), this.boundingBox.maxZ() + 1, Direction.SOUTH, i);
                        }
                }
            }

            if (i < 8) {
                int k;
                int l;
                if (direction != Direction.NORTH && direction != Direction.SOUTH) {
                    for(k = this.boundingBox.minX() + 3; k + 3 <= this.boundingBox.maxX(); k += 5) {
                        l = randomSource.nextInt(5);
                        if (l == 0) {
                            MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, k, this.boundingBox.minY(), this.boundingBox.minZ() - 1, Direction.NORTH, i + 1);
                        } else if (l == 1) {
                            MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, k, this.boundingBox.minY(), this.boundingBox.maxZ() + 1, Direction.SOUTH, i + 1);
                        }
                    }
                } else {
                    for(k = this.boundingBox.minZ() + 3; k + 3 <= this.boundingBox.maxZ(); k += 5) {
                        l = randomSource.nextInt(5);
                        if (l == 0) {
                            MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() - 1, this.boundingBox.minY(), k, Direction.WEST, i + 1);
                        } else if (l == 1) {
                            MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.maxX() + 1, this.boundingBox.minY(), k, Direction.EAST, i + 1);
                        }
                    }
                }
            }

        }

        protected boolean createChest(WorldGenLevel worldGenLevel, BoundingBox boundingBox, RandomSource randomSource, int i, int j, int k, ResourceLocation resourceLocation) {
            BlockPos blockPos = this.getWorldPos(i, j, k);
            if (boundingBox.isInside(blockPos) && worldGenLevel.getBlockState(blockPos).isAir() && !worldGenLevel.getBlockState(blockPos.below()).isAir()) {
                BlockState blockState = (BlockState)Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, randomSource.nextBoolean() ? RailShape.NORTH_SOUTH : RailShape.EAST_WEST);
                this.placeBlock(worldGenLevel, blockState, i, j, k, boundingBox);
                MinecartChest minecartChest = new MinecartChest(worldGenLevel.getLevel(), (double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5);
                minecartChest.setLootTable(resourceLocation, randomSource.nextLong());
                worldGenLevel.addFreshEntity(minecartChest);
                return true;
            } else {
                return false;
            }
        }

        public void postProcess(WorldGenLevel worldGenLevel, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource randomSource, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            if (!this.isInInvalidLocation(worldGenLevel, boundingBox)) {
                int i = false;
                int j = true;
                int k = false;
                int l = true;
                int m = this.numSections * 5 - 1;
                BlockState blockState = this.type.getPlanksState();
                this.generateBox(worldGenLevel, boundingBox, 0, 0, 0, 2, 1, m, CAVE_AIR, CAVE_AIR, false);
                this.generateMaybeBox(worldGenLevel, boundingBox, randomSource, 0.8F, 0, 2, 0, 2, 2, m, CAVE_AIR, CAVE_AIR, false, false);
                if (this.spiderCorridor) {
                    this.generateMaybeBox(worldGenLevel, boundingBox, randomSource, 0.6F, 0, 0, 0, 2, 1, m, Blocks.COBWEB.defaultBlockState(), CAVE_AIR, false, true);
                }

                int r;
                int o;
                for(r = 0; r < this.numSections; ++r) {
                    o = 2 + r * 5;
                    this.placeSupport(worldGenLevel, boundingBox, 0, 0, o, 2, 2, randomSource);
                    this.maybePlaceCobWeb(worldGenLevel, boundingBox, randomSource, 0.1F, 0, 2, o - 1);
                    this.maybePlaceCobWeb(worldGenLevel, boundingBox, randomSource, 0.1F, 2, 2, o - 1);
                    this.maybePlaceCobWeb(worldGenLevel, boundingBox, randomSource, 0.1F, 0, 2, o + 1);
                    this.maybePlaceCobWeb(worldGenLevel, boundingBox, randomSource, 0.1F, 2, 2, o + 1);
                    this.maybePlaceCobWeb(worldGenLevel, boundingBox, randomSource, 0.05F, 0, 2, o - 2);
                    this.maybePlaceCobWeb(worldGenLevel, boundingBox, randomSource, 0.05F, 2, 2, o - 2);
                    this.maybePlaceCobWeb(worldGenLevel, boundingBox, randomSource, 0.05F, 0, 2, o + 2);
                    this.maybePlaceCobWeb(worldGenLevel, boundingBox, randomSource, 0.05F, 2, 2, o + 2);
                    if (randomSource.nextInt(100) == 0) {
                        this.createChest(worldGenLevel, boundingBox, randomSource, 2, 0, o - 1, BuiltInLootTables.ABANDONED_MINESHAFT);
                    }

                    if (randomSource.nextInt(100) == 0) {
                        this.createChest(worldGenLevel, boundingBox, randomSource, 0, 0, o + 1, BuiltInLootTables.ABANDONED_MINESHAFT);
                    }

                    if (this.spiderCorridor && !this.hasPlacedSpider) {
                        int p = true;
                        int q = o - 1 + randomSource.nextInt(3);
                        BlockPos blockPos2 = this.getWorldPos(1, 0, q);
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

                for(r = 0; r <= 2; ++r) {
                    for(o = 0; o <= m; ++o) {
                        this.setPlanksBlock(worldGenLevel, boundingBox, blockState, r, -1, o);
                    }
                }

                int t = true;
                this.placeDoubleLowerOrUpperSupport(worldGenLevel, boundingBox, 0, -1, 2);
                if (this.numSections > 1) {
                    o = m - 2;
                    this.placeDoubleLowerOrUpperSupport(worldGenLevel, boundingBox, 0, -1, o);
                }

                if (this.hasRails) {
                    BlockState blockState2 = (BlockState)Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.NORTH_SOUTH);

                    for(int v = 0; v <= m; ++v) {
                        BlockState blockState3 = this.getBlock(worldGenLevel, 1, -1, v, boundingBox);
                        if (!blockState3.isAir() && blockState3.isSolidRender(worldGenLevel, this.getWorldPos(1, -1, v))) {
                            float f = this.isInterior(worldGenLevel, 1, 0, v, boundingBox) ? 0.7F : 0.9F;
                            this.maybeGenerateBlock(worldGenLevel, boundingBox, randomSource, f, 1, 0, v, blockState2);
                        }
                    }
                }

            }
        }

        private void placeDoubleLowerOrUpperSupport(WorldGenLevel worldGenLevel, BoundingBox boundingBox, int i, int j, int k) {
            BlockState blockState = this.type.getWoodState();
            BlockState blockState2 = this.type.getPlanksState();
            if (this.getBlock(worldGenLevel, i, j, k, boundingBox).is(blockState2.getBlock())) {
                this.fillPillarDownOrChainUp(worldGenLevel, blockState, i, j, k, boundingBox);
            }

            if (this.getBlock(worldGenLevel, i + 2, j, k, boundingBox).is(blockState2.getBlock())) {
                this.fillPillarDownOrChainUp(worldGenLevel, blockState, i + 2, j, k, boundingBox);
            }

        }

        protected void fillColumnDown(WorldGenLevel worldGenLevel, BlockState blockState, int i, int j, int k, BoundingBox boundingBox) {
            BlockPos.MutableBlockPos mutableBlockPos = this.getWorldPos(i, j, k);
            if (boundingBox.isInside(mutableBlockPos)) {
                int l = mutableBlockPos.getY();

                while(this.isReplaceableByStructures(worldGenLevel.getBlockState(mutableBlockPos)) && mutableBlockPos.getY() > worldGenLevel.getMinBuildHeight() + 1) {
                    mutableBlockPos.move(Direction.DOWN);
                }

                if (this.canPlaceColumnOnTopOf(worldGenLevel, mutableBlockPos, worldGenLevel.getBlockState(mutableBlockPos))) {
                    while(mutableBlockPos.getY() < l) {
                        mutableBlockPos.move(Direction.UP);
                        worldGenLevel.setBlock(mutableBlockPos, blockState, 2);
                    }

                }
            }
        }

        protected void fillPillarDownOrChainUp(WorldGenLevel worldGenLevel, BlockState blockState, int i, int j, int k, BoundingBox boundingBox) {
            BlockPos.MutableBlockPos mutableBlockPos = this.getWorldPos(i, j, k);
            if (boundingBox.isInside(mutableBlockPos)) {
                int l = mutableBlockPos.getY();
                int m = 1;
                boolean bl = true;

                for(boolean bl2 = true; bl || bl2; ++m) {
                    BlockState blockState3;
                    boolean bl4;
                    if (bl) {
                        mutableBlockPos.setY(l - m);
                        blockState3 = worldGenLevel.getBlockState(mutableBlockPos);
                        bl4 = this.isReplaceableByStructures(blockState3) && !blockState3.is(Blocks.LAVA);
                        if (!bl4 && this.canPlaceColumnOnTopOf(worldGenLevel, mutableBlockPos, blockState3)) {
                            fillColumnBetween(worldGenLevel, blockState, mutableBlockPos, l - m + 1, l);
                            return;
                        }

                        bl = m <= 20 && bl4 && mutableBlockPos.getY() > worldGenLevel.getMinBuildHeight() + 1;
                    }

                    if (bl2) {
                        mutableBlockPos.setY(l + m);
                        blockState3 = worldGenLevel.getBlockState(mutableBlockPos);
                        bl4 = this.isReplaceableByStructures(blockState3);
                        if (!bl4 && this.canHangChainBelow(worldGenLevel, mutableBlockPos, blockState3)) {
                            worldGenLevel.setBlock(mutableBlockPos.setY(l + 1), this.type.getFenceState(), 2);
                            fillColumnBetween(worldGenLevel, Blocks.CHAIN.defaultBlockState(), mutableBlockPos, l + 2, l + m);
                            return;
                        }

                        bl2 = m <= 50 && bl4 && mutableBlockPos.getY() < worldGenLevel.getMaxBuildHeight() - 1;
                    }
                }

            }
        }

        private static void fillColumnBetween(WorldGenLevel worldGenLevel, BlockState blockState, BlockPos.MutableBlockPos mutableBlockPos, int i, int j) {
            for(int k = i; k < j; ++k) {
                worldGenLevel.setBlock(mutableBlockPos.setY(k), blockState, 2);
            }

        }

        private boolean canPlaceColumnOnTopOf(LevelReader levelReader, BlockPos blockPos, BlockState blockState) {
            return blockState.isFaceSturdy(levelReader, blockPos, Direction.UP);
        }

        private boolean canHangChainBelow(LevelReader levelReader, BlockPos blockPos, BlockState blockState) {
            return Block.canSupportCenter(levelReader, blockPos, Direction.DOWN) && !(blockState.getBlock() instanceof FallingBlock);
        }

        private void placeSupport(WorldGenLevel worldGenLevel, BoundingBox boundingBox, int i, int j, int k, int l, int m, RandomSource randomSource) {
            if (this.isSupportingBox(worldGenLevel, boundingBox, i, m, l, k)) {
                BlockState blockState = this.type.getPlanksState();
                BlockState blockState2 = this.type.getFenceState();
                this.generateBox(worldGenLevel, boundingBox, i, j, k, i, l - 1, k, (BlockState)blockState2.setValue(FenceBlock.WEST, true), CAVE_AIR, false);
                this.generateBox(worldGenLevel, boundingBox, m, j, k, m, l - 1, k, (BlockState)blockState2.setValue(FenceBlock.EAST, true), CAVE_AIR, false);
                if (randomSource.nextInt(4) == 0) {
                    this.generateBox(worldGenLevel, boundingBox, i, l, k, i, l, k, blockState, CAVE_AIR, false);
                    this.generateBox(worldGenLevel, boundingBox, m, l, k, m, l, k, blockState, CAVE_AIR, false);
                } else {
                    this.generateBox(worldGenLevel, boundingBox, i, l, k, m, l, k, blockState, CAVE_AIR, false);
                    this.maybeGenerateBlock(worldGenLevel, boundingBox, randomSource, 0.05F, i + 1, l, k - 1, (BlockState)Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.SOUTH));
                    this.maybeGenerateBlock(worldGenLevel, boundingBox, randomSource, 0.05F, i + 1, l, k + 1, (BlockState)Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.NORTH));
                }

            }
        }

        private void maybePlaceCobWeb(WorldGenLevel worldGenLevel, BoundingBox boundingBox, RandomSource randomSource, float f, int i, int j, int k) {
            if (this.isInterior(worldGenLevel, i, j, k, boundingBox) && randomSource.nextFloat() < f && this.hasSturdyNeighbours(worldGenLevel, boundingBox, i, j, k, 2)) {
                this.placeBlock(worldGenLevel, Blocks.COBWEB.defaultBlockState(), i, j, k, boundingBox);
            }

        }

        private boolean hasSturdyNeighbours(WorldGenLevel worldGenLevel, BoundingBox boundingBox, int i, int j, int k, int l) {
            BlockPos.MutableBlockPos mutableBlockPos = this.getWorldPos(i, j, k);
            int m = 0;
            Direction[] var9 = Direction.values();
            int var10 = var9.length;

            for(int var11 = 0; var11 < var10; ++var11) {
                Direction direction = var9[var11];
                mutableBlockPos.move(direction);
                if (boundingBox.isInside(mutableBlockPos) && worldGenLevel.getBlockState(mutableBlockPos).isFaceSturdy(worldGenLevel, mutableBlockPos, direction.getOpposite())) {
                    ++m;
                    if (m >= l) {
                        return true;
                    }
                }

                mutableBlockPos.move(direction.getOpposite());
            }

            return false;
        }
    }

    private abstract static class MineShaftPiece extends StructurePiece {
        protected MineshaftStructure.Type type;
        private final TagKey<Biome> biomeTag;

        public MineShaftPiece(StructurePieceType structurePieceType, int i, MineshaftStructure.Type type, BoundingBox boundingBox) {
            super(structurePieceType, i, boundingBox);
            this.type = type;
            this.biomeTag = type == MineshaftStructure.Type.MESA ? BiomeTags.HAS_MINESHAFT_MESA : BiomeTags.HAS_MINESHAFT;
        }

        public MineShaftPiece(StructurePieceType structurePieceType, CompoundTag compoundTag) {
            super(structurePieceType, compoundTag);
            this.type = MineshaftStructure.Type.byId(compoundTag.getInt("MST"));
            this.biomeTag = this.type == MineshaftStructure.Type.MESA ? BiomeTags.HAS_MINESHAFT_MESA : BiomeTags.HAS_MINESHAFT;
        }

        protected boolean canBeReplaced(LevelReader levelReader, int i, int j, int k, BoundingBox boundingBox) {
            BlockState blockState = this.getBlock(levelReader, i, j, k, boundingBox);
            return !blockState.is(this.type.getPlanksState().getBlock()) && !blockState.is(this.type.getWoodState().getBlock()) && !blockState.is(this.type.getFenceState().getBlock()) && !blockState.is(Blocks.CHAIN);
        }

        protected void addAdditionalSaveData(StructurePieceSerializationContext structurePieceSerializationContext, CompoundTag compoundTag) {
            compoundTag.putInt("MST", this.type.ordinal());
        }

        protected boolean isSupportingBox(BlockGetter blockGetter, BoundingBox boundingBox, int i, int j, int k, int l) {
            for(int m = i; m <= j; ++m) {
                if (this.getBlock(blockGetter, m, k + 1, l, boundingBox).isAir()) {
                    return false;
                }
            }

            return true;
        }

        protected boolean isInInvalidLocation(LevelAccessor levelAccessor, BoundingBox boundingBox) {
            int i = Math.max(this.boundingBox.minX() - 1, boundingBox.minX());
            int j = Math.max(this.boundingBox.minY() - 1, boundingBox.minY());
            int k = Math.max(this.boundingBox.minZ() - 1, boundingBox.minZ());
            int l = Math.min(this.boundingBox.maxX() + 1, boundingBox.maxX());
            int m = Math.min(this.boundingBox.maxY() + 1, boundingBox.maxY());
            int n = Math.min(this.boundingBox.maxZ() + 1, boundingBox.maxZ());
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos((i + l) / 2, (j + m) / 2, (k + n) / 2);
            if (!levelAccessor.getBiome(mutableBlockPos).is(this.biomeTag)) {
                return true;
            } else {
                int s;
                int t;
                for(s = i; s <= l; ++s) {
                    for(t = k; t <= n; ++t) {
                        if (levelAccessor.getBlockState(mutableBlockPos.set(s, j, t)).getMaterial().isLiquid()) {
                            return true;
                        }

                        if (levelAccessor.getBlockState(mutableBlockPos.set(s, m, t)).getMaterial().isLiquid()) {
                            return true;
                        }
                    }
                }

                for(s = i; s <= l; ++s) {
                    for(t = j; t <= m; ++t) {
                        if (levelAccessor.getBlockState(mutableBlockPos.set(s, t, k)).getMaterial().isLiquid()) {
                            return true;
                        }

                        if (levelAccessor.getBlockState(mutableBlockPos.set(s, t, n)).getMaterial().isLiquid()) {
                            return true;
                        }
                    }
                }

                for(s = k; s <= n; ++s) {
                    for(t = j; t <= m; ++t) {
                        if (levelAccessor.getBlockState(mutableBlockPos.set(i, t, s)).getMaterial().isLiquid()) {
                            return true;
                        }

                        if (levelAccessor.getBlockState(mutableBlockPos.set(l, t, s)).getMaterial().isLiquid()) {
                            return true;
                        }
                    }
                }

                return false;
            }
        }

        protected void setPlanksBlock(WorldGenLevel worldGenLevel, BoundingBox boundingBox, BlockState blockState, int i, int j, int k) {
            if (this.isInterior(worldGenLevel, i, j, k, boundingBox)) {
                BlockPos blockPos = this.getWorldPos(i, j, k);
                BlockState blockState2 = worldGenLevel.getBlockState(blockPos);
                if (!blockState2.isFaceSturdy(worldGenLevel, blockPos, Direction.UP)) {
                    worldGenLevel.setBlock(blockPos, blockState, 2);
                }

            }
        }
    }

    public static class MineShaftRoom extends MineShaftPiece {
        private final List<BoundingBox> childEntranceBoxes = Lists.newLinkedList();

        public MineShaftRoom(int i, RandomSource randomSource, int j, int k, MineshaftStructure.Type type) {
            super(StructurePieceType.MINE_SHAFT_ROOM, i, type, new BoundingBox(j, 50, k, j + 7 + randomSource.nextInt(6), 54 + randomSource.nextInt(6), k + 7 + randomSource.nextInt(6)));
            this.type = type;
        }

        public MineShaftRoom(CompoundTag compoundTag) {
            super(StructurePieceType.MINE_SHAFT_ROOM, compoundTag);
            DataResult var10000 = BoundingBox.CODEC.listOf().parse(NbtOps.INSTANCE, compoundTag.getList("Entrances", 11));
            Logger var10001 = MineshaftPieces.LOGGER;
            Objects.requireNonNull(var10001);
            Optional var2 = var10000.resultOrPartial(var10001::error);
            List var3 = this.childEntranceBoxes;
            Objects.requireNonNull(var3);
            var2.ifPresent(var3::addAll);
        }

        public void addChildren(StructurePiece structurePiece, StructurePieceAccessor structurePieceAccessor, RandomSource randomSource) {
            int i = this.getGenDepth();
            int j = this.boundingBox.getYSpan() - 3 - 1;
            if (j <= 0) {
                j = 1;
            }

            int k;
            MineShaftPiece structurePiece2;
            BoundingBox boundingBox4;
            for(k = 0; k < this.boundingBox.getXSpan(); k += 4) {
                k += randomSource.nextInt(this.boundingBox.getXSpan());
                if (k + 3 > this.boundingBox.getXSpan()) {
                    break;
                }

                structurePiece2 = MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() + k, this.boundingBox.minY() + randomSource.nextInt(j) + 1, this.boundingBox.minZ() - 1, Direction.NORTH, i);
                if (structurePiece2 != null) {
                    boundingBox4 = structurePiece2.getBoundingBox();
                    this.childEntranceBoxes.add(new BoundingBox(boundingBox4.minX(), boundingBox4.minY(), this.boundingBox.minZ(), boundingBox4.maxX(), boundingBox4.maxY(), this.boundingBox.minZ() + 1));
                }
            }

            for(k = 0; k < this.boundingBox.getXSpan(); k += 4) {
                k += randomSource.nextInt(this.boundingBox.getXSpan());
                if (k + 3 > this.boundingBox.getXSpan()) {
                    break;
                }

                structurePiece2 = MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() + k, this.boundingBox.minY() + randomSource.nextInt(j) + 1, this.boundingBox.maxZ() + 1, Direction.SOUTH, i);
                if (structurePiece2 != null) {
                    boundingBox4 = structurePiece2.getBoundingBox();
                    this.childEntranceBoxes.add(new BoundingBox(boundingBox4.minX(), boundingBox4.minY(), this.boundingBox.maxZ() - 1, boundingBox4.maxX(), boundingBox4.maxY(), this.boundingBox.maxZ()));
                }
            }

            for(k = 0; k < this.boundingBox.getZSpan(); k += 4) {
                k += randomSource.nextInt(this.boundingBox.getZSpan());
                if (k + 3 > this.boundingBox.getZSpan()) {
                    break;
                }

                structurePiece2 = MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.minX() - 1, this.boundingBox.minY() + randomSource.nextInt(j) + 1, this.boundingBox.minZ() + k, Direction.WEST, i);
                if (structurePiece2 != null) {
                    boundingBox4 = structurePiece2.getBoundingBox();
                    this.childEntranceBoxes.add(new BoundingBox(this.boundingBox.minX(), boundingBox4.minY(), boundingBox4.minZ(), this.boundingBox.minX() + 1, boundingBox4.maxY(), boundingBox4.maxZ()));
                }
            }

            for(k = 0; k < this.boundingBox.getZSpan(); k += 4) {
                k += randomSource.nextInt(this.boundingBox.getZSpan());
                if (k + 3 > this.boundingBox.getZSpan()) {
                    break;
                }

                structurePiece2 = MineshaftPieces.generateAndAddPiece(structurePiece, structurePieceAccessor, randomSource, this.boundingBox.maxX() + 1, this.boundingBox.minY() + randomSource.nextInt(j) + 1, this.boundingBox.minZ() + k, Direction.EAST, i);
                if (structurePiece2 != null) {
                    boundingBox4 = structurePiece2.getBoundingBox();
                    this.childEntranceBoxes.add(new BoundingBox(this.boundingBox.maxX() - 1, boundingBox4.minY(), boundingBox4.minZ(), this.boundingBox.maxX(), boundingBox4.maxY(), boundingBox4.maxZ()));
                }
            }

        }

        public void postProcess(WorldGenLevel worldGenLevel, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource randomSource, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
            if (!this.isInInvalidLocation(worldGenLevel, boundingBox)) {
                this.generateBox(worldGenLevel, boundingBox, this.boundingBox.minX(), this.boundingBox.minY() + 1, this.boundingBox.minZ(), this.boundingBox.maxX(), Math.min(this.boundingBox.minY() + 3, this.boundingBox.maxY()), this.boundingBox.maxZ(), CAVE_AIR, CAVE_AIR, false);
                Iterator var8 = this.childEntranceBoxes.iterator();

                while(var8.hasNext()) {
                    BoundingBox boundingBox2 = (BoundingBox)var8.next();
                    this.generateBox(worldGenLevel, boundingBox, boundingBox2.minX(), boundingBox2.maxY() - 2, boundingBox2.minZ(), boundingBox2.maxX(), boundingBox2.maxY(), boundingBox2.maxZ(), CAVE_AIR, CAVE_AIR, false);
                }

                this.generateUpperHalfSphere(worldGenLevel, boundingBox, this.boundingBox.minX(), this.boundingBox.minY() + 4, this.boundingBox.minZ(), this.boundingBox.maxX(), this.boundingBox.maxY(), this.boundingBox.maxZ(), CAVE_AIR, false);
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

        protected void addAdditionalSaveData(StructurePieceSerializationContext structurePieceSerializationContext, CompoundTag compoundTag) {
            super.addAdditionalSaveData(structurePieceSerializationContext, compoundTag);
            DataResult var10000 = BoundingBox.CODEC.listOf().encodeStart(NbtOps.INSTANCE, this.childEntranceBoxes);
            Logger var10001 = MineshaftPieces.LOGGER;
            Objects.requireNonNull(var10001);
            var10000.resultOrPartial(var10001::error).ifPresent((tag) -> {
                compoundTag.put("Entrances", tag);
            });
        }
    }
}

