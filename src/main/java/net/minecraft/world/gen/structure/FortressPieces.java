package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.util.math.Direction;

public class FortressPieces {
    private static final FortressPieces__FortressPieceWeight[] BRIDGE_PIECE_WEIGHTS = new FortressPieces__FortressPieceWeight[]{
        new FortressPieces__FortressPieceWeight(FortressPieces__StraightBridge.class, 30, 0, true),
        new FortressPieces__FortressPieceWeight(FortressPieces__BridgeCrossing.class, 10, 4),
        new FortressPieces__FortressPieceWeight(FortressPieces__LargeCrossing.class, 10, 4),
        new FortressPieces__FortressPieceWeight(FortressPieces__BridgeStairs.class, 10, 3),
        new FortressPieces__FortressPieceWeight(FortressPieces__BlazeSpawner.class, 5, 2),
        new FortressPieces__FortressPieceWeight(FortressPieces__CastleEntrance.class, 5, 1)
    };
    private static final FortressPieces__FortressPieceWeight[] CASTLE_PIECE_WEIGHTS = new FortressPieces__FortressPieceWeight[]{
        new FortressPieces__FortressPieceWeight(FortressPieces__SmallCorridor.class, 25, 0, true),
        new FortressPieces__FortressPieceWeight(FortressPieces__SmallCorridorCrossing.class, 15, 5),
        new FortressPieces__FortressPieceWeight(FortressPieces__SmallCorridorRightTurn.class, 5, 10),
        new FortressPieces__FortressPieceWeight(FortressPieces__SmallCorridorLeftTurn.class, 5, 10),
        new FortressPieces__FortressPieceWeight(FortressPieces__StairsCorridor.class, 10, 3, true),
        new FortressPieces__FortressPieceWeight(FortressPieces__CorridorBalcony.class, 7, 2),
        new FortressPieces__FortressPieceWeight(FortressPieces__NetherwartFarm.class, 5, 2)
    };

    public static void register() {
        StructureRegistry.registerPiece(FortressPieces__BridgeCrossing.class, "NeBCr");
        StructureRegistry.registerPiece(FortressPieces__BridgeEnd.class, "NeBEF");
        StructureRegistry.registerPiece(FortressPieces__StraightBridge.class, "NeBS");
        StructureRegistry.registerPiece(FortressPieces__StairsCorridor.class, "NeCCS");
        StructureRegistry.registerPiece(FortressPieces__CorridorBalcony.class, "NeCTB");
        StructureRegistry.registerPiece(FortressPieces__CastleEntrance.class, "NeCE");
        StructureRegistry.registerPiece(FortressPieces__SmallCorridorCrossing.class, "NeSCSC");
        StructureRegistry.registerPiece(FortressPieces__SmallCorridorLeftTurn.class, "NeSCLT");
        StructureRegistry.registerPiece(FortressPieces__SmallCorridor.class, "NeSC");
        StructureRegistry.registerPiece(FortressPieces__SmallCorridorRightTurn.class, "NeSCRT");
        StructureRegistry.registerPiece(FortressPieces__NetherwartFarm.class, "NeCSR");
        StructureRegistry.registerPiece(FortressPieces__BlazeSpawner.class, "NeMT");
        StructureRegistry.registerPiece(FortressPieces__LargeCrossing.class, "NeRC");
        StructureRegistry.registerPiece(FortressPieces__BridgeStairs.class, "NeSR");
        StructureRegistry.registerPiece(FortressPieces__Start.class, "NeStart");
    }

    private static FortressPieces__FortressPiece createPiece(
        FortressPieces__FortressPieceWeight var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7
    ) {
        Class var8 = var0.type;
        FortressPieces__FortressPiece var9 = null;
        if (var8 == FortressPieces__StraightBridge.class) {
            var9 = FortressPieces__StraightBridge.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == FortressPieces__BridgeCrossing.class) {
            var9 = FortressPieces__BridgeCrossing.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == FortressPieces__LargeCrossing.class) {
            var9 = FortressPieces__LargeCrossing.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == FortressPieces__BridgeStairs.class) {
            var9 = FortressPieces__BridgeStairs.of(var1, var2, var3, var4, var5, var7, var6);
        } else if (var8 == FortressPieces__BlazeSpawner.class) {
            var9 = FortressPieces__BlazeSpawner.of(var1, var2, var3, var4, var5, var7, var6);
        } else if (var8 == FortressPieces__CastleEntrance.class) {
            var9 = FortressPieces__CastleEntrance.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == FortressPieces__SmallCorridor.class) {
            var9 = FortressPieces__SmallCorridor.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == FortressPieces__SmallCorridorRightTurn.class) {
            var9 = FortressPieces__SmallCorridorRightTurn.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == FortressPieces__SmallCorridorLeftTurn.class) {
            var9 = FortressPieces__SmallCorridorLeftTurn.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == FortressPieces__StairsCorridor.class) {
            var9 = FortressPieces__StairsCorridor.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == FortressPieces__CorridorBalcony.class) {
            var9 = FortressPieces__CorridorBalcony.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == FortressPieces__SmallCorridorCrossing.class) {
            var9 = FortressPieces__SmallCorridorCrossing.of(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == FortressPieces__NetherwartFarm.class) {
            var9 = FortressPieces__NetherwartFarm.of(var1, var2, var3, var4, var5, var6, var7);
        }

        return var9;
    }
}

