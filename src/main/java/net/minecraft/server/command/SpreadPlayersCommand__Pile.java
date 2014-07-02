package net.minecraft.server.command;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

class SpreadPlayersCommand__Pile {
    double x;
    double z;

    SpreadPlayersCommand__Pile() {
    }

    SpreadPlayersCommand__Pile(double var1, double var3) {
        this.x = var1;
        this.z = var3;
    }

    double distanceTo(SpreadPlayersCommand__Pile var1) {
        double var2 = this.x - var1.x;
        double var4 = this.z - var1.z;
        return Math.sqrt(var2 * var2 + var4 * var4);
    }

    void normalize() {
        double var1 = this.absolute();
        this.x /= var1;
        this.z /= var1;
    }

    float absolute() {
        return MathHelper.sqrt(this.x * this.x + this.z * this.z);
    }

    public void subtract(SpreadPlayersCommand__Pile var1) {
        this.x = this.x - var1.x;
        this.z = this.z - var1.z;
    }

    public boolean clamp(double var1, double var3, double var5, double var7) {
        boolean var9 = false;
        if (this.x < var1) {
            this.x = var1;
            var9 = true;
        } else if (this.x > var5) {
            this.x = var5;
            var9 = true;
        }

        if (this.z < var3) {
            this.z = var3;
            var9 = true;
        } else if (this.z > var7) {
            this.z = var7;
            var9 = true;
        }

        return var9;
    }

    public int getAboveHighestNonAir(World var1) {
        BlockPos var2 = new BlockPos(this.x, 256.0, this.z);

        while (var2.getY() > 0) {
            var2 = var2.down();
            if (var1.getBlockState(var2).getBlock().getMaterial() != Material.AIR) {
                return var2.getY() + 1;
            }
        }

        return 257;
    }

    public boolean isNotFireOrLiquidAtTopOfWorld(World var1) {
        BlockPos var2 = new BlockPos(this.x, 256.0, this.z);

        while (var2.getY() > 0) {
            var2 = var2.down();
            Material var3 = var1.getBlockState(var2).getBlock().getMaterial();
            if (var3 != Material.AIR) {
                return !var3.isLiquid() && var3 != Material.FIRE;
            }
        }

        return false;
    }

    public void setPileLocation(Random var1, double var2, double var4, double var6, double var8) {
        this.x = MathHelper.nextDouble(var1, var2, var6);
        this.z = MathHelper.nextDouble(var1, var4, var8);
    }
}

