package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;

public class BookshelfBlock extends Block {
    public BookshelfBlock(int var1, int var2) {
        super(var1, var2, Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getSprite(int var1) {
        return var1 <= 1 ? 4 : this.sprite;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 3;
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Item.BOOK.id;
    }
}

