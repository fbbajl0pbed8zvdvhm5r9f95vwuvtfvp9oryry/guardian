package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public class GravelBlock extends FallingBlock {
    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        if (var3 > 3) {
            var3 = 3;
        }

        return var2.nextInt(10 - var3 * 3) == 0 ? Items.FLINT : Item.fromBlock(this);
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        return MaterialColor.STONE;
    }
}

