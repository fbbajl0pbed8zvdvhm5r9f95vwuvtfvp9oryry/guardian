package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.math.Direction;

interface OceanMonumentPieces__RoomFitter {
    boolean fits(OceanMonumentPieces__PieceDefinition oceanMonumentPieces__PieceDefinition);

    OceanMonumentPieces__OceanMonumentPiece create(
        Direction direction, OceanMonumentPieces__PieceDefinition oceanMonumentPieces__PieceDefinition, Random random
    );
}

