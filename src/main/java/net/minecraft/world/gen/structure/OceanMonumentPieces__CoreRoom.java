package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class OceanMonumentPieces__CoreRoom extends OceanMonumentPieces__OceanMonumentPiece {
    public OceanMonumentPieces__CoreRoom() {
    }

    public OceanMonumentPieces__CoreRoom(Direction var1, OceanMonumentPieces__PieceDefinition var2, Random var3) {
        super(1, var1, var2, 2, 2, 2);
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        this.replaceFiller(var1, var3, 1, 8, 0, 14, 8, 14, PRISMARINE, BASE_GRAY);
        byte var4 = 7;
        Block var5 = PRISMARINE;
        int var6 = BASE_LIGHT;
        this.fillWithOutline(var1, var3, 0, var4, 0, 0, var4, 15, var5, var6, var5, var6, false);
        this.fillWithOutline(var1, var3, 15, var4, 0, 15, var4, 15, var5, var6, var5, var6, false);
        this.fillWithOutline(var1, var3, 1, var4, 0, 15, var4, 0, var5, var6, var5, var6, false);
        this.fillWithOutline(var1, var3, 1, var4, 15, 14, var4, 15, var5, var6, var5, var6, false);

        for (int var8 = 1; var8 <= 6; var8++) {
            var5 = PRISMARINE;
            var6 = BASE_LIGHT;
            if (var8 == 2 || var8 == 6) {
                var6 = BASE_GRAY;
            }

            for (byte var7 = 0; var7 <= 15; var7 += 15) {
                this.fillWithOutline(var1, var3, var7, var8, 0, var7, var8, 1, var5, var6, var5, var6, false);
                this.fillWithOutline(var1, var3, var7, var8, 6, var7, var8, 9, var5, var6, var5, var6, false);
                this.fillWithOutline(var1, var3, var7, var8, 14, var7, var8, 15, var5, var6, var5, var6, false);
            }

            this.fillWithOutline(var1, var3, 1, var8, 0, 1, var8, 0, var5, var6, var5, var6, false);
            this.fillWithOutline(var1, var3, 6, var8, 0, 9, var8, 0, var5, var6, var5, var6, false);
            this.fillWithOutline(var1, var3, 14, var8, 0, 14, var8, 0, var5, var6, var5, var6, false);
            this.fillWithOutline(var1, var3, 1, var8, 15, 14, var8, 15, var5, var6, var5, var6, false);
        }

        this.fillWithOutline(var1, var3, 6, 3, 6, 9, 6, 9, PRISMARINE, BASE_BLACK, PRISMARINE, BASE_BLACK, false);
        this.fillWithOutline(var1, var3, 7, 4, 7, 8, 5, 8, Blocks.GOLD_BLOCK, 0, Blocks.GOLD_BLOCK, 0, false);

        for (byte var9 = 3; var9 <= 6; var9 += 3) {
            for (byte var11 = 6; var11 <= 9; var11 += 3) {
                this.setBlockWithMetadata(var1, LAMP, 0, var11, var9, 6, var3);
                this.setBlockWithMetadata(var1, LAMP, 0, var11, var9, 9, var3);
            }
        }

        this.fillWithOutline(var1, var3, 5, 1, 6, 5, 2, 6, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 5, 1, 9, 5, 2, 9, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 10, 1, 6, 10, 2, 6, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 10, 1, 9, 10, 2, 9, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 6, 1, 5, 6, 2, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 9, 1, 5, 9, 2, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 6, 1, 10, 6, 2, 10, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 9, 1, 10, 9, 2, 10, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 5, 2, 5, 5, 6, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 5, 2, 10, 5, 6, 10, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 10, 2, 5, 10, 6, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 10, 2, 10, 10, 6, 10, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 5, 7, 1, 5, 7, 6, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 10, 7, 1, 10, 7, 6, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 5, 7, 9, 5, 7, 14, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 10, 7, 9, 10, 7, 14, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 7, 5, 6, 7, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 7, 10, 6, 7, 10, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 9, 7, 5, 14, 7, 5, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 9, 7, 10, 14, 7, 10, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 2, 1, 2, 2, 1, 3, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 3, 1, 2, 3, 1, 2, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 13, 1, 2, 13, 1, 3, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 12, 1, 2, 12, 1, 2, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 2, 1, 12, 2, 1, 13, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 3, 1, 13, 3, 1, 13, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 13, 1, 12, 13, 1, 13, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 12, 1, 13, 12, 1, 13, PRISMARINE, BASE_LIGHT, PRISMARINE, BASE_LIGHT, false);
        return true;
    }
}

