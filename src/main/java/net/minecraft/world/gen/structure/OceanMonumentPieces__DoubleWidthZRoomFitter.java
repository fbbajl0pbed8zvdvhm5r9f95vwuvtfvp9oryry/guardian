package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.math.Direction;

class OceanMonumentPieces__DoubleWidthZRoomFitter implements OceanMonumentPieces__RoomFitter {
    private OceanMonumentPieces__DoubleWidthZRoomFitter() {
    }

    @Override
    public boolean fits(OceanMonumentPieces__PieceDefinition var1) {
        return var1.hasEntrance[Direction.NORTH.getId()] && !var1.connections[Direction.NORTH.getId()].claimed;
    }

    @Override
    public OceanMonumentPieces__OceanMonumentPiece create(Direction var1, OceanMonumentPieces__PieceDefinition var2, Random var3) {
        OceanMonumentPieces__PieceDefinition var4 = var2;
        if (!var2.hasEntrance[Direction.NORTH.getId()] || var2.connections[Direction.NORTH.getId()].claimed) {
            var4 = var2.connections[Direction.SOUTH.getId()];
        }

        var4.claimed = true;
        var4.connections[Direction.NORTH.getId()].claimed = true;
        return new OceanMonumentPieces__DoubleWidthZRoom(var1, var4, var3);
    }
}

