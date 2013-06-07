package net.minecraft.server.command;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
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
        int var2 = MathHelper.floor(this.x);
        int var3 = MathHelper.floor(this.z);

        for (int var4 = 256; var4 > 0; var4--) {
            int var5 = var1.getBlock(var2, var4, var3);
            if (var5 != 0) {
                return var4 + 1;
            }
        }

        return 257;
    }

    public boolean isNotFireOrLiquidAtTopOfWorld(World var1) {
        int var2 = MathHelper.floor(this.x);
        int var3 = MathHelper.floor(this.z);

        for (int var4 = 256; var4 > 0; var4--) {
            int var5 = var1.getBlock(var2, var4, var3);
            if (var5 != 0) {
                Material var6 = Block.BY_ID[var5].material;
                return !var6.isLiquid() && var6 != Material.FIRE;
            }
        }

        return false;
    }

    public void setPileLocation(Random var1, double var2, double var4, double var6, double var8) {
        this.x = MathHelper.nextDouble(var1, var2, var6);
        this.z = MathHelper.nextDouble(var1, var4, var8);
    }
}

