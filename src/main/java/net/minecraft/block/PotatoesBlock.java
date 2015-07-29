package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PotatoesBlock extends WheatBlock {
    @Override
    protected Item getSeedItem() {
        return Items.POTATO;
    }

    @Override
    protected Item getPlantItem() {
        return Items.POTATO;
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
        super.dropItems(world, blockPos, blockState, f, i);
        if (!world.isClient) {
            if (this.isMaxAge(blockState) && world.random.nextInt(50) == 0) {
                dropItem(world, blockPos, new ItemStack(Items.POISONOUS_POTATO));
            }
        }
    }
}

