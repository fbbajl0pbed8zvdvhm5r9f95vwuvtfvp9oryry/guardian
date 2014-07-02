package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class OceanMonumentPieces__WingRoom extends OceanMonumentPieces__OceanMonumentPiece {
    private int design;

    public OceanMonumentPieces__WingRoom() {
    }

    public OceanMonumentPieces__WingRoom(Direction var1, StructureBox var2, int var3) {
        super(var1, var2);
        this.design = var3 & 1;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.design == 0) {
            for (int var4 = 0; var4 < 4; var4++) {
                this.fillWithOutline(var1, var3, 10 - var4, 3 - var4, 20 - var4, 12 + var4, 3 - var4, 20, BASE_LIGHT, BASE_LIGHT, false);
            }

            this.fillWithOutline(var1, var3, 7, 0, 6, 15, 0, 16, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 6, 0, 6, 6, 3, 20, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 16, 0, 6, 16, 3, 20, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 7, 1, 7, 7, 1, 20, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 15, 1, 7, 15, 1, 20, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 7, 1, 6, 9, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 13, 1, 6, 15, 3, 6, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 8, 1, 7, 9, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 13, 1, 7, 14, 1, 7, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 9, 0, 5, 13, 0, 5, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 10, 0, 7, 12, 0, 7, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(var1, var3, 8, 0, 10, 8, 0, 12, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(var1, var3, 14, 0, 10, 14, 0, 12, BASE_DARK, BASE_DARK, false);

            for (byte var8 = 18; var8 >= 7; var8 -= 3) {
                this.setBlockState(var1, LIGHT_SOURCE, 6, 3, var8, var3);
                this.setBlockState(var1, LIGHT_SOURCE, 16, 3, var8, var3);
            }

            this.setBlockState(var1, LIGHT_SOURCE, 10, 0, 10, var3);
            this.setBlockState(var1, LIGHT_SOURCE, 12, 0, 10, var3);
            this.setBlockState(var1, LIGHT_SOURCE, 10, 0, 12, var3);
            this.setBlockState(var1, LIGHT_SOURCE, 12, 0, 12, var3);
            this.setBlockState(var1, LIGHT_SOURCE, 8, 3, 6, var3);
            this.setBlockState(var1, LIGHT_SOURCE, 14, 3, 6, var3);
            this.setBlockState(var1, BASE_LIGHT, 4, 2, 4, var3);
            this.setBlockState(var1, LIGHT_SOURCE, 4, 1, 4, var3);
            this.setBlockState(var1, BASE_LIGHT, 4, 0, 4, var3);
            this.setBlockState(var1, BASE_LIGHT, 18, 2, 4, var3);
            this.setBlockState(var1, LIGHT_SOURCE, 18, 1, 4, var3);
            this.setBlockState(var1, BASE_LIGHT, 18, 0, 4, var3);
            this.setBlockState(var1, BASE_LIGHT, 4, 2, 18, var3);
            this.setBlockState(var1, LIGHT_SOURCE, 4, 1, 18, var3);
            this.setBlockState(var1, BASE_LIGHT, 4, 0, 18, var3);
            this.setBlockState(var1, BASE_LIGHT, 18, 2, 18, var3);
            this.setBlockState(var1, LIGHT_SOURCE, 18, 1, 18, var3);
            this.setBlockState(var1, BASE_LIGHT, 18, 0, 18, var3);
            this.setBlockState(var1, BASE_LIGHT, 9, 7, 20, var3);
            this.setBlockState(var1, BASE_LIGHT, 13, 7, 20, var3);
            this.fillWithOutline(var1, var3, 6, 0, 21, 7, 4, 21, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 15, 0, 21, 16, 4, 21, BASE_LIGHT, BASE_LIGHT, false);
            this.spawnElderGuardian(var1, var3, 11, 2, 16);
        } else if (this.design == 1) {
            this.fillWithOutline(var1, var3, 9, 3, 18, 13, 3, 20, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 9, 0, 18, 9, 2, 18, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var3, 13, 0, 18, 13, 2, 18, BASE_LIGHT, BASE_LIGHT, false);
            byte var9 = 9;
            byte var5 = 20;
            byte var6 = 5;

            for (int var7 = 0; var7 < 2; var7++) {
                this.setBlockState(var1, BASE_LIGHT, var9, var6 + 1, var5, var3);
                this.setBlockState(var1, LIGHT_SOURCE, var9, var6, var5, var3);
                this.setBlockState(var1, BASE_LIGHT, var9, var6 - 1, var5, var3);
                var9 = 13;
            }

            this.fillWithOutline(var1, var3, 7, 3, 7, 15, 3, 14, BASE_LIGHT, BASE_LIGHT, false);
            var9 = 10;

            for (int var12 = 0; var12 < 2; var12++) {
                this.fillWithOutline(var1, var3, var9, 0, 10, var9, 6, 10, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, var9, 0, 12, var9, 6, 12, BASE_LIGHT, BASE_LIGHT, false);
                this.setBlockState(var1, LIGHT_SOURCE, var9, 0, 10, var3);
                this.setBlockState(var1, LIGHT_SOURCE, var9, 0, 12, var3);
                this.setBlockState(var1, LIGHT_SOURCE, var9, 4, 10, var3);
                this.setBlockState(var1, LIGHT_SOURCE, var9, 4, 12, var3);
                var9 = 12;
            }

            var9 = 8;

            for (int var13 = 0; var13 < 2; var13++) {
                this.fillWithOutline(var1, var3, var9, 0, 7, var9, 2, 7, BASE_LIGHT, BASE_LIGHT, false);
                this.fillWithOutline(var1, var3, var9, 0, 14, var9, 2, 14, BASE_LIGHT, BASE_LIGHT, false);
                var9 = 14;
            }

            this.fillWithOutline(var1, var3, 8, 3, 8, 8, 3, 13, BASE_DARK, BASE_DARK, false);
            this.fillWithOutline(var1, var3, 14, 3, 8, 14, 3, 13, BASE_DARK, BASE_DARK, false);
            this.spawnElderGuardian(var1, var3, 11, 5, 13);
        }

        return true;
    }
}

