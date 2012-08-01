package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.itemgroup.ItemGroup;

public class BookshelfBlock extends Block {
    public BookshelfBlock(int var1, int var2) {
        super(var1, var2, Material.WOOD);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int method_395(int var1) {
        return var1 <= 1 ? 4 : this.field_439;
    }

    @Override
    public int getDropCount(Random var1) {
        return 3;
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Item.BOOK.id;
    }
}

