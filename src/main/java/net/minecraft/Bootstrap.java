package net.minecraft;

import net.minecraft.block.DispenserBlock;
import net.minecraft.item.Item;

public class Bootstrap {
    public static void registerDispenseBehaviors() {
        DispenserBlock.BEHAVIORS.put(Item.ARROW, new Bootstrap__10164769());
        DispenserBlock.BEHAVIORS.put(Item.EGG, new Bootstrap__14030265());
        DispenserBlock.BEHAVIORS.put(Item.SNOWBALL, new Bootstrap__91057592());
        DispenserBlock.BEHAVIORS.put(Item.EXPERIENCE_BOTTLE, new Bootstrap__29490797());
        DispenserBlock.BEHAVIORS.put(Item.POTION, new Bootstrap__45686073());
        DispenserBlock.BEHAVIORS.put(Item.SPAWN_EGG, new Bootstrap__61132505());
        DispenserBlock.BEHAVIORS.put(Item.FIREWORKS, new Bootstrap__26924956());
        DispenserBlock.BEHAVIORS.put(Item.FIRE_CHARGE, new Bootstrap__45763565());
        Bootstrap__78919150 var0 = new Bootstrap__78919150();
        DispenserBlock.BEHAVIORS.put(Item.MINECART, var0);
        DispenserBlock.BEHAVIORS.put(Item.CHEST_MINECART, var0);
        DispenserBlock.BEHAVIORS.put(Item.FURNACE_MINECART, var0);
        DispenserBlock.BEHAVIORS.put(Item.TNT_MINECART, var0);
        DispenserBlock.BEHAVIORS.put(Item.BOAT, new Bootstrap__44668523());
        Bootstrap__49887269 var1 = new Bootstrap__49887269();
        DispenserBlock.BEHAVIORS.put(Item.LAVA_BUCKET, var1);
        DispenserBlock.BEHAVIORS.put(Item.WATER_BUCKET, var1);
        DispenserBlock.BEHAVIORS.put(Item.BUCKET, new Bootstrap__73665004());
    }
}

