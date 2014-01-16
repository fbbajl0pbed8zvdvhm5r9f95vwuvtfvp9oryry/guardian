package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.util.math.Direction;

public class StrongholdPieces {
    private static final StrongholdPieces__StrongholdPieceWeight[] PIECE_WEIGHTS = new StrongholdPieces__StrongholdPieceWeight[]{
        new StrongholdPieces__StrongholdPieceWeight(StrongholdPieces__StraightCorridor.class, 40, 0),
        new StrongholdPieces__StrongholdPieceWeight(StrongholdPieces__Prison.class, 5, 5),
        new StrongholdPieces__StrongholdPieceWeight(StrongholdPieces__LeftTurn.class, 20, 0),
        new StrongholdPieces__StrongholdPieceWeight(StrongholdPieces__RightTurn.class, 20, 0),
        new StrongholdPieces__StrongholdPieceWeight(StrongholdPieces__RoomCrossing.class, 10, 6),
        new StrongholdPieces__StrongholdPieceWeight(StrongholdPieces__StraightStairs.class, 5, 5),
        new StrongholdPieces__StrongholdPieceWeight(StrongholdPieces__SpiralStaircase.class, 5, 5),
        new StrongholdPieces__StrongholdPieceWeight(StrongholdPieces__FiveWayCrossing.class, 5, 4),
        new StrongholdPieces__StrongholdPieceWeight(StrongholdPieces__ChestCorridor.class, 5, 4),
        new StrongholdPieces__62522369(StrongholdPieces__Library.class, 10, 2),
        new StrongholdPieces__96768844(StrongholdPieces__EndPortalRoom.class, 20, 1)
    };
    private static List currentWeights;
    private static Class forcedPiece;
    static int totalWeight;
    private static final StrongholdPieces__StoneBrickPicker STONE_BRICK_PICKER = new StrongholdPieces__StoneBrickPicker(null);

    public static void register() {
        StructureRegistry.registerPiece(StrongholdPieces__ChestCorridor.class, "SHCC");
        StructureRegistry.registerPiece(StrongholdPieces__PlainCorridor.class, "SHFC");
        StructureRegistry.registerPiece(StrongholdPieces__FiveWayCrossing.class, "SH5C");
        StructureRegistry.registerPiece(StrongholdPieces__LeftTurn.class, "SHLT");
        StructureRegistry.registerPiece(StrongholdPieces__Library.class, "SHLi");
        StructureRegistry.registerPiece(StrongholdPieces__EndPortalRoom.class, "SHPR");
        StructureRegistry.registerPiece(StrongholdPieces__Prison.class, "SHPH");
        StructureRegistry.registerPiece(StrongholdPieces__RightTurn.class, "SHRT");
        StructureRegistry.registerPiece(StrongholdPieces__RoomCrossing.class, "SHRC");
        StructureRegistry.registerPiece(StrongholdPieces__SpiralStaircase.class, "SHSD");
        StructureRegistry.registerPiece(StrongholdPieces__Start.class, "SHStart");
        StructureRegistry.registerPiece(StrongholdPieces__StraightCorridor.class, "SHS");
        StructureRegistry.registerPiece(StrongholdPieces__StraightStairs.class, "SHSSD");
    }

    public static void resetWeights() {
        currentWeights = Lists.newArrayList();

        for (StrongholdPieces__StrongholdPieceWeight var3 : PIECE_WEIGHTS) {
            var3.amountGenerated = 0;
            currentWeights.add(var3);
        }

        forcedPiece = null;
    }

    private static boolean updateTotalWeight() {
        boolean var0 = false;
        totalWeight = 0;

        for (StrongholdPieces__StrongholdPieceWeight var2 : currentWeights) {
            if (var2.maxAmount > 0 && var2.amountGenerated < var2.maxAmount) {
                var0 = true;
            }

            totalWeight = totalWeight + var2.weight;
        }

        return var0;
    }

    private static StrongholdPieces__StrongholdPiece createPiece(Class var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        StrongholdPieces__StrongholdPiece var8 = null;
        if (var0 == StrongholdPieces__StraightCorridor.class) {
            var8 = StrongholdPieces__StraightCorridor.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == StrongholdPieces__Prison.class) {
            var8 = StrongholdPieces__Prison.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == StrongholdPieces__LeftTurn.class) {
            var8 = StrongholdPieces__LeftTurn.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == StrongholdPieces__RightTurn.class) {
            var8 = StrongholdPieces__RightTurn.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == StrongholdPieces__RoomCrossing.class) {
            var8 = StrongholdPieces__RoomCrossing.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == StrongholdPieces__StraightStairs.class) {
            var8 = StrongholdPieces__StraightStairs.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == StrongholdPieces__SpiralStaircase.class) {
            var8 = StrongholdPieces__SpiralStaircase.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == StrongholdPieces__FiveWayCrossing.class) {
            var8 = StrongholdPieces__FiveWayCrossing.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == StrongholdPieces__ChestCorridor.class) {
            var8 = StrongholdPieces__ChestCorridor.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == StrongholdPieces__Library.class) {
            var8 = StrongholdPieces__Library.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == StrongholdPieces__EndPortalRoom.class) {
            var8 = StrongholdPieces__EndPortalRoom.of(var1, var2, var3, var4, var5, var6, var7);
        }

        return var8;
    }

    private static StrongholdPieces__StrongholdPiece generateNextPiece(
        StrongholdPieces__Start var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7
    ) {
        if (!updateTotalWeight()) {
            return null;
        }

        if (forcedPiece != null) {
            StrongholdPieces__StrongholdPiece var8 = createPiece(forcedPiece, var1, var2, var3, var4, var5, var6, var7);
            forcedPiece = null;
            if (var8 != null) {
                return var8;
            }
        }

        int var13 = 0;

        while (var13 < 5) {
            var13++;
            int var9 = var2.nextInt(totalWeight);

            for (StrongholdPieces__StrongholdPieceWeight var11 : currentWeights) {
                var9 -= var11.weight;
                if (var9 < 0) {
                    if (!var11.isValid(var7) || var11 == var0.previous) {
                        break;
                    }

                    StrongholdPieces__StrongholdPiece var12 = createPiece(var11.type, var1, var2, var3, var4, var5, var6, var7);
                    if (var12 != null) {
                        var11.amountGenerated++;
                        var0.previous = var11;
                        if (!var11.isValid()) {
                            currentWeights.remove(var11);
                        }

                        return var12;
                    }
                }
            }
        }

        StructureBox var14 = StrongholdPieces__PlainCorridor.findSize(var1, var2, var3, var4, var5, var6);
        return var14 != null && var14.minY > 1 ? new StrongholdPieces__PlainCorridor(var7, var2, var14, var6) : null;
    }

    private static StructurePiece tryGenerateNextPiece(
        StrongholdPieces__Start var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7
    ) {
        if (var7 > 50) {
            return null;
        }

        if (Math.abs(var3 - var0.getBounds().minX) <= 112 && Math.abs(var5 - var0.getBounds().minZ) <= 112) {
            StrongholdPieces__StrongholdPiece var8 = generateNextPiece(var0, var1, var2, var3, var4, var5, var6, var7 + 1);
            if (var8 != null) {
                var1.add(var8);
                var0.children.add(var8);
            }

            return var8;
        } else {
            return null;
        }
    }
}

