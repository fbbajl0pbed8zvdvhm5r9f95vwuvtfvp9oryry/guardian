package net.minecraft.block.dispenser;

import net.minecraft.block.DispenserBlock;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.util.math.IPosition;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

public class DispenseItemBehavior implements DispenseBehavior {
    @Override
    public final ItemStack dispense(IBlockSource var1, ItemStack var2) {
        ItemStack var3 = this.dispenseItem(var1, var2);
        this.playSound(var1);
        this.doWorldEvent(var1, DispenserBlock.getDirection(var1.getBlockMetadata()));
        return var3;
    }

    protected ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        Direction var3 = DispenserBlock.getDirection(var1.getBlockMetadata());
        IPosition var4 = DispenserBlock.getDispensePos(var1);
        ItemStack var5 = var2.split(1);
        spawnItem(var1.getWorld(), var5, 6, var3, var4);
        return var2;
    }

    public static void spawnItem(World var0, ItemStack var1, int var2, Direction var3, IPosition var4) {
        double var5 = var4.getX();
        double var7 = var4.getY();
        double var9 = var4.getZ();
        if (var3.getAxis() == Direction__Axis.Y) {
            var7 -= 0.125;
        } else {
            var7 -= 0.15625;
        }

        ItemEntity var11 = new ItemEntity(var0, var5, var7, var9, var1);
        double var12 = var0.random.nextDouble() * 0.1 + 0.2;
        var11.velocityX = var3.getOffsetX() * var12;
        var11.velocityY = 0.2F;
        var11.velocityZ = var3.getOffsetZ() * var12;
        var11.velocityX = var11.velocityX + var0.random.nextGaussian() * 0.0075F * var2;
        var11.velocityY = var11.velocityY + var0.random.nextGaussian() * 0.0075F * var2;
        var11.velocityZ = var11.velocityZ + var0.random.nextGaussian() * 0.0075F * var2;
        var0.addEntity(var11);
    }

    protected void playSound(IBlockSource var1) {
        var1.getWorld().doEvent(1000, var1.getPos(), 0);
    }

    protected void doWorldEvent(IBlockSource var1, Direction var2) {
        var1.getWorld().doEvent(2000, var1.getPos(), this.toInt(var2));
    }

    private int toInt(Direction var1) {
        return var1.getOffsetX() + 1 + (var1.getOffsetZ() + 1) * 3;
    }
}

