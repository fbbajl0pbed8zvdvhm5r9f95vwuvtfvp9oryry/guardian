package net.minecraft.block;

import java.util.Random;
import net.minecraft.item.Item;

public class GravelBlock extends FallingBlock {
    public GravelBlock(int var1, int var2) {
        super(var1, var2);
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        if (var3 > 3) {
            var3 = 3;
        }

        return var2.nextInt(10 - var3 * 3) == 0 ? Item.FLINT.id : this.id;
    }
}

