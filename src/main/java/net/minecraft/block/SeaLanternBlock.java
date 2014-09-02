package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.MathHelper;

public class SeaLanternBlock extends Block {
    public SeaLanternBlock(Material var1) {
        super(var1);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int getDropCount(Random var1) {
        return 2 + var1.nextInt(2);
    }

    @Override
    public int getBonusDrops(int var1, Random var2) {
        return MathHelper.clamp(this.getDropCount(var2) + var2.nextInt(var1 + 1), 1, 5);
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.PRISMARINE_CRYSTALS;
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        return MaterialColor.QUARTZ;
    }

    @Override
    protected boolean requiresSilkTouch() {
        return true;
    }
}

