package net.minecraft.block.dispenser;

import java.util.Random;
import net.minecraft.block.DispenserBlock;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;

public class FireballDispenserBehavior extends ItemDispenserBehavior {
    public FireballDispenserBehavior(MinecraftServer var1) {
        this.field_5294 = var1;
    }

    @Override
    public ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        Direction var3 = Direction.getById(var1.getBlockStateData());
        Position var4 = DispenserBlock.getPosition(var1);
        double var5 = var4.getX() + var3.getOffsetX() * 0.3F;
        double var7 = var4.getY();
        double var9 = var4.getZ() + var3.getOffsetZ() * 0.3F;
        World var11 = var1.getWorld();
        Random var12 = var11.random;
        double var13 = var12.nextGaussian() * 0.05 + var3.getOffsetX();
        double var15 = var12.nextGaussian() * 0.05;
        double var17 = var12.nextGaussian() * 0.05 + var3.getOffsetZ();
        var11.spawnEntity(new SmallFireballEntity(var11, var5, var7, var9, var13, var15, var17));
        var2.split(1);
        return var2;
    }

    @Override
    protected void playSound(BlockPointer var1) {
        var1.getWorld().dispatchEvent(1009, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
    }
}

