package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class OceanMonumentPieces__DoubleHeightRoom extends OceanMonumentPieces__OceanMonumentPiece {
    public OceanMonumentPieces__DoubleHeightRoom() {
    }

    public OceanMonumentPieces__DoubleHeightRoom(Direction var1, OceanMonumentPieces__PieceDefinition var2, Random var3) {
        super(1, var1, var2, 1, 2, 1);
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.pieceDefinition.index / 25 > 0) {
            this.generateFloor(var1, var3, 0, 0, this.pieceDefinition.hasEntrance[Direction.DOWN.getId()]);
        }

        OceanMonumentPieces__PieceDefinition var4 = this.pieceDefinition.connections[Direction.UP.getId()];
        if (var4.connections[Direction.UP.getId()] == null) {
            this.replaceFiller(var1, var3, 1, 8, 1, 6, 8, 6, PRISMARINE, BASE_GRAY);
        }

        this.fillWithOutline(var1, var3, 0, 4, 0, 0, 4, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 7, 4, 0, 7, 4, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 4, 0, 6, 4, 0, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 4, 7, 6, 4, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 2, 4, 1, 2, 4, 2, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 4, 2, 1, 4, 2, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 5, 4, 1, 5, 4, 2, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 6, 4, 2, 6, 4, 2, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 2, 4, 5, 2, 4, 6, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 4, 5, 1, 4, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 5, 4, 5, 5, 4, 6, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 6, 4, 5, 6, 4, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        OceanMonumentPieces__PieceDefinition var5 = this.pieceDefinition;

        for (byte var6 = 1; var6 <= 5; var6 += 4) {
            byte var7 = 0;
            if (var5.hasEntrance[Direction.SOUTH.getId()]) {
                this.fillWithOutline(var1, var3, 2, var6, var7, 2, var6 + 2, var7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, 5, var6, var7, 5, var6 + 2, var7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, 3, var6 + 2, var7, 4, var6 + 2, var7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            } else {
                this.fillWithOutline(var1, var3, 0, var6, var7, 7, var6 + 2, var7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, 0, var6 + 1, var7, 7, var6 + 1, var7, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            }

            var7 = 7;
            if (var5.hasEntrance[Direction.NORTH.getId()]) {
                this.fillWithOutline(var1, var3, 2, var6, var7, 2, var6 + 2, var7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, 5, var6, var7, 5, var6 + 2, var7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, 3, var6 + 2, var7, 4, var6 + 2, var7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            } else {
                this.fillWithOutline(var1, var3, 0, var6, var7, 7, var6 + 2, var7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, 0, var6 + 1, var7, 7, var6 + 1, var7, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            }

            byte var8 = 0;
            if (var5.hasEntrance[Direction.WEST.getId()]) {
                this.fillWithOutline(var1, var3, var8, var6, 2, var8, var6 + 2, 2, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, var8, var6, 5, var8, var6 + 2, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, var8, var6 + 2, 3, var8, var6 + 2, 4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            } else {
                this.fillWithOutline(var1, var3, var8, var6, 0, var8, var6 + 2, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, var8, var6 + 1, 0, var8, var6 + 1, 7, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            }

            var8 = 7;
            if (var5.hasEntrance[Direction.EAST.getId()]) {
                this.fillWithOutline(var1, var3, var8, var6, 2, var8, var6 + 2, 2, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, var8, var6, 5, var8, var6 + 2, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, var8, var6 + 2, 3, var8, var6 + 2, 4, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
            } else {
                this.fillWithOutline(var1, var3, var8, var6, 0, var8, var6 + 2, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, var8, var6 + 1, 0, var8, var6 + 1, 7, PRISMARINE, BASE_GRAY, PRISMARINE, BASE_GRAY, false);
            }

            var5 = var4;
        }

        return true;
    }
}

