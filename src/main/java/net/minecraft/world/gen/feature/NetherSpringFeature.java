package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class NetherSpringFeature extends Feature {
    private Block block;
    private boolean denySurfaceSpawn;

    public NetherSpringFeature(Block var1, boolean var2) {
        this.block = var1;
        this.denySurfaceSpawn = var2;
    }

    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        if (var1.getBlock(var3, var4 + 1, var5) != Blocks.NETHERRACK) {
            return false;
        }

        if (var1.getBlock(var3, var4, var5).getMaterial() != Material.AIR && var1.getBlock(var3, var4, var5) != Blocks.NETHERRACK) {
            return false;
        }

        int var6 = 0;
        if (var1.getBlock(var3 - 1, var4, var5) == Blocks.NETHERRACK) {
            var6++;
        }

        if (var1.getBlock(var3 + 1, var4, var5) == Blocks.NETHERRACK) {
            var6++;
        }

        if (var1.getBlock(var3, var4, var5 - 1) == Blocks.NETHERRACK) {
            var6++;
        }

        if (var1.getBlock(var3, var4, var5 + 1) == Blocks.NETHERRACK) {
            var6++;
        }

        if (var1.getBlock(var3, var4 - 1, var5) == Blocks.NETHERRACK) {
            var6++;
        }

        int var7 = 0;
        if (var1.isAir(var3 - 1, var4, var5)) {
            var7++;
        }

        if (var1.isAir(var3 + 1, var4, var5)) {
            var7++;
        }

        if (var1.isAir(var3, var4, var5 - 1)) {
            var7++;
        }

        if (var1.isAir(var3, var4, var5 + 1)) {
            var7++;
        }

        if (var1.isAir(var3, var4 - 1, var5)) {
            var7++;
        }

        if (!this.denySurfaceSpawn && var6 == 4 && var7 == 1 || var6 == 5) {
            var1.setBlock(var3, var4, var5, this.block, 0, 2);
            var1.immediateUpdates = true;
            this.block.onTick(var1, var3, var4, var5, var2);
            var1.immediateUpdates = false;
        }

        return true;
    }
}

