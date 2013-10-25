package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class OreBlock extends Block {
    public OreBlock() {
        super(Material.STONE);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        if (this == Blocks.COAL_ORE) {
            return Items.COAL;
        } else if (this == Blocks.DIAMOND_ORE) {
            return Items.DIAMOND;
        } else if (this == Blocks.LAPIS_LAZULI_ORE) {
            return Items.DYE;
        } else if (this == Blocks.EMERALD_ORE) {
            return Items.EMERALD;
        } else {
            return this == Blocks.NETHER_QUARTZ_ORE ? Items.QUARTZ : Item.fromBlock(this);
        }
    }

    @Override
    public int getDropCount(Random var1) {
        return this == Blocks.LAPIS_LAZULI_ORE ? 4 + var1.nextInt(5) : 1;
    }

    @Override
    public int getBonusDrops(int var1, Random var2) {
        if (var1 > 0 && Item.fromBlock(this) != this.method_398(0, var2, var1)) {
            int var3 = var2.nextInt(var1 + 2) - 1;
            if (var3 < 0) {
                var3 = 0;
            }

            return this.getDropCount(var2) * (var3 + 1);
        } else {
            return this.getDropCount(var2);
        }
    }

    @Override
    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        super.method_410(var1, var2, var3, var4, var5, var6, var7);
        if (this.method_398(var5, var1.random, var7) != Item.fromBlock(this)) {
            int var8 = 0;
            if (this == Blocks.COAL_ORE) {
                var8 = MathHelper.nextInt(var1.random, 0, 2);
            } else if (this == Blocks.DIAMOND_ORE) {
                var8 = MathHelper.nextInt(var1.random, 3, 7);
            } else if (this == Blocks.EMERALD_ORE) {
                var8 = MathHelper.nextInt(var1.random, 3, 7);
            } else if (this == Blocks.LAPIS_LAZULI_ORE) {
                var8 = MathHelper.nextInt(var1.random, 2, 5);
            } else if (this == Blocks.NETHER_QUARTZ_ORE) {
                var8 = MathHelper.nextInt(var1.random, 2, 5);
            }

            this.method_461(var1, var2, var3, var4, var8);
        }
    }

    @Override
    public int method_431(int var1) {
        return this == Blocks.LAPIS_LAZULI_ORE ? 4 : 0;
    }
}

