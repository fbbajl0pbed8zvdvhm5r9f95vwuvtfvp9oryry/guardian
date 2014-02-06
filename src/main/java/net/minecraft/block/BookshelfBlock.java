package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.Direction;

public class BookshelfBlock extends Block {
    public BookshelfBlock() {
        super(Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return var1 != Direction.UP && var1 != Direction.DOWN ? super.getSprite(var1, var2) : Blocks.PLANKS.getSprite(var1);
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 3;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.BOOK;
    }

    @Override
    public int getRenderType() {
        return 43;
    }
}

