package net.minecraft;

import net.minecraft.block.Block;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.ArrowDispenserBehavior;
import net.minecraft.block.dispenser.BoatDispenserBehavior;
import net.minecraft.block.dispenser.BucketDispenserBehavior;
import net.minecraft.block.dispenser.DyeDispenserBehavior;
import net.minecraft.block.dispenser.EggDispenserBehavior;
import net.minecraft.block.dispenser.FireballDispenserBehavior;
import net.minecraft.block.dispenser.FireworksDispenserBehavior;
import net.minecraft.block.dispenser.FlintAndStillDispenserBehavior;
import net.minecraft.block.dispenser.FluidDispenserBehavior;
import net.minecraft.block.dispenser.PotionDispenserBehavior;
import net.minecraft.block.dispenser.SnowballDispenserBehavior;
import net.minecraft.block.dispenser.SpawnEggDispenserBehavior;
import net.minecraft.block.dispenser.TNTDispenserBehavior;
import net.minecraft.block.dispenser.XPBottleDispenserBehavior;
import net.minecraft.item.Item;

public class Bootstrap {
    public static void registerDispenserBehaviors() {
        DispenserBlock.BEHAVIOR_REGISTRY.put(Item.ARROW, new ArrowDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Item.EGG, new EggDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Item.SNOWBALL, new SnowballDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Item.XP_BOTTLE, new XPBottleDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Item.POTION, new PotionDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Item.SPAWN_EGG, new SpawnEggDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Item.FIREWORKS, new FireworksDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Item.FIREBALL, new FireballDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Item.BOAT, new BoatDispenserBehavior());
        FluidDispenserBehavior var0 = new FluidDispenserBehavior();
        DispenserBlock.BEHAVIOR_REGISTRY.put(Item.LAVA_BUCKET, var0);
        DispenserBlock.BEHAVIOR_REGISTRY.put(Item.WATER_BUCKET, var0);
        DispenserBlock.BEHAVIOR_REGISTRY.put(Item.BUCKET, new BucketDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Item.FLINT_AND_STEEL, new FlintAndStillDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Item.DYES, new DyeDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Item.ITEMS[Block.TNT.id], new TNTDispenserBehavior());
    }
}

