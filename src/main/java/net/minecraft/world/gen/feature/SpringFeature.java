package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class SpringFeature extends Feature {
    private int field_4897;

    public SpringFeature(int var1) {
        this.field_4897 = var1;
    }

    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        if (var1.getBlock(var3, var4 + 1, var5) != Block.STONE_BLOCK.id) {
            return false;
        }

        if (var1.getBlock(var3, var4 - 1, var5) != Block.STONE_BLOCK.id) {
            return false;
        }

        if (var1.getBlock(var3, var4, var5) != 0 && var1.getBlock(var3, var4, var5) != Block.STONE_BLOCK.id) {
            return false;
        }

        int var6 = 0;
        if (var1.getBlock(var3 - 1, var4, var5) == Block.STONE_BLOCK.id) {
            var6++;
        }

        if (var1.getBlock(var3 + 1, var4, var5) == Block.STONE_BLOCK.id) {
            var6++;
        }

        if (var1.getBlock(var3, var4, var5 - 1) == Block.STONE_BLOCK.id) {
            var6++;
        }

        if (var1.getBlock(var3, var4, var5 + 1) == Block.STONE_BLOCK.id) {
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

        if (var6 == 3 && var7 == 1) {
            var1.method_4721(var3, var4, var5, this.field_4897, 0, 2);
            var1.immediateUpdates = true;
            Block.BLOCKS[this.field_4897].onTick(var1, var3, var4, var5, var2);
            var1.immediateUpdates = false;
        }

        return true;
    }
}

