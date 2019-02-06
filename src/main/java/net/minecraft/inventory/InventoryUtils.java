package net.minecraft.inventory;

import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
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
            dropItem(world, d, e, f, inventory.getItem(i));
        }
    }

    public static void m_04932775(World world, BlockPos blockPos, DefaultedList<ItemStack> defaultedList) {
        defaultedList.forEach(itemStack -> dropItem(world, blockPos.getX(), blockPos.getY(), blockPos.getZ(), itemStack));
    }

    public static void dropItem(World world, double d, double e, double f, ItemStack itemStack) {
        double g = EntityType.ITEM.m_20079164();
        double h = 1.0 - g;
        double i = g / 2.0;
        double j = Math.floor(d) + RANDOM.nextDouble() * h + i;
        double k = Math.floor(e) + RANDOM.nextDouble() * h;
        double l = Math.floor(f) + RANDOM.nextDouble() * h + i;

        while (!itemStack.isEmpty()) {
            ItemEntity itemEntity = new ItemEntity(world, j, k, l, itemStack.split(RANDOM.nextInt(21) + 10));
            float m = 0.05F;
            itemEntity.velocityX = RANDOM.nextGaussian() * 0.05F;
            itemEntity.velocityY = RANDOM.nextGaussian() * 0.05F + 0.2F;
            itemEntity.velocityZ = RANDOM.nextGaussian() * 0.05F;
            world.addEntity(itemEntity);
        }
    }
}

