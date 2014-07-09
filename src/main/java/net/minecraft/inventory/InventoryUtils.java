package net.minecraft.inventory;

import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class InventoryUtils {
    private static final Random RANDOM = new Random();

    public static void dropItems(World var0, BlockPos var1, Inventory var2) {
        dropItems(var0, var1.getX(), var1.getY(), var1.getZ(), var2);
    }

    public static void dropItems(World var0, Entity var1, Inventory var2) {
        dropItems(var0, var1.x, var1.y, var1.z, var2);
    }

    private static void dropItems(World var0, double var1, double var3, double var5, Inventory var7) {
        for (int var8 = 0; var8 < var7.getSize(); var8++) {
            ItemStack var9 = var7.getItem(var8);
            if (var9 != null) {
                dropItem(var0, var1, var3, var5, var9);
            }
        }
    }

    private static void dropItem(World var0, double var1, double var3, double var5, ItemStack var7) {
        float var8 = RANDOM.nextFloat() * 0.8F + 0.1F;
        float var9 = RANDOM.nextFloat() * 0.8F + 0.1F;
        float var10 = RANDOM.nextFloat() * 0.8F + 0.1F;

        while (var7.size > 0) {
            int var11 = RANDOM.nextInt(21) + 10;
            if (var11 > var7.size) {
                var11 = var7.size;
            }

            var7.size -= var11;
            ItemEntity var12 = new ItemEntity(var0, var1 + var8, var3 + var9, var5 + var10, new ItemStack(var7.getItem(), var11, var7.getMetadata()));
            if (var7.hasNbt()) {
                var12.getItem().setNbt((NbtCompound)var7.getNbt().copy());
            }

            float var13 = 0.05F;
            var12.velocityX = RANDOM.nextGaussian() * var13;
            var12.velocityY = RANDOM.nextGaussian() * var13 + 0.2F;
            var12.velocityZ = RANDOM.nextGaussian() * var13;
            var0.addEntity(var12);
        }
    }
}

