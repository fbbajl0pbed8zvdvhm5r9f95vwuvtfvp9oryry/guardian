package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;

public class MelonBlock extends Block {
    protected MelonBlock(int var1) {
        super(var1, Material.PUMPKIN);
        this.sprite = 136;
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getSprite(int var1, int var2) {
        return var1 != 1 && var1 != 0 ? 136 : 137;
    }

    @Override
    public int getSprite(int var1) {
        return var1 != 1 && var1 != 0 ? 136 : 137;
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Item.MELON.id;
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

