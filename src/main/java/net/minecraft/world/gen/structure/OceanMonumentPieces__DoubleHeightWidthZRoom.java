package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class OceanMonumentPieces__DoubleHeightWidthZRoom extends OceanMonumentPieces__OceanMonumentPiece {
    public OceanMonumentPieces__DoubleHeightWidthZRoom() {
    }

    public OceanMonumentPieces__DoubleHeightWidthZRoom(Direction var1, OceanMonumentPieces__PieceDefinition var2, Random var3) {
        super(1, var1, var2, 1, 2, 2);
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        OceanMonumentPieces__PieceDefinition var4 = this.pieceDefinition.connections[Direction.NORTH.getId()];
        OceanMonumentPieces__PieceDefinition var5 = this.pieceDefinition;
        OceanMonumentPieces__PieceDefinition var6 = var4.connections[Direction.UP.getId()];
        OceanMonumentPieces__PieceDefinition var7 = var5.connections[Direction.UP.getId()];
        if (this.pieceDefinition.index / 25 > 0) {
            this.generateFloor(var1, var3, 0, 8, var4.hasEntrance[Direction.DOWN.getId()]);
            this.generateFloor(var1, var3, 0, 0, var5.hasEntrance[Direction.DOWN.getId()]);
        }

        if (var7.connections[Direction.UP.getId()] == null) {
            this.replaceFiller(var1, var3, 1, 8, 1, 6, 8, 7, PRISMARINE, BASE_GRAY);
        }

        if (var6.connections[Direction.UP.getId()] == null) {
            this.replaceFiller(var1, var3, 1, 8, 8, 6, 8, 14, PRISMARINE, BASE_GRAY);
        }

        for (int var8 = 1; var8 <= 7; var8++) {
            Block var9 = PRISMARINE;
            int var10 = BASE_LIGHT;
            if (var8 == 2 || var8 == 6) {
                var10 = BASE_GRAY;
            }

            this.fillWithOutline(var1, var3, 0, var8, 0, 0, var8, 15, var9, var10, var9, var10, false);
            this.fillWithOutline(var1, var3, 7, var8, 0, 7, var8, 15, var9, var10, var9, var10, false);
            this.fillWithOutline(var1, var3, 1, var8, 0, 6, var8, 0, var9, var10, var9, var10, false);
            this.fillWithOutline(var1, var3, 1, var8, 15, 6, var8, 15, var9, var10, var9, var10, false);
        }

        for (int var11 = 1; var11 <= 7; var11++) {
            Block var12 = PRISMARINE;
            int var13 = BASE_BLACK;
            if (var11 == 2 || var11 == 6) {
                var12 = LAMP;
                var13 = 0;
            }

            this.fillWithOutline(var1, var3, 3, var11, 7, 4, var11, 8, var12, var13, var12, var13, false);
        }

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

        if (var7.hasEntrance[Direction.SOUTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 5, 0, 4, 6, 0, FILLER, 0, FILLER, 0, false);
        }

        if (var7.hasEntrance[Direction.EAST.getId()]) {
            this.fillWithOutline(var1, var3, 7, 5, 3, 7, 6, 4, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 5, 4, 2, 6, 4, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 6, 1, 2, 6, 3, 2, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 6, 1, 5, 6, 3, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        }

        if (var7.hasEntrance[Direction.WEST.getId()]) {
            this.fillWithOutline(var1, var3, 0, 5, 3, 0, 6, 4, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 1, 4, 2, 2, 4, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 1, 1, 2, 1, 3, 2, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 1, 1, 5, 1, 3, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        }

        if (var6.hasEntrance[Direction.NORTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 5, 15, 4, 6, 15, FILLER, 0, FILLER, 0, false);
        }

        if (var6.hasEntrance[Direction.WEST.getId()]) {
            this.fillWithOutline(var1, var3, 0, 5, 11, 0, 6, 12, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 1, 4, 10, 2, 4, 13, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 1, 1, 10, 1, 3, 10, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 1, 1, 13, 1, 3, 13, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        }

        if (var6.hasEntrance[Direction.EAST.getId()]) {
            this.fillWithOutline(var1, var3, 7, 5, 11, 7, 6, 12, FILLER, 0, FILLER, 0, false);
            this.fillWithOutline(var1, var3, 5, 4, 10, 6, 4, 13, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 6, 1, 10, 6, 3, 10, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 6, 1, 13, 6, 3, 13, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        }

        return true;
    }
}

