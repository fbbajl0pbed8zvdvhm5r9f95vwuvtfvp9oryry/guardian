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

    public static void dropItems(World world, BlockPos blockPos, Inventory inventory) {
        dropItems(world, blockPos.getX(), blockPos.getY(), blockPos.getZ(), inventory);
    }

    public static void dropItems(World world, Entity entity, Inventory inventory) {
        dropItems(world, entity.x, entity.y, entity.z, inventory);
    }

    private static void dropItems(World world, double d, double e, double f, Inventory inventory) {
        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack itemStack = inventory.getItem(i);
            if (itemStack != null) {
                dropItem(world, d, e, f, itemStack);
            }
        }
    }

    private static void dropItem(World world, double d, double e, double f, ItemStack itemStack) {
        float g = RANDOM.nextFloat() * 0.8F + 0.1F;
        float h = RANDOM.nextFloat() * 0.8F + 0.1F;
        float i = RANDOM.nextFloat() * 0.8F + 0.1F;

        while (itemStack.size > 0) {
            int j = RANDOM.nextInt(21) + 10;
            if (j > itemStack.size) {
                j = itemStack.size;
            }

            itemStack.size -= j;
            ItemEntity itemEntity = new ItemEntity(world, d + g, e + h, f + i, new ItemStack(itemStack.getItem(), j, itemStack.getMetadata()));
            if (itemStack.hasNbt()) {
                itemEntity.getItem().setNbt((NbtCompound)itemStack.getNbt().copy());
            }

            float k = 0.05F;
            itemEntity.velocityX = RANDOM.nextGaussian() * k;
            itemEntity.velocityY = RANDOM.nextGaussian() * k + 0.2F;
            itemEntity.velocityZ = RANDOM.nextGaussian() * k;
            world.addEntity(itemEntity);
        }
    }
}

