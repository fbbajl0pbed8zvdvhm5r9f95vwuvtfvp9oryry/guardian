package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class MelonBlock extends GrowableBlock {
    protected MelonBlock() {
        super(Material.PUMPKIN, MapColor.LIME);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.MELON;
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return 3 + random.nextInt(5);
    }

    @Override
    public int getDropCount(BlockState blockState, int i, World world, BlockPos blockPos, Random random) {
        return Math.min(9, this.getBaseDropCount(blockState, random) + random.nextInt(1 + i));
    }

    @Override
    public StemBlock getStemBlock() {
        return (StemBlock)Blocks.MELON_STEM;
    }

    @Override
    public AttachedPlantStem getAttachedPlantStem() {
        return (AttachedPlantStem)Blocks.ATTACHED_MELON_STEM;
    }
}

