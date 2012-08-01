package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.itemgroup.ItemGroup;

public class MelonBlock extends Block {
    protected MelonBlock(int var1) {
        super(var1, Material.PUMPKIN);
        this.field_439 = 136;
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int method_396(int var1, int var2) {
        return var1 != 1 && var1 != 0 ? 136 : 137;
    }

    @Override
    public int method_395(int var1) {
        return var1 != 1 && var1 != 0 ? 136 : 137;
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Item.MELON.id;
    }

    @Override
    public int getDropCount(Random var1) {
        return 3 + var1.nextInt(5);
    }

    @Override
    public int getBonusDrops(int var1, Random var2) {
        int var3 = this.getDropCount(var2) + var2.nextInt(1 + var1);
        if (var3 > 9) {
            var3 = 9;
        }

        return var3;
    }
}

