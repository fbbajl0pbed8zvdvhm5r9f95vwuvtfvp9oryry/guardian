package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.MathHelper;

public class GlowstoneBlock extends Block {
    public GlowstoneBlock(int var1, int var2, Material var3) {
        super(var1, var2, var3);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int getBonusDrops(int var1, Random var2) {
        return MathHelper.clamp(this.getDropCount(var2) + var2.nextInt(var1 + 1), 1, 4);
    }

    @Override
    public int getDropCount(Random var1) {
        return 2 + var1.nextInt(3);
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Item.GLOWSTONE.id;
    }
}

