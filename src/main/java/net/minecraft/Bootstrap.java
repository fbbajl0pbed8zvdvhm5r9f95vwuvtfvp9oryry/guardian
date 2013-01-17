package net.minecraft;

import net.minecraft.block.DispenserBlock;
import net.minecraft.item.Item;

public class Bootstrap {
    public static void registerDispenseBehaviors() {
        DispenserBlock.BEHAVIORS.put(Item.ARROW, new Bootstrap__0673797());
        DispenserBlock.BEHAVIORS.put(Item.EGG, new Bootstrap__4440484());
        DispenserBlock.BEHAVIORS.put(Item.SNOWBALL, new Bootstrap__1736773());
        DispenserBlock.BEHAVIORS.put(Item.EXPERIENCE_BOTTLE, new Bootstrap__6289161());
        DispenserBlock.BEHAVIORS.put(Item.POTION, new Bootstrap__7525977());
        DispenserBlock.BEHAVIORS.put(Item.SPAWN_EGG, new Bootstrap__6886603());
        DispenserBlock.BEHAVIORS.put(Item.FIREWORKS, new Bootstrap__5226639());
        DispenserBlock.BEHAVIORS.put(Item.FIRE_CHARGE, new Bootstrap__4999413());
        Bootstrap__7123234 var0 = new Bootstrap__7123234();
        DispenserBlock.BEHAVIORS.put(Item.MINECART, var0);
        DispenserBlock.BEHAVIORS.put(Item.CHEST_MINECART, var0);
        DispenserBlock.BEHAVIORS.put(Item.FURNACE_MINECART, var0);
        DispenserBlock.BEHAVIORS.put(Item.TNT_MINECART, var0);
        DispenserBlock.BEHAVIORS.put(Item.BOAT, new Bootstrap__5994497());
        Bootstrap__5121935 var1 = new Bootstrap__5121935();
        DispenserBlock.BEHAVIORS.put(Item.LAVA_BUCKET, var1);
        DispenserBlock.BEHAVIORS.put(Item.WATER_BUCKET, var1);
        DispenserBlock.BEHAVIORS.put(Item.BUCKET, new Bootstrap__1370944());
    }
}

