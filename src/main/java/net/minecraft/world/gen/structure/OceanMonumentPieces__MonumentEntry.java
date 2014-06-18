package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class OceanMonumentPieces__MonumentEntry extends OceanMonumentPieces__OceanMonumentPiece {
    public OceanMonumentPieces__MonumentEntry() {
    }

    public OceanMonumentPieces__MonumentEntry(Direction var1, OceanMonumentPieces__PieceDefinition var2) {
        super(1, var1, var2, 1, 1, 1);
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        this.fillWithOutline(var1, var3, 0, 3, 0, 2, 3, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 5, 3, 0, 7, 3, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 0, 2, 0, 1, 2, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 6, 2, 0, 7, 2, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 0, 1, 0, 0, 1, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 7, 1, 0, 7, 1, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 0, 1, 7, 7, 3, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 1, 0, 2, 3, 0, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 5, 1, 0, 6, 3, 0, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        if (this.pieceDefinition.hasEntrance[Direction.NORTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 1, 7, 4, 2, 7, FILLER, 0, FILLER, 0, false);
        }

        if (this.pieceDefinition.hasEntrance[Direction.WEST.getId()]) {
            this.fillWithOutline(var1, var3, 0, 1, 3, 1, 2, 4, FILLER, 0, FILLER, 0, false);
        }

        if (this.pieceDefinition.hasEntrance[Direction.EAST.getId()]) {
            this.fillWithOutline(var1, var3, 6, 1, 3, 7, 2, 4, FILLER, 0, FILLER, 0, false);
        }

        return true;
    }
}

