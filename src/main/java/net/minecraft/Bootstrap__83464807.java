package net.minecraft;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

final class Bootstrap__83464807 extends DispenseItemBehavior {
    @Override
    protected ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        World var3 = var1.getWorld();
        BlockPos var4 = var1.getPos().offset(DispenserBlock.getDirection(var1.getBlockMetadata()));
        PrimedTntEntity var5 = new PrimedTntEntity(var3, var4.getX() + 0.5F, var4.getY() + 0.5F, var4.getZ() + 0.5F, null);
        var3.addEntity(var5);
        var3.playSound(var5, "game.tnt.primed", 1.0F, 1.0F);
        var2.size--;
        return var2;
    }
}

