package net.minecraft.util;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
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
        BlockPos var2 = new BlockPos(this.field_6263, 256.0, this.field_6264);

        while (var2.getY() > 0) {
            var2 = var2.down();
            if (var1.getBlockState(var2).getBlock().getMaterial() != Material.AIR) {
                return var2.getY() + 1;
            }
        }

        return 257;
    }

    public boolean method_5563(World var1) {
        BlockPos var2 = new BlockPos(this.field_6263, 256.0, this.field_6264);

        while (var2.getY() > 0) {
            var2 = var2.down();
            Material var3 = var1.getBlockState(var2).getBlock().getMaterial();
            if (var3 != Material.AIR) {
                return !var3.isFluid() && var3 != Material.FIRE;
            }
        }

        return false;
    }

    public void method_5561(Random var1, double var2, double var4, double var6, double var8) {
        this.field_6263 = MathHelper.nextDouble(var1, var2, var6);
        this.field_6264 = MathHelper.nextDouble(var1, var4, var8);
    }
}

