package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.math.Direction;

class OceanMonumentPieces__SimpleRoomFitter implements OceanMonumentPieces__RoomFitter {
    private OceanMonumentPieces__SimpleRoomFitter() {
    }

    @Override
    public boolean fits(OceanMonumentPieces__PieceDefinition var1) {
        return true;
    }

    @Override
    public OceanMonumentPieces__OceanMonumentPiece create(Direction var1, OceanMonumentPieces__PieceDefinition var2, Random var3) {
        var2.claimed = true;
        return new OceanMonumentPieces__SimpleRoom(var1, var2, var3);
    }
}

