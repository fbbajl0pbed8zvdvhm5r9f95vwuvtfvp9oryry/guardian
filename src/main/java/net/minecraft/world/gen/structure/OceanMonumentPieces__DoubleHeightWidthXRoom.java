package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class OceanMonumentPieces__DoubleHeightWidthXRoom extends OceanMonumentPieces__OceanMonumentPiece {
    public OceanMonumentPieces__DoubleHeightWidthXRoom() {
    }

    public OceanMonumentPieces__DoubleHeightWidthXRoom(Direction var1, OceanMonumentPieces__PieceDefinition var2, Random var3) {
        super(1, var1, var2, 2, 2, 1);
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        OceanMonumentPieces__PieceDefinition var4 = this.pieceDefinition.connections[Direction.EAST.getId()];
        OceanMonumentPieces__PieceDefinition var5 = this.pieceDefinition;
        OceanMonumentPieces__PieceDefinition var6 = var5.connections[Direction.UP.getId()];
        OceanMonumentPieces__PieceDefinition var7 = var4.connections[Direction.UP.getId()];
        if (this.pieceDefinition.index / 25 > 0) {
            this.generateFloor(var1, var3, 8, 0, var4.hasEntrance[Direction.DOWN.getId()]);
            this.generateFloor(var1, var3, 0, 0, var5.hasEntrance[Direction.DOWN.getId()]);
        }

        if (var6.connections[Direction.UP.getId()] == null) {
            this.replaceFiller(var1, var3, 1, 8, 1, 7, 8, 6, PRISMARINE, BASE_GRAY);
        }

        if (var7.connections[Direction.UP.getId()] == null) {
            this.replaceFiller(var1, var3, 8, 8, 1, 14, 8, 6, PRISMARINE, BASE_GRAY);
        }

        for (int var8 = 1; var8 <= 7; var8++) {
            Block var9 = PRISMARINE;
            int var10 = BASE_LIGHT;
            if (var8 == 2 || var8 == 6) {
                var10 = BASE_GRAY;
            }

            this.fillWithOutline(var1, var3, 0, var8, 0, 0, var8, 7, var9, var10, var9, var10, false);
            this.fillWithOutline(var1, var3, 15, var8, 0, 15, var8, 7, var9, var10, var9, var10, false);
            this.fillWithOutline(var1, var3, 1, var8, 0, 15, var8, 0, var9, var10, var9, var10, false);
            this.fillWithOutline(var1, var3, 1, var8, 7, 14, var8, 7, var9, var10, var9, var10, false);
        }

        this.fillWithOutline(var1, var3, 2, 1, 3, 2, 7, 4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 3, 1, 2, 4, 7, 2, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 3, 1, 5, 4, 7, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 13, 1, 3, 13, 7, 4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 11, 1, 2, 12, 7, 2, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 11, 1, 5, 12, 7, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 5, 1, 3, 5, 3, 4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 10, 1, 3, 10, 3, 4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 5, 7, 2, 10, 7, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 5, 5, 2, 5, 7, 2, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 10, 5, 2, 10, 7, 2, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 5, 5, 5, 5, 7, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 10, 5, 5, 10, 7, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 6, 6, 2, var3);
        this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 9, 6, 2, var3);
        this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 6, 6, 5, var3);
        this.setBlockWithMetadata(var1, PRISMARINE, BASE_LIGHT, 9, 6, 5, var3);
        this.fillWithOutline(var1, var3, 5, 4, 3, 6, 4, 4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 9, 4, 3, 10, 4, 4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.setBlockWithMetadata(var1, LAMP, 0, 5, 4, 2, var3);
        this.setBlockWithMetadata(var1, LAMP, 0, 5, 4, 5, var3);
        this.setBlockWithMetadata(var1, LAMP, 0, 10, 4, 2, var3);
        this.setBlockWithMetadata(var1, LAMP, 0, 10, 4, 5, var3);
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

        if (var6.hasEntrance[Direction.SOUTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 5, 0, 4, 6, 0, FILLER, 0, FILLER, 0, false);
        }

        if (var6.hasEntrance[Direction.NORTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 5, 7, 4, 6, 7, FILLER, 0, FILLER, 0, false);
        }

        if (var6.hasEntrance[Direction.WEST.getId()]) {
            this.fillWithOutline(var1, var3, 0, 5, 3, 0, 6, 4, FILLER, 0, FILLER, 0, false);
        }

        if (var7.hasEntrance[Direction.SOUTH.getId()]) {
            this.fillWithOutline(var1, var3, 11, 5, 0, 12, 6, 0, FILLER, 0, FILLER, 0, false);
        }

        if (var7.hasEntrance[Direction.NORTH.getId()]) {
            this.fillWithOutline(var1, var3, 11, 5, 7, 12, 6, 7, FILLER, 0, FILLER, 0, false);
        }

        if (var7.hasEntrance[Direction.EAST.getId()]) {
            this.fillWithOutline(var1, var3, 15, 5, 3, 15, 6, 4, FILLER, 0, FILLER, 0, false);
        }

        return true;
    }
}

