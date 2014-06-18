package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;

public class SeaLanternBlock extends Block {
    public SeaLanternBlock(Material var1) {
        super(var1);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 2 + var1.nextInt(2);
    }

    @Override
    public int getDropCount(int var1, Random var2) {
        return MathHelper.clamp(this.getBaseDropCount(var2) + var2.nextInt(var1 + 1), 1, 5);
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.PRISMARINE_CRYSTALS;
    }

    @Override
    public MapColor getMapColor(BlockState var1) {
        return MapColor.QUARTZ;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }
}

