package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class OreBlock extends Block {
    public OreBlock() {
        this(Material.STONE.getColor());
    }

    public OreBlock(MaterialColor var1) {
        super(Material.STONE, var1);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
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
        if (var1 > 0 && Item.fromBlock(this) != this.getDropItem((BlockState)this.getStateManager().getBlockStates().iterator().next(), var2, var1)) {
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
    public void randomDropAsItem(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        super.randomDropAsItem(var1, var2, var3, var4, var5);
        if (this.getDropItem(var3, var1.random, var5) != Item.fromBlock(this)) {
            int var6 = 0;
            if (this == Blocks.COAL_ORE) {
                var6 = MathHelper.nextInt(var1.random, 0, 2);
            } else if (this == Blocks.DIAMOND_ORE) {
                var6 = MathHelper.nextInt(var1.random, 3, 7);
            } else if (this == Blocks.EMERALD_ORE) {
                var6 = MathHelper.nextInt(var1.random, 3, 7);
            } else if (this == Blocks.LAPIS_LAZULI_ORE) {
                var6 = MathHelper.nextInt(var1.random, 2, 5);
            } else if (this == Blocks.NETHER_QUARTZ_ORE) {
                var6 = MathHelper.nextInt(var1.random, 2, 5);
            }

            this.dropExperience(var1, var2, var6);
        }
    }

    @Override
    public int getMeta(World var1, BlockPos var2) {
        return 0;
    }

    @Override
    public int getMeta(BlockState var1) {
        return this == Blocks.LAPIS_LAZULI_ORE ? DyeColor.BLUE.getSwappedId() : 0;
    }
}

