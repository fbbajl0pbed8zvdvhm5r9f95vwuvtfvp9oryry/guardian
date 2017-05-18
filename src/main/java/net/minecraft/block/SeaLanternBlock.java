package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldView;

public class SeaLanternBlock extends Block {
    public SeaLanternBlock(Material material) {
        super(material);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 2 + random.nextInt(2);
    }

    @Override
    public int getDropCount(int i, Random random) {
        return MathHelper.clamp(this.getBaseDropCount(random) + random.nextInt(i + 1), 1, 5);
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.PRISMARINE_CRYSTALS;
    }

    @Override
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return MapColor.QUARTZ;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }
}

