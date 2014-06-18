package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public class MelonBlock extends Block {
    protected MelonBlock() {
        super(Material.PUMPKIN);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.MELON;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 3 + var1.nextInt(5);
    }

    @Override
    public int getDropCount(int var1, Random var2) {
        int var3 = this.getBaseDropCount(var2) + var2.nextInt(1 + var1);
        if (var3 > 9) {
            var3 = 9;
        }

        return var3;
    }
}

