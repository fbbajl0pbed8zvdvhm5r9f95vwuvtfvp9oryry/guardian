package net.minecraft.block;

import java.util.Random;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public class GravelBlock extends FallingBlock {
    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        if (var3 > 3) {
            var3 = 3;
        }

        return var2.nextInt(10 - var3 * 3) == 0 ? Items.FLINT : Item.byBlock(this);
    }

    @Override
    public int getRenderType() {
        return 43;
    }
}

