package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class OceanMonumentPieces__SimpleRoom extends OceanMonumentPieces__OceanMonumentPiece {
    private int design;

    public OceanMonumentPieces__SimpleRoom() {
    }

    public OceanMonumentPieces__SimpleRoom(Direction var1, OceanMonumentPieces__PieceDefinition var2, Random var3) {
        super(1, var1, var2, 1, 1, 1);
        this.design = var3.nextInt(3);
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.pieceDefinition.index / 25 > 0) {
            this.generateFloor(var1, var3, 0, 0, this.pieceDefinition.hasEntrance[Direction.DOWN.getId()]);
        }

        if (this.pieceDefinition.connections[Direction.UP.getId()] == null) {
            this.replaceFiller(var1, var3, 1, 4, 1, 6, 4, 6, BASE);
        }

        boolean var4 = this.design != 0
            && var2.nextBoolean()
            && !this.pieceDefinition.hasEntrance[Direction.DOWN.getId()]
            && !this.pieceDefinition.hasEntrance[Direction.UP.getId()]
            && this.pieceDefinition.countEntrances() > 1;
        if (this.design == 0) {
            this.fillWithOutline(var1, var3, 0, 1, 0, 2, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 0, 3, 0, 2, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 0, 2, 0, 0, 2, 2, BASE, BASE, false);
            this.fillWithOutline(var1, var3, 1, 2, 0, 2, 2, 0, BASE, BASE, false);
            this.setBlockState(var1, LIGHT_SOURCE, 1, 2, 1, var3);
            this.fillWithOutline(var1, var3, 5, 1, 0, 7, 1, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 5, 3, 0, 7, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 7, 2, 0, 7, 2, 2, BASE, BASE, false);
            this.fillWithOutline(var1, var3, 5, 2, 0, 6, 2, 0, BASE, BASE, false);
            this.setBlockState(var1, LIGHT_SOURCE, 6, 2, 1, var3);
            this.fillWithOutline(var1, var3, 0, 1, 5, 2, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 0, 3, 5, 2, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 0, 2, 5, 0, 2, 7, BASE, BASE, false);
            this.fillWithOutline(var1, var3, 1, 2, 7, 2, 2, 7, BASE, BASE, false);
            this.setBlockState(var1, LIGHT_SOURCE, 1, 2, 6, var3);
            this.fillWithOutline(var1, var3, 5, 1, 5, 7, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 5, 3, 5, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 7, 2, 5, 7, 2, 7, BASE, BASE, false);
            this.fillWithOutline(var1, var3, 5, 2, 7, 6, 2, 7, BASE, BASE, false);
            this.setBlockState(var1, LIGHT_SOURCE, 6, 2, 6, var3);
            if (this.pieceDefinition.hasEntrance[Direction.SOUTH.getId()]) {
                this.fillWithOutline(var1, var3, 3, 3, 0, 4, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            } else {
                this.fillWithOutline(var1, var3, 3, 3, 0, 4, 3, 1, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, 3, 2, 0, 4, 2, 0, BASE, BASE, false);
                this.fillWithOutline(var1, var3, 3, 1, 0, 4, 1, 1, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (this.pieceDefinition.hasEntrance[Direction.NORTH.getId()]) {
                this.fillWithOutline(var1, var3, 3, 3, 7, 4, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            } else {
                this.fillWithOutline(var1, var3, 3, 3, 6, 4, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, 3, 2, 7, 4, 2, 7, BASE, BASE, false);
                this.fillWithOutline(var1, var3, 3, 1, 6, 4, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (this.pieceDefinition.hasEntrance[Direction.WEST.getId()]) {
                this.fillWithOutline(var1, var3, 0, 3, 3, 0, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
            } else {
                this.fillWithOutline(var1, var3, 0, 3, 3, 1, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, 0, 2, 3, 0, 2, 4, BASE, BASE, false);
                this.fillWithOutline(var1, var3, 0, 1, 3, 1, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (this.pieceDefinition.hasEntrance[Direction.EAST.getId()]) {
                this.fillWithOutline(var1, var3, 7, 3, 3, 7, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
            } else {
                this.fillWithOutline(var1, var3, 6, 3, 3, 7, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, 7, 2, 3, 7, 2, 4, BASE, BASE, false);
                this.fillWithOutline(var1, var3, 6, 1, 3, 7, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
            }
        } else if (this.design == 1) {
            this.fillWithOutline(var1, var3, 2, 1, 2, 2, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 2, 1, 5, 2, 3, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 5, 1, 5, 5, 3, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 5, 1, 2, 5, 3, 2, BASE_LIGHT, BASE_LIGHT, false);
            this.setBlockState(var1, LIGHT_SOURCE, 2, 2, 2, var3);
            this.setBlockState(var1, LIGHT_SOURCE, 2, 2, 5, var3);
            this.setBlockState(var1, LIGHT_SOURCE, 5, 2, 5, var3);
            this.setBlockState(var1, LIGHT_SOURCE, 5, 2, 2, var3);
            this.fillWithOutline(var1, var3, 0, 1, 0, 1, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 0, 1, 1, 0, 3, 1, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 0, 1, 7, 1, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 0, 1, 6, 0, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 6, 1, 7, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 7, 1, 6, 7, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 6, 1, 0, 7, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 7, 1, 1, 7, 3, 1, BASE_LIGHT, BASE_LIGHT, false);
            this.setBlockState(var1, BASE, 1, 2, 0, var3);
            this.setBlockState(var1, BASE, 0, 2, 1, var3);
            this.setBlockState(var1, BASE, 1, 2, 7, var3);
            this.setBlockState(var1, BASE, 0, 2, 6, var3);
            this.setBlockState(var1, BASE, 6, 2, 7, var3);
            this.setBlockState(var1, BASE, 7, 2, 6, var3);
            this.setBlockState(var1, BASE, 6, 2, 0, var3);
            this.setBlockState(var1, BASE, 7, 2, 1, var3);
            if (!this.pieceDefinition.hasEntrance[Direction.SOUTH.getId()]) {
                this.fillWithOutline(var1, var3, 1, 3, 0, 6, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, 1, 2, 0, 6, 2, 0, BASE, BASE, false);
                this.fillWithOutline(var1, var3, 1, 1, 0, 6, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (!this.pieceDefinition.hasEntrance[Direction.NORTH.getId()]) {
                this.fillWithOutline(var1, var3, 1, 3, 7, 6, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, 1, 2, 7, 6, 2, 7, BASE, BASE, false);
                this.fillWithOutline(var1, var3, 1, 1, 7, 6, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (!this.pieceDefinition.hasEntrance[Direction.WEST.getId()]) {
                this.fillWithOutline(var1, var3, 0, 3, 1, 0, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, 0, 2, 1, 0, 2, 6, BASE, BASE, false);
                this.fillWithOutline(var1, var3, 0, 1, 1, 0, 1, 6, BASE_LIGHT, BASE_LIGHT, false);
            }

            if (!this.pieceDefinition.hasEntrance[Direction.EAST.getId()]) {
                this.fillWithOutline(var1, var3, 7, 3, 1, 7, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, 7, 2, 1, 7, 2, 6, BASE, BASE, false);
                this.fillWithOutline(var1, var3, 7, 1, 1, 7, 1, 6, BASE_LIGHT, BASE_LIGHT, false);
            }
        } else if (this.design == 2) {
            this.fillWithOutline(var1, var3, 0, 1, 0, 0, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 7, 1, 0, 7, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 1, 1, 0, 6, 1, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 1, 1, 7, 6, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 0, 2, 0, 0, 2, 7, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(var1, var3, 7, 2, 0, 7, 2, 7, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(var1, var3, 1, 2, 0, 6, 2, 0, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(var1, var3, 1, 2, 7, 6, 2, 7, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(var1, var3, 0, 3, 0, 0, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 7, 3, 0, 7, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 1, 3, 0, 6, 3, 0, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 1, 3, 7, 6, 3, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 0, 1, 3, 0, 2, 4, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(var1, var3, 7, 1, 3, 7, 2, 4, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(var1, var3, 3, 1, 0, 4, 2, 0, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(var1, var3, 3, 1, 7, 4, 2, 7, BASE_DARK, BASE_DARK, false);
            if (this.pieceDefinition.hasEntrance[Direction.SOUTH.getId()]) {
                this.fillWithOutline(var1, var3, 3, 1, 0, 4, 2, 0, FILLER, FILLER, false);
            }

            if (this.pieceDefinition.hasEntrance[Direction.NORTH.getId()]) {
                this.fillWithOutline(var1, var3, 3, 1, 7, 4, 2, 7, FILLER, FILLER, false);
            }

            if (this.pieceDefinition.hasEntrance[Direction.WEST.getId()]) {
                this.fillWithOutline(var1, var3, 0, 1, 3, 0, 2, 4, FILLER, FILLER, false);
            }

            if (this.pieceDefinition.hasEntrance[Direction.EAST.getId()]) {
                this.fillWithOutline(var1, var3, 7, 1, 3, 7, 2, 4, FILLER, FILLER, false);
            }
        }

        if (var4) {
            this.fillWithOutline(var1, var3, 3, 1, 3, 4, 1, 4, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 3, 2, 3, 4, 2, 4, BASE, BASE, false);
            this.fillWithOutline(var1, var3, 3, 3, 3, 4, 3, 4, BASE_LIGHT, BASE_LIGHT, false);
        }

        return true;
    }
}

