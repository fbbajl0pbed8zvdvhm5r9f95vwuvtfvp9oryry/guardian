package net.minecraft.util;

import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ItemScatterer {
    private static final Random RANDOM = new Random();

    public static void spawn(World var0, BlockPos var1, Inventory var2) {
        spawn(var0, var1.getX(), var1.getY(), var1.getZ(), var2);
    }

    public static void spawn(World var0, Entity var1, Inventory var2) {
        spawn(var0, var1.x, var1.y, var1.z, var2);
    }

    private static void spawn(World var0, double var1, double var3, double var5, Inventory var7) {
        for (int var8 = 0; var8 < var7.getInvSize(); var8++) {
            ItemStack var9 = var7.getInvStack(var8);
            if (var9 != null) {
                spawnItemStack(var0, var1, var3, var5, var9);
            }
        }
    }

    private static void spawnItemStack(World var0, double var1, double var3, double var5, ItemStack var7) {
        float var8 = RANDOM.nextFloat() * 0.8F + 0.1F;
        float var9 = RANDOM.nextFloat() * 0.8F + 0.1F;
        float var10 = RANDOM.nextFloat() * 0.8F + 0.1F;

        while (var7.count > 0) {
            int var11 = RANDOM.nextInt(21) + 10;
            if (var11 > var7.count) {
                var11 = var7.count;
            }

            var7.count -= var11;
            ItemEntity var12 = new ItemEntity(var0, var1 + var8, var3 + var9, var5 + var10, new ItemStack(var7.getItem(), var11, var7.getData()));
            if (var7.hasNbt()) {
                var12.getItemStack().setNbt((NbtCompound)var7.getNbt().copy());
            }

            float var13 = 0.05F;
            var12.velocityX = RANDOM.nextGaussian() * var13;
            var12.velocityY = RANDOM.nextGaussian() * var13 + 0.2F;
            var12.velocityZ = RANDOM.nextGaussian() * var13;
            var0.spawnEntity(var12);
        }
    }
}

