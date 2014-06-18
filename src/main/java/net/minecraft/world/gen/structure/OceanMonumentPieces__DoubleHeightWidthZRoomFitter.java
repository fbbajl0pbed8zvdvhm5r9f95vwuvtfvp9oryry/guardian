package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.math.Direction;

class OceanMonumentPieces__DoubleHeightWidthZRoomFitter implements OceanMonumentPieces__RoomFitter {
    private OceanMonumentPieces__DoubleHeightWidthZRoomFitter() {
    }

    @Override
    public boolean fits(OceanMonumentPieces__PieceDefinition var1) {
        if (var1.hasEntrance[Direction.NORTH.getId()]
            && !var1.connections[Direction.NORTH.getId()].claimed
            && var1.hasEntrance[Direction.UP.getId()]
            && !var1.connections[Direction.UP.getId()].claimed) {
            OceanMonumentPieces__PieceDefinition var2 = var1.connections[Direction.NORTH.getId()];
            return var2.hasEntrance[Direction.UP.getId()] && !var2.connections[Direction.UP.getId()].claimed;
        } else {
            return false;
        }
    }

    @Override
    public OceanMonumentPieces__OceanMonumentPiece create(Direction var1, OceanMonumentPieces__PieceDefinition var2, Random var3) {
        var2.claimed = true;
        var2.connections[Direction.NORTH.getId()].claimed = true;
        var2.connections[Direction.UP.getId()].claimed = true;
        var2.connections[Direction.NORTH.getId()].connections[Direction.UP.getId()].claimed = true;
        return new OceanMonumentPieces__DoubleHeightWidthZRoom(var1, var2, var3);
    }
}

