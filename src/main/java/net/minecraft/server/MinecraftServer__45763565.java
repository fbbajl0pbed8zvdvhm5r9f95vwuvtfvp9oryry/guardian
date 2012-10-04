package net.minecraft.server;

import java.util.Random;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.IPosition;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

public class MinecraftServer__45763565 extends DispenseItemBehavior {
    public MinecraftServer__45763565(MinecraftServer var1) {
        this.f_42190715 = var1;
    }

    @Override
    public ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        Direction var3 = Direction.byId(var1.getBlockMetadata());
        IPosition var4 = DispenserBlock.getDispensePos(var1);
        double var5 = var4.getX() + var3.getOffsetX() * 0.3F;
        double var7 = var4.getY();
        double var9 = var4.getZ() + var3.getOffsetZ() * 0.3F;
        World var11 = var1.getWorld();
        Random var12 = var11.random;
        double var13 = var12.nextGaussian() * 0.05 + var3.getOffsetX();
        double var15 = var12.nextGaussian() * 0.05;
        double var17 = var12.nextGaussian() * 0.05 + var3.getOffsetZ();
        var11.addEntity(new SmallFireballEntity(var11, var5, var7, var9, var13, var15, var17));
        var2.split(1);
        return var2;
    }

    @Override
    protected void playSound(IBlockSource var1) {
        var1.getWorld().doEvent(1009, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
    }
}

