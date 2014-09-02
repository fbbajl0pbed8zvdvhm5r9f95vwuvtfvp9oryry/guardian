package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ShearsItem extends Item {
    public ShearsItem() {
        this.setMaxCount(1);
        this.setMaxDamage(238);
        this.setItemGroup(ItemGroup.TOOLS);
    }

    @Override
    public boolean onBlockBroken(ItemStack var1, World var2, Block var3, BlockPos var4, LivingEntity var5) {
        if (var3.getMaterial() != Material.FOLIAGE
            && var3 != Blocks.COBWEB
            && var3 != Blocks.TALLGRASS
            && var3 != Blocks.VINE
            && var3 != Blocks.TRIPWIRE
            && var3 != Blocks.WOOL) {
            return super.onBlockBroken(var1, var2, var3, var4, var5);
        }

        var1.damage(1, var5);
        return true;
    }

    @Override
    public boolean isEffectiveOn(Block var1) {
        return var1 == Blocks.COBWEB || var1 == Blocks.REDSTONE_WIRE || var1 == Blocks.TRIPWIRE;
    }

    @Override
    public float getMiningSpeedMultiplier(ItemStack var1, Block var2) {
        if (var2 == Blocks.COBWEB || var2.getMaterial() == Material.FOLIAGE) {
            return 15.0F;
        } else {
            return var2 == Blocks.WOOL ? 5.0F : super.getMiningSpeedMultiplier(var1, var2);
        }
    }
}

