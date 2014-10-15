package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;

public class MelonBlock extends Block {
    protected MelonBlock() {
        super(Material.PUMPKIN, MaterialColor.LIME);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.MELON;
    }

    @Override
    public int getDropCount(Random var1) {
        return 3 + var1.nextInt(5);
    }

    @Override
    public int getBonusDrops(int var1, Random var2) {
        return Math.min(9, this.getDropCount(var2) + var2.nextInt(1 + var1));
    }
}

