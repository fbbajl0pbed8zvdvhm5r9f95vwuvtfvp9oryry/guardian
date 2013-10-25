package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class FlowerPatchFeature extends Feature {
    private Block field_7524;
    private int field_7525;

    public FlowerPatchFeature(Block var1) {
        this.field_7524 = var1;
    }

    public void method_6551(Block var1, int var2) {
        this.field_7524 = var1;
        this.field_7525 = var2;
    }

    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        for (int var6 = 0; var6 < 64; var6++) {
            int var7 = var3 + var2.nextInt(8) - var2.nextInt(8);
            int var8 = var4 + var2.nextInt(4) - var2.nextInt(4);
            int var9 = var5 + var2.nextInt(8) - var2.nextInt(8);
            if (var1.isAir(var7, var8, var9) && (!var1.dimension.hasNoSkylight || var8 < 255) && this.field_7524.canStayPlaced(var1, var7, var8, var9)) {
                var1.setBlock(var7, var8, var9, this.field_7524, this.field_7525, 2);
            }
        }

        return true;
    }
}

