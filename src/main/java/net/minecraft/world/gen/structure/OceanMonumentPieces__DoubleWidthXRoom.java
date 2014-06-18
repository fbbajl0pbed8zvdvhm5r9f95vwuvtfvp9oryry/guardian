package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class OceanMonumentPieces__DoubleWidthXRoom extends OceanMonumentPieces__OceanMonumentPiece {
    public OceanMonumentPieces__DoubleWidthXRoom() {
    }

    public OceanMonumentPieces__DoubleWidthXRoom(Direction var1, OceanMonumentPieces__PieceDefinition var2, Random var3) {
        super(1, var1, var2, 2, 1, 1);
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        OceanMonumentPieces__PieceDefinition var4 = this.pieceDefinition.connections[Direction.EAST.getId()];
        OceanMonumentPieces__PieceDefinition var5 = this.pieceDefinition;
        if (this.pieceDefinition.index / 25 > 0) {
            this.generateFloor(var1, var3, 8, 0, var4.hasEntrance[Direction.DOWN.getId()]);
            this.generateFloor(var1, var3, 0, 0, var5.hasEntrance[Direction.DOWN.getId()]);
        }

        if (var5.connections[Direction.UP.getId()] == null) {
            this.replaceFiller(var1, var3, 1, 4, 1, 7, 4, 6, PRISMARINE, BASE_GRAY);
        }

        if (var4.connections[Direction.UP.getId()] == null) {
            this.replaceFiller(var1, var3, 8, 4, 1, 14, 4, 6, PRISMARINE, BASE_GRAY);
        }

        this.fillWithOutline(var1, var3, 0, 3, 0, 0, 3, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 15, 3, 0, 15, 3, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 3, 0, 15, 3, 0, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 3, 7, 14, 3, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 0, 2, 0, 0, 2, 7, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
        this.fillWithOutline(var1, var3, 15, 2, 0, 15, 2, 7, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
        this.fillWithOutline(var1, var3, 1, 2, 0, 15, 2, 0, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
        this.fillWithOutline(var1, var3, 1, 2, 7, 14, 2, 7, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
        this.fillWithOutline(var1, var3, 0, 1, 0, 0, 1, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 15, 1, 0, 15, 1, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 1, 0, 15, 1, 0, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 1, 7, 14, 1, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 5, 1, 0, 10, 1, 4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 6, 2, 0, 9, 2, 3, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
        this.fillWithOutline(var1, var3, 5, 3, 0, 10, 3, 4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.setBlockWithMetadata(var1, LAMP, 0, 6, 2, 3, var3);
        this.setBlockWithMetadata(var1, LAMP, 0, 9, 2, 3, var3);
        if (var5.hasEntrance[Direction.SOUTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 1, 0, 4, 2, 0, FILLER, 0, FILLER, 0, false);
        }

        if (var5.hasEntrance[Direction.NORTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 1, 7, 4, 2, 7, FILLER, 0, FILLER, 0, false);
        }

        if (var5.hasEntrance[Direction.WEST.getId()]) {
            this.fillWithOutline(var1, var3, 0, 1, 3, 0, 2, 4, FILLER, 0, FILLER, 0, false);
        }

        if (var4.hasEntrance[Direction.SOUTH.getId()]) {
            this.fillWithOutline(var1, var3, 11, 1, 0, 12, 2, 0, FILLER, 0, FILLER, 0, false);
        }

        if (var4.hasEntrance[Direction.NORTH.getId()]) {
            this.fillWithOutline(var1, var3, 11, 1, 7, 12, 2, 7, FILLER, 0, FILLER, 0, false);
        }

        if (var4.hasEntrance[Direction.EAST.getId()]) {
            this.fillWithOutline(var1, var3, 15, 1, 3, 15, 2, 4, FILLER, 0, FILLER, 0, false);
        }

        return true;
    }
}

