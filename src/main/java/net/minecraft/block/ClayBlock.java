package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public class ClayBlock extends Block {
    public ClayBlock() {
        super(Material.CLAY);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Nullable
    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.CLAY_BALL;
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 4;
    }
}

