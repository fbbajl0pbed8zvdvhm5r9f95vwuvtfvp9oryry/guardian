package net.minecraft.util;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

class class_1598 {
    double field_6263;
    double field_6264;

    class_1598() {
    }

    class_1598(double var1, double var3) {
        this.field_6263 = var1;
        this.field_6264 = var3;
    }

    double method_5560(class_1598 var1) {
        double var2 = this.field_6263 - var1.field_6263;
        double var4 = this.field_6264 - var1.field_6264;
        return Math.sqrt(var2 * var2 + var4 * var4);
    }

    void method_5557() {
        double var1 = this.method_5562();
        this.field_6263 /= var1;
        this.field_6264 /= var1;
    }

    float method_5562() {
        return MathHelper.sqrt(this.field_6263 * this.field_6263 + this.field_6264 * this.field_6264);
    }

    public void method_5564(class_1598 var1) {
        this.field_6263 = this.field_6263 - var1.field_6263;
        this.field_6264 = this.field_6264 - var1.field_6264;
    }

    public boolean method_5558(double var1, double var3, double var5, double var7) {
        boolean var9 = false;
        if (this.field_6263 < var1) {
            this.field_6263 = var1;
            var9 = true;
        } else if (this.field_6263 > var5) {
            this.field_6263 = var5;
            var9 = true;
        }

        if (this.field_6264 < var3) {
            this.field_6264 = var3;
            var9 = true;
        } else if (this.field_6264 > var7) {
            this.field_6264 = var7;
            var9 = true;
        }

        return var9;
    }

    public int method_5559(World var1) {
        int var2 = MathHelper.floor(this.field_6263);
        int var3 = MathHelper.floor(this.field_6264);

        for (int var4 = 256; var4 > 0; var4--) {
            int var5 = var1.getBlock(var2, var4, var3);
            if (var5 != 0) {
                return var4 + 1;
            }
        }

        return 257;
    }

    public boolean method_5563(World var1) {
        int var2 = MathHelper.floor(this.field_6263);
        int var3 = MathHelper.floor(this.field_6264);

        for (int var4 = 256; var4 > 0; var4--) {
            int var5 = var1.getBlock(var2, var4, var3);
            if (var5 != 0) {
                Material var6 = Block.BLOCKS[var5].material;
                return !var6.isFluid() && var6 != Material.FIRE;
            }
        }

        return false;
    }

    public void method_5561(Random var1, double var2, double var4, double var6, double var8) {
        this.field_6263 = MathHelper.nextDouble(var1, var2, var6);
        this.field_6264 = MathHelper.nextDouble(var1, var4, var8);
    }
}

