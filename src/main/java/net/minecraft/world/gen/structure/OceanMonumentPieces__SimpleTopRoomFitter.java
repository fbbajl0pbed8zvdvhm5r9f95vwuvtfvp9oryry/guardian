package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.math.Direction;

class OceanMonumentPieces__SimpleTopRoomFitter implements OceanMonumentPieces__RoomFitter {
    private OceanMonumentPieces__SimpleTopRoomFitter() {
    }

    @Override
    public boolean fits(OceanMonumentPieces__PieceDefinition var1) {
        return !var1.hasEntrance[Direction.WEST.getId()]
            && !var1.hasEntrance[Direction.EAST.getId()]
            && !var1.hasEntrance[Direction.NORTH.getId()]
            && !var1.hasEntrance[Direction.SOUTH.getId()]
            && !var1.hasEntrance[Direction.UP.getId()];
    }

    @Override
    public OceanMonumentPieces__OceanMonumentPiece create(Direction var1, OceanMonumentPieces__PieceDefinition var2, Random var3) {
        var2.claimed = true;
        return new OceanMonumentPieces__SimpleTopRoom(var1, var2, var3);
    }
}

