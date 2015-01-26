package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class FortressPieces {
    private static final FortressPieces.FortressPieceWeight[] BRIDGE_PIECE_WEIGHTS = new FortressPieces.FortressPieceWeight[]{
        new FortressPieces.FortressPieceWeight(FortressPieces.StraightBridge.class, 30, 0, true),
        new FortressPieces.FortressPieceWeight(FortressPieces.BridgeCrossing.class, 10, 4),
        new FortressPieces.FortressPieceWeight(FortressPieces.LargeCrossing.class, 10, 4),
        new FortressPieces.FortressPieceWeight(FortressPieces.BridgeStairs.class, 10, 3),
        new FortressPieces.FortressPieceWeight(FortressPieces.BlazeSpawner.class, 5, 2),
        new FortressPieces.FortressPieceWeight(FortressPieces.CastleEntrance.class, 5, 1)
    };
    private static final FortressPieces.FortressPieceWeight[] CASTLE_PIECE_WEIGHTS = new FortressPieces.FortressPieceWeight[]{
        new FortressPieces.FortressPieceWeight(FortressPieces.SmallCorridor.class, 25, 0, true),
        new FortressPieces.FortressPieceWeight(FortressPieces.SmallCorridorCrossing.class, 15, 5),
        new FortressPieces.FortressPieceWeight(FortressPieces.SmallCorridorRightTurn.class, 5, 10),
        new FortressPieces.FortressPieceWeight(FortressPieces.SmallCorridorLeftTurn.class, 5, 10),
        new FortressPieces.FortressPieceWeight(FortressPieces.StairsCorridor.class, 10, 3, true),
        new FortressPieces.FortressPieceWeight(FortressPieces.CorridorBalcony.class, 7, 2),
        new FortressPieces.FortressPieceWeight(FortressPieces.NetherwartFarm.class, 5, 2)
    };

    public static void register() {
        StructureRegistry.registerPiece(FortressPieces.BridgeCrossing.class, "NeBCr");
        StructureRegistry.registerPiece(FortressPieces.BridgeEnd.class, "NeBEF");
        StructureRegistry.registerPiece(FortressPieces.StraightBridge.class, "NeBS");
        StructureRegistry.registerPiece(FortressPieces.StairsCorridor.class, "NeCCS");
        StructureRegistry.registerPiece(FortressPieces.CorridorBalcony.class, "NeCTB");
        StructureRegistry.registerPiece(FortressPieces.CastleEntrance.class, "NeCE");
        StructureRegistry.registerPiece(FortressPieces.SmallCorridorCrossing.class, "NeSCSC");
        StructureRegistry.registerPiece(FortressPieces.SmallCorridorLeftTurn.class, "NeSCLT");
        StructureRegistry.registerPiece(FortressPieces.SmallCorridor.class, "NeSC");
        StructureRegistry.registerPiece(FortressPieces.SmallCorridorRightTurn.class, "NeSCRT");
        StructureRegistry.registerPiece(FortressPieces.NetherwartFarm.class, "NeCSR");
        StructureRegistry.registerPiece(FortressPieces.BlazeSpawner.class, "NeMT");
        StructureRegistry.registerPiece(FortressPieces.LargeCrossing.class, "NeRC");
        StructureRegistry.registerPiece(FortressPieces.BridgeStairs.class, "NeSR");
        StructureRegistry.registerPiece(FortressPieces.Start.class, "NeStart");
    }

    private static FortressPieces.FortressPiece createPiece(
        FortressPieces.FortressPieceWeight fortressPieceWeight, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l
    ) {
        Class<? extends FortressPieces.FortressPiece> class_ = fortressPieceWeight.type;
        FortressPieces.FortressPiece fortressPiece = null;
        if (class_ == FortressPieces.StraightBridge.class) {
            fortressPiece = FortressPieces.StraightBridge.of(list, random, i, j, k, direction, l);
        } else if (class_ == FortressPieces.BridgeCrossing.class) {
            fortressPiece = FortressPieces.BridgeCrossing.of(list, random, i, j, k, direction, l);
        } else if (class_ == FortressPieces.LargeCrossing.class) {
            fortressPiece = FortressPieces.LargeCrossing.of(list, random, i, j, k, direction, l);
        } else if (class_ == FortressPieces.BridgeStairs.class) {
            fortressPiece = FortressPieces.BridgeStairs.of(list, random, i, j, k, l, direction);
        } else if (class_ == FortressPieces.BlazeSpawner.class) {
            fortressPiece = FortressPieces.BlazeSpawner.of(list, random, i, j, k, l, direction);
        } else if (class_ == FortressPieces.CastleEntrance.class) {
            fortressPiece = FortressPieces.CastleEntrance.of(list, random, i, j, k, direction, l);
        } else if (class_ == FortressPieces.SmallCorridor.class) {
            fortressPiece = FortressPieces.SmallCorridor.of(list, random, i, j, k, direction, l);
        } else if (class_ == FortressPieces.SmallCorridorRightTurn.class) {
            fortressPiece = FortressPieces.SmallCorridorRightTurn.of(list, random, i, j, k, direction, l);
        } else if (class_ == FortressPieces.SmallCorridorLeftTurn.class) {
            fortressPiece = FortressPieces.SmallCorridorLeftTurn.of(list, random, i, j, k, direction, l);
        } else if (class_ == FortressPieces.StairsCorridor.class) {
            fortressPiece = FortressPieces.StairsCorridor.of(list, random, i, j, k, direction, l);
        } else if (class_ == FortressPieces.CorridorBalcony.class) {
            fortressPiece = FortressPieces.CorridorBalcony.of(list, random, i, j, k, direction, l);
        } else if (class_ == FortressPieces.SmallCorridorCrossing.class) {
            fortressPiece = FortressPieces.SmallCorridorCrossing.of(list, random, i, j, k, direction, l);
        } else if (class_ == FortressPieces.NetherwartFarm.class) {
            fortressPiece = FortressPieces.NetherwartFarm.of(list, random, i, j, k, direction, l);
        }

        return fortressPiece;
    }

    public static class BlazeSpawner extends FortressPieces.FortressPiece {
        private boolean shouldGenerateMobSpawner;

        public BlazeSpawner() {
        }

        public BlazeSpawner(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.facing = direction;
            this.bounds = structureBox;
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound) {
            super.readNbt(nbtCompound);
            this.shouldGenerateMobSpawner = nbtCompound.getBoolean("Mob");
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putBoolean("Mob", this.shouldGenerateMobSpawner);
        }

        public static FortressPieces.BlazeSpawner of(List<StructurePiece> list, Random random, int i, int j, int k, int l, Direction direction) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -2, 0, 0, 7, 8, 9, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new FortressPieces.BlazeSpawner(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            this.fillWithOutline(world, structureBox, 0, 2, 0, 6, 7, 7, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 0, 0, 5, 1, 7, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 2, 1, 5, 2, 7, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 3, 2, 5, 3, 7, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 4, 3, 5, 4, 7, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 2, 0, 1, 4, 2, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 5, 2, 0, 5, 4, 2, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 5, 2, 1, 5, 3, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 5, 5, 2, 5, 5, 3, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 5, 3, 0, 5, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 6, 5, 3, 6, 5, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 5, 8, 5, 5, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.setBlockState(world, Blocks.NETHER_BRICK_FENCE.defaultState(), 1, 6, 3, structureBox);
            this.setBlockState(world, Blocks.NETHER_BRICK_FENCE.defaultState(), 5, 6, 3, structureBox);
            this.fillWithOutline(
                world, structureBox, 0, 6, 3, 0, 6, 8, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 6, 6, 3, 6, 6, 8, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 1, 6, 8, 5, 7, 8, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 2, 8, 8, 4, 8, 8, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            if (!this.shouldGenerateMobSpawner) {
                BlockPos blockPos = new BlockPos(this.transformX(3, 5), this.transformY(5), this.transformZ(3, 5));
                if (structureBox.contains(blockPos)) {
                    this.shouldGenerateMobSpawner = true;
                    world.setBlockState(blockPos, Blocks.MOB_SPAWNER.defaultState(), 2);
                    BlockEntity blockEntity = world.getBlockEntity(blockPos);
                    if (blockEntity instanceof MobSpawnerBlockEntity) {
                        ((MobSpawnerBlockEntity)blockEntity).getSpawner().setType("Blaze");
                    }
                }
            }

            for (int i = 0; i <= 6; i++) {
                for (int j = 0; j <= 6; j++) {
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), i, -1, j, structureBox);
                }
            }

            return true;
        }
    }

    public static class BridgeCrossing extends FortressPieces.FortressPiece {
        public BridgeCrossing() {
        }

        public BridgeCrossing(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.facing = direction;
            this.bounds = structureBox;
        }

        protected BridgeCrossing(Random random, int i, int j) {
            super(0);
            this.facing = Direction.Plane.HORIZONTAL.pick(random);
            switch (this.facing) {
                case NORTH:
                case SOUTH:
                    this.bounds = new StructureBox(i, 64, j, i + 19 - 1, 73, j + 19 - 1);
                    break;
                default:
                    this.bounds = new StructureBox(i, 64, j, i + 19 - 1, 73, j + 19 - 1);
            }
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            this.generatePieceForward((FortressPieces.Start)structurePiece, list, random, 8, 3, false);
            this.generatePieceLeft((FortressPieces.Start)structurePiece, list, random, 3, 8, false);
            this.generatePieceRight((FortressPieces.Start)structurePiece, list, random, 3, 8, false);
        }

        public static FortressPieces.BridgeCrossing of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -8, -3, 0, 19, 10, 19, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new FortressPieces.BridgeCrossing(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            this.fillWithOutline(world, structureBox, 7, 3, 0, 11, 4, 18, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 3, 7, 18, 4, 11, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 8, 5, 0, 10, 7, 18, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 5, 8, 18, 7, 10, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 7, 5, 0, 7, 5, 7, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 7, 5, 11, 7, 5, 18, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 11, 5, 0, 11, 5, 7, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 11, 5, 11, 11, 5, 18, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 5, 7, 7, 5, 7, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 11, 5, 7, 18, 5, 7, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 5, 11, 7, 5, 11, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 11, 5, 11, 18, 5, 11, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 7, 2, 0, 11, 2, 5, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 7, 2, 13, 11, 2, 18, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 7, 0, 0, 11, 1, 3, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 7, 0, 15, 11, 1, 18, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);

            for (int i = 7; i <= 11; i++) {
                for (int j = 0; j <= 2; j++) {
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), i, -1, j, structureBox);
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), i, -1, 18 - j, structureBox);
                }
            }

            this.fillWithOutline(world, structureBox, 0, 2, 7, 5, 2, 11, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 13, 2, 7, 18, 2, 11, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 7, 3, 1, 11, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 15, 0, 7, 18, 1, 11, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);

            for (int k = 0; k <= 2; k++) {
                for (int l = 7; l <= 11; l++) {
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), k, -1, l, structureBox);
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), 18 - k, -1, l, structureBox);
                }
            }

            return true;
        }
    }

    public static class BridgeEnd extends FortressPieces.FortressPiece {
        private int seed;

        public BridgeEnd() {
        }

        public BridgeEnd(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.facing = direction;
            this.bounds = structureBox;
            this.seed = random.nextInt();
        }

        public static FortressPieces.BridgeEnd of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -1, -3, 0, 5, 10, 8, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new FortressPieces.BridgeEnd(l, random, structureBox, direction)
                : null;
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound) {
            super.readNbt(nbtCompound);
            this.seed = nbtCompound.getInt("Seed");
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putInt("Seed", this.seed);
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            Random random2 = new Random(this.seed);

            for (int i = 0; i <= 4; i++) {
                for (int j = 3; j <= 4; j++) {
                    int k = random2.nextInt(8);
                    this.fillWithOutline(world, structureBox, i, j, 0, i, j, k, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
                }
            }

            int l = random2.nextInt(8);
            this.fillWithOutline(world, structureBox, 0, 5, 0, 0, 5, l, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            l = random2.nextInt(8);
            this.fillWithOutline(world, structureBox, 4, 5, 0, 4, 5, l, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);

            for (int n = 0; n <= 4; n++) {
                int o = random2.nextInt(5);
                this.fillWithOutline(world, structureBox, n, 2, 0, n, 2, o, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            }

            for (int p = 0; p <= 4; p++) {
                for (int q = 0; q <= 1; q++) {
                    int r = random2.nextInt(3);
                    this.fillWithOutline(world, structureBox, p, q, 0, p, q, r, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
                }
            }

            return true;
        }
    }

    public static class BridgeStairs extends FortressPieces.FortressPiece {
        public BridgeStairs() {
        }

        public BridgeStairs(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.facing = direction;
            this.bounds = structureBox;
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            this.generatePieceRight((FortressPieces.Start)structurePiece, list, random, 6, 2, false);
        }

        public static FortressPieces.BridgeStairs of(List<StructurePiece> list, Random random, int i, int j, int k, int l, Direction direction) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -2, 0, 0, 7, 11, 7, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new FortressPieces.BridgeStairs(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            this.fillWithOutline(world, structureBox, 0, 0, 0, 6, 1, 6, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 6, 10, 6, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 1, 8, 0, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 5, 2, 0, 6, 8, 0, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 1, 0, 8, 6, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 6, 2, 1, 6, 8, 6, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 2, 6, 5, 8, 6, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(
                world, structureBox, 0, 3, 2, 0, 5, 4, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 6, 3, 2, 6, 5, 2, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 6, 3, 4, 6, 5, 4, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.setBlockState(world, Blocks.NETHER_BRICKS.defaultState(), 5, 2, 5, structureBox);
            this.fillWithOutline(world, structureBox, 4, 2, 5, 4, 3, 5, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 3, 2, 5, 3, 4, 5, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 2, 5, 2, 5, 5, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 2, 5, 1, 6, 5, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 7, 1, 5, 7, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 6, 8, 2, 6, 8, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 6, 0, 4, 8, 0, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(
                world, structureBox, 2, 5, 0, 4, 5, 0, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );

            for (int i = 0; i <= 6; i++) {
                for (int j = 0; j <= 6; j++) {
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), i, -1, j, structureBox);
                }
            }

            return true;
        }
    }

    public static class CastleEntrance extends FortressPieces.FortressPiece {
        public CastleEntrance() {
        }

        public CastleEntrance(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.facing = direction;
            this.bounds = structureBox;
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            this.generatePieceForward((FortressPieces.Start)structurePiece, list, random, 5, 3, true);
        }

        public static FortressPieces.CastleEntrance of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -5, -3, 0, 13, 14, 13, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new FortressPieces.CastleEntrance(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            this.fillWithOutline(world, structureBox, 0, 3, 0, 12, 4, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 5, 0, 12, 13, 12, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 5, 0, 1, 12, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 11, 5, 0, 12, 12, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 5, 11, 4, 12, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 8, 5, 11, 10, 12, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 5, 9, 11, 7, 12, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 5, 0, 4, 12, 1, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 8, 5, 0, 10, 12, 1, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 5, 9, 0, 7, 12, 1, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 11, 2, 10, 12, 10, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(
                world, structureBox, 5, 8, 0, 7, 8, 0, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );

            for (int i = 1; i <= 11; i += 2) {
                this.fillWithOutline(
                    world, structureBox, i, 10, 0, i, 11, 0, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
                );
                this.fillWithOutline(
                    world, structureBox, i, 10, 12, i, 11, 12, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
                );
                this.fillWithOutline(
                    world, structureBox, 0, 10, i, 0, 11, i, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
                );
                this.fillWithOutline(
                    world, structureBox, 12, 10, i, 12, 11, i, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
                );
                this.setBlockState(world, Blocks.NETHER_BRICKS.defaultState(), i, 13, 0, structureBox);
                this.setBlockState(world, Blocks.NETHER_BRICKS.defaultState(), i, 13, 12, structureBox);
                this.setBlockState(world, Blocks.NETHER_BRICKS.defaultState(), 0, 13, i, structureBox);
                this.setBlockState(world, Blocks.NETHER_BRICKS.defaultState(), 12, 13, i, structureBox);
                this.setBlockState(world, Blocks.NETHER_BRICK_FENCE.defaultState(), i + 1, 13, 0, structureBox);
                this.setBlockState(world, Blocks.NETHER_BRICK_FENCE.defaultState(), i + 1, 13, 12, structureBox);
                this.setBlockState(world, Blocks.NETHER_BRICK_FENCE.defaultState(), 0, 13, i + 1, structureBox);
                this.setBlockState(world, Blocks.NETHER_BRICK_FENCE.defaultState(), 12, 13, i + 1, structureBox);
            }

            this.setBlockState(world, Blocks.NETHER_BRICK_FENCE.defaultState(), 0, 13, 0, structureBox);
            this.setBlockState(world, Blocks.NETHER_BRICK_FENCE.defaultState(), 0, 13, 12, structureBox);
            this.setBlockState(world, Blocks.NETHER_BRICK_FENCE.defaultState(), 0, 13, 0, structureBox);
            this.setBlockState(world, Blocks.NETHER_BRICK_FENCE.defaultState(), 12, 13, 0, structureBox);

            for (int j = 3; j <= 9; j += 2) {
                this.fillWithOutline(
                    world, structureBox, 1, 7, j, 1, 8, j, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
                );
                this.fillWithOutline(
                    world, structureBox, 11, 7, j, 11, 8, j, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
                );
            }

            this.fillWithOutline(world, structureBox, 4, 2, 0, 8, 2, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 4, 12, 2, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 0, 0, 8, 1, 3, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 0, 9, 8, 1, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 4, 3, 1, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 9, 0, 4, 12, 1, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);

            for (int k = 4; k <= 8; k++) {
                for (int l = 0; l <= 2; l++) {
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), k, -1, l, structureBox);
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), k, -1, 12 - l, structureBox);
                }
            }

            for (int m = 0; m <= 2; m++) {
                for (int n = 4; n <= 8; n++) {
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), m, -1, n, structureBox);
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), 12 - m, -1, n, structureBox);
                }
            }

            this.fillWithOutline(world, structureBox, 5, 5, 5, 7, 5, 7, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 6, 1, 6, 6, 4, 6, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.setBlockState(world, Blocks.NETHER_BRICKS.defaultState(), 6, 0, 6, structureBox);
            this.setBlockState(world, Blocks.FLOWING_LAVA.defaultState(), 6, 5, 6, structureBox);
            BlockPos blockPos = new BlockPos(this.transformX(6, 6), this.transformY(5), this.transformZ(6, 6));
            if (structureBox.contains(blockPos)) {
                world.tickBlockNow(Blocks.FLOWING_LAVA, blockPos, random);
            }

            return true;
        }
    }

    public static class CorridorBalcony extends FortressPieces.FortressPiece {
        public CorridorBalcony() {
        }

        public CorridorBalcony(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.facing = direction;
            this.bounds = structureBox;
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            int i = 1;
            if (this.facing == Direction.WEST || this.facing == Direction.NORTH) {
                i = 5;
            }

            this.generatePieceLeft((FortressPieces.Start)structurePiece, list, random, 0, i, random.nextInt(8) > 0);
            this.generatePieceRight((FortressPieces.Start)structurePiece, list, random, 0, i, random.nextInt(8) > 0);
        }

        public static FortressPieces.CorridorBalcony of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -3, 0, 0, 9, 7, 9, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new FortressPieces.CorridorBalcony(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            this.fillWithOutline(world, structureBox, 0, 0, 0, 8, 1, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 8, 5, 8, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 6, 0, 8, 6, 5, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 2, 5, 0, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 6, 2, 0, 8, 5, 0, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(
                world, structureBox, 1, 3, 0, 1, 4, 0, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 7, 3, 0, 7, 4, 0, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(world, structureBox, 0, 2, 4, 8, 2, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 1, 4, 2, 2, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 6, 1, 4, 7, 2, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(
                world, structureBox, 0, 3, 8, 8, 3, 8, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 0, 3, 6, 0, 3, 7, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 8, 3, 6, 8, 3, 7, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(world, structureBox, 0, 3, 4, 0, 5, 5, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 8, 3, 4, 8, 5, 5, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 3, 5, 2, 5, 5, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 6, 3, 5, 7, 5, 5, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(
                world, structureBox, 1, 4, 5, 1, 5, 5, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 7, 4, 5, 7, 5, 5, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );

            for (int i = 0; i <= 5; i++) {
                for (int j = 0; j <= 8; j++) {
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), j, -1, i, structureBox);
                }
            }

            return true;
        }
    }

    abstract static class FortressPiece extends StructurePiece {
        protected static final List<LootEntry> LOOT_ENTRIES = Lists.newArrayList(
            new LootEntry(Items.DIAMOND, 0, 1, 3, 5),
            new LootEntry(Items.IRON_INGOT, 0, 1, 5, 5),
            new LootEntry(Items.GOLD_INGOT, 0, 1, 3, 15),
            new LootEntry(Items.GOLDEN_SWORD, 0, 1, 1, 5),
            new LootEntry(Items.GOLDEN_CHESTPLATE, 0, 1, 1, 5),
            new LootEntry(Items.FLINT_AND_STEEL, 0, 1, 1, 5),
            new LootEntry(Items.NETHER_WART, 0, 3, 7, 5),
            new LootEntry(Items.SADDLE, 0, 1, 1, 10),
            new LootEntry(Items.GOLDEN_HORSE_ARMOR, 0, 1, 1, 8),
            new LootEntry(Items.IRON_HORSE_ARMOR, 0, 1, 1, 5),
            new LootEntry(Items.DIAMOND_HORSE_ARMOR, 0, 1, 1, 3),
            new LootEntry(Item.byBlock(Blocks.OBSIDIAN), 0, 2, 4, 2)
        );

        public FortressPiece() {
        }

        protected FortressPiece(int i) {
            super(i);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound) {
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
        }

        private int getTotalWeight(List<FortressPieces.FortressPieceWeight> list) {
            boolean bl = false;
            int i = 0;

            for (FortressPieces.FortressPieceWeight fortressPieceWeight : list) {
                if (fortressPieceWeight.maxAmount > 0 && fortressPieceWeight.amountGenerated < fortressPieceWeight.maxAmount) {
                    bl = true;
                }

                i += fortressPieceWeight.weight;
            }

            return bl ? i : -1;
        }

        private FortressPieces.FortressPiece generateNextPiece(
            FortressPieces.Start start,
            List<FortressPieces.FortressPieceWeight> list,
            List<StructurePiece> list2,
            Random random,
            int i,
            int j,
            int k,
            Direction direction,
            int l
        ) {
            int m = this.getTotalWeight(list);
            boolean bl = m > 0 && l <= 30;
            int n = 0;

            while (n < 5 && bl) {
                n++;
                int o = random.nextInt(m);

                for (FortressPieces.FortressPieceWeight fortressPieceWeight : list) {
                    o -= fortressPieceWeight.weight;
                    if (o < 0) {
                        if (!fortressPieceWeight.isValid(l) || fortressPieceWeight == start.previous && !fortressPieceWeight.isConnectorPiece) {
                            break;
                        }

                        FortressPieces.FortressPiece fortressPiece = FortressPieces.createPiece(fortressPieceWeight, list2, random, i, j, k, direction, l);
                        if (fortressPiece != null) {
                            fortressPieceWeight.amountGenerated++;
                            start.previous = fortressPieceWeight;
                            if (!fortressPieceWeight.isValid()) {
                                list.remove(fortressPieceWeight);
                            }

                            return fortressPiece;
                        }
                    }
                }
            }

            return FortressPieces.BridgeEnd.of(list2, random, i, j, k, direction, l);
        }

        private StructurePiece generateNextPiece(
            FortressPieces.Start start, List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l, boolean bl
        ) {
            if (Math.abs(i - start.getBounds().minX) <= 112 && Math.abs(k - start.getBounds().minZ) <= 112) {
                List<FortressPieces.FortressPieceWeight> list2 = start.bridgePieces;
                if (bl) {
                    list2 = start.castlePieces;
                }

                StructurePiece structurePiece = this.generateNextPiece(start, list2, list, random, i, j, k, direction, l + 1);
                if (structurePiece != null) {
                    list.add(structurePiece);
                    start.children.add(structurePiece);
                }

                return structurePiece;
            } else {
                return FortressPieces.BridgeEnd.of(list, random, i, j, k, direction, l);
            }
        }

        protected StructurePiece generatePieceForward(FortressPieces.Start start, List<StructurePiece> list, Random random, int i, int j, boolean bl) {
            if (this.facing != null) {
                switch (this.facing) {
                    case NORTH:
                        return this.generateNextPiece(
                            start, list, random, this.bounds.minX + i, this.bounds.minY + j, this.bounds.minZ - 1, this.facing, this.getGenerationDepth(), bl
                        );
                    case SOUTH:
                        return this.generateNextPiece(
                            start, list, random, this.bounds.minX + i, this.bounds.minY + j, this.bounds.maxZ + 1, this.facing, this.getGenerationDepth(), bl
                        );
                    case WEST:
                        return this.generateNextPiece(
                            start, list, random, this.bounds.minX - 1, this.bounds.minY + j, this.bounds.minZ + i, this.facing, this.getGenerationDepth(), bl
                        );
                    case EAST:
                        return this.generateNextPiece(
                            start, list, random, this.bounds.maxX + 1, this.bounds.minY + j, this.bounds.minZ + i, this.facing, this.getGenerationDepth(), bl
                        );
                }
            }

            return null;
        }

        protected StructurePiece generatePieceLeft(FortressPieces.Start start, List<StructurePiece> list, Random random, int i, int j, boolean bl) {
            if (this.facing != null) {
                switch (this.facing) {
                    case NORTH:
                        return this.generateNextPiece(
                            start,
                            list,
                            random,
                            this.bounds.minX - 1,
                            this.bounds.minY + i,
                            this.bounds.minZ + j,
                            Direction.WEST,
                            this.getGenerationDepth(),
                            bl
                        );
                    case SOUTH:
                        return this.generateNextPiece(
                            start,
                            list,
                            random,
                            this.bounds.minX - 1,
                            this.bounds.minY + i,
                            this.bounds.minZ + j,
                            Direction.WEST,
                            this.getGenerationDepth(),
                            bl
                        );
                    case WEST:
                        return this.generateNextPiece(
                            start,
                            list,
                            random,
                            this.bounds.minX + j,
                            this.bounds.minY + i,
                            this.bounds.minZ - 1,
                            Direction.NORTH,
                            this.getGenerationDepth(),
                            bl
                        );
                    case EAST:
                        return this.generateNextPiece(
                            start,
                            list,
                            random,
                            this.bounds.minX + j,
                            this.bounds.minY + i,
                            this.bounds.minZ - 1,
                            Direction.NORTH,
                            this.getGenerationDepth(),
                            bl
                        );
                }
            }

            return null;
        }

        protected StructurePiece generatePieceRight(FortressPieces.Start start, List<StructurePiece> list, Random random, int i, int j, boolean bl) {
            if (this.facing != null) {
                switch (this.facing) {
                    case NORTH:
                        return this.generateNextPiece(
                            start,
                            list,
                            random,
                            this.bounds.maxX + 1,
                            this.bounds.minY + i,
                            this.bounds.minZ + j,
                            Direction.EAST,
                            this.getGenerationDepth(),
                            bl
                        );
                    case SOUTH:
                        return this.generateNextPiece(
                            start,
                            list,
                            random,
                            this.bounds.maxX + 1,
                            this.bounds.minY + i,
                            this.bounds.minZ + j,
                            Direction.EAST,
                            this.getGenerationDepth(),
                            bl
                        );
                    case WEST:
                        return this.generateNextPiece(
                            start,
                            list,
                            random,
                            this.bounds.minX + j,
                            this.bounds.minY + i,
                            this.bounds.maxZ + 1,
                            Direction.SOUTH,
                            this.getGenerationDepth(),
                            bl
                        );
                    case EAST:
                        return this.generateNextPiece(
                            start,
                            list,
                            random,
                            this.bounds.minX + j,
                            this.bounds.minY + i,
                            this.bounds.maxZ + 1,
                            Direction.SOUTH,
                            this.getGenerationDepth(),
                            bl
                        );
                }
            }

            return null;
        }

        protected static boolean isValidBounds(StructureBox structureBox) {
            return structureBox != null && structureBox.minY > 10;
        }
    }

    static class FortressPieceWeight {
        public Class<? extends FortressPieces.FortressPiece> type;
        public final int weight;
        public int amountGenerated;
        public int maxAmount;
        public boolean isConnectorPiece;

        public FortressPieceWeight(Class<? extends FortressPieces.FortressPiece> class_, int i, int j, boolean bl) {
            this.type = class_;
            this.weight = i;
            this.maxAmount = j;
            this.isConnectorPiece = bl;
        }

        public FortressPieceWeight(Class<? extends FortressPieces.FortressPiece> class_, int i, int j) {
            this(class_, i, j, false);
        }

        public boolean isValid(int i) {
            return this.maxAmount == 0 || this.amountGenerated < this.maxAmount;
        }

        public boolean isValid() {
            return this.maxAmount == 0 || this.amountGenerated < this.maxAmount;
        }
    }

    public static class LargeCrossing extends FortressPieces.FortressPiece {
        public LargeCrossing() {
        }

        public LargeCrossing(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.facing = direction;
            this.bounds = structureBox;
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            this.generatePieceForward((FortressPieces.Start)structurePiece, list, random, 2, 0, false);
            this.generatePieceLeft((FortressPieces.Start)structurePiece, list, random, 0, 2, false);
            this.generatePieceRight((FortressPieces.Start)structurePiece, list, random, 0, 2, false);
        }

        public static FortressPieces.LargeCrossing of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -2, 0, 0, 7, 9, 7, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new FortressPieces.LargeCrossing(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            this.fillWithOutline(world, structureBox, 0, 0, 0, 6, 1, 6, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 6, 7, 6, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 1, 6, 0, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 6, 1, 6, 6, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 5, 2, 0, 6, 6, 0, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 5, 2, 6, 6, 6, 6, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 0, 6, 1, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 5, 0, 6, 6, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 6, 2, 0, 6, 6, 1, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 6, 2, 5, 6, 6, 6, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 6, 0, 4, 6, 0, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(
                world, structureBox, 2, 5, 0, 4, 5, 0, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(world, structureBox, 2, 6, 6, 4, 6, 6, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(
                world, structureBox, 2, 5, 6, 4, 5, 6, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(world, structureBox, 0, 6, 2, 0, 6, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(
                world, structureBox, 0, 5, 2, 0, 5, 4, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(world, structureBox, 6, 6, 2, 6, 6, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(
                world, structureBox, 6, 5, 2, 6, 5, 4, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );

            for (int i = 0; i <= 6; i++) {
                for (int j = 0; j <= 6; j++) {
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), i, -1, j, structureBox);
                }
            }

            return true;
        }
    }

    public static class NetherwartFarm extends FortressPieces.FortressPiece {
        public NetherwartFarm() {
        }

        public NetherwartFarm(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.facing = direction;
            this.bounds = structureBox;
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            this.generatePieceForward((FortressPieces.Start)structurePiece, list, random, 5, 3, true);
            this.generatePieceForward((FortressPieces.Start)structurePiece, list, random, 5, 11, true);
        }

        public static FortressPieces.NetherwartFarm of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -5, -3, 0, 13, 14, 13, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new FortressPieces.NetherwartFarm(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            this.fillWithOutline(world, structureBox, 0, 3, 0, 12, 4, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 5, 0, 12, 13, 12, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 5, 0, 1, 12, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 11, 5, 0, 12, 12, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 5, 11, 4, 12, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 8, 5, 11, 10, 12, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 5, 9, 11, 7, 12, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 5, 0, 4, 12, 1, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 8, 5, 0, 10, 12, 1, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 5, 9, 0, 7, 12, 1, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 11, 2, 10, 12, 10, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);

            for (int i = 1; i <= 11; i += 2) {
                this.fillWithOutline(
                    world, structureBox, i, 10, 0, i, 11, 0, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
                );
                this.fillWithOutline(
                    world, structureBox, i, 10, 12, i, 11, 12, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
                );
                this.fillWithOutline(
                    world, structureBox, 0, 10, i, 0, 11, i, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
                );
                this.fillWithOutline(
                    world, structureBox, 12, 10, i, 12, 11, i, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
                );
                this.setBlockState(world, Blocks.NETHER_BRICKS.defaultState(), i, 13, 0, structureBox);
                this.setBlockState(world, Blocks.NETHER_BRICKS.defaultState(), i, 13, 12, structureBox);
                this.setBlockState(world, Blocks.NETHER_BRICKS.defaultState(), 0, 13, i, structureBox);
                this.setBlockState(world, Blocks.NETHER_BRICKS.defaultState(), 12, 13, i, structureBox);
                this.setBlockState(world, Blocks.NETHER_BRICK_FENCE.defaultState(), i + 1, 13, 0, structureBox);
                this.setBlockState(world, Blocks.NETHER_BRICK_FENCE.defaultState(), i + 1, 13, 12, structureBox);
                this.setBlockState(world, Blocks.NETHER_BRICK_FENCE.defaultState(), 0, 13, i + 1, structureBox);
                this.setBlockState(world, Blocks.NETHER_BRICK_FENCE.defaultState(), 12, 13, i + 1, structureBox);
            }

            this.setBlockState(world, Blocks.NETHER_BRICK_FENCE.defaultState(), 0, 13, 0, structureBox);
            this.setBlockState(world, Blocks.NETHER_BRICK_FENCE.defaultState(), 0, 13, 12, structureBox);
            this.setBlockState(world, Blocks.NETHER_BRICK_FENCE.defaultState(), 0, 13, 0, structureBox);
            this.setBlockState(world, Blocks.NETHER_BRICK_FENCE.defaultState(), 12, 13, 0, structureBox);

            for (int j = 3; j <= 9; j += 2) {
                this.fillWithOutline(
                    world, structureBox, 1, 7, j, 1, 8, j, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
                );
                this.fillWithOutline(
                    world, structureBox, 11, 7, j, 11, 8, j, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
                );
            }

            int k = this.postProcessBlockMetadata(Blocks.NETHER_BRICK_STAIRS, 3);

            for (int l = 0; l <= 6; l++) {
                int m = l + 4;

                for (int n = 5; n <= 7; n++) {
                    this.setBlockState(world, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(k), n, 5 + l, m, structureBox);
                }

                if (m >= 5 && m <= 8) {
                    this.fillWithOutline(
                        world, structureBox, 5, 5, m, 7, l + 4, m, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false
                    );
                } else if (m >= 9 && m <= 10) {
                    this.fillWithOutline(
                        world, structureBox, 5, 8, m, 7, l + 4, m, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false
                    );
                }

                if (l >= 1) {
                    this.fillWithOutline(world, structureBox, 5, 6 + l, m, 7, 9 + l, m, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
                }
            }

            for (int o = 5; o <= 7; o++) {
                this.setBlockState(world, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(k), o, 12, 11, structureBox);
            }

            this.fillWithOutline(
                world, structureBox, 5, 6, 7, 5, 7, 7, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 7, 6, 7, 7, 7, 7, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(world, structureBox, 5, 13, 12, 7, 13, 12, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 5, 2, 3, 5, 3, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 5, 9, 3, 5, 10, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 2, 5, 4, 2, 5, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 9, 5, 2, 10, 5, 3, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 9, 5, 9, 10, 5, 10, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 10, 5, 4, 10, 5, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            int p = this.postProcessBlockMetadata(Blocks.NETHER_BRICK_STAIRS, 0);
            int q = this.postProcessBlockMetadata(Blocks.NETHER_BRICK_STAIRS, 1);
            this.setBlockState(world, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(q), 4, 5, 2, structureBox);
            this.setBlockState(world, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(q), 4, 5, 3, structureBox);
            this.setBlockState(world, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(q), 4, 5, 9, structureBox);
            this.setBlockState(world, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(q), 4, 5, 10, structureBox);
            this.setBlockState(world, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(p), 8, 5, 2, structureBox);
            this.setBlockState(world, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(p), 8, 5, 3, structureBox);
            this.setBlockState(world, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(p), 8, 5, 9, structureBox);
            this.setBlockState(world, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(p), 8, 5, 10, structureBox);
            this.fillWithOutline(world, structureBox, 3, 4, 4, 4, 4, 8, Blocks.SOUL_SAND.defaultState(), Blocks.SOUL_SAND.defaultState(), false);
            this.fillWithOutline(world, structureBox, 8, 4, 4, 9, 4, 8, Blocks.SOUL_SAND.defaultState(), Blocks.SOUL_SAND.defaultState(), false);
            this.fillWithOutline(world, structureBox, 3, 5, 4, 4, 5, 8, Blocks.NETHER_WART.defaultState(), Blocks.NETHER_WART.defaultState(), false);
            this.fillWithOutline(world, structureBox, 8, 5, 4, 9, 5, 8, Blocks.NETHER_WART.defaultState(), Blocks.NETHER_WART.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 2, 0, 8, 2, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 4, 12, 2, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 0, 0, 8, 1, 3, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 0, 9, 8, 1, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 4, 3, 1, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 9, 0, 4, 12, 1, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);

            for (int r = 4; r <= 8; r++) {
                for (int s = 0; s <= 2; s++) {
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), r, -1, s, structureBox);
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), r, -1, 12 - s, structureBox);
                }
            }

            for (int t = 0; t <= 2; t++) {
                for (int u = 4; u <= 8; u++) {
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), t, -1, u, structureBox);
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), 12 - t, -1, u, structureBox);
                }
            }

            return true;
        }
    }

    public static class SmallCorridor extends FortressPieces.FortressPiece {
        public SmallCorridor() {
        }

        public SmallCorridor(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.facing = direction;
            this.bounds = structureBox;
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            this.generatePieceForward((FortressPieces.Start)structurePiece, list, random, 1, 0, true);
        }

        public static FortressPieces.SmallCorridor of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -1, 0, 0, 5, 7, 5, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new FortressPieces.SmallCorridor(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            this.fillWithOutline(world, structureBox, 0, 0, 0, 4, 1, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 4, 5, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 0, 5, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 2, 0, 4, 5, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(
                world, structureBox, 0, 3, 1, 0, 4, 1, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 0, 3, 3, 0, 4, 3, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 4, 3, 1, 4, 4, 1, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 4, 3, 3, 4, 4, 3, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(world, structureBox, 0, 6, 0, 4, 6, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);

            for (int i = 0; i <= 4; i++) {
                for (int j = 0; j <= 4; j++) {
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), i, -1, j, structureBox);
                }
            }

            return true;
        }
    }

    public static class SmallCorridorCrossing extends FortressPieces.FortressPiece {
        public SmallCorridorCrossing() {
        }

        public SmallCorridorCrossing(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.facing = direction;
            this.bounds = structureBox;
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            this.generatePieceForward((FortressPieces.Start)structurePiece, list, random, 1, 0, true);
            this.generatePieceLeft((FortressPieces.Start)structurePiece, list, random, 0, 1, true);
            this.generatePieceRight((FortressPieces.Start)structurePiece, list, random, 0, 1, true);
        }

        public static FortressPieces.SmallCorridorCrossing of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -1, 0, 0, 5, 7, 5, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new FortressPieces.SmallCorridorCrossing(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            this.fillWithOutline(world, structureBox, 0, 0, 0, 4, 1, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 4, 5, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 0, 5, 0, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 2, 0, 4, 5, 0, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 4, 0, 5, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 2, 4, 4, 5, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 6, 0, 4, 6, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);

            for (int i = 0; i <= 4; i++) {
                for (int j = 0; j <= 4; j++) {
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), i, -1, j, structureBox);
                }
            }

            return true;
        }
    }

    public static class SmallCorridorLeftTurn extends FortressPieces.FortressPiece {
        private boolean hasChest;

        public SmallCorridorLeftTurn() {
        }

        public SmallCorridorLeftTurn(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.facing = direction;
            this.bounds = structureBox;
            this.hasChest = random.nextInt(3) == 0;
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound) {
            super.readNbt(nbtCompound);
            this.hasChest = nbtCompound.getBoolean("Chest");
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putBoolean("Chest", this.hasChest);
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            this.generatePieceLeft((FortressPieces.Start)structurePiece, list, random, 0, 1, true);
        }

        public static FortressPieces.SmallCorridorLeftTurn of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -1, 0, 0, 5, 7, 5, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new FortressPieces.SmallCorridorLeftTurn(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            this.fillWithOutline(world, structureBox, 0, 0, 0, 4, 1, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 4, 5, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 2, 0, 4, 5, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(
                world, structureBox, 4, 3, 1, 4, 4, 1, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 4, 3, 3, 4, 4, 3, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(world, structureBox, 0, 2, 0, 0, 5, 0, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 4, 3, 5, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 3, 4, 1, 4, 4, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 3, 3, 4, 3, 4, 4, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            if (this.hasChest && structureBox.contains(new BlockPos(this.transformX(3, 3), this.transformY(2), this.transformZ(3, 3)))) {
                this.hasChest = false;
                this.placeChestWithLoot(world, structureBox, random, 3, 2, 3, LOOT_ENTRIES, 2 + random.nextInt(4));
            }

            this.fillWithOutline(world, structureBox, 0, 6, 0, 4, 6, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);

            for (int i = 0; i <= 4; i++) {
                for (int j = 0; j <= 4; j++) {
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), i, -1, j, structureBox);
                }
            }

            return true;
        }
    }

    public static class SmallCorridorRightTurn extends FortressPieces.FortressPiece {
        private boolean hasLootChest;

        public SmallCorridorRightTurn() {
        }

        public SmallCorridorRightTurn(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.facing = direction;
            this.bounds = structureBox;
            this.hasLootChest = random.nextInt(3) == 0;
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound) {
            super.readNbt(nbtCompound);
            this.hasLootChest = nbtCompound.getBoolean("Chest");
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putBoolean("Chest", this.hasLootChest);
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            this.generatePieceRight((FortressPieces.Start)structurePiece, list, random, 0, 1, true);
        }

        public static FortressPieces.SmallCorridorRightTurn of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -1, 0, 0, 5, 7, 5, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new FortressPieces.SmallCorridorRightTurn(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            this.fillWithOutline(world, structureBox, 0, 0, 0, 4, 1, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 4, 5, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 0, 5, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(
                world, structureBox, 0, 3, 1, 0, 4, 1, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 0, 3, 3, 0, 4, 3, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(world, structureBox, 4, 2, 0, 4, 5, 0, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 2, 4, 4, 5, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 3, 4, 1, 4, 4, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 3, 3, 4, 3, 4, 4, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            if (this.hasLootChest && structureBox.contains(new BlockPos(this.transformX(1, 3), this.transformY(2), this.transformZ(1, 3)))) {
                this.hasLootChest = false;
                this.placeChestWithLoot(world, structureBox, random, 1, 2, 3, LOOT_ENTRIES, 2 + random.nextInt(4));
            }

            this.fillWithOutline(world, structureBox, 0, 6, 0, 4, 6, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);

            for (int i = 0; i <= 4; i++) {
                for (int j = 0; j <= 4; j++) {
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), i, -1, j, structureBox);
                }
            }

            return true;
        }
    }

    public static class StairsCorridor extends FortressPieces.FortressPiece {
        public StairsCorridor() {
        }

        public StairsCorridor(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.facing = direction;
            this.bounds = structureBox;
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            this.generatePieceForward((FortressPieces.Start)structurePiece, list, random, 1, 0, true);
        }

        public static FortressPieces.StairsCorridor of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -1, -7, 0, 5, 14, 10, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new FortressPieces.StairsCorridor(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            int i = this.postProcessBlockMetadata(Blocks.NETHER_BRICK_STAIRS, 2);

            for (int j = 0; j <= 9; j++) {
                int k = Math.max(1, 7 - j);
                int l = Math.min(Math.max(k + 5, 14 - j), 13);
                int m = j;
                this.fillWithOutline(world, structureBox, 0, 0, m, 4, k, m, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
                this.fillWithOutline(world, structureBox, 1, k + 1, m, 3, l - 1, m, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
                if (j <= 6) {
                    this.setBlockState(world, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(i), 1, k + 1, m, structureBox);
                    this.setBlockState(world, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(i), 2, k + 1, m, structureBox);
                    this.setBlockState(world, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(i), 3, k + 1, m, structureBox);
                }

                this.fillWithOutline(world, structureBox, 0, l, m, 4, l, m, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
                this.fillWithOutline(
                    world, structureBox, 0, k + 1, m, 0, l - 1, m, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false
                );
                this.fillWithOutline(
                    world, structureBox, 4, k + 1, m, 4, l - 1, m, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false
                );
                if ((j & 1) == 0) {
                    this.fillWithOutline(
                        world,
                        structureBox,
                        0,
                        k + 2,
                        m,
                        0,
                        k + 3,
                        m,
                        Blocks.NETHER_BRICK_FENCE.defaultState(),
                        Blocks.NETHER_BRICK_FENCE.defaultState(),
                        false
                    );
                    this.fillWithOutline(
                        world,
                        structureBox,
                        4,
                        k + 2,
                        m,
                        4,
                        k + 3,
                        m,
                        Blocks.NETHER_BRICK_FENCE.defaultState(),
                        Blocks.NETHER_BRICK_FENCE.defaultState(),
                        false
                    );
                }

                for (int n = 0; n <= 4; n++) {
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), n, -1, m, structureBox);
                }
            }

            return true;
        }
    }

    public static class Start extends FortressPieces.BridgeCrossing {
        public FortressPieces.FortressPieceWeight previous;
        public List<FortressPieces.FortressPieceWeight> bridgePieces;
        public List<FortressPieces.FortressPieceWeight> castlePieces;
        public List<StructurePiece> children = Lists.newArrayList();

        public Start() {
        }

        public Start(Random random, int i, int j) {
            super(random, i, j);
            this.bridgePieces = Lists.newArrayList();

            for (FortressPieces.FortressPieceWeight fortressPieceWeight : FortressPieces.BRIDGE_PIECE_WEIGHTS) {
                fortressPieceWeight.amountGenerated = 0;
                this.bridgePieces.add(fortressPieceWeight);
            }

            this.castlePieces = Lists.newArrayList();

            for (FortressPieces.FortressPieceWeight fortressPieceWeight2 : FortressPieces.CASTLE_PIECE_WEIGHTS) {
                fortressPieceWeight2.amountGenerated = 0;
                this.castlePieces.add(fortressPieceWeight2);
            }
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound) {
            super.readNbt(nbtCompound);
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
        }
    }

    public static class StraightBridge extends FortressPieces.FortressPiece {
        public StraightBridge() {
        }

        public StraightBridge(int i, Random random, StructureBox structureBox, Direction direction) {
            super(i);
            this.facing = direction;
            this.bounds = structureBox;
        }

        @Override
        public void addChildren(StructurePiece structurePiece, List<StructurePiece> list, Random random) {
            this.generatePieceForward((FortressPieces.Start)structurePiece, list, random, 1, 3, false);
        }

        public static FortressPieces.StraightBridge of(List<StructurePiece> list, Random random, int i, int j, int k, Direction direction, int l) {
            StructureBox structureBox = StructureBox.orient(i, j, k, -1, -3, 0, 5, 10, 19, direction);
            return isValidBounds(structureBox) && StructurePiece.getIntersectingPiece(list, structureBox) == null
                ? new FortressPieces.StraightBridge(l, random, structureBox, direction)
                : null;
        }

        @Override
        public boolean postProcess(World world, Random random, StructureBox structureBox) {
            this.fillWithOutline(world, structureBox, 0, 3, 0, 4, 4, 18, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 1, 5, 0, 3, 7, 18, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 5, 0, 0, 5, 18, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 4, 5, 0, 4, 5, 18, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 0, 4, 2, 5, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 2, 13, 4, 2, 18, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 0, 4, 1, 3, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(world, structureBox, 0, 0, 15, 4, 1, 18, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);

            for (int i = 0; i <= 4; i++) {
                for (int j = 0; j <= 2; j++) {
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), i, -1, j, structureBox);
                    this.fillColumnDown(world, Blocks.NETHER_BRICKS.defaultState(), i, -1, 18 - j, structureBox);
                }
            }

            this.fillWithOutline(
                world, structureBox, 0, 1, 1, 0, 4, 1, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 0, 3, 4, 0, 4, 4, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 0, 3, 14, 0, 4, 14, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 0, 1, 17, 0, 4, 17, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 4, 1, 1, 4, 4, 1, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 4, 3, 4, 4, 4, 4, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 4, 3, 14, 4, 4, 14, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                world, structureBox, 4, 1, 17, 4, 4, 17, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            return true;
        }
    }
}

