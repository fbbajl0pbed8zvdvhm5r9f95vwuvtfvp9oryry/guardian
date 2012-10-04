package net.minecraft.server;

import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IBlockSource;

public class MinecraftServer__61132505 extends DispenseItemBehavior {
    public MinecraftServer__61132505(MinecraftServer var1) {
        this.f_41955619 = var1;
    }

    @Override
    public ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        Direction var3 = Direction.byId(var1.getBlockMetadata());
        double var4 = var1.getX() + var3.getOffsetX();
        double var6 = var1.getBlockY() + 0.2F;
        double var8 = var1.getZ() + var3.getOffsetZ();
        SpawnEggItem.spawnEntity(var1.getWorld(), var2.getMetadata(), var4, var6, var8);
        var2.split(1);
        return var2;
    }

    @Override
    protected void playSound(IBlockSource var1) {
        var1.getWorld().doEvent(1002, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
    }
}

