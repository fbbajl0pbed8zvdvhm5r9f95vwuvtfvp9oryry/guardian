package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.IronBarsBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Half;
import net.minecraft.block.state.property.SlabType;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.structure.template.StructureManager;

public class StrongholdPieces {
    private static final StrongholdPieces.StrongholdPieceWeight[] PIECE_WEIGHTS = new StrongholdPieces.StrongholdPieceWeight[]{
        new StrongholdPieces.StrongholdPieceWeight(StrongholdPieces.StraightCorridor.class, 40, 0),
        new StrongholdPieces.StrongholdPieceWeight(StrongholdPieces.Prison.class, 5, 5),
        new StrongholdPieces.StrongholdPieceWeight(StrongholdPieces.LeftTurn.class, 20, 0),
        new StrongholdPieces.StrongholdPieceWeight(StrongholdPieces.RightTurn.class, 20, 0),
        new StrongholdPieces.StrongholdPieceWeight(StrongholdPieces.RoomCrossing.class, 10, 6),
        new StrongholdPieces.StrongholdPieceWeight(StrongholdPieces.StraightStairs.class, 5, 5),
        new StrongholdPieces.StrongholdPieceWeight(StrongholdPieces.SpiralStaircase.class, 5, 5),
        new StrongholdPieces.StrongholdPieceWeight(StrongholdPieces.FiveWayCrossing.class, 5, 4),
        new StrongholdPieces.StrongholdPieceWeight(StrongholdPieces.ChestCorridor.class, 5, 4),
        new StrongholdPieces.StrongholdPieceWeight(StrongholdPieces.Library.class, 10, 2) {
            @Override
            public boolean isValid(int i) {
                return super.isValid(i) && i > 4;
            }
        },
        new StrongholdPieces.StrongholdPieceWeight(StrongholdPieces.EndPortalRoom.class, 20, 1) {
            @Override
            public boolean isValid(int i) {
                return super.isValid(i) && i > 5;
            }
        }
    };
    private static List<StrongholdPieces.StrongholdPieceWeight> currentWeights;
    private static Class<? extends StrongholdPieces.StrongholdPiece> forcedPiece;
    private static int totalWeight;
    private static final StrongholdPieces.StoneBrickPicker STONE_BRICK_PICKER = new StrongholdPieces.StoneBrickPicker();

    public static void register() {
        StructureRegistry.registerPiece(StrongholdPieces.ChestCorridor.class, "SHCC");
        StructureRegistry.registerPiece(StrongholdPieces.PlainCorridor.class, "SHFC");
        StructureRegistry.registerPiece(StrongholdPieces.FiveWayCrossing.class, "SH5C");
        StructureRegistry.registerPiece(StrongholdPieces.LeftTurn.class, "SHLT");
        StructureRegistry.registerPiece(StrongholdPieces.Library.class, "SHLi");
        StructureRegistry.registerPiece(StrongholdPieces.EndPortalRoom.class, "SHPR");
        StructureRegistry.registerPiece(StrongholdPieces.Prison.class, "SHPH");
        StructureRegistry.registerPiece(StrongholdPieces.RightTurn.class, "SHRT");
        StructureRegistry.registerPiece(StrongholdPieces.RoomCrossing.class, "SHRC");
        StructureRegistry.registerPiece(StrongholdPieces.SpiralStaircase.class, "SHSD");
        StructureRegistry.registerPiece(StrongholdPieces.Start.class, "SHStart");
        StructureRegistry.registerPiece(StrongholdPieces.StraightCorridor.class, "SHS");
        StructureRegistry.registerPiece(StrongholdPieces.StraightStairs.class, "SHSSD");
    }

    public static void resetWeights() {
        currentWeights = Lists.newArrayList();

        for (StrongholdPieces.StrongholdPieceWeight strongholdPieceWeight : PIECE_WEIGHTS) {
            strongholdPieceWeight.amountGenerated = 0;
            currentWeights.add(strongholdPieceWeight);
        }

        forcedPiece = null;
    }

    private static boolean updateTotalWeight() {
        boolean bl = false;
        totalWeight = 0;

        for (StrongholdPieces.StrongholdPieceWeight strongholdPieceWeight : currentWeights) {
            if (strongholdPieceWeight.maxAmount > 0 && strongholdPieceWeight.amountGenerated < strongholdPieceWeight.maxAmount) {
                bl = true;
            }

            totalWeight = totalWeight + strongholdPieceWeight.weight;
        }

        return bl;
    }

    private static StrongholdPieces.StrongholdPiece createPiece(
        Class<? extends StrongholdPieces.StrongholdPiece> class_,
        List<StructurePiece> list,
        Random random,
        int i,
        int j,
        int k,
        @Nullable Direction direction,
        int l
    ) {
        StrongholdPieces.StrongholdPiece strongholdPiece = null;
        if (class_ == StrongholdPieces.StraightCorridor.class) {
            strongholdPiece = StrongholdPieces.StraightCorridor.of(list, random, i, j, k, direction, l);
        } else if (class_ == StrongholdPieces.Prison.class) {
            strongholdPiece = StrongholdPieces.Prison.of(list, random, i, j, k, direction, l);
        } else if (class_ == StrongholdPieces.LeftTurn.class) {
            strongholdPiece = StrongholdPieces.LeftTurn.of(list, random, i, j, k, direction, l);
        } else if (class_ == StrongholdPieces.RightTurn.class) {
            strongholdPiece = StrongholdPieces.RightTurn.of(list, random, i, j, k, direction, l);
        } else if (class_ == StrongholdPieces.RoomCrossing.class) {
            strongholdPiece = StrongholdPieces.RoomCrossing.of(list, random, i, j, k, direction, l);
        } else if (class_ == StrongholdPieces.StraightStairs.class) {
            strongholdPiece = StrongholdPieces.StraightStairs.of(list, random, i, j, k, direction, l);
        } else if (class_ == StrongholdPieces.SpiralStaircase.class) {
            strongholdPiece = StrongholdPieces.SpiralStaircase.of(list, random, i, j, k, direction, l);
        } else if (class_ == StrongholdPieces.FiveWayCrossing.class) {
            strongholdPiece = StrongholdPieces.FiveWayCrossing.of(list, random, i, j, k, direction, l);
        } else if (class_ == StrongholdPieces.ChestCorridor.class) {
            strongholdPiece = StrongholdPieces.ChestCorridor.of(list, random, i, j, k, direction, l);
        } else if (class_ == StrongholdPieces.Library.class) {
            strongholdPiece = StrongholdPieces.Library.of(list, random, i, j, k, direction, l);
        } else if (class_ == StrongholdPieces.EndPortalRoom.class) {
            strongholdPiece = StrongholdPieces.EndPortalRoom.of(list, random, i, j, k, direction, l);
        }

        return strongholdPiece;
    }

    private static StrongholdPieces.StrongholdPiece generateNextPiece(
        StrongholdPieces.Start start, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l
    ) {
        if (!updateTotalWeight()) {
            return null;
        }

        if (forcedPiece != null) {
            StrongholdPieces.StrongholdPiece strongholdPiece = createPiece(forcedPiece, list, random, i, j, k, direction, l);
            forcedPiece = null;
            if (strongholdPiece != null) {
                return strongholdPiece;
            }
        }

        int m = 0;

        while (m < 5) {
            m++;
            int n = random.nextInt(totalWeight);

            for (StrongholdPieces.StrongholdPieceWeight strongholdPieceWeight : currentWeights) {
                n -= strongholdPieceWeight.weight;
                if (n < 0) {
                    if (!strongholdPieceWeight.isValid(l) || strongholdPieceWeight == start.previous) {
                        break;
                    }

                    StrongholdPieces.StrongholdPiece strongholdPiece2 = createPiece(strongholdPieceWeight.type, list, random, i, j, k, direction, l);
                    if (strongholdPiece2 != null) {
                        strongholdPieceWeight.amountGenerated++;
                        start.previous = strongholdPieceWeight;
                        if (!strongholdPieceWeight.isValid()) {
                            currentWeights.remove(strongholdPieceWeight);
                        }

                        return strongholdPiece2;
                    }
                }
            }
        }

        StructureBox structureBox = StrongholdPieces.PlainCorridor.findSize(list, random, i, j, k, direction);
        return structureBox != null && structureBox.minY > 1 ? new StrongholdPieces.PlainCorridor(l, random, structureBox, direction) : null;
    }

    private static StructurePiece tryGenerateNextPiece(
        StrongholdPieces.Start start, List<StructurePiece> list, Random random, int i, int j, int k, @Nullable Direction direction, int l
    ) {
        if (l > 50) {
            return null;
        }

        if (Math.abs(i - start.getBounds().minX) <= 112 && Math.abs(k - start.getBounds().minZ) <= 112) {
            StructurePiece structurePiece = generateNextPiece(start, list, random, i, j, k, direction, l + 1);
            if (structurePiece != null) {
                list.add(structurePiece);
                start.children.add(structurePiece);
            }

            return structurePiece;
        } else {
            return null;
        }
    }

    public static class ChestCorridor extends StrongholdPieces.StrongholdPiece {
        private boolean hasChest;

        public ChestCorridor() {
        }

        public ChestCorridor(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.setFacing(direction);
            this.entranceType = this.pickEntranceType(random);
            this.bounds = structureBox;
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putBoolean("Chest", this.hasChest);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.hasChest = nbtCompound.getBoolean("Chest");
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            this.generatePieceForward((StrongholdPieces.Start)structurePiece, list, random, 1, 1);
        }

        public static StrongholdPieces.ChestCorridor of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -1, -1, 0, 5, 5, 7, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new StrongholdPieces.ChestCorridor(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            if (this.bordersOnLiquids(worldAccess, structureBox)) {
                return false;
            }

            this.fill(worldAccess, structureBox, 0, 0, 0, 4, 4, 6, true, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.generateEntrance(worldAccess, random, structureBox, this.entranceType, 1, 1, 0);
            this.generateEntrance(worldAccess, random, structureBox, StrongholdPieces.StrongholdPiece.EntranceType.OPENING, 1, 1, 6);
            this.fillWithOutline(worldAccess, structureBox, 3, 1, 2, 3, 1, 4, Blocks.STONE_BRICKS.defaultState(), Blocks.STONE_BRICKS.defaultState(), false);
            this.setBlockState(worldAccess, Blocks.STONE_BRICK_SLAB.defaultState(), 3, 1, 1, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_BRICK_SLAB.defaultState(), 3, 1, 5, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_BRICK_SLAB.defaultState(), 3, 2, 2, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_BRICK_SLAB.defaultState(), 3, 2, 4, structureBox);

            for (int i = 2; i <= 4; i++) {
                this.setBlockState(worldAccess, Blocks.STONE_BRICK_SLAB.defaultState(), 2, 1, i, structureBox);
            }

            if (!this.hasChest && structureBox.contains(new BlockPos(this.transformX(3, 3), this.transformY(2), this.transformZ(3, 3)))) {
                this.hasChest = true;
                this.placeChestWithLoot(worldAccess, structureBox, random, 3, 2, 3, BuiltInLootTables.STRONGHOLD_CORRIDOR);
            }

            return true;
        }
    }

    public static class EndPortalRoom extends StrongholdPieces.StrongholdPiece {
        private boolean hasSpawner;

        public EndPortalRoom() {
        }

        public EndPortalRoom(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.setFacing(direction);
            this.bounds = structureBox;
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putBoolean("Mob", this.hasSpawner);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.hasSpawner = nbtCompound.getBoolean("Mob");
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            if (structurePiece != null) {
                ((StrongholdPieces.Start)structurePiece).endPortalRoom = this;
            }
        }

        public static StrongholdPieces.EndPortalRoom of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -4, -1, 0, 11, 8, 16, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new StrongholdPieces.EndPortalRoom(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            this.fill(worldAccess, structureBox, 0, 0, 0, 10, 7, 15, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.generateEntrance(worldAccess, random, structureBox, StrongholdPieces.StrongholdPiece.EntranceType.GATES, 4, 1, 0);
            int i = 6;
            this.fill(worldAccess, structureBox, 1, i, 1, 1, i, 14, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.fill(worldAccess, structureBox, 9, i, 1, 9, i, 14, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.fill(worldAccess, structureBox, 2, i, 1, 8, i, 2, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.fill(worldAccess, structureBox, 2, i, 14, 8, i, 14, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.fill(worldAccess, structureBox, 1, 1, 1, 2, 1, 4, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.fill(worldAccess, structureBox, 8, 1, 1, 9, 1, 4, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.fillWithOutline(worldAccess, structureBox, 1, 1, 1, 1, 1, 3, Blocks.LAVA.defaultState(), Blocks.LAVA.defaultState(), false);
            this.fillWithOutline(worldAccess, structureBox, 9, 1, 1, 9, 1, 3, Blocks.LAVA.defaultState(), Blocks.LAVA.defaultState(), false);
            this.fill(worldAccess, structureBox, 3, 1, 8, 7, 1, 12, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.fillWithOutline(worldAccess, structureBox, 4, 1, 9, 6, 1, 11, Blocks.LAVA.defaultState(), Blocks.LAVA.defaultState(), false);
            BlockState blockState = Blocks.IRON_BARS.defaultState().set(IronBarsBlock.NORTH, true).set(IronBarsBlock.SOUTH, true);
            BlockState blockState2 = Blocks.IRON_BARS.defaultState().set(IronBarsBlock.WEST, true).set(IronBarsBlock.EAST, true);

            for (int j = 3; j < 14; j += 2) {
                this.fillWithOutline(worldAccess, structureBox, 0, 3, j, 0, 4, j, blockState, blockState, false);
                this.fillWithOutline(worldAccess, structureBox, 10, 3, j, 10, 4, j, blockState, blockState, false);
            }

            for (int k = 2; k < 9; k += 2) {
                this.fillWithOutline(worldAccess, structureBox, k, 3, 15, k, 4, 15, blockState2, blockState2, false);
            }

            BlockState blockState3 = Blocks.STONE_BRICK_STAIRS.defaultState().set(StairsBlock.FACING, Direction.NORTH);
            this.fill(worldAccess, structureBox, 4, 1, 5, 6, 1, 7, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.fill(worldAccess, structureBox, 4, 2, 6, 6, 2, 7, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.fill(worldAccess, structureBox, 4, 3, 7, 6, 3, 7, false, random, StrongholdPieces.STONE_BRICK_PICKER);

            for (int l = 4; l <= 6; l++) {
                this.setBlockState(worldAccess, blockState3, l, 1, 4, structureBox);
                this.setBlockState(worldAccess, blockState3, l, 2, 5, structureBox);
                this.setBlockState(worldAccess, blockState3, l, 3, 6, structureBox);
            }

            BlockState blockState4 = Blocks.END_PORTAL_FRAME.defaultState().set(EndPortalFrameBlock.FACING, Direction.NORTH);
            BlockState blockState5 = Blocks.END_PORTAL_FRAME.defaultState().set(EndPortalFrameBlock.FACING, Direction.SOUTH);
            BlockState blockState6 = Blocks.END_PORTAL_FRAME.defaultState().set(EndPortalFrameBlock.FACING, Direction.EAST);
            BlockState blockState7 = Blocks.END_PORTAL_FRAME.defaultState().set(EndPortalFrameBlock.FACING, Direction.WEST);
            boolean bl = true;
            boolean[] bls = new boolean[12];

            for (int m = 0; m < bls.length; m++) {
                bls[m] = random.nextFloat() > 0.9F;
                bl &= bls[m];
            }

            this.setBlockState(worldAccess, blockState4.set(EndPortalFrameBlock.EYE, bls[0]), 4, 3, 8, structureBox);
            this.setBlockState(worldAccess, blockState4.set(EndPortalFrameBlock.EYE, bls[1]), 5, 3, 8, structureBox);
            this.setBlockState(worldAccess, blockState4.set(EndPortalFrameBlock.EYE, bls[2]), 6, 3, 8, structureBox);
            this.setBlockState(worldAccess, blockState5.set(EndPortalFrameBlock.EYE, bls[3]), 4, 3, 12, structureBox);
            this.setBlockState(worldAccess, blockState5.set(EndPortalFrameBlock.EYE, bls[4]), 5, 3, 12, structureBox);
            this.setBlockState(worldAccess, blockState5.set(EndPortalFrameBlock.EYE, bls[5]), 6, 3, 12, structureBox);
            this.setBlockState(worldAccess, blockState6.set(EndPortalFrameBlock.EYE, bls[6]), 3, 3, 9, structureBox);
            this.setBlockState(worldAccess, blockState6.set(EndPortalFrameBlock.EYE, bls[7]), 3, 3, 10, structureBox);
            this.setBlockState(worldAccess, blockState6.set(EndPortalFrameBlock.EYE, bls[8]), 3, 3, 11, structureBox);
            this.setBlockState(worldAccess, blockState7.set(EndPortalFrameBlock.EYE, bls[9]), 7, 3, 9, structureBox);
            this.setBlockState(worldAccess, blockState7.set(EndPortalFrameBlock.EYE, bls[10]), 7, 3, 10, structureBox);
            this.setBlockState(worldAccess, blockState7.set(EndPortalFrameBlock.EYE, bls[11]), 7, 3, 11, structureBox);
            if (bl) {
                BlockState blockState8 = Blocks.END_PORTAL.defaultState();
                this.setBlockState(worldAccess, blockState8, 4, 3, 9, structureBox);
                this.setBlockState(worldAccess, blockState8, 5, 3, 9, structureBox);
                this.setBlockState(worldAccess, blockState8, 6, 3, 9, structureBox);
                this.setBlockState(worldAccess, blockState8, 4, 3, 10, structureBox);
                this.setBlockState(worldAccess, blockState8, 5, 3, 10, structureBox);
                this.setBlockState(worldAccess, blockState8, 6, 3, 10, structureBox);
                this.setBlockState(worldAccess, blockState8, 4, 3, 11, structureBox);
                this.setBlockState(worldAccess, blockState8, 5, 3, 11, structureBox);
                this.setBlockState(worldAccess, blockState8, 6, 3, 11, structureBox);
            }

            if (!this.hasSpawner) {
                i = this.transformY(3);
                BlockPos blockPos = new BlockPos(this.transformX(5, 6), i, this.transformZ(5, 6));
                if (structureBox.contains(blockPos)) {
                    this.hasSpawner = true;
                    worldAccess.setBlockState(blockPos, Blocks.MOB_SPAWNER.defaultState(), 2);
                    BlockEntity blockEntity = worldAccess.getBlockEntity(blockPos);
                    if (blockEntity instanceof MobSpawnerBlockEntity) {
                        ((MobSpawnerBlockEntity)blockEntity).getSpawner().setEntityId(EntityType.SILVERFISH);
                    }
                }
            }

            return true;
        }
    }

    public static class FiveWayCrossing extends StrongholdPieces.StrongholdPiece {
        private boolean leftLow;
        private boolean leftHigh;
        private boolean rightLow;
        private boolean rightHigh;

        public FiveWayCrossing() {
        }

        public FiveWayCrossing(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.setFacing(direction);
            this.entranceType = this.pickEntranceType(random);
            this.bounds = structureBox;
            this.leftLow = random.nextBoolean();
            this.leftHigh = random.nextBoolean();
            this.rightLow = random.nextBoolean();
            this.rightHigh = random.nextInt(3) > 0;
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putBoolean("leftLow", this.leftLow);
            nbtCompound.putBoolean("leftHigh", this.leftHigh);
            nbtCompound.putBoolean("rightLow", this.rightLow);
            nbtCompound.putBoolean("rightHigh", this.rightHigh);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.leftLow = nbtCompound.getBoolean("leftLow");
            this.leftHigh = nbtCompound.getBoolean("leftHigh");
            this.rightLow = nbtCompound.getBoolean("rightLow");
            this.rightHigh = nbtCompound.getBoolean("rightHigh");
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            int i = 3;
            int j = 5;
            Direction direction = this.getFacing();
            if (direction == Direction.WEST || direction == Direction.NORTH) {
                i = 8 - i;
                j = 8 - j;
            }

            this.generatePieceForward((StrongholdPieces.Start)structurePiece, list, random, 5, 1);
            if (this.leftLow) {
                this.generatePieceLeft((StrongholdPieces.Start)structurePiece, list, random, i, 1);
            }

            if (this.leftHigh) {
                this.generatePieceLeft((StrongholdPieces.Start)structurePiece, list, random, j, 7);
            }

            if (this.rightLow) {
                this.generatePieceRight((StrongholdPieces.Start)structurePiece, list, random, i, 1);
            }

            if (this.rightHigh) {
                this.generatePieceRight((StrongholdPieces.Start)structurePiece, list, random, j, 7);
            }
        }

        public static StrongholdPieces.FiveWayCrossing of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -4, -3, 0, 10, 9, 11, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new StrongholdPieces.FiveWayCrossing(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            if (this.bordersOnLiquids(worldAccess, structureBox)) {
                return false;
            }

            this.fill(worldAccess, structureBox, 0, 0, 0, 9, 8, 10, true, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.generateEntrance(worldAccess, random, structureBox, this.entranceType, 4, 3, 0);
            if (this.leftLow) {
                this.fillWithOutline(worldAccess, structureBox, 0, 3, 1, 0, 5, 3, CAVE_AIR, CAVE_AIR, false);
            }

            if (this.rightLow) {
                this.fillWithOutline(worldAccess, structureBox, 9, 3, 1, 9, 5, 3, CAVE_AIR, CAVE_AIR, false);
            }

            if (this.leftHigh) {
                this.fillWithOutline(worldAccess, structureBox, 0, 5, 7, 0, 7, 9, CAVE_AIR, CAVE_AIR, false);
            }

            if (this.rightHigh) {
                this.fillWithOutline(worldAccess, structureBox, 9, 5, 7, 9, 7, 9, CAVE_AIR, CAVE_AIR, false);
            }

            this.fillWithOutline(worldAccess, structureBox, 5, 1, 10, 7, 3, 10, CAVE_AIR, CAVE_AIR, false);
            this.fill(worldAccess, structureBox, 1, 2, 1, 8, 2, 6, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.fill(worldAccess, structureBox, 4, 1, 5, 4, 4, 9, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.fill(worldAccess, structureBox, 8, 1, 5, 8, 4, 9, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.fill(worldAccess, structureBox, 1, 4, 7, 3, 4, 9, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.fill(worldAccess, structureBox, 1, 3, 5, 3, 3, 6, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.fillWithOutline(worldAccess, structureBox, 1, 3, 4, 3, 3, 4, Blocks.STONE_SLAB.defaultState(), Blocks.STONE_SLAB.defaultState(), false);
            this.fillWithOutline(worldAccess, structureBox, 1, 4, 6, 3, 4, 6, Blocks.STONE_SLAB.defaultState(), Blocks.STONE_SLAB.defaultState(), false);
            this.fill(worldAccess, structureBox, 5, 1, 7, 7, 1, 8, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.fillWithOutline(worldAccess, structureBox, 5, 1, 9, 7, 1, 9, Blocks.STONE_SLAB.defaultState(), Blocks.STONE_SLAB.defaultState(), false);
            this.fillWithOutline(worldAccess, structureBox, 5, 2, 7, 7, 2, 7, Blocks.STONE_SLAB.defaultState(), Blocks.STONE_SLAB.defaultState(), false);
            this.fillWithOutline(worldAccess, structureBox, 4, 5, 7, 4, 5, 9, Blocks.STONE_SLAB.defaultState(), Blocks.STONE_SLAB.defaultState(), false);
            this.fillWithOutline(worldAccess, structureBox, 8, 5, 7, 8, 5, 9, Blocks.STONE_SLAB.defaultState(), Blocks.STONE_SLAB.defaultState(), false);
            this.fillWithOutline(
                worldAccess,
                structureBox,
                5,
                5,
                7,
                7,
                5,
                9,
                Blocks.STONE_SLAB.defaultState().set(SlabBlock.HALF, SlabType.DOUBLE),
                Blocks.STONE_SLAB.defaultState().set(SlabBlock.HALF, SlabType.DOUBLE),
                false
            );
            this.setBlockState(worldAccess, Blocks.WALL_TORCH.defaultState().set(WallTorchBlock.FACING, Direction.SOUTH), 6, 5, 6, structureBox);
            return true;
        }
    }

    public static class LeftTurn extends StrongholdPieces.StrongholdPiece {
        public LeftTurn() {
        }

        public LeftTurn(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.setFacing(direction);
            this.entranceType = this.pickEntranceType(random);
            this.bounds = structureBox;
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            Direction direction = this.getFacing();
            if (direction != Direction.NORTH && direction != Direction.EAST) {
                this.generatePieceRight((StrongholdPieces.Start)structurePiece, list, random, 1, 1);
            } else {
                this.generatePieceLeft((StrongholdPieces.Start)structurePiece, list, random, 1, 1);
            }
        }

        public static StrongholdPieces.LeftTurn of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -1, -1, 0, 5, 5, 5, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new StrongholdPieces.LeftTurn(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            if (this.bordersOnLiquids(worldAccess, structureBox)) {
                return false;
            }

            this.fill(worldAccess, structureBox, 0, 0, 0, 4, 4, 4, true, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.generateEntrance(worldAccess, random, structureBox, this.entranceType, 1, 1, 0);
            Direction direction = this.getFacing();
            if (direction != Direction.NORTH && direction != Direction.EAST) {
                this.fillWithOutline(worldAccess, structureBox, 4, 1, 1, 4, 3, 3, CAVE_AIR, CAVE_AIR, false);
            } else {
                this.fillWithOutline(worldAccess, structureBox, 0, 1, 1, 0, 3, 3, CAVE_AIR, CAVE_AIR, false);
            }

            return true;
        }
    }

    public static class Library extends StrongholdPieces.StrongholdPiece {
        private boolean tall;

        public Library() {
        }

        public Library(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.setFacing(direction);
            this.entranceType = this.pickEntranceType(random);
            this.bounds = structureBox;
            this.tall = structureBox.getSpanY() > 6;
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putBoolean("Tall", this.tall);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.tall = nbtCompound.getBoolean("Tall");
        }

        public static StrongholdPieces.Library of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -4, -1, 0, 14, 11, 15, direction);
            if (!isValidBounds(structureBox) || StructurePiece.getIntersectingPiece(list, structureBox) != null) {
                structureBox = StructureBox.orient(i, j, k, -4, -1, 0, 14, 6, 15, direction);
                if (!isValidBounds(structureBox) || StructurePiece.getIntersectingPiece(list, structureBox) != null) {
                    return null;
                }
            }

            return new StrongholdPieces.Library(l, random, structureBox, direction);
        }

        @Override
        public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            if (this.bordersOnLiquids(worldAccess, structureBox)) {
                return false;
            }

            int i = 11;
            if (!this.tall) {
                i = 6;
            }

            this.fill(worldAccess, structureBox, 0, 0, 0, 13, i - 1, 14, true, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.generateEntrance(worldAccess, random, structureBox, this.entranceType, 4, 1, 0);
            this.fillRandomlyWithOutline(
                worldAccess, structureBox, random, 0.07F, 2, 1, 1, 11, 4, 13, Blocks.WEB.defaultState(), Blocks.WEB.defaultState(), false, false
            );
            int j = 1;
            int k = 12;

            for (int l = 1; l <= 13; l++) {
                if ((l - 1) % 4 == 0) {
                    this.fillWithOutline(worldAccess, structureBox, 1, 1, l, 1, 4, l, Blocks.OAK_PLANKS.defaultState(), Blocks.OAK_PLANKS.defaultState(), false);
                    this.fillWithOutline(
                        worldAccess, structureBox, 12, 1, l, 12, 4, l, Blocks.OAK_PLANKS.defaultState(), Blocks.OAK_PLANKS.defaultState(), false
                    );
                    this.setBlockState(worldAccess, Blocks.WALL_TORCH.defaultState().set(WallTorchBlock.FACING, Direction.EAST), 2, 3, l, structureBox);
                    this.setBlockState(worldAccess, Blocks.WALL_TORCH.defaultState().set(WallTorchBlock.FACING, Direction.WEST), 11, 3, l, structureBox);
                    if (this.tall) {
                        this.fillWithOutline(
                            worldAccess, structureBox, 1, 6, l, 1, 9, l, Blocks.OAK_PLANKS.defaultState(), Blocks.OAK_PLANKS.defaultState(), false
                        );
                        this.fillWithOutline(
                            worldAccess, structureBox, 12, 6, l, 12, 9, l, Blocks.OAK_PLANKS.defaultState(), Blocks.OAK_PLANKS.defaultState(), false
                        );
                    }
                } else {
                    this.fillWithOutline(worldAccess, structureBox, 1, 1, l, 1, 4, l, Blocks.BOOKSHELF.defaultState(), Blocks.BOOKSHELF.defaultState(), false);
                    this.fillWithOutline(worldAccess, structureBox, 12, 1, l, 12, 4, l, Blocks.BOOKSHELF.defaultState(), Blocks.BOOKSHELF.defaultState(), false);
                    if (this.tall) {
                        this.fillWithOutline(
                            worldAccess, structureBox, 1, 6, l, 1, 9, l, Blocks.BOOKSHELF.defaultState(), Blocks.BOOKSHELF.defaultState(), false
                        );
                        this.fillWithOutline(
                            worldAccess, structureBox, 12, 6, l, 12, 9, l, Blocks.BOOKSHELF.defaultState(), Blocks.BOOKSHELF.defaultState(), false
                        );
                    }
                }
            }

            for (int m = 3; m < 12; m += 2) {
                this.fillWithOutline(worldAccess, structureBox, 3, 1, m, 4, 3, m, Blocks.BOOKSHELF.defaultState(), Blocks.BOOKSHELF.defaultState(), false);
                this.fillWithOutline(worldAccess, structureBox, 6, 1, m, 7, 3, m, Blocks.BOOKSHELF.defaultState(), Blocks.BOOKSHELF.defaultState(), false);
                this.fillWithOutline(worldAccess, structureBox, 9, 1, m, 10, 3, m, Blocks.BOOKSHELF.defaultState(), Blocks.BOOKSHELF.defaultState(), false);
            }

            if (this.tall) {
                this.fillWithOutline(worldAccess, structureBox, 1, 5, 1, 3, 5, 13, Blocks.OAK_PLANKS.defaultState(), Blocks.OAK_PLANKS.defaultState(), false);
                this.fillWithOutline(worldAccess, structureBox, 10, 5, 1, 12, 5, 13, Blocks.OAK_PLANKS.defaultState(), Blocks.OAK_PLANKS.defaultState(), false);
                this.fillWithOutline(worldAccess, structureBox, 4, 5, 1, 9, 5, 2, Blocks.OAK_PLANKS.defaultState(), Blocks.OAK_PLANKS.defaultState(), false);
                this.fillWithOutline(worldAccess, structureBox, 4, 5, 12, 9, 5, 13, Blocks.OAK_PLANKS.defaultState(), Blocks.OAK_PLANKS.defaultState(), false);
                this.setBlockState(worldAccess, Blocks.OAK_PLANKS.defaultState(), 9, 5, 11, structureBox);
                this.setBlockState(worldAccess, Blocks.OAK_PLANKS.defaultState(), 8, 5, 11, structureBox);
                this.setBlockState(worldAccess, Blocks.OAK_PLANKS.defaultState(), 9, 5, 10, structureBox);
                BlockState blockState = Blocks.FENCE.defaultState().set(FenceBlock.WEST, true).set(FenceBlock.EAST, true);
                BlockState blockState2 = Blocks.FENCE.defaultState().set(FenceBlock.NORTH, true).set(FenceBlock.SOUTH, true);
                this.fillWithOutline(worldAccess, structureBox, 3, 6, 3, 3, 6, 11, blockState2, blockState2, false);
                this.fillWithOutline(worldAccess, structureBox, 10, 6, 3, 10, 6, 9, blockState2, blockState2, false);
                this.fillWithOutline(worldAccess, structureBox, 4, 6, 2, 9, 6, 2, blockState, blockState, false);
                this.fillWithOutline(worldAccess, structureBox, 4, 6, 12, 7, 6, 12, blockState, blockState, false);
                this.setBlockState(worldAccess, Blocks.FENCE.defaultState().set(FenceBlock.NORTH, true).set(FenceBlock.EAST, true), 3, 6, 2, structureBox);
                this.setBlockState(worldAccess, Blocks.FENCE.defaultState().set(FenceBlock.SOUTH, true).set(FenceBlock.EAST, true), 3, 6, 12, structureBox);
                this.setBlockState(worldAccess, Blocks.FENCE.defaultState().set(FenceBlock.NORTH, true).set(FenceBlock.WEST, true), 10, 6, 2, structureBox);

                for (int n = 0; n <= 2; n++) {
                    this.setBlockState(
                        worldAccess, Blocks.FENCE.defaultState().set(FenceBlock.SOUTH, true).set(FenceBlock.WEST, true), 8 + n, 6, 12 - n, structureBox
                    );
                    if (n != 2) {
                        this.setBlockState(
                            worldAccess, Blocks.FENCE.defaultState().set(FenceBlock.NORTH, true).set(FenceBlock.EAST, true), 8 + n, 6, 11 - n, structureBox
                        );
                    }
                }

                BlockState blockState3 = Blocks.LADDER.defaultState().set(LadderBlock.FACING, Direction.SOUTH);
                this.setBlockState(worldAccess, blockState3, 10, 1, 13, structureBox);
                this.setBlockState(worldAccess, blockState3, 10, 2, 13, structureBox);
                this.setBlockState(worldAccess, blockState3, 10, 3, 13, structureBox);
                this.setBlockState(worldAccess, blockState3, 10, 4, 13, structureBox);
                this.setBlockState(worldAccess, blockState3, 10, 5, 13, structureBox);
                this.setBlockState(worldAccess, blockState3, 10, 6, 13, structureBox);
                this.setBlockState(worldAccess, blockState3, 10, 7, 13, structureBox);
                int o = 7;
                int p = 7;
                BlockState blockState4 = Blocks.FENCE.defaultState().set(FenceBlock.EAST, true);
                this.setBlockState(worldAccess, blockState4, 6, 9, 7, structureBox);
                BlockState blockState5 = Blocks.FENCE.defaultState().set(FenceBlock.WEST, true);
                this.setBlockState(worldAccess, blockState5, 7, 9, 7, structureBox);
                this.setBlockState(worldAccess, blockState4, 6, 8, 7, structureBox);
                this.setBlockState(worldAccess, blockState5, 7, 8, 7, structureBox);
                BlockState blockState6 = blockState2.set(FenceBlock.WEST, true).set(FenceBlock.EAST, true);
                this.setBlockState(worldAccess, blockState6, 6, 7, 7, structureBox);
                this.setBlockState(worldAccess, blockState6, 7, 7, 7, structureBox);
                this.setBlockState(worldAccess, blockState4, 5, 7, 7, structureBox);
                this.setBlockState(worldAccess, blockState5, 8, 7, 7, structureBox);
                this.setBlockState(worldAccess, blockState4.set(FenceBlock.NORTH, true), 6, 7, 6, structureBox);
                this.setBlockState(worldAccess, blockState4.set(FenceBlock.SOUTH, true), 6, 7, 8, structureBox);
                this.setBlockState(worldAccess, blockState5.set(FenceBlock.NORTH, true), 7, 7, 6, structureBox);
                this.setBlockState(worldAccess, blockState5.set(FenceBlock.SOUTH, true), 7, 7, 8, structureBox);
                BlockState blockState7 = Blocks.TORCH.defaultState();
                this.setBlockState(worldAccess, blockState7, 5, 8, 7, structureBox);
                this.setBlockState(worldAccess, blockState7, 8, 8, 7, structureBox);
                this.setBlockState(worldAccess, blockState7, 6, 8, 6, structureBox);
                this.setBlockState(worldAccess, blockState7, 6, 8, 8, structureBox);
                this.setBlockState(worldAccess, blockState7, 7, 8, 6, structureBox);
                this.setBlockState(worldAccess, blockState7, 7, 8, 8, structureBox);
            }

            this.placeChestWithLoot(worldAccess, structureBox, random, 3, 3, 5, BuiltInLootTables.STRONGHOLD_LIBRARY);
            if (this.tall) {
                this.setBlockState(worldAccess, CAVE_AIR, 12, 9, 1, structureBox);
                this.placeChestWithLoot(worldAccess, structureBox, random, 12, 8, 1, BuiltInLootTables.STRONGHOLD_LIBRARY);
            }

            return true;
        }
    }

    public static class PlainCorridor extends StrongholdPieces.StrongholdPiece {
        private int steps;

        public PlainCorridor() {
        }

        public PlainCorridor(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.setFacing(direction);
            this.bounds = structureBox;
            this.steps = direction != Direction.NORTH && direction != Direction.SOUTH ? structureBox.getSpanX() : structureBox.getSpanZ();
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putInt("Steps", this.steps);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.steps = nbtCompound.getInt("Steps");
        }

        public static StructureBox findSize(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction) {
            int l = 3;
            StructureBox structureBox = StructureBox.orient(i, j, k, -1, -1, 0, 5, 5, 4, direction);
            StructurePiece structurePiece = StructurePiece.getIntersectingPiece(list, structureBox);
            if (structurePiece == null) {
                return null;
            }

            if (structurePiece.getBounds().minY == structureBox.minY) {
                for (int m = 3; m >= 1; m--) {
                    structureBox = StructureBox.orient(i, j, k, -1, -1, 0, 5, 5, m - 1, direction);
                    if (!structurePiece.getBounds().intersects(structureBox)) {
                        return StructureBox.orient(i, j, k, -1, -1, 0, 5, 5, m, direction);
                    }
                }
            }

            return null;
        }

        @Override
        public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            if (this.bordersOnLiquids(worldAccess, structureBox)) {
                return false;
            }

            for (int i = 0; i < this.steps; i++) {
                this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 0, 0, i, structureBox);
                this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 1, 0, i, structureBox);
                this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 2, 0, i, structureBox);
                this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 3, 0, i, structureBox);
                this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 4, 0, i, structureBox);

                for (int j = 1; j <= 3; j++) {
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 0, j, i, structureBox);
                    this.setBlockState(worldAccess, Blocks.CAVE_AIR.defaultState(), 1, j, i, structureBox);
                    this.setBlockState(worldAccess, Blocks.CAVE_AIR.defaultState(), 2, j, i, structureBox);
                    this.setBlockState(worldAccess, Blocks.CAVE_AIR.defaultState(), 3, j, i, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 4, j, i, structureBox);
                }

                this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 0, 4, i, structureBox);
                this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 1, 4, i, structureBox);
                this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 2, 4, i, structureBox);
                this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 3, 4, i, structureBox);
                this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 4, 4, i, structureBox);
            }

            return true;
        }
    }

    public static class Prison extends StrongholdPieces.StrongholdPiece {
        public Prison() {
        }

        public Prison(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.setFacing(direction);
            this.entranceType = this.pickEntranceType(random);
            this.bounds = structureBox;
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            this.generatePieceForward((StrongholdPieces.Start)structurePiece, list, random, 1, 1);
        }

        public static StrongholdPieces.Prison of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -1, -1, 0, 9, 5, 11, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new StrongholdPieces.Prison(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            if (this.bordersOnLiquids(worldAccess, structureBox)) {
                return false;
            }

            this.fill(worldAccess, structureBox, 0, 0, 0, 8, 4, 10, true, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.generateEntrance(worldAccess, random, structureBox, this.entranceType, 1, 1, 0);
            this.fillWithOutline(worldAccess, structureBox, 1, 1, 10, 3, 3, 10, CAVE_AIR, CAVE_AIR, false);
            this.fill(worldAccess, structureBox, 4, 1, 1, 4, 3, 1, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.fill(worldAccess, structureBox, 4, 1, 3, 4, 3, 3, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.fill(worldAccess, structureBox, 4, 1, 7, 4, 3, 7, false, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.fill(worldAccess, structureBox, 4, 1, 9, 4, 3, 9, false, random, StrongholdPieces.STONE_BRICK_PICKER);

            for (int i = 1; i <= 3; i++) {
                this.setBlockState(
                    worldAccess, Blocks.IRON_BARS.defaultState().set(IronBarsBlock.NORTH, true).set(IronBarsBlock.SOUTH, true), 4, i, 4, structureBox
                );
                this.setBlockState(
                    worldAccess,
                    Blocks.IRON_BARS.defaultState().set(IronBarsBlock.NORTH, true).set(IronBarsBlock.SOUTH, true).set(IronBarsBlock.EAST, true),
                    4,
                    i,
                    5,
                    structureBox
                );
                this.setBlockState(
                    worldAccess, Blocks.IRON_BARS.defaultState().set(IronBarsBlock.NORTH, true).set(IronBarsBlock.SOUTH, true), 4, i, 6, structureBox
                );
                this.setBlockState(
                    worldAccess, Blocks.IRON_BARS.defaultState().set(IronBarsBlock.WEST, true).set(IronBarsBlock.EAST, true), 5, i, 5, structureBox
                );
                this.setBlockState(
                    worldAccess, Blocks.IRON_BARS.defaultState().set(IronBarsBlock.WEST, true).set(IronBarsBlock.EAST, true), 6, i, 5, structureBox
                );
                this.setBlockState(
                    worldAccess, Blocks.IRON_BARS.defaultState().set(IronBarsBlock.WEST, true).set(IronBarsBlock.EAST, true), 7, i, 5, structureBox
                );
            }

            this.setBlockState(
                worldAccess, Blocks.IRON_BARS.defaultState().set(IronBarsBlock.NORTH, true).set(IronBarsBlock.SOUTH, true), 4, 3, 2, structureBox
            );
            this.setBlockState(
                worldAccess, Blocks.IRON_BARS.defaultState().set(IronBarsBlock.NORTH, true).set(IronBarsBlock.SOUTH, true), 4, 3, 8, structureBox
            );
            BlockState blockState = Blocks.IRON_DOOR.defaultState().set(DoorBlock.FACING, Direction.WEST);
            BlockState blockState2 = Blocks.IRON_DOOR.defaultState().set(DoorBlock.FACING, Direction.WEST).set(DoorBlock.HALF, Half.UPPER);
            this.setBlockState(worldAccess, blockState, 4, 1, 2, structureBox);
            this.setBlockState(worldAccess, blockState2, 4, 2, 2, structureBox);
            this.setBlockState(worldAccess, blockState, 4, 1, 8, structureBox);
            this.setBlockState(worldAccess, blockState2, 4, 2, 8, structureBox);
            return true;
        }
    }

    public static class RightTurn extends StrongholdPieces.LeftTurn {
        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            Direction direction = this.getFacing();
            if (direction != Direction.NORTH && direction != Direction.EAST) {
                this.generatePieceLeft((StrongholdPieces.Start)structurePiece, list, random, 1, 1);
            } else {
                this.generatePieceRight((StrongholdPieces.Start)structurePiece, list, random, 1, 1);
            }
        }

        @Override
        public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            if (this.bordersOnLiquids(worldAccess, structureBox)) {
                return false;
            }

            this.fill(worldAccess, structureBox, 0, 0, 0, 4, 4, 4, true, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.generateEntrance(worldAccess, random, structureBox, this.entranceType, 1, 1, 0);
            Direction direction = this.getFacing();
            if (direction != Direction.NORTH && direction != Direction.EAST) {
                this.fillWithOutline(worldAccess, structureBox, 0, 1, 1, 0, 3, 3, CAVE_AIR, CAVE_AIR, false);
            } else {
                this.fillWithOutline(worldAccess, structureBox, 4, 1, 1, 4, 3, 3, CAVE_AIR, CAVE_AIR, false);
            }

            return true;
        }
    }

    public static class RoomCrossing extends StrongholdPieces.StrongholdPiece {
        protected int type;

        public RoomCrossing() {
        }

        public RoomCrossing(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.setFacing(direction);
            this.entranceType = this.pickEntranceType(random);
            this.bounds = structureBox;
            this.type = random.nextInt(5);
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putInt("Type", this.type);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.type = nbtCompound.getInt("Type");
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            this.generatePieceForward((StrongholdPieces.Start)structurePiece, list, random, 4, 1);
            this.generatePieceLeft((StrongholdPieces.Start)structurePiece, list, random, 1, 4);
            this.generatePieceRight((StrongholdPieces.Start)structurePiece, list, random, 1, 4);
        }

        public static StrongholdPieces.RoomCrossing of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -4, -1, 0, 11, 7, 11, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new StrongholdPieces.RoomCrossing(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            if (this.bordersOnLiquids(worldAccess, structureBox)) {
                return false;
            }

            this.fill(worldAccess, structureBox, 0, 0, 0, 10, 6, 10, true, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.generateEntrance(worldAccess, random, structureBox, this.entranceType, 4, 1, 0);
            this.fillWithOutline(worldAccess, structureBox, 4, 1, 10, 6, 3, 10, CAVE_AIR, CAVE_AIR, false);
            this.fillWithOutline(worldAccess, structureBox, 0, 1, 4, 0, 3, 6, CAVE_AIR, CAVE_AIR, false);
            this.fillWithOutline(worldAccess, structureBox, 10, 1, 4, 10, 3, 6, CAVE_AIR, CAVE_AIR, false);
            switch (this.type) {
                case 0:
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 5, 1, 5, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 5, 2, 5, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 5, 3, 5, structureBox);
                    this.setBlockState(worldAccess, Blocks.WALL_TORCH.defaultState().set(WallTorchBlock.FACING, Direction.WEST), 4, 3, 5, structureBox);
                    this.setBlockState(worldAccess, Blocks.WALL_TORCH.defaultState().set(WallTorchBlock.FACING, Direction.EAST), 6, 3, 5, structureBox);
                    this.setBlockState(worldAccess, Blocks.WALL_TORCH.defaultState().set(WallTorchBlock.FACING, Direction.SOUTH), 5, 3, 4, structureBox);
                    this.setBlockState(worldAccess, Blocks.WALL_TORCH.defaultState().set(WallTorchBlock.FACING, Direction.NORTH), 5, 3, 6, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_SLAB.defaultState(), 4, 1, 4, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_SLAB.defaultState(), 4, 1, 5, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_SLAB.defaultState(), 4, 1, 6, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_SLAB.defaultState(), 6, 1, 4, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_SLAB.defaultState(), 6, 1, 5, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_SLAB.defaultState(), 6, 1, 6, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_SLAB.defaultState(), 5, 1, 4, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_SLAB.defaultState(), 5, 1, 6, structureBox);
                    break;
                case 1:
                    for (int i = 0; i < 5; i++) {
                        this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 3, 1, 3 + i, structureBox);
                        this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 7, 1, 3 + i, structureBox);
                        this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 3 + i, 1, 3, structureBox);
                        this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 3 + i, 1, 7, structureBox);
                    }

                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 5, 1, 5, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 5, 2, 5, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 5, 3, 5, structureBox);
                    this.setBlockState(worldAccess, Blocks.WATER.defaultState(), 5, 4, 5, structureBox);
                    break;
                case 2:
                    for (int j = 1; j <= 9; j++) {
                        this.setBlockState(worldAccess, Blocks.COBBLESTONE.defaultState(), 1, 3, j, structureBox);
                        this.setBlockState(worldAccess, Blocks.COBBLESTONE.defaultState(), 9, 3, j, structureBox);
                    }

                    for (int k = 1; k <= 9; k++) {
                        this.setBlockState(worldAccess, Blocks.COBBLESTONE.defaultState(), k, 3, 1, structureBox);
                        this.setBlockState(worldAccess, Blocks.COBBLESTONE.defaultState(), k, 3, 9, structureBox);
                    }

                    this.setBlockState(worldAccess, Blocks.COBBLESTONE.defaultState(), 5, 1, 4, structureBox);
                    this.setBlockState(worldAccess, Blocks.COBBLESTONE.defaultState(), 5, 1, 6, structureBox);
                    this.setBlockState(worldAccess, Blocks.COBBLESTONE.defaultState(), 5, 3, 4, structureBox);
                    this.setBlockState(worldAccess, Blocks.COBBLESTONE.defaultState(), 5, 3, 6, structureBox);
                    this.setBlockState(worldAccess, Blocks.COBBLESTONE.defaultState(), 4, 1, 5, structureBox);
                    this.setBlockState(worldAccess, Blocks.COBBLESTONE.defaultState(), 6, 1, 5, structureBox);
                    this.setBlockState(worldAccess, Blocks.COBBLESTONE.defaultState(), 4, 3, 5, structureBox);
                    this.setBlockState(worldAccess, Blocks.COBBLESTONE.defaultState(), 6, 3, 5, structureBox);

                    for (int l = 1; l <= 3; l++) {
                        this.setBlockState(worldAccess, Blocks.COBBLESTONE.defaultState(), 4, l, 4, structureBox);
                        this.setBlockState(worldAccess, Blocks.COBBLESTONE.defaultState(), 6, l, 4, structureBox);
                        this.setBlockState(worldAccess, Blocks.COBBLESTONE.defaultState(), 4, l, 6, structureBox);
                        this.setBlockState(worldAccess, Blocks.COBBLESTONE.defaultState(), 6, l, 6, structureBox);
                    }

                    this.setBlockState(worldAccess, Blocks.TORCH.defaultState(), 5, 3, 5, structureBox);

                    for (int m = 2; m <= 8; m++) {
                        this.setBlockState(worldAccess, Blocks.OAK_PLANKS.defaultState(), 2, 3, m, structureBox);
                        this.setBlockState(worldAccess, Blocks.OAK_PLANKS.defaultState(), 3, 3, m, structureBox);
                        if (m <= 3 || m >= 7) {
                            this.setBlockState(worldAccess, Blocks.OAK_PLANKS.defaultState(), 4, 3, m, structureBox);
                            this.setBlockState(worldAccess, Blocks.OAK_PLANKS.defaultState(), 5, 3, m, structureBox);
                            this.setBlockState(worldAccess, Blocks.OAK_PLANKS.defaultState(), 6, 3, m, structureBox);
                        }

                        this.setBlockState(worldAccess, Blocks.OAK_PLANKS.defaultState(), 7, 3, m, structureBox);
                        this.setBlockState(worldAccess, Blocks.OAK_PLANKS.defaultState(), 8, 3, m, structureBox);
                    }

                    BlockState blockState = Blocks.LADDER.defaultState().set(LadderBlock.FACING, Direction.WEST);
                    this.setBlockState(worldAccess, blockState, 9, 1, 3, structureBox);
                    this.setBlockState(worldAccess, blockState, 9, 2, 3, structureBox);
                    this.setBlockState(worldAccess, blockState, 9, 3, 3, structureBox);
                    this.placeChestWithLoot(worldAccess, structureBox, random, 3, 4, 8, BuiltInLootTables.STRONGHOLD_CROSSING);
            }

            return true;
        }
    }

    public static class SpiralStaircase extends StrongholdPieces.StrongholdPiece {
        private boolean isSource;

        public SpiralStaircase() {
        }

        public SpiralStaircase(int i, Random random, int j, int k) {
            super(i);
            this.isSource = true;
            this.setFacing(Direction.Plane.HORIZONTAL.pick(random));
            this.entranceType = StrongholdPieces.StrongholdPiece.EntranceType.OPENING;
            if (this.getFacing().getAxis() == Direction.Axis.Z) {
                this.bounds = new StructureBox(j, 64, k, j + 5 - 1, 74, k + 5 - 1);
            } else {
                this.bounds = new StructureBox(j, 64, k, j + 5 - 1, 74, k + 5 - 1);
            }
        }

        public SpiralStaircase(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.isSource = false;
            this.setFacing(direction);
            this.entranceType = this.pickEntranceType(random);
            this.bounds = structureBox;
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putBoolean("Source", this.isSource);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.isSource = nbtCompound.getBoolean("Source");
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            if (this.isSource) {
                StrongholdPieces.forcedPiece = StrongholdPieces.FiveWayCrossing.class;
            }

            this.generatePieceForward((StrongholdPieces.Start)structurePiece, list, random, 1, 1);
        }

        public static StrongholdPieces.SpiralStaircase of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -1, -7, 0, 5, 11, 5, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new StrongholdPieces.SpiralStaircase(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            if (this.bordersOnLiquids(worldAccess, structureBox)) {
                return false;
            }

            this.fill(worldAccess, structureBox, 0, 0, 0, 4, 10, 4, true, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.generateEntrance(worldAccess, random, structureBox, this.entranceType, 1, 7, 0);
            this.generateEntrance(worldAccess, random, structureBox, StrongholdPieces.StrongholdPiece.EntranceType.OPENING, 1, 1, 4);
            this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 2, 6, 1, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 1, 5, 1, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_SLAB.defaultState(), 1, 6, 1, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 1, 5, 2, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 1, 4, 3, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_SLAB.defaultState(), 1, 5, 3, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 2, 4, 3, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 3, 3, 3, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_SLAB.defaultState(), 3, 4, 3, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 3, 3, 2, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 3, 2, 1, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_SLAB.defaultState(), 3, 3, 1, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 2, 2, 1, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 1, 1, 1, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_SLAB.defaultState(), 1, 2, 1, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 1, 1, 2, structureBox);
            this.setBlockState(worldAccess, Blocks.STONE_SLAB.defaultState(), 1, 1, 3, structureBox);
            return true;
        }
    }

    public static class Start extends StrongholdPieces.SpiralStaircase {
        public StrongholdPieces.StrongholdPieceWeight previous;
        public StrongholdPieces.EndPortalRoom endPortalRoom;
        public List<StructurePiece> children = Lists.newArrayList();

        public Start() {
        }

        public Start(int i, Random random, int j, int k) {
            super(0, random, j, k);
        }
    }

    static class StoneBrickPicker extends StructurePiece.BlockPicker {
        private StoneBrickPicker() {
        }

        @Override
        public void pick(Random random, int i, int j, int k, boolean bl) {
            if (bl) {
                float f = random.nextFloat();
                if (f < 0.2F) {
                    this.state = Blocks.CRACKED_STONE_BRICKS.defaultState();
                } else if (f < 0.5F) {
                    this.state = Blocks.MOSSY_STONE_BRICKS.defaultState();
                } else if (f < 0.55F) {
                    this.state = Blocks.INFESTED_STONE_BRICKS.defaultState();
                } else {
                    this.state = Blocks.STONE_BRICKS.defaultState();
                }
            } else {
                this.state = Blocks.CAVE_AIR.defaultState();
            }
        }
    }

    public static class StraightCorridor extends StrongholdPieces.StrongholdPiece {
        private boolean left;
        private boolean right;

        public StraightCorridor() {
        }

        public StraightCorridor(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.setFacing(direction);
            this.entranceType = this.pickEntranceType(random);
            this.bounds = structureBox;
            this.left = random.nextInt(2) == 0;
            this.right = random.nextInt(2) == 0;
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putBoolean("Left", this.left);
            nbtCompound.putBoolean("Right", this.right);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.left = nbtCompound.getBoolean("Left");
            this.right = nbtCompound.getBoolean("Right");
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            this.generatePieceForward((StrongholdPieces.Start)structurePiece, list, random, 1, 1);
            if (this.left) {
                this.generatePieceLeft((StrongholdPieces.Start)structurePiece, list, random, 1, 2);
            }

            if (this.right) {
                this.generatePieceRight((StrongholdPieces.Start)structurePiece, list, random, 1, 2);
            }
        }

        public static StrongholdPieces.StraightCorridor of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -1, -1, 0, 5, 5, 7, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new StrongholdPieces.StraightCorridor(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            if (this.bordersOnLiquids(worldAccess, structureBox)) {
                return false;
            }

            this.fill(worldAccess, structureBox, 0, 0, 0, 4, 4, 6, true, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.generateEntrance(worldAccess, random, structureBox, this.entranceType, 1, 1, 0);
            this.generateEntrance(worldAccess, random, structureBox, StrongholdPieces.StrongholdPiece.EntranceType.OPENING, 1, 1, 6);
            BlockState blockState = Blocks.WALL_TORCH.defaultState().set(WallTorchBlock.FACING, Direction.EAST);
            BlockState blockState2 = Blocks.WALL_TORCH.defaultState().set(WallTorchBlock.FACING, Direction.WEST);
            this.setBlockStateWithThreshold(worldAccess, structureBox, random, 0.1F, 1, 2, 1, blockState);
            this.setBlockStateWithThreshold(worldAccess, structureBox, random, 0.1F, 3, 2, 1, blockState2);
            this.setBlockStateWithThreshold(worldAccess, structureBox, random, 0.1F, 1, 2, 5, blockState);
            this.setBlockStateWithThreshold(worldAccess, structureBox, random, 0.1F, 3, 2, 5, blockState2);
            if (this.left) {
                this.fillWithOutline(worldAccess, structureBox, 0, 1, 2, 0, 3, 4, CAVE_AIR, CAVE_AIR, false);
            }

            if (this.right) {
                this.fillWithOutline(worldAccess, structureBox, 4, 1, 2, 4, 3, 4, CAVE_AIR, CAVE_AIR, false);
            }

            return true;
        }
    }

    public static class StraightStairs extends StrongholdPieces.StrongholdPiece {
        public StraightStairs() {
        }

        public StraightStairs(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.setFacing(direction);
            this.entranceType = this.pickEntranceType(random);
            this.bounds = structureBox;
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            this.generatePieceForward((StrongholdPieces.Start)structurePiece, list, random, 1, 1);
        }

        public static StrongholdPieces.StraightStairs of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -1, -7, 0, 5, 11, 8, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new StrongholdPieces.StraightStairs(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            if (this.bordersOnLiquids(worldAccess, structureBox)) {
                return false;
            }

            this.fill(worldAccess, structureBox, 0, 0, 0, 4, 10, 7, true, random, StrongholdPieces.STONE_BRICK_PICKER);
            this.generateEntrance(worldAccess, random, structureBox, this.entranceType, 1, 7, 0);
            this.generateEntrance(worldAccess, random, structureBox, StrongholdPieces.StrongholdPiece.EntranceType.OPENING, 1, 1, 7);
            BlockState blockState = Blocks.COBBLESTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.SOUTH);

            for (int i = 0; i < 6; i++) {
                this.setBlockState(worldAccess, blockState, 1, 6 - i, 1 + i, structureBox);
                this.setBlockState(worldAccess, blockState, 2, 6 - i, 1 + i, structureBox);
                this.setBlockState(worldAccess, blockState, 3, 6 - i, 1 + i, structureBox);
                if (i < 5) {
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 1, 5 - i, 1 + i, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 2, 5 - i, 1 + i, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), 3, 5 - i, 1 + i, structureBox);
                }
            }

            return true;
        }
    }

    abstract static class StrongholdPiece extends StructurePiece {
        protected StrongholdPieces.StrongholdPiece.EntranceType entranceType = StrongholdPieces.StrongholdPiece.EntranceType.OPENING;

        public StrongholdPiece() {
        }

        protected StrongholdPiece(int i) {
            super(i);
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            nbtCompound.putString("EntryDoor", this.entranceType.name());
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            this.entranceType = StrongholdPieces.StrongholdPiece.EntranceType.valueOf(nbtCompound.getString("EntryDoor"));
        }

        protected void generateEntrance(
            WorldAccess worldAccess, Random random, StructureBox structureBox, StrongholdPieces.StrongholdPiece.EntranceType entranceType, int i, int j, int k
        ) {
            switch (entranceType) {
                case OPENING:
                    this.fillWithOutline(worldAccess, structureBox, i, j, k, i + 3 - 1, j + 3 - 1, k, CAVE_AIR, CAVE_AIR, false);
                    break;
                case WOOD_DOOR:
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), i, j, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), i, j + 1, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), i, j + 2, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), i + 1, j + 2, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), i + 2, j + 2, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), i + 2, j + 1, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), i + 2, j, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.WOODEN_DOOR.defaultState(), i + 1, j, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.WOODEN_DOOR.defaultState().set(DoorBlock.HALF, Half.UPPER), i + 1, j + 1, k, structureBox);
                    break;
                case GATES:
                    this.setBlockState(worldAccess, Blocks.CAVE_AIR.defaultState(), i + 1, j, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.CAVE_AIR.defaultState(), i + 1, j + 1, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.IRON_BARS.defaultState().set(IronBarsBlock.WEST, true), i, j, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.IRON_BARS.defaultState().set(IronBarsBlock.WEST, true), i, j + 1, k, structureBox);
                    this.setBlockState(
                        worldAccess, Blocks.IRON_BARS.defaultState().set(IronBarsBlock.EAST, true).set(IronBarsBlock.WEST, true), i, j + 2, k, structureBox
                    );
                    this.setBlockState(
                        worldAccess, Blocks.IRON_BARS.defaultState().set(IronBarsBlock.EAST, true).set(IronBarsBlock.WEST, true), i + 1, j + 2, k, structureBox
                    );
                    this.setBlockState(
                        worldAccess, Blocks.IRON_BARS.defaultState().set(IronBarsBlock.EAST, true).set(IronBarsBlock.WEST, true), i + 2, j + 2, k, structureBox
                    );
                    this.setBlockState(worldAccess, Blocks.IRON_BARS.defaultState().set(IronBarsBlock.EAST, true), i + 2, j + 1, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.IRON_BARS.defaultState().set(IronBarsBlock.EAST, true), i + 2, j, k, structureBox);
                    break;
                case IRON_DOOR:
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), i, j, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), i, j + 1, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), i, j + 2, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), i + 1, j + 2, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), i + 2, j + 2, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), i + 2, j + 1, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.STONE_BRICKS.defaultState(), i + 2, j, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.IRON_DOOR.defaultState(), i + 1, j, k, structureBox);
                    this.setBlockState(worldAccess, Blocks.IRON_DOOR.defaultState().set(DoorBlock.HALF, Half.UPPER), i + 1, j + 1, k, structureBox);
                    this.setBlockState(
                        worldAccess, Blocks.STONE_BUTTON.defaultState().set(ButtonBlock.FACING, Direction.NORTH), i + 2, j + 1, k + 1, structureBox
                    );
                    this.setBlockState(
                        worldAccess, Blocks.STONE_BUTTON.defaultState().set(ButtonBlock.FACING, Direction.SOUTH), i + 2, j + 1, k - 1, structureBox
                    );
            }
        }

        protected StrongholdPieces.StrongholdPiece.EntranceType pickEntranceType(Random random) {
            int i = random.nextInt(5);
            switch (i) {
                case 0:
                case 1:
                default:
                    return StrongholdPieces.StrongholdPiece.EntranceType.OPENING;
                case 2:
                    return StrongholdPieces.StrongholdPiece.EntranceType.WOOD_DOOR;
                case 3:
                    return StrongholdPieces.StrongholdPiece.EntranceType.GATES;
                case 4:
                    return StrongholdPieces.StrongholdPiece.EntranceType.IRON_DOOR;
            }
        }

        @Nullable
        protected StructurePiece generatePieceForward(StrongholdPieces.Start start, List<StructurePiece> list, Random random, int i, int j) {
            Direction direction = this.getFacing();
            if (direction != null) {
                switch (direction) {
                    case NORTH:
                        return StrongholdPieces.tryGenerateNextPiece(
                            start, list, random, this.bounds.minX + i, this.bounds.minY + j, this.bounds.minZ - 1, direction, this.getGenerationDepth()
                        );
                    case SOUTH:
                        return StrongholdPieces.tryGenerateNextPiece(
                            start, list, random, this.bounds.minX + i, this.bounds.minY + j, this.bounds.maxZ + 1, direction, this.getGenerationDepth()
                        );
                    case WEST:
                        return StrongholdPieces.tryGenerateNextPiece(
                            start, list, random, this.bounds.minX - 1, this.bounds.minY + j, this.bounds.minZ + i, direction, this.getGenerationDepth()
                        );
                    case EAST:
                        return StrongholdPieces.tryGenerateNextPiece(
                            start, list, random, this.bounds.maxX + 1, this.bounds.minY + j, this.bounds.minZ + i, direction, this.getGenerationDepth()
                        );
                }
            }

            return null;
        }

        @Nullable
        protected StructurePiece generatePieceLeft(StrongholdPieces.Start start, List<StructurePiece> list, Random random, int i, int j) {
            Direction direction = this.getFacing();
            if (direction != null) {
                switch (direction) {
                    case NORTH:
                        return StrongholdPieces.tryGenerateNextPiece(
                            start, list, random, this.bounds.minX - 1, this.bounds.minY + i, this.bounds.minZ + j, Direction.WEST, this.getGenerationDepth()
                        );
                    case SOUTH:
                        return StrongholdPieces.tryGenerateNextPiece(
                            start, list, random, this.bounds.minX - 1, this.bounds.minY + i, this.bounds.minZ + j, Direction.WEST, this.getGenerationDepth()
                        );
                    case WEST:
                        return StrongholdPieces.tryGenerateNextPiece(
                            start, list, random, this.bounds.minX + j, this.bounds.minY + i, this.bounds.minZ - 1, Direction.NORTH, this.getGenerationDepth()
                        );
                    case EAST:
                        return StrongholdPieces.tryGenerateNextPiece(
                            start, list, random, this.bounds.minX + j, this.bounds.minY + i, this.bounds.minZ - 1, Direction.NORTH, this.getGenerationDepth()
                        );
                }
            }

            return null;
        }

        @Nullable
        protected StructurePiece generatePieceRight(StrongholdPieces.Start start, List<StructurePiece> list, Random random, int i, int j) {
            Direction direction = this.getFacing();
            if (direction != null) {
                switch (direction) {
                    case NORTH:
                        return StrongholdPieces.tryGenerateNextPiece(
                            start, list, random, this.bounds.maxX + 1, this.bounds.minY + i, this.bounds.minZ + j, Direction.EAST, this.getGenerationDepth()
                        );
                    case SOUTH:
                        return StrongholdPieces.tryGenerateNextPiece(
                            start, list, random, this.bounds.maxX + 1, this.bounds.minY + i, this.bounds.minZ + j, Direction.EAST, this.getGenerationDepth()
                        );
                    case WEST:
                        return StrongholdPieces.tryGenerateNextPiece(
                            start, list, random, this.bounds.minX + j, this.bounds.minY + i, this.bounds.maxZ + 1, Direction.SOUTH, this.getGenerationDepth()
                        );
                    case EAST:
                        return StrongholdPieces.tryGenerateNextPiece(
                            start, list, random, this.bounds.minX + j, this.bounds.minY + i, this.bounds.maxZ + 1, Direction.SOUTH, this.getGenerationDepth()
                        );
                }
            }

            return null;
        }

        protected static boolean isValidBounds(StructureBox structureBox) {
            return structureBox != null && structureBox.minY > 10;
        }

        public enum EntranceType {
            OPENING,
            WOOD_DOOR,
            GATES,
            IRON_DOOR;
        }
    }

    static class StrongholdPieceWeight {
        public Class<? extends StrongholdPieces.StrongholdPiece> type;
        public final int weight;
        public int amountGenerated;
        public int maxAmount;

        public StrongholdPieceWeight(Class<? extends StrongholdPieces.StrongholdPiece> class_, int i, int j) {
            this.type = class_;
            this.weight = i;
            this.maxAmount = j;
        }

        public boolean isValid(int i) {
            return this.maxAmount == 0 || this.amountGenerated < this.maxAmount;
        }

        public boolean isValid() {
            return this.maxAmount == 0 || this.amountGenerated < this.maxAmount;
        }
    }
}

