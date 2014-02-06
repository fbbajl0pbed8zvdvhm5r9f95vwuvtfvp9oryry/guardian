package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public class SnowBlock extends Block {
    protected SnowBlock() {
        super(Material.SNOW);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.SNOWBALL;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 4;
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (var1.getLight(LightType.BLOCK, var2) > 11) {
            this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
            var1.removeBlock(var2);
        }
    }

    @Override
    public int getRenderType() {
        return 43;
    }
}

