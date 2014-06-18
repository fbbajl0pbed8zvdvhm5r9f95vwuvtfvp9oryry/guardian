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
    public void dropItems(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        super.dropItems(var1, var2, var3, var4, var5);
        if (!var1.isClient) {
            if ((Integer)var3.get(AGE) >= 7 && var1.random.nextInt(50) == 0) {
                this.dropItem(var1, var2, new ItemStack(Items.POISONOUS_POTATO));
            }
        }
    }
}

