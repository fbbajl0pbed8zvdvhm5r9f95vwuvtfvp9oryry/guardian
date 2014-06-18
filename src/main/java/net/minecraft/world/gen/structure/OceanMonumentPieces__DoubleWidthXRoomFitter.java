package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.math.Direction;

class OceanMonumentPieces__DoubleWidthXRoomFitter implements OceanMonumentPieces__RoomFitter {
    private OceanMonumentPieces__DoubleWidthXRoomFitter() {
    }

    @Override
    public boolean fits(OceanMonumentPieces__PieceDefinition var1) {
        return var1.hasEntrance[Direction.EAST.getId()] && !var1.connections[Direction.EAST.getId()].claimed;
    }

    @Override
    public OceanMonumentPieces__OceanMonumentPiece create(Direction var1, OceanMonumentPieces__PieceDefinition var2, Random var3) {
        OceanMonumentPieces__PieceDefinition var4 = var2;
        var4.claimed = true;
        var4.connections[Direction.EAST.getId()].claimed = true;
        return new OceanMonumentPieces__DoubleWidthXRoom(var1, var4, var3);
    }
}

