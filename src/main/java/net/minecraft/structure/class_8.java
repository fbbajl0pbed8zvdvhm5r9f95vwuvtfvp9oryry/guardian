package net.minecraft.structure;

import java.util.Random;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

abstract class class_8 extends StructurePiece {
    protected final int field_14;
    protected final int field_15;
    protected final int field_16;
    protected int field_17 = -1;

    protected class_8(Random var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        super(0);
        this.field_14 = var5;
        this.field_15 = var6;
        this.field_16 = var7;
        this.field_65 = var1.nextInt(4);
        switch (this.field_65) {
            case 0:
            case 2:
                this.boundingBox = new BlockBox(var2, var3, var4, var2 + var5 - 1, var3 + var6 - 1, var4 + var7 - 1);
                break;
            default:
                this.boundingBox = new BlockBox(var2, var3, var4, var2 + var7 - 1, var3 + var6 - 1, var4 + var5 - 1);
        }
    }

    protected boolean method_16(World var1, BlockBox var2, int var3) {
        if (this.field_17 >= 0) {
            return true;
        }

        int var4 = 0;
        int var5 = 0;

        for (int var6 = this.boundingBox.minZ; var6 <= this.boundingBox.maxZ; var6++) {
            for (int var7 = this.boundingBox.minX; var7 <= this.boundingBox.maxX; var7++) {
                if (var2.intersects(var7, 64, var6)) {
                    var4 += Math.max(var1.method_3708(var7, var6), var1.dimension.getAverageYLevel());
                    var5++;
                }
            }
        }

        if (var5 == 0) {
            return false;
        }

        this.field_17 = var4 / var5;
        this.boundingBox.move(0, this.field_17 - this.boundingBox.minY + var3, 0);
        return true;
    }
}

