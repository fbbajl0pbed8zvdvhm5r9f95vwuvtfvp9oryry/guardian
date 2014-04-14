package net.minecraft.block.dispenser;

import net.minecraft.block.DispenserBlock;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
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
        boolean var5 = var3.getAxis().isHorizontal();
        double var6 = var4.getX();
        double var8 = var4.getY() - (var5 ? 0.3 : 0.0);
        double var10 = var4.getZ();
        ItemEntity var12 = new ItemEntity(var0, var6, var8, var10, var1);
        double var13 = var0.random.nextDouble() * 0.1 + 0.2;
        var12.velocityX = var3.getOffsetX() * var13;
        var12.velocityY = 0.2F;
        var12.velocityZ = var3.getOffsetZ() * var13;
        var12.velocityX = var12.velocityX + var0.random.nextGaussian() * 0.0075F * var2;
        var12.velocityY = var12.velocityY + var0.random.nextGaussian() * 0.0075F * var2;
        var12.velocityZ = var12.velocityZ + var0.random.nextGaussian() * 0.0075F * var2;
        var0.addEntity(var12);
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

