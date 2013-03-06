package net.minecraft;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

final class Bootstrap__83464807 extends DispenseItemBehavior {
    @Override
    protected ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        Direction var3 = DispenserBlock.getDirection(var1.getBlockMetadata());
        World var4 = var1.getWorld();
        int var5 = var1.getBlockX() + var3.getOffsetX();
        int var6 = var1.getBlockY() + var3.getOffsetY();
        int var7 = var1.getBlockZ() + var3.getOffsetZ();
        PrimedTntEntity var8 = new PrimedTntEntity(var4, var5 + 0.5F, var6 + 0.5F, var7 + 0.5F, null);
        var4.addEntity(var8);
        var2.size--;
        return var2;
    }
}

