package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public class SnowBlock extends Block {
    protected SnowBlock() {
        super(Material.SNOW);
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.SNOWBALL;
    }

    @Override
    public int getDropCount(Random var1) {
        return 4;
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (var1.getLightAtPos(LightType.BLOCK, var2) > 11) {
            this.dropAsItem(var1, var2, var1.getBlockState(var2), 0);
            var1.setAir(var2);
        }
    }
}

