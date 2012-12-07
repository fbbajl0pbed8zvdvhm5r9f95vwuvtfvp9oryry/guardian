package net.minecraft.server;

import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IBlockSource;

public class MinecraftServer__26924956 extends DispenseItemBehavior {
    public MinecraftServer__26924956(MinecraftServer var1) {
        this.f_40202596 = var1;
    }

    @Override
    public ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        Direction var3 = Direction.byId(var1.getBlockMetadata());
        double var4 = var1.getX() + var3.getOffsetX();
        double var6 = var1.getBlockY() + 0.2F;
        double var8 = var1.getZ() + var3.getOffsetZ();
        FireworksEntity var10 = new FireworksEntity(var1.getWorld(), var4, var6, var8, var2);
        var1.getWorld().addEntity(var10);
        var2.split(1);
        return var2;
    }

    @Override
    protected void playSound(IBlockSource var1) {
        var1.getWorld().doEvent(1002, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
    }
}

