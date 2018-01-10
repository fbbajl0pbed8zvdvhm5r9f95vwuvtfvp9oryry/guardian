package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SeaLanternBlock extends Block {
    public SeaLanternBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public int getDropCount(BlockState blockState, int i, World world, BlockPos blockPos, Random random) {
        return MathHelper.clamp(this.getBaseDropCount(blockState, random) + random.nextInt(i + 1), 1, 5);
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.PRISMARINE_CRYSTALS;
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return 2 + random.nextInt(2);
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }
}

