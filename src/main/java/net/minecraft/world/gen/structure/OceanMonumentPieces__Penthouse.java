package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class OceanMonumentPieces__Penthouse extends OceanMonumentPieces__OceanMonumentPiece {
    public OceanMonumentPieces__Penthouse() {
    }

    public OceanMonumentPieces__Penthouse(Direction var1, StructureBox var2) {
        super(var1, var2);
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        this.fillWithOutline(var1, var3, 2, -1, 2, 11, -1, 11, BASE_LIGHT, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 0, -1, 0, 1, -1, 11, BASE, BASE, false);
        this.fillWithOutline(var1, var3, 12, -1, 0, 13, -1, 11, BASE, BASE, false);
        this.fillWithOutline(var1, var3, 2, -1, 0, 11, -1, 1, BASE, BASE, false);
        this.fillWithOutline(var1, var3, 2, -1, 12, 11, -1, 13, BASE, BASE, false);
        this.fillWithOutline(var1, var3, 0, 0, 0, 0, 0, 13, BASE_LIGHT, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 13, 0, 0, 13, 0, 13, BASE_LIGHT, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 0, 0, 12, 0, 0, BASE_LIGHT, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 1, 0, 13, 12, 0, 13, BASE_LIGHT, BASE_LIGHT, false);

        for (byte var4 = 2; var4 <= 11; var4 += 3) {
            this.setBlockState(var1, LIGHT_SOURCE, 0, 0, var4, var3);
            this.setBlockState(var1, LIGHT_SOURCE, 13, 0, var4, var3);
            this.setBlockState(var1, LIGHT_SOURCE, var4, 0, 0, var3);
        }

        this.fillWithOutline(var1, var3, 2, 0, 3, 4, 0, 9, BASE_LIGHT, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 9, 0, 3, 11, 0, 9, BASE_LIGHT, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 4, 0, 9, 9, 0, 11, BASE_LIGHT, BASE_LIGHT, false);
        this.setBlockState(var1, BASE_LIGHT, 5, 0, 8, var3);
        this.setBlockState(var1, BASE_LIGHT, 8, 0, 8, var3);
        this.setBlockState(var1, BASE_LIGHT, 10, 0, 10, var3);
        this.setBlockState(var1, BASE_LIGHT, 3, 0, 10, var3);
        this.fillWithOutline(var1, var3, 3, 0, 3, 3, 0, 7, BASE_DARK, BASE_DARK, false);
        this.fillWithOutline(var1, var3, 10, 0, 3, 10, 0, 7, BASE_DARK, BASE_DARK, false);
        this.fillWithOutline(var1, var3, 6, 0, 10, 7, 0, 10, BASE_DARK, BASE_DARK, false);
        byte var7 = 3;

        for (int var5 = 0; var5 < 2; var5++) {
            for (byte var6 = 2; var6 <= 8; var6 += 3) {
                this.fillWithOutline(var1, var3, var7, 0, var6, var7, 2, var6, BASE_LIGHT, BASE_LIGHT, false);
            }

            var7 = 10;
        }

        this.fillWithOutline(var1, var3, 5, 0, 10, 5, 2, 10, BASE_LIGHT, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 8, 0, 10, 8, 2, 10, BASE_LIGHT, BASE_LIGHT, false);
        this.fillWithOutline(var1, var3, 6, -1, 7, 7, -1, 8, BASE_DARK, BASE_DARK, false);
        this.fillWithOutline(var1, var3, 6, -1, 3, 7, -1, 4, FILLER, FILLER, false);
        this.spawnElderGuardian(var1, var3, 6, 1, 6);
        return true;
    }
}

