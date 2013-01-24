package net.minecraft;

import net.minecraft.block.Block;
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
        DispenserBlock.BEHAVIORS.put(Item.BOAT, new Bootstrap__5994497());
        Bootstrap__5121935 var0 = new Bootstrap__5121935();
        DispenserBlock.BEHAVIORS.put(Item.LAVA_BUCKET, var0);
        DispenserBlock.BEHAVIORS.put(Item.WATER_BUCKET, var0);
        DispenserBlock.BEHAVIORS.put(Item.BUCKET, new Bootstrap__1370944());
        DispenserBlock.BEHAVIORS.put(Item.FLINT_AND_STEEL, new Bootstrap__4614909());
        DispenserBlock.BEHAVIORS.put(Item.DYE, new Bootstrap__5104661());
        DispenserBlock.BEHAVIORS.put(Item.BY_ID[Block.TNT.id], new Bootstrap__8418764());
    }
}

