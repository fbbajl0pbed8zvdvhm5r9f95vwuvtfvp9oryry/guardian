package net.minecraft.block.dispenser;

import net.minecraft.class_2558;
import net.minecraft.block.DispenserBlock;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;

public class ItemDispenserBehavior implements DispenserBehavior {
    @Override
    public final ItemStack dispense(BlockPointer var1, ItemStack var2) {
        ItemStack var3 = this.dispenseSilently(var1, var2);
        this.playSound(var1);
        this.spawnParticles(var1, DispenserBlock.getDirection(var1.getBlockStateData()));
        return var3;
    }

    protected ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        Direction var3 = DispenserBlock.getDirection(var1.getBlockStateData());
        Position var4 = DispenserBlock.getPosition(var1);
        ItemStack var5 = var2.split(1);
        spawnItem(var1.getWorld(), var5, 6, var3, var4);
        return var2;
    }

    public static void spawnItem(World var0, ItemStack var1, int var2, Direction var3, Position var4) {
        double var5 = var4.getX();
        double var7 = var4.getY();
        double var9 = var4.getZ();
        if (var3.method_10538() == class_2558.Y) {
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
        var0.spawnEntity(var11);
    }

    protected void playSound(BlockPointer var1) {
        var1.getWorld().syncGlobalEvent(1000, var1.getBlockPos(), 0);
    }

    protected void spawnParticles(BlockPointer var1, Direction var2) {
        var1.getWorld().syncGlobalEvent(2000, var1.getBlockPos(), this.getDataFromDirection(var2));
    }

    private int getDataFromDirection(Direction var1) {
        return var1.getOffsetX() + 1 + (var1.getOffsetZ() + 1) * 3;
    }
}

