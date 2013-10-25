package net.minecraft;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.FireBlock;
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
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;

public class Bootstrap {
    private static boolean initialized = false;

    static void setupDispenserBehavior() {
        DispenserBlock.BEHAVIOR_REGISTRY.put(Items.ARROW, new ArrowDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Items.EGG, new EggDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Items.SNOWBALL, new SnowballDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Items.EXPERIENCE_BOTTLE, new XPBottleDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Items.POTION, new PotionDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Items.SPAWN_EGG, new SpawnEggDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Items.FIREWORKS, new FireworksDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Items.FIRE_CHARGE, new FireballDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Items.BOAT, new BoatDispenserBehavior());
        FluidDispenserBehavior var0 = new FluidDispenserBehavior();
        DispenserBlock.BEHAVIOR_REGISTRY.put(Items.LAVA_BUCKET, var0);
        DispenserBlock.BEHAVIOR_REGISTRY.put(Items.WATER_BUCKET, var0);
        DispenserBlock.BEHAVIOR_REGISTRY.put(Items.BUCKET, new BucketDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Items.FLINT_AND_STEEL, new FlintAndStillDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Items.DYE, new DyeDispenserBehavior());
        DispenserBlock.BEHAVIOR_REGISTRY.put(Item.fromBlock(Blocks.TNT), new TNTDispenserBehavior());
    }

    public static void initialize() {
        if (!initialized) {
            initialized = true;
            Block.setup();
            FireBlock.registerDefaultFlammables();
            Item.setup();
            Stats.setup();
            setupDispenserBehavior();
        }
    }
}

