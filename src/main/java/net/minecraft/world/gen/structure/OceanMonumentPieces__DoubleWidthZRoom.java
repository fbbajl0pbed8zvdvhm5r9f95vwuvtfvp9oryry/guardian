package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class OceanMonumentPieces__DoubleWidthZRoom extends OceanMonumentPieces__OceanMonumentPiece {
    public OceanMonumentPieces__DoubleWidthZRoom() {
    }

    public OceanMonumentPieces__DoubleWidthZRoom(Direction var1, OceanMonumentPieces__PieceDefinition var2, Random var3) {
        super(1, var1, var2, 1, 1, 2);
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        OceanMonumentPieces__PieceDefinition var4 = this.pieceDefinition.connections[Direction.NORTH.getId()];
        OceanMonumentPieces__PieceDefinition var5 = this.pieceDefinition;
        if (this.pieceDefinition.index / 25 > 0) {
            this.generateFloor(var1, var3, 0, 8, var4.hasEntrance[Direction.DOWN.getId()]);
            this.generateFloor(var1, var3, 0, 0, var5.hasEntrance[Direction.DOWN.getId()]);
        }

        if (var5.connections[Direction.UP.getId()] == null) {
            this.replaceFiller(var1, var3, 1, 4, 1, 6, 4, 7, PRISMARINE, BASE_GRAY);
        }

        if (var4.connections[Direction.UP.getId()] == null) {
            this.replaceFiller(var1, var3, 1, 4, 8, 6, 4, 14, PRISMARINE, BASE_GRAY);
        }

        this.fillWithOutline(var1, var3, 0, 3, 0, 0, 3, 15, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 7, 3, 0, 7, 3, 15, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 3, 0, 7, 3, 0, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 3, 15, 6, 3, 15, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 0, 2, 0, 0, 2, 15, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
        this.fillWithOutline(var1, var3, 7, 2, 0, 7, 2, 15, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
        this.fillWithOutline(var1, var3, 1, 2, 0, 7, 2, 0, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
        this.fillWithOutline(var1, var3, 1, 2, 15, 6, 2, 15, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
        this.fillWithOutline(var1, var3, 0, 1, 0, 0, 1, 15, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 7, 1, 0, 7, 1, 15, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 1, 0, 7, 1, 0, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 1, 15, 6, 1, 15, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 1, 1, 1, 1, 2, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 6, 1, 1, 6, 1, 2, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 3, 1, 1, 3, 2, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 6, 3, 1, 6, 3, 2, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 1, 13, 1, 1, 14, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 6, 1, 13, 6, 1, 14, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 3, 13, 1, 3, 14, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 6, 3, 13, 6, 3, 14, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 2, 1, 6, 2, 3, 6, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 5, 1, 6, 5, 3, 6, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 2, 1, 9, 2, 3, 9, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 5, 1, 9, 5, 3, 9, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 3, 2, 6, 4, 2, 6, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 3, 2, 9, 4, 2, 9, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 2, 2, 7, 2, 2, 8, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 5, 2, 7, 5, 2, 8, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.setBlockWithMetadata(var1, LAMP, 0, 2, 2, 5, var3);
        this.setBlockWithMetadata(var1, LAMP, 0, 5, 2, 5, var3);
        this.setBlockWithMetadata(var1, LAMP, 0, 2, 2, 10, var3);
        this.setBlockWithMetadata(var1, LAMP, 0, 5, 2, 10, var3);
        this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 2, 3, 5, var3);
        this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 5, 3, 5, var3);
        this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 2, 3, 10, var3);
        this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 5, 3, 10, var3);
        if (var5.hasEntrance[Direction.SOUTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 1, 0, 4, 2, 0, FILLER, 0, FILLER, 0, false);
        }

        if (var5.hasEntrance[Direction.EAST.getId()]) {
            this.fillWithOutline(var1, var3, 7, 1, 3, 7, 2, 4, FILLER, 0, FILLER, 0, false);
        }

        if (var5.hasEntrance[Direction.WEST.getId()]) {
            this.fillWithOutline(var1, var3, 0, 1, 3, 0, 2, 4, FILLER, 0, FILLER, 0, false);
        }

        if (var4.hasEntrance[Direction.NORTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 1, 15, 4, 2, 15, FILLER, 0, FILLER, 0, false);
        }

        if (var4.hasEntrance[Direction.WEST.getId()]) {
            this.fillWithOutline(var1, var3, 0, 1, 11, 0, 2, 12, FILLER, 0, FILLER, 0, false);
        }

        if (var4.hasEntrance[Direction.EAST.getId()]) {
            this.fillWithOutline(var1, var3, 7, 1, 11, 7, 2, 12, FILLER, 0, FILLER, 0, false);
        }

        return true;
    }
}

