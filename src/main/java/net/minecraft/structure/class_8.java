package net.minecraft.structure;

import java.util.Random;
import net.minecraft.class_2553;
import net.minecraft.class_2560;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

abstract class class_8 extends StructurePiece {
    protected int field_14;
    protected int field_15;
    protected int field_16;
    protected int field_17 = -1;

    public class_8() {
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected class_8(Random var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        super(0);
        this.field_14 = var5;
        this.field_15 = var6;
        this.field_16 = var7;
        this.facing = class_2560.HORIZONTAL.method_10551(var1);
        switch (this.facing) {
            case NORTH:
            case SOUTH:
                this.boundingBox = new BlockBox(var2, var3, var4, var2 + var5 - 1, var3 + var6 - 1, var4 + var7 - 1);
                break;
            default:
                this.boundingBox = new BlockBox(var2, var3, var4, var2 + var7 - 1, var3 + var6 - 1, var4 + var5 - 1);
        }
    }

    @Override
    protected void serialize(NbtCompound var1) {
        var1.putInt("Width", this.field_14);
        var1.putInt("Height", this.field_15);
        var1.putInt("Depth", this.field_16);
        var1.putInt("HPos", this.field_17);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        this.field_14 = var1.getInt("Width");
        this.field_15 = var1.getInt("Height");
        this.field_16 = var1.getInt("Depth");
        this.field_17 = var1.getInt("HPos");
    }

    protected boolean method_16(World var1, BlockBox var2, int var3) {
        if (this.field_17 >= 0) {
            return true;
        }

        int var4 = 0;
        int var5 = 0;
        class_2553 var6 = new class_2553();

        for (int var7 = this.boundingBox.minZ; var7 <= this.boundingBox.maxZ; var7++) {
            for (int var8 = this.boundingBox.minX; var8 <= this.boundingBox.maxX; var8++) {
                var6.method_10512(var8, 64, var7);
                if (var2.contains(var6)) {
                    var4 += Math.max(var1.getTopPosition(var6).getY(), var1.dimension.getAverageYLevel());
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

