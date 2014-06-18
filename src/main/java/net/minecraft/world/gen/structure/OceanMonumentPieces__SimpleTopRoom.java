package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class OceanMonumentPieces__SimpleTopRoom extends OceanMonumentPieces__OceanMonumentPiece {
    public OceanMonumentPieces__SimpleTopRoom() {
    }

    public OceanMonumentPieces__SimpleTopRoom(Direction var1, OceanMonumentPieces__PieceDefinition var2, Random var3) {
        super(1, var1, var2, 1, 1, 1);
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.pieceDefinition.index / 25 > 0) {
            this.generateFloor(var1, var3, 0, 0, this.pieceDefinition.hasEntrance[Direction.DOWN.getId()]);
        }

        if (this.pieceDefinition.connections[Direction.UP.getId()] == null) {
            this.replaceFiller(var1, var3, 1, 4, 1, 6, 4, 6, PRISMARINE, BASE_GRAY);
        }

        for (int var4 = 1; var4 <= 6; var4++) {
            for (int var5 = 1; var5 <= 6; var5++) {
                if (var2.nextInt(3) != 0) {
                    int var6 = 2 + (var2.nextInt(4) == 0 ? 0 : 1);
                    this.fillWithOutline(var1, var3, var4, var6, var5, var4, 3, var5, Blocks.SPONGE, 1, Blocks.SPONGE, 1, false);
                }
            }
        }

        this.fillWithOutline(var1, var3, 0, 1, 0, 0, 1, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 7, 1, 0, 7, 1, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 1, 0, 6, 1, 0, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 1, 7, 6, 1, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 0, 2, 0, 0, 2, 7, PRISMARINE, BASE_BLACK, PRISMARINE, BASE_BLACK, false);
        this.fillWithOutline(var1, var3, 7, 2, 0, 7, 2, 7, PRISMARINE, BASE_BLACK, PRISMARINE, BASE_BLACK, false);
        this.fillWithOutline(var1, var3, 1, 2, 0, 6, 2, 0, PRISMARINE, BASE_BLACK, PRISMARINE, BASE_BLACK, false);
        this.fillWithOutline(var1, var3, 1, 2, 7, 6, 2, 7, PRISMARINE, BASE_BLACK, PRISMARINE, BASE_BLACK, false);
        this.fillWithOutline(var1, var3, 0, 3, 0, 0, 3, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 7, 3, 0, 7, 3, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 3, 0, 6, 3, 0, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 3, 7, 6, 3, 7, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 0, 1, 3, 0, 2, 4, PRISMARINE, BASE_BLACK, PRISMARINE, BASE_BLACK, false);
        this.fillWithOutline(var1, var3, 7, 1, 3, 7, 2, 4, PRISMARINE, BASE_BLACK, PRISMARINE, BASE_BLACK, false);
        this.fillWithOutline(var1, var3, 3, 1, 0, 4, 2, 0, PRISMARINE, BASE_BLACK, PRISMARINE, BASE_BLACK, false);
        this.fillWithOutline(var1, var3, 3, 1, 7, 4, 2, 7, PRISMARINE, BASE_BLACK, PRISMARINE, BASE_BLACK, false);
        if (this.pieceDefinition.hasEntrance[Direction.SOUTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 1, 0, 4, 2, 0, FILLER, 0, FILLER, 0, false);
        }

        return true;
    }
}

