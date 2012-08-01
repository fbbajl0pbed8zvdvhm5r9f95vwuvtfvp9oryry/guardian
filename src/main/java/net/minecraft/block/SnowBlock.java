package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public class SnowBlock extends Block {
    protected SnowBlock(int var1, int var2) {
        super(var1, var2, Material.SNOW);
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Item.SNOWBALL.id;
    }

    @Override
    public int getDropCount(Random var1) {
        return 4;
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (var1.method_3667(LightType.BLOCK, var2, var3, var4) > 11) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_3690(var2, var3, var4, 0);
        }
    }
}

