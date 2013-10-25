package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;

public class BookshelfBlock extends Block {
    public BookshelfBlock() {
        super(Material.WOOD);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return var1 != 1 && var1 != 0 ? super.getTexture(var1, var2) : Blocks.PLANKS.getSideTexture(var1);
    }

    @Override
    public int getDropCount(Random var1) {
        return 3;
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Items.BOOK;
    }
}

