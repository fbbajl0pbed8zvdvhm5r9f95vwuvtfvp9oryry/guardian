package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ShearsItem extends Item {
    public ShearsItem() {
        this.setMaxStackSize(1);
        this.setMaxDamage(238);
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
    }

    @Override
    public boolean mineBlock(ItemStack var1, World var2, Block var3, BlockPos var4, LivingEntity var5) {
        if (var3.getMaterial() != Material.LEAVES
            && var3 != Blocks.WEB
            && var3 != Blocks.TALLGRASS
            && var3 != Blocks.VINE
            && var3 != Blocks.TRIPWIRE
            && var3 != Blocks.WOOL) {
            return super.mineBlock(var1, var2, var3, var4, var5);
        }

        var1.takeDamageAndBreak(1, var5);
        return true;
    }

    @Override
    public boolean canMineBlock(Block var1) {
        return var1 == Blocks.WEB || var1 == Blocks.REDSTONE_WIRE || var1 == Blocks.TRIPWIRE;
    }

    @Override
    public float getMiningSpeed(ItemStack var1, Block var2) {
        if (var2 == Blocks.WEB || var2.getMaterial() == Material.LEAVES) {
            return 15.0F;
        } else {
            return var2 == Blocks.WOOL ? 5.0F : super.getMiningSpeed(var1, var2);
        }
    }
}

