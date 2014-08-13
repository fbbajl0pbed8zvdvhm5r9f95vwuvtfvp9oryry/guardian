package net.minecraft;

import java.io.PrintStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.FireBlock;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.PrintStreamLogger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Bootstrap {
    private static final PrintStream SYSOUT = System.out;
    private static boolean initialized = false;
    private static final Logger LOGGER = LogManager.getLogger();

    public static boolean isInitialized() {
        return initialized;
    }

    static void registerDispenseBehaviors() {
        DispenserBlock.BEHAVIORS.put(Items.ARROW, new Bootstrap__0673797());
        DispenserBlock.BEHAVIORS.put(Items.EGG, new Bootstrap__4440484());
        DispenserBlock.BEHAVIORS.put(Items.SNOWBALL, new Bootstrap__1736773());
        DispenserBlock.BEHAVIORS.put(Items.EXPERIENCE_BOTTLE, new Bootstrap__6289161());
        DispenserBlock.BEHAVIORS.put(Items.POTION, new Bootstrap__7525977());
        DispenserBlock.BEHAVIORS.put(Items.SPAWN_EGG, new Bootstrap__6886603());
        DispenserBlock.BEHAVIORS.put(Items.FIREWORKS, new Bootstrap__5226639());
        DispenserBlock.BEHAVIORS.put(Items.FIRE_CHARGE, new Bootstrap__4999413());
        DispenserBlock.BEHAVIORS.put(Items.BOAT, new Bootstrap__5994497());
        Bootstrap__5121935 var0 = new Bootstrap__5121935();
        DispenserBlock.BEHAVIORS.put(Items.LAVA_BUCKET, var0);
        DispenserBlock.BEHAVIORS.put(Items.WATER_BUCKET, var0);
        DispenserBlock.BEHAVIORS.put(Items.BUCKET, new Bootstrap__1370944());
        DispenserBlock.BEHAVIORS.put(Items.FLINT_AND_STEEL, new Bootstrap__4614909());
        DispenserBlock.BEHAVIORS.put(Items.DYE, new Bootstrap__5104661());
        DispenserBlock.BEHAVIORS.put(Item.byBlock(Blocks.TNT), new Bootstrap__8418764());
        DispenserBlock.BEHAVIORS.put(Items.SKULL, new Bootstrap__8541361());
        DispenserBlock.BEHAVIORS.put(Item.byBlock(Blocks.PUMPKIN), new Bootstrap__1930394());
        DispenserBlock.BEHAVIORS.put(Item.byBlock(Blocks.COMMAND_BLOCK), new Bootstrap__4565217());
    }

    public static void init() {
        if (!initialized) {
            initialized = true;
            if (LOGGER.isDebugEnabled()) {
                wrapPrintStreams();
            }

            Block.init();
            FireBlock.init();
            Item.init();
            Stats.init();
            registerDispenseBehaviors();
        }
    }

    private static void wrapPrintStreams() {
        System.setErr(new PrintStreamLogger("STDERR", System.err));
        System.setOut(new PrintStreamLogger("STDOUT", SYSOUT));
    }

    @Environment(EnvType.CLIENT)
    public static void sysout(String var0) {
        SYSOUT.println(var0);
    }
}

